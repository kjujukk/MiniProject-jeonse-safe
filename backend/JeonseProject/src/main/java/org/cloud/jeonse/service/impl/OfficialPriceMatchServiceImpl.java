package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.cloud.jeonse.dto.BuildingCacheDTO;
import org.cloud.jeonse.dto.BuildingUnitDTO;
import org.cloud.jeonse.dto.OfficialPriceDTO;
import org.cloud.jeonse.dto.OfficialPriceCacheDTO;
import org.cloud.jeonse.dto.OfficialPriceMatchDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BuildingMapper;

import org.cloud.jeonse.service.BuildingCacheService;
import org.cloud.jeonse.service.OfficialPriceCacheService;
import org.cloud.jeonse.service.OfficialPriceMatchService;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OfficialPriceMatchServiceImpl
        implements OfficialPriceMatchService {

    private final BuildingMapper buildingMapper;

    private final BuildingCacheService
            buildingCacheService;

    private final OfficialPriceCacheService
            officialPriceCacheService;

    // 전용면적 허용 오차
    private static final BigDecimal AREA_TOLERANCE =
            new BigDecimal("0.1");


    @Override
    public OfficialPriceMatchDTO matchByUnitId(
            Long buildingUnitId) {

        // 1. 호실 ID 검증
        if (buildingUnitId == null
                || buildingUnitId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "호실 ID가 올바르지 않습니다."
            );
        }


        // 2. 기존 호실 정보 조회
        BuildingUnitDTO unit =
                buildingMapper.findUnitById(
                        buildingUnitId);

        if (unit == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "존재하지 않는 호실입니다."
            );
        }


        // 3. 최신 건축물대장 캐시 확인
        BuildingCacheDTO buildingCache =
                buildingCacheService
                        .getBuildingCache(unit.getPnu());

        BuildingUnitDTO currentUnit =
                buildingCache.getUnits()
                        .stream()
                        .filter(item -> Objects.equals(
                                item.getBuildingUnitId(),
                                buildingUnitId))
                        .findFirst()
                        .orElse(null);

        if (currentUnit == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재 건축물대장에서 확인되지 않는 호실입니다."
            );
        }

        unit = currentUnit;


        // 4. 매칭 결과 DTO 생성
        OfficialPriceMatchDTO result =
                new OfficialPriceMatchDTO();

        result.setBuildingUnitId(buildingUnitId);
        result.setPnu(unit.getPnu());
        result.setBuildingDong(unit.getBuildingDong());
        result.setUnitHo(unit.getUnitHo());
        result.setMatched(false);
        result.setCandidateCount(0);


        // 5. 필수 호실 정보 확인
        if (unit.getBuildingId() == null

                || unit.getUnitHo() == null

                || unit.getUnitHo().isBlank()

                || unit.getExcluUseAr() == null

                || unit.getExcluUseAr()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            return fail(
                    result,
                    "INSUFFICIENT_DATA",
                    "건물 또는 호실 정보가 부족합니다."
            );
        }


        // 6. 동·호수 정규화
        String targetDong =
                normalizeDong(unit.getBuildingDong());

        String targetHo =
                normalizeHo(unit.getUnitHo());

        BigDecimal targetArea =
                unit.getExcluUseAr();

        String targetPnu = unit.getPnu();


        // 동일 필지 내 건축물대장 후보 확인
        long registryCount =
                buildingCache.getUnits()
                        .stream()

                        .filter(item ->
                                targetDong.equals(
                                    normalizeDong(
                                        item.getBuildingDong())))

                        .filter(item ->
                                targetHo.equals(
                                    normalizeHo(
                                        item.getUnitHo())))

                        .count();

        if (registryCount != 1) {

            return fail(
                    result,
                    "AMBIGUOUS",
                    "동일 필지에 같은 동·호수의 호실이 존재합니다."
            );
        }


        // 7. 공시가격 캐시 조회
        OfficialPriceCacheDTO cache =
                officialPriceCacheService
                        .getOfficialPriceCache(targetPnu);

        result.setSource(cache.getSource());


        // 8. PNU 및 동·호수 일치 후보 검색
        List<OfficialPriceDTO> addressCandidates =
                cache.getPrices()
                        .stream()

                        .filter(price ->
                                targetPnu.equals(
                                        price.getPnu()))

                        .filter(price ->
                                targetDong.equals(
                                    normalizeDong(
                                        price.getBuildingDong())))

                        .filter(price ->
                                targetHo.equals(
                                    normalizeHo(
                                        price.getUnitHo())))

                        .toList();


        if (addressCandidates.isEmpty()) {

            return fail(
                    result,
                    "NOT_FOUND",
                    "일치하는 공시가격 정보가 없습니다."
            );
        }


        // 9. 서로 다른 공동주택 및 대장 후보 확인
        long identityCount =
                addressCandidates.stream()

                        .map(price -> List.of(
                                price.getAphusCode(),
                                price.getRegistryTypeCd()
                        ))

                        .distinct()
                        .count();

        if (identityCount != 1) {

            result.setCandidateCount(
                    addressCandidates.size());

            return fail(
                    result,
                    "AMBIGUOUS",
                    "서로 다른 공동주택 또는 대장 후보가 존재합니다."
            );
        }


        // 10. 최신 기준연도·기준월 확인
        OfficialPriceDTO latest =
                addressCandidates.stream()

                        .max(
                            Comparator.comparing(
                                OfficialPriceDTO::getBaseYear)

                            .thenComparing(
                                OfficialPriceDTO::getBaseMonth)
                        )

                        .orElseThrow();


        // 11. 최신 기준의 후보만 추출
        List<OfficialPriceDTO> latestCandidates =
                addressCandidates.stream()

                        .filter(price ->
                                Objects.equals(
                                    price.getBaseYear(),
                                    latest.getBaseYear()))

                        .filter(price ->
                                Objects.equals(
                                    price.getBaseMonth(),
                                    latest.getBaseMonth()))

                        .toList();

        result.setCandidateCount(
                latestCandidates.size());


        // 12. 복수 후보 확인
        if (latestCandidates.size() != 1) {

            return fail(
                    result,
                    "AMBIGUOUS",
                    "최신 공시가격 후보가 여러 개 존재합니다."
            );
        }

        OfficialPriceDTO matchedPrice =
                latestCandidates.get(0);


        // 13. 전용면적 검증
        if (!isAreaMatched(
                targetArea,
                matchedPrice.getExcluUseAr())) {

            return fail(
                    result,
                    "AREA_MISMATCH",
                    "건축물대장과 공시가격의 전용면적이 일치하지 않습니다."
            );
        }


        // 14. 최종 매칭 성공
        result.setMatched(true);

        result.setMatchStatus("MATCHED");

        result.setMatchMessage(
                "해당 호실의 최신 공시가격을 확인했습니다.");

        result.setOfficialPrice(matchedPrice);

        return result;
    }


    // 매칭 실패 결과 반환
    private OfficialPriceMatchDTO fail(

            OfficialPriceMatchDTO result,

            String status,

            String message) {

        result.setMatched(false);

        result.setMatchStatus(status);

        result.setMatchMessage(message);

        result.setOfficialPrice(null);

        return result;
    }


    // 전용면적 비교
    private boolean isAreaMatched(

            BigDecimal targetArea,

            BigDecimal officialArea) {

        if (targetArea == null
                || officialArea == null
                || officialArea.compareTo(
                        BigDecimal.ZERO) <= 0) {

            return false;
        }

        BigDecimal difference =
                targetArea.subtract(officialArea).abs();

        return difference.compareTo(
                AREA_TOLERANCE) <= 0;
    }


    // 동 명칭 정규화
    private String normalizeDong(String value) {

        if (value == null || value.isBlank()) {
            return "";
        }

        String result = value.trim()
                .replaceFirst("동$", "")
                .replaceAll("\\s+", "");

        return normalizeNumber(result);
    }


    // 호실 명칭 정규화
    private String normalizeHo(String value) {

        if (value == null || value.isBlank()) {
            return "";
        }

        String result = value.trim()
                .replaceFirst("호$", "")
                .replaceAll("\\s+", "");

        return normalizeNumber(result);
    }


    // 숫자형 동·호수의 앞자리 0 제거
    private String normalizeNumber(String value) {

        if (value.matches("\\d+")) {

            return value.replaceFirst(
                    "^0+(?!$)", "");
        }

        return value;
    }

}