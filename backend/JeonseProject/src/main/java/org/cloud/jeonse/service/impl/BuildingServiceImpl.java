package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.cloud.jeonse.dto.BuildingAreaApiResponse;
import org.cloud.jeonse.dto.BuildingUnitApiResponse;
import org.cloud.jeonse.dto.BuildingUnitDTO;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.external.BuildingApiClient;
import org.cloud.jeonse.service.BuildingService;
import org.cloud.jeonse.util.AddressUtil;

import org.springframework.stereotype.Service;


import java.util.Objects;

import org.cloud.jeonse.dto.BuildingDTO;
import org.cloud.jeonse.dto.BuildingCacheDTO;
import org.cloud.jeonse.dto.BuildingResponseDTO;
import org.cloud.jeonse.dto.BuildingUnitResponseDTO;

import org.cloud.jeonse.mapper.BuildingMapper;
import org.cloud.jeonse.service.BuildingCacheService;

import org.springframework.context.annotation.Lazy;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class BuildingServiceImpl
        implements BuildingService {

    private final BuildingApiClient buildingApiClient;

    private final BuildingMapper buildingMapper;

    private final BuildingCacheService buildingCacheService;

    public BuildingServiceImpl(
            BuildingApiClient buildingApiClient,
            BuildingMapper buildingMapper,
            @Lazy BuildingCacheService buildingCacheService) {

        this.buildingApiClient = buildingApiClient;
        this.buildingMapper = buildingMapper;
        this.buildingCacheService = buildingCacheService;
    }

    @Override
    public List<BuildingUnitDTO> getUnitsByPnu(String pnu) {

        AddressUtil.validatePnu(pnu);

        // 전유부 전체 조회
        List<BuildingUnitApiResponse.Item> units =
                buildingApiClient.getAllUnitInfo(pnu);

        if (units.isEmpty()) {
            return List.of();
        }

        // 전유공용면적 전체 조회
        List<BuildingAreaApiResponse.Item> areas =
                buildingApiClient.getAllAreaInfo(pnu);

        // 관리번호 기준 면적 데이터 그룹화
        Map<String, List<BuildingAreaApiResponse.Item>>
                areaMap = areas.stream()

                .filter(area ->
                    area.getMgmBldrgstPk() != null
                    && !area.getMgmBldrgstPk().isBlank())

                .collect(Collectors.groupingBy(
                    BuildingAreaApiResponse.Item
                        ::getMgmBldrgstPk
                ));

        List<BuildingUnitDTO> result =
                new ArrayList<>();

        Set<String> seenIds = new HashSet<>();

        LocalDateTime fetchedAt = LocalDateTime.now();

        for (BuildingUnitApiResponse.Item unit : units) {

            String pk = unit.getMgmBldrgstPk();

            if (pk == null || pk.isBlank()
                    || !seenIds.add(pk)) {

                throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "전유부 관리번호가 올바르지 않습니다.");
            }

            List<BuildingAreaApiResponse.Item> unitAreas =
                    areaMap.getOrDefault(pk, List.of());

            BuildingUnitDTO dto =
                    convertUnit(pnu, unit, unitAreas);

            dto.setFetchedAt(fetchedAt);

            result.add(dto);
        }

        return result;
    }

    // 호실 정보 변환
    private BuildingUnitDTO convertUnit(
            String pnu,
            BuildingUnitApiResponse.Item unit,
            List<BuildingAreaApiResponse.Item> areas) {

        BuildingUnitDTO dto = new BuildingUnitDTO();

        dto.setMgmBldrgstPk(unit.getMgmBldrgstPk());

        dto.setPnu(pnu);
        dto.setFullCd(
                AddressUtil.getFullCdFromPnu(pnu));

        dto.setPlatGbCd(
                AddressUtil.getPlatGbCdFromPnu(pnu));

        dto.setJibunMain(
                AddressUtil.getBunFromPnu(pnu));

        dto.setJibunSub(
                AddressUtil.getJiFromPnu(pnu));

        dto.setBuildingNm(
                normalizeText(unit.getBldNm()));

        dto.setBuildingDong(
                normalizeText(unit.getDongNm()));

        dto.setUnitHo(
                normalizeHo(unit.getHoNm()));

        dto.setFloorTypeCd(unit.getFlrGbCd());
        dto.setFloorTypeNm(unit.getFlrGbCdNm());
        dto.setFloor(unit.getFlrNo());

        dto.setRegistryCreatedDate(
                parseDate(unit.getCrtnDay()));

        applyExclusiveArea(dto, areas);

        return dto;
    }

    // 전유면적 및 용도 정보 적용
    private void applyExclusiveArea(
            BuildingUnitDTO dto,
            List<BuildingAreaApiResponse.Item> areas) {

        List<BuildingAreaApiResponse.Item> exclusiveAreas =
                areas.stream()

                .filter(area ->
                    "1".equals(area.getExposPubuseGbCd()))

                .toList();

        if (exclusiveAreas.isEmpty()) {
            return;
        }

        // 전유면적 합산
        // 일부 면적이 누락된 경우 전체 면적을 확정하지 않음
        boolean validAreas = exclusiveAreas.stream()
                .allMatch(area ->
                    area.getArea() != null
                    && area.getArea().signum() >= 0);

        if (validAreas) {

            BigDecimal totalArea = exclusiveAreas.stream()
                    .map(BuildingAreaApiResponse.Item::getArea)
                    .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                    );

            if (totalArea.signum() > 0) {
                dto.setExcluUseAr(totalArea);
            }
        }

        // 전유부의 용도코드가 모두 일치하는지 확인
        Set<String> purposeCodes = new HashSet<>();

        for (BuildingAreaApiResponse.Item area
                : exclusiveAreas) {

            purposeCodes.add(
                normalizeText(area.getMainPurpsCd())
            );
        }

        // 여러 용도가 혼재하면 주택 유형 확정하지 않음
        if (purposeCodes.size() != 1
                || purposeCodes.contains(null)) {
            return;
        }

        BuildingAreaApiResponse.Item purpose =
                exclusiveAreas.get(0);

        dto.setPurposeCd(
                normalizeText(purpose.getMainPurpsCd()));

        dto.setPurposeNm(
                normalizeText(purpose.getMainPurpsCdNm()));

        dto.setEtcPurpose(
                normalizeText(purpose.getEtcPurps()));

        if (purpose.getCrtnDay() != null) {

            LocalDate createdDate =
                    parseDate(purpose.getCrtnDay());

            if (createdDate != null) {
                dto.setRegistryCreatedDate(createdDate);
            }
        }

        applyHouseType(dto);
    }

    // 주택 유형 판정
    private void applyHouseType(BuildingUnitDTO dto) {

        String purposeCd = dto.getPurposeCd();

        if (purposeCd == null) {
            return;
        }

        switch (purposeCd) {

            case "02001" -> {
                dto.setHouseType("APT");
                dto.setHouseSubType(null);
            }

            case "02002" -> {
                dto.setHouseType("RH");
                dto.setHouseSubType("ROW");
            }

            case "02003" -> {
                dto.setHouseType("RH");
                dto.setHouseSubType("MULTI");
            }

            default -> {
                dto.setHouseType(null);
                dto.setHouseSubType(null);
            }
        }
    }

    // 문자열 정규화
    private String normalizeText(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    // 호실명 정규화
    private String normalizeHo(String value) {

        value = normalizeText(value);

        if (value == null) {
            return null;
        }

        // 숫자형 호실명만 정규화
        if (value.matches("[0-9]+\\s*호?")) {

            return value.replaceAll("[^0-9]", "")
                    .replaceFirst("^0+(?!$)", "");
        }

        // 문자 정보가 포함된 호실명은 유지
        return value;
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
    
 // 정식 건물 정보 조회
    @Override
    public List<BuildingResponseDTO> getBuildings(
            String pnu) {

        AddressUtil.validatePnu(pnu);

        BuildingCacheDTO cache =
                buildingCacheService.getBuildingCache(pnu);

        return cache.getBuildings().stream()
                .map(this::toBuildingResponse)
                .toList();
    }

    // 건물 응답 DTO 변환
    private BuildingResponseDTO toBuildingResponse(
            BuildingDTO building) {

        BuildingResponseDTO response =
                new BuildingResponseDTO();

        response.setBuildingId(
                building.getBuildingId());

        response.setMgmBldrgstPk(
                building.getMgmBldrgstPk());

        response.setBuildingName(
                building.getBuildingNm());

        response.setPnu(
                building.getPnu());

        response.setMainPurpose(
                building.getMainPurposeNm());

        response.setUseApprovalDate(
                building.getApprovalDate());

        response.setHouseholdCount(
                building.getHouseholdCnt());

        return response;
    }
    
 // 정식 건물별 호실 조회
    @Override
    public List<BuildingUnitResponseDTO> getBuildingUnits(
            Long buildingId) {

        if (buildingId == null || buildingId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "건물 ID가 올바르지 않습니다.");
        }

        // 건물 ID로 기존 건물 조회
        BuildingDTO building =
                buildingMapper.findBuildingById(buildingId);

        if (building == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "존재하지 않는 건물입니다.");
        }

        // PNU 기준 캐시 조회 및 필요 시 갱신
        BuildingCacheDTO cache =
                buildingCacheService.getBuildingCache(
                        building.getPnu());

        // 최신 조회 결과에 해당 건물이 존재하는지 확인
        boolean exists = cache.getBuildings().stream()
                .anyMatch(b -> Objects.equals(
                        buildingId, b.getBuildingId()));

        if (!exists) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "현재 건물 정보를 확인할 수 없습니다.");
        }

        // 선택한 건물에 소속된 호실만 반환
        return cache.getUnits().stream()

                .filter(unit -> Objects.equals(
                        buildingId, unit.getBuildingId()))

                .map(this::toUnitResponse)

                .toList();
    }

    // 호실 응답 DTO 변환
    private BuildingUnitResponseDTO toUnitResponse(
            BuildingUnitDTO unit) {

        BuildingUnitResponseDTO response =
                new BuildingUnitResponseDTO();

        response.setUnitId(
                unit.getBuildingUnitId());

        response.setBuildingId(
                unit.getBuildingId());

        response.setDongName(
                unit.getBuildingDong());

        response.setHoName(
                unit.getUnitHo());

        response.setFloor(
                unit.getFloor());

        response.setExclusiveArea(
                unit.getExcluUseAr());

        response.setHouseType(
                unit.getHouseType());

        response.setHouseSubType(
                unit.getHouseSubType());

        response.setMainPurpose(
                unit.getPurposeNm());

        return response;
    }
}