package org.cloud.jeonse.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.cloud.jeonse.dto.BuildingCacheDTO;
import org.cloud.jeonse.dto.BuildingDTO;
import org.cloud.jeonse.dto.BuildingTitleApiResponse;
import org.cloud.jeonse.dto.BuildingUnitDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.external.BuildingApiClient;
import org.cloud.jeonse.mapper.BuildingMapper;
import org.cloud.jeonse.service.BuildingCacheService;
import org.cloud.jeonse.service.BuildingService;
import org.cloud.jeonse.util.AddressUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.cloud.jeonse.util.HouseTypeUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildingCacheServiceImpl
        implements BuildingCacheService {

    private final BuildingMapper buildingMapper;
    private final BuildingApiClient buildingApiClient;
    private final BuildingService buildingService;

    private static final int CACHE_DAYS = 7;

    @Override
    @Transactional
    public BuildingCacheDTO getBuildingCache(String pnu) {

        AddressUtil.validatePnu(pnu);

        LocalDateTime cutoff =
                LocalDateTime.now().minusDays(CACHE_DAYS);

        // 1. 기존 캐시 조회
        List<BuildingDTO> cachedBuildings =
                buildingMapper.findBuildingsByPnu(
                        pnu, cutoff);

        List<BuildingUnitDTO> cachedUnits =
                buildingMapper.findUnitsByPnu(
                        pnu, cutoff);

        // 2. 유효한 캐시 확인
        if (isValidCache(cachedBuildings, cachedUnits)) {

            log.info("건축물대장 CACHE 조회: pnu={}", pnu);

            cachedUnits.forEach(this::applyHouseType);

            return new BuildingCacheDTO(
                    pnu,
                    "CACHE",
                    cachedBuildings,
                    cachedUnits
            );
        }

        log.info("건축물대장 API 조회: pnu={}", pnu);

        // 3. 표제부 전체 조회
        List<BuildingTitleApiResponse.Item> titles =
                buildingApiClient.getAllTitleInfo(pnu);

        if (titles.isEmpty()) {

            return new BuildingCacheDTO(
                    pnu, "API", List.of(), List.of());
        }

        // 4. 전유부 및 전유공용면적 조회
        List<BuildingUnitDTO> units =
                buildingService.getUnitsByPnu(pnu);

        // 5. 표제부 DTO 변환
        List<BuildingDTO> buildings = new ArrayList<>();

        Set<String> seenIds = new HashSet<>();

        LocalDateTime fetchedAt =
                LocalDateTime.now().withNano(0);

        for (BuildingTitleApiResponse.Item title : titles) {

            String pk = title.getMgmBldrgstPk();

            if (pk == null || pk.isBlank()
                    || !seenIds.add(pk)) {

                throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "표제부 관리번호가 올바르지 않습니다.");
            }

            BuildingDTO dto =
                    convertBuilding(pnu, title);

            dto.setFetchedAt(fetchedAt);

            buildings.add(dto);
        }

        // 6. 호실 정보 검증 및 주소 보완
        for (BuildingUnitDTO unit : units) {

            if (unit.getUnitHo() == null
                    || unit.getUnitHo().isBlank()) {

                throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "호실 정보가 올바르지 않습니다.");
            }

            unit.setSggCd(pnu.substring(0, 5));
            unit.setUmdCd(pnu.substring(5, 10));
            unit.setLandType(pnu.substring(10, 11));

            unit.setFetchedAt(fetchedAt);
        }

        // 7. 건물 정보 저장
        for (BuildingDTO building : buildings) {

            buildingMapper.upsertBuilding(building);

            Long buildingId =
                buildingMapper.findBuildingIdByMgmPk(
                    building.getMgmBldrgstPk());

            building.setBuildingId(buildingId);
        }

        // 8. 소속 건물 연결 및 호실 저장
        for (BuildingUnitDTO unit : units) {

            Long buildingId =
                    matchBuildingId(unit, buildings);

            unit.setBuildingId(buildingId);

            buildingMapper.upsertUnit(unit);
        }

        // 9. 저장된 데이터 재조회
        List<BuildingDTO> savedBuildings =
                buildingMapper.findBuildingsByPnu(
                        pnu, fetchedAt);

        List<BuildingUnitDTO> savedUnits =
                buildingMapper.findUnitsByPnu(
                        pnu, fetchedAt);

        savedUnits.forEach(this::applyHouseType);

        return new BuildingCacheDTO(
                pnu,
                "API",
                savedBuildings,
                savedUnits
        );
    }

    // 캐시 유효성 확인
    private boolean isValidCache(
            List<BuildingDTO> buildings,
            List<BuildingUnitDTO> units) {

        if (buildings.isEmpty() || units.isEmpty()) {
            return false;
        }

        LocalDateTime fetchedAt =
                buildings.get(0).getFetchedAt();

        if (fetchedAt == null) {
            return false;
        }

        boolean sameBuildingTime = buildings.stream()
                .allMatch(b -> Objects.equals(
                        fetchedAt, b.getFetchedAt()));

        boolean sameUnitTime = units.stream()
                .allMatch(u -> Objects.equals(
                        fetchedAt, u.getFetchedAt()));

        // 소속 건물이 지정된 호실의 건물 ID 검증
        Set<Long> buildingIds = new HashSet<>();

        for (BuildingDTO building : buildings) {
            buildingIds.add(building.getBuildingId());
        }

        boolean validRelations = units.stream()
                .allMatch(unit ->
                        unit.getBuildingId() == null
                        || buildingIds.contains(
                                unit.getBuildingId()));

        return sameBuildingTime
                && sameUnitTime
                && validRelations;
    }

    // 표제부 DTO 변환
    private BuildingDTO convertBuilding(
            String pnu,
            BuildingTitleApiResponse.Item item) {

        BuildingDTO dto = new BuildingDTO();

        dto.setMgmBldrgstPk(item.getMgmBldrgstPk());

        // 주소 정보
        dto.setPnu(pnu);
        dto.setFullCd(pnu.substring(0, 10));
        dto.setSggCd(pnu.substring(0, 5));
        dto.setUmdCd(pnu.substring(5, 10));

        dto.setPlatGbCd(
                AddressUtil.getPlatGbCdFromPnu(pnu));

        dto.setLandType(pnu.substring(10, 11));

        dto.setJibunMain(
                AddressUtil.getBunFromPnu(pnu));

        dto.setJibunSub(
                AddressUtil.getJiFromPnu(pnu));

        dto.setAddressRoad(
                normalizeText(item.getNewPlatPlc()));

        dto.setAddressJibun(
                normalizeText(item.getPlatPlc()));

        // 건물 정보
        dto.setBuildingNm(
                normalizeText(item.getBldNm()));

        dto.setBuildingDong(
                normalizeText(item.getDongNm()));

        dto.setRegstrGbCd(item.getRegstrGbCd());
        dto.setRegstrKindCd(item.getRegstrKindCd());
        dto.setMainAtchGbCd(item.getMainAtchGbCd());

        dto.setMainPurposeCd(item.getMainPurpsCd());
        dto.setMainPurposeNm(item.getMainPurpsCdNm());
        dto.setEtcPurpose(item.getEtcPurps());

        dto.setStructureNm(item.getStrctCdNm());

        dto.setApprovalDate(
                parseDate(item.getUseAprDay()));

        // 층수 및 세대 정보
        dto.setGroundFloorCnt(item.getGrndFlrCnt());
        dto.setUndergroundFloorCnt(item.getUgrndFlrCnt());
        dto.setHouseholdCnt(item.getHhldCnt());

        // 면적 정보
        dto.setLandArea(item.getPlatArea());
        dto.setBuildingArea(item.getArchArea());
        dto.setTotalArea(item.getTotArea());

        // 위반 여부 미확인
        dto.setIsViolation(null);

        dto.setRegistryCreatedDate(
                parseDate(item.getCrtnDay()));

        return dto;
    }

    // 호실의 소속 건물 확인
    private Long matchBuildingId(
            BuildingUnitDTO unit,
            List<BuildingDTO> buildings) {

        String unitBuildingNm =
                normalizeText(unit.getBuildingNm());

        String unitDong =
                normalizeText(unit.getBuildingDong());

        if (unitBuildingNm == null) {
            return null;
        }

        List<BuildingDTO> candidates = buildings.stream()

                .filter(b -> "2".equals(b.getRegstrGbCd()))

                .filter(b -> Objects.equals(
                        unitBuildingNm,
                        normalizeText(b.getBuildingNm())))

                .filter(b -> Objects.equals(
                        unitDong,
                        normalizeText(b.getBuildingDong())))

                .toList();

        if (candidates.size() == 1) {
            return candidates.get(0).getBuildingId();
        }

        return null;
    }

    // DB 조회 후 주택 유형 재계산
    private void applyHouseType(BuildingUnitDTO unit) {

        String purposeCode = unit.getPurposeCd();

        unit.setHouseType(
                HouseTypeUtil.fromPurposeCode(
                        purposeCode));

        unit.setHouseSubType(
                HouseTypeUtil.subTypeFromPurposeCode(
                        purposeCode));
    }

    // 문자열 정규화
    private String normalizeText(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    // 날짜 변환
    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return LocalDate.parse(
                    value.trim(),
                    DateTimeFormatter.BASIC_ISO_DATE);

        } catch (DateTimeParseException e) {
            return null;
        }
    }
}