package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.cloud.jeonse.dto.BuildingCacheDTO;
import org.cloud.jeonse.dto.BuildingDTO;
import org.cloud.jeonse.dto.BuildingUnitDTO;

import org.cloud.jeonse.dto.BuildingPriceEstimateRequestDTO;
import org.cloud.jeonse.dto.BuildingPriceEstimateResultDTO;

import org.cloud.jeonse.dto.OfficialPriceCacheDTO;
import org.cloud.jeonse.dto.OfficialPriceDTO;

import org.cloud.jeonse.dto.PriceEstimateRequestDTO;
import org.cloud.jeonse.dto.PriceEstimateResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BuildingMapper;

import org.cloud.jeonse.service.BuildingCacheService;
import org.cloud.jeonse.service.OfficialPriceCacheService;
import org.cloud.jeonse.service.PriceEstimateService;
import org.cloud.jeonse.service.BuildingPriceEstimateService;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildingPriceEstimateServiceImpl
        implements BuildingPriceEstimateService {

    private final BuildingMapper buildingMapper;

    private final BuildingCacheService buildingCacheService;

    private final OfficialPriceCacheService officialPriceCacheService;

    private final PriceEstimateService priceEstimateService;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    // 공시가격 면적 비교 허용 오차
    private static final BigDecimal AREA_TOLERANCE =
            new BigDecimal("0.01");


    @Override
    public BuildingPriceEstimateResultDTO estimatePrice(
            BuildingPriceEstimateRequestDTO request) {

        validateRequest(request);


        // =====================================
        // 1. 기존 건물 정보 조회
        // =====================================

        BuildingDTO originalBuilding =
                buildingMapper.findBuildingById(
                        request.getBuildingId());

        if (originalBuilding == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "존재하지 않는 건물입니다."
            );
        }

        BuildingUnitDTO originalUnit =
                buildingMapper.findUnitById(
                        request.getUnitId());

        if (originalUnit == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "존재하지 않는 호실입니다."
            );
        }

        validateRelation(
                originalBuilding,
                originalUnit
        );

        String pnu = originalBuilding.getPnu();


        // =====================================
        // 2. 건축물대장 캐시 조회 및 갱신
        // =====================================

        BuildingCacheDTO buildingCache =
                buildingCacheService.getBuildingCache(pnu);


        BuildingDTO building =
                buildingCache.getBuildings()
                        .stream()
                        .filter(b -> Objects.equals(
                                b.getBuildingId(),
                                request.getBuildingId()))
                        .findFirst()
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.INVALID_INPUT,
                                        "현재 건축물대장에서 "
                                        + "건물을 확인할 수 없습니다."
                                )
                        );


        BuildingUnitDTO unit =
                buildingCache.getUnits()
                        .stream()
                        .filter(u -> Objects.equals(
                                u.getBuildingUnitId(),
                                request.getUnitId()))
                        .findFirst()
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.INVALID_INPUT,
                                        "현재 건축물대장에서 "
                                        + "호실을 확인할 수 없습니다."
                                )
                        );

        validateRelation(building, unit);

        validateUnit(unit);


        // =====================================
        // 3. 공시가격 캐시 조회
        // =====================================

        OfficialPriceDTO officialPrice = null;

        String officialPriceSource = null;

        String officialPriceStatus = "NOT_FOUND";

        try {

            OfficialPriceCacheDTO priceCache =
                    officialPriceCacheService
                            .getOfficialPriceCache(pnu);

            officialPriceSource =
                    priceCache.getSource();

            officialPrice =
                    findMatchingOfficialPrice(
                            priceCache.getPrices(),
                            building,
                            unit
                    );

            if (officialPrice != null) {

                officialPriceStatus = "MATCHED";

            } else {

                officialPriceStatus =
                        "NO_UNIQUE_MATCH";
            }

        } catch (BusinessException e) {

            // 공시가격 조회 실패 시
            // 실거래가 기반 추정은 계속 진행
            officialPriceStatus = "ERROR";

            log.warn(
                    "공시가격 조회 실패: pnu={}, type={}",
                    pnu,
                    e.getClass().getSimpleName()
            );
        }


        // =====================================
        // 4. 추정 요청 DTO 자동 구성
        // =====================================

        PriceEstimateRequestDTO estimateRequest =
                new PriceEstimateRequestDTO();

        estimateRequest.setFullCd(
                building.getFullCd());

        estimateRequest.setHouseType(
                unit.getHouseType());

        estimateRequest.setLandType(
                building.getLandType());

        estimateRequest.setJibunMain(
                building.getJibunMain());

        estimateRequest.setJibunSub(
                building.getJibunSub());

        estimateRequest.setBuildingName(
                building.getBuildingNm());

        // 건축물대장에는 아파트 식별번호가 없음
        estimateRequest.setAptSeq(null);

        estimateRequest.setExclusiveArea(
                unit.getExcluUseAr());

        Integer buildYear = null;

        if (building.getApprovalDate() != null) {

            buildYear =
                    building.getApprovalDate()
                            .getYear();
        }

        estimateRequest.setBuildYear(buildYear);

        if (officialPrice != null) {

            estimateRequest.setOfficialPrice(
                    officialPrice.getPriceWon());

        } else {

            estimateRequest.setOfficialPrice(null);
        }


        // =====================================
        // 5. 기존 매매가격 추정 알고리즘 실행
        // =====================================

        PriceEstimateResultDTO estimateResult =
                priceEstimateService
                        .estimatePrice(estimateRequest);


        // =====================================
        // 6. 최종 응답 구성
        // =====================================

        BuildingPriceEstimateResultDTO result =
                new BuildingPriceEstimateResultDTO();

        result.setBuildingId(
                building.getBuildingId());

        result.setUnitId(
                unit.getBuildingUnitId());
        
        result.setFullCd(building.getFullCd());

        result.setPurposeCd(unit.getPurposeCd());
        result.setPurposeNm(unit.getPurposeNm());

        result.setIsViolation(building.getIsViolation());
        result.setApprovalDate(building.getApprovalDate());

        result.setPnu(pnu);

        result.setBuildingName(
                building.getBuildingNm());

        result.setDongName(
                unit.getBuildingDong());

        result.setHoName(
                unit.getUnitHo());

        result.setHouseType(
                unit.getHouseType());

        result.setHouseSubType(
                unit.getHouseSubType());

        result.setExclusiveArea(
                unit.getExcluUseAr());

        result.setBuildYear(buildYear);

        result.setBuildingSource(
                buildingCache.getSource());

        result.setOfficialPriceSource(
                officialPriceSource);

        result.setOfficialPriceStatus(
                officialPriceStatus);

        if (officialPrice != null) {

            result.setOfficialPrice(
                    officialPrice.getPriceWon());

            result.setOfficialPriceYear(
                    officialPrice.getBaseYear());

            result.setOfficialPriceMonth(
                    officialPrice.getBaseMonth());
        }

        result.setPriceEstimate(estimateResult);

        return result;
    }


    // =====================================
    // 공시가격 매칭
    // =====================================

    private OfficialPriceDTO findMatchingOfficialPrice(

            List<OfficialPriceDTO> prices,

            BuildingDTO building,

            BuildingUnitDTO unit) {

        if (prices == null || prices.isEmpty()) {

            return null;
        }

        String targetDong =
                normalizeDong(unit.getBuildingDong());

        String targetHo =
                normalizeHo(unit.getUnitHo());

        if (targetHo == null) {

            return null;
        }

        YearMonth currentYm =
                YearMonth.now(KOREA_ZONE);


        // PNU + 동 + 호 + 전용면적 + 주택 유형 비교
        List<OfficialPriceDTO> candidates =
                prices.stream()

                        .filter(p -> Objects.equals(
                                building.getPnu(),
                                p.getPnu()))

                        .filter(p -> Objects.equals(
                                targetDong,
                                normalizeDong(
                                        p.getBuildingDong())))

                        .filter(p -> Objects.equals(
                                targetHo,
                                normalizeHo(
                                        p.getUnitHo())))

                        .filter(p -> isSameArea(
                                unit.getExcluUseAr(),
                                p.getExcluUseAr()))

                        .filter(p -> isSameHouseType(
                                unit.getHouseType(),
                                p.getHouseTypeCd()))

                        .filter(p -> isValidPrice(
                                p, currentYm))

                        .toList();

        if (candidates.isEmpty()) {

            return null;
        }


        // 서로 다른 공동주택 식별번호가 있으면
        // 동일 호실이라고 확정할 수 없음
        long distinctProperties =
                candidates.stream()
                        .map(OfficialPriceDTO::getAphusCode)
                        .distinct()
                        .count();

        if (distinctProperties != 1) {

            return null;
        }


        // 서로 다른 대장 구분이 혼재한 경우 제외
        long distinctRegistryTypes =
                candidates.stream()
                        .map(OfficialPriceDTO::getRegistryTypeCd)
                        .distinct()
                        .count();

        if (distinctRegistryTypes != 1) {

            return null;
        }


        // 최신 기준연월 선택
        YearMonth latestYm =
                candidates.stream()
                        .map(p -> YearMonth.of(
                                p.getBaseYear(),
                                p.getBaseMonth()))
                        .max(Comparator.naturalOrder())
                        .orElseThrow();


        List<OfficialPriceDTO> latestPrices =
                candidates.stream()

                        .filter(p -> latestYm.equals(
                                YearMonth.of(
                                        p.getBaseYear(),
                                        p.getBaseMonth())))

                        .toList();


        // 최신 기준연월에서 후보가 하나일 때만 사용
        if (latestPrices.size() != 1) {

            return null;
        }

        return latestPrices.get(0);
    }


    // =====================================
    // 공시가격 유효성 검증
    // =====================================

    private boolean isValidPrice(
            OfficialPriceDTO price,
            YearMonth currentYm) {

        if (price.getPriceWon() == null
                || price.getPriceWon() <= 0) {

            return false;
        }

        if (price.getAphusCode() == null
                || price.getAphusCode().isBlank()
                || price.getRegistryTypeCd() == null
                || price.getRegistryTypeCd().isBlank()) {

            return false;
        }

        if (price.getBaseYear() == null
                || price.getBaseYear() <= 0
                || price.getBaseMonth() == null
                || price.getBaseMonth() < 1
                || price.getBaseMonth() > 12) {

            return false;
        }

        YearMonth priceYm =
                YearMonth.of(
                        price.getBaseYear(),
                        price.getBaseMonth());

        return !priceYm.isAfter(currentYm);
    }


    // =====================================
    // 주택 유형 비교
    // =====================================

    private boolean isSameHouseType(
            String houseType,
            String officialHouseTypeCd) {

        if ("APT".equals(houseType)) {

            return "1".equals(officialHouseTypeCd);
        }

        if ("ROW_HOUSE".equals(houseType)) {

            return "2".equals(officialHouseTypeCd)
                    || "3".equals(officialHouseTypeCd);
        }

        return false;
    }


    // =====================================
    // 전용면적 비교
    // =====================================

    private boolean isSameArea(
            BigDecimal target,
            BigDecimal candidate) {

        if (target == null || candidate == null) {

            return false;
        }

        if (target.signum() <= 0
                || candidate.signum() <= 0) {

            return false;
        }

        return target.subtract(candidate)
                .abs()
                .compareTo(AREA_TOLERANCE) <= 0;
    }


    // =====================================
    // 동·호수 정규화
    // =====================================

    private String normalizeDong(String value) {

        return normalizeIdentifier(value, "동");
    }

    private String normalizeHo(String value) {

        return normalizeIdentifier(value, "호");
    }

    private String normalizeIdentifier(
            String value,
            String suffix) {

        if (value == null || value.isBlank()) {

            return null;
        }

        String normalized =
                value.replaceAll("\\s+", "");

        if (normalized.endsWith(suffix)) {

            normalized =
                    normalized.substring(
                            0,
                            normalized.length()
                                    - suffix.length());
        }

        if (normalized.isBlank()) {

            return null;
        }

        // 0101과 101을 동일하게 처리
        if (normalized.matches("\\d+")) {

            normalized =
                    normalized.replaceFirst(
                            "^0+(?!$)", "");
        }

        return normalized;
    }


    // =====================================
    // 요청값 검증
    // =====================================

    private void validateRequest(
            BuildingPriceEstimateRequestDTO request) {

        if (request == null
                || request.getBuildingId() == null
                || request.getBuildingId() <= 0
                || request.getUnitId() == null
                || request.getUnitId() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바른 건물 ID와 호실 ID가 필요합니다."
            );
        }
    }


    // =====================================
    // 건물과 호실의 소속 관계 검증
    // =====================================

    private void validateRelation(
            BuildingDTO building,
            BuildingUnitDTO unit) {

        if (!Objects.equals(
                building.getBuildingId(),
                unit.getBuildingId())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선택한 건물에 소속된 호실이 아닙니다."
            );
        }

        if (building.getPnu() == null
                || !Objects.equals(
                        building.getPnu(),
                        unit.getPnu())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "건물과 호실의 주소 정보가 일치하지 않습니다."
            );
        }
    }


    // =====================================
    // 호실 정보 검증
    // =====================================

    private void validateUnit(BuildingUnitDTO unit) {

        if (!"APT".equals(unit.getHouseType())
                && !"ROW_HOUSE".equals(
                        unit.getHouseType())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "지원하지 않는 주택 유형입니다."
            );
        }

        if (unit.getExcluUseAr() == null
                || unit.getExcluUseAr().signum() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "유효한 전용면적 정보가 없습니다."
            );
        }
    }
}