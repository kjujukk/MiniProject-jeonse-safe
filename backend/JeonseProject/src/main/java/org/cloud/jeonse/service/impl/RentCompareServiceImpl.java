package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.List;

import org.cloud.jeonse.dto.RentCompareRequestDTO;
import org.cloud.jeonse.dto.RentCompareResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.RentCompareMapper;

import org.cloud.jeonse.service.RentCompareService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentCompareServiceImpl
        implements RentCompareService {

    private final RentCompareMapper rentCompareMapper;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final int MIN_SAMPLE_COUNT = 3;

    private static final BigDecimal AREA_MIN =
            new BigDecimal("0.8");

    private static final BigDecimal AREA_MAX =
            new BigDecimal("1.2");

    private static final BigDecimal HUNDRED =
            new BigDecimal("100");

    private static final BigDecimal SAFE_LIMIT =
            new BigDecimal("110");

    private static final BigDecimal CAUTION_LIMIT =
            new BigDecimal("130");

    private static final BigDecimal TWO =
            new BigDecimal("2");


    @Override
    @Transactional(readOnly = true)
    public RentCompareResultDTO compareRent(
            RentCompareRequestDTO request) {

        validateInput(request);

        RentCompareResultDTO result =
                new RentCompareResultDTO();

        result.setDeposit(request.getDeposit());


        // =====================================
        // 1. 건축년도 확인
        // =====================================

        if (request.getBuildYear() == null) {

            return createUnknownResult(
                    result,
                    0,
                    "건축년도 정보가 없어 "
                    + "주변 유사 주택을 비교할 수 없습니다."
            );
        }


        // =====================================
        // 2. 조회 조건 설정
        // =====================================

        LocalDate today =
                LocalDate.now(KOREA_ZONE);

        LocalDate startDate =
                today.minusMonths(12);

        BigDecimal targetArea =
                request.getExclusiveArea();

        BigDecimal minArea =
                targetArea.multiply(AREA_MIN);

        BigDecimal maxArea =
                targetArea.multiply(AREA_MAX);

        int buildYear =
                request.getBuildYear();


        // =====================================
        // 3. 주변 전세 실거래가 조회
        // =====================================

        List<BigDecimal> unitPrices =
                rentCompareMapper
                        .findSimilarJeonseUnitPrices(

                                request.getFullCd(),

                                request.getHouseType(),

                                startDate,

                                today,

                                minArea,

                                maxArea,

                                buildYear - 5,

                                buildYear + 5
                        );

        int sampleCount = unitPrices.size();

        result.setNearbySampleCount(sampleCount);


        // =====================================
        // 4. 최소 표본 수 검증
        // =====================================

        if (sampleCount < MIN_SAMPLE_COUNT) {

            return createUnknownResult(

                    result,

                    sampleCount,

                    "주변 유사 전세 거래가 "
                    + MIN_SAMPLE_COUNT
                    + "건 미만이므로 비교할 수 없습니다."
            );
        }


        // =====================================
        // 5. 주변 비교 전세가격 계산
        // =====================================

        BigDecimal medianUnitPrice =
                calculateMedian(unitPrices);

        BigDecimal nearbyDeposit =
                medianUnitPrice
                        .multiply(targetArea)
                        .setScale(
                                0,
                                RoundingMode.HALF_UP
                        );

        if (nearbyDeposit.signum() <= 0) {

            return createUnknownResult(

                    result,

                    sampleCount,

                    "유효한 주변 전세가격을 "
                    + "산출할 수 없습니다."
            );
        }

        result.setNearbyDeposit(
                nearbyDeposit.longValueExact());


        // =====================================
        // 6. 시세비교비율 계산
        // =====================================

        BigDecimal depositTimes100 =
                BigDecimal.valueOf(
                        request.getDeposit()
                ).multiply(HUNDRED);

        BigDecimal marketRatio =
                depositTimes100.divide(

                        nearbyDeposit,

                        2,

                        RoundingMode.HALF_UP
                );

        result.setMarketRatio(marketRatio);


        // =====================================
        // 7. 위험도 및 감점 판정
        // =====================================

        // 표시용 반올림 비율이 아니라
        // 원래 금액을 기준으로 경계값 비교
        BigDecimal safeBoundary =
                nearbyDeposit.multiply(SAFE_LIMIT);

        BigDecimal cautionBoundary =
                nearbyDeposit.multiply(CAUTION_LIMIT);


        if (depositTimes100.compareTo(
                safeBoundary) <= 0) {

            result.setRiskLevel("SAFE");

            result.setDeductionScore(0);

            result.setMessage(
                    "입력한 보증금이 주변 전세 시세의 "
                    + "110% 이하입니다."
            );

        } else if (depositTimes100.compareTo(
                cautionBoundary) <= 0) {

            result.setRiskLevel("CAUTION");

            result.setDeductionScore(7);

            result.setMessage(
                    "입력한 보증금이 주변 전세 시세보다 "
                    + "높아 주의가 필요합니다."
            );

        } else {

            result.setRiskLevel("DANGER");

            result.setDeductionScore(15);

            result.setMessage(
                    "입력한 보증금이 주변 전세 시세의 "
                    + "130%를 초과합니다."
            );
        }


        log.info(
                "주변 전세 시세 비교 완료: "
                + "법정동={}, 표본={}, 비교가격={}, "
                + "비율={}, 위험도={}",

                request.getFullCd(),

                sampleCount,

                result.getNearbyDeposit(),

                result.getMarketRatio(),

                result.getRiskLevel()
        );

        return result;
    }


    // =====================================
    // 중앙값 계산
    // =====================================

    private BigDecimal calculateMedian(
            List<BigDecimal> values) {

        List<BigDecimal> sorted =
                values.stream()
                        .sorted()
                        .toList();

        int size = sorted.size();

        int middle = size / 2;

        if (size % 2 == 1) {

            return sorted.get(middle);
        }

        return sorted.get(middle - 1)
                .add(sorted.get(middle))
                .divide(TWO);
    }


    // =====================================
    // 비교 불가 결과 생성
    // =====================================

    private RentCompareResultDTO createUnknownResult(

            RentCompareResultDTO result,

            int sampleCount,

            String message) {

        result.setNearbyDeposit(null);

        result.setNearbySampleCount(sampleCount);

        result.setMarketRatio(null);

        result.setRiskLevel("UNKNOWN");

        result.setDeductionScore(null);

        result.setMessage(message);

        return result;
    }


    // =====================================
    // 입력값 검증
    // =====================================

    private void validateInput(
            RentCompareRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전세 시세 비교 정보가 필요합니다."
            );
        }

        if (request.getFullCd() == null
                || !request.getFullCd()
                           .matches("\\d{10}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "법정동코드는 10자리여야 합니다."
            );
        }

        if (!"APT".equals(request.getHouseType())
                && !"ROW_HOUSE".equals(
                        request.getHouseType())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "지원하지 않는 주택 유형입니다."
            );
        }

        if (request.getExclusiveArea() == null
                || request.getExclusiveArea()
                          .signum() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전용면적은 0보다 커야 합니다."
            );
        }

        if (request.getDeposit() == null
                || request.getDeposit() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전세보증금은 0보다 커야 합니다."
            );
        }

        Integer buildYear =
                request.getBuildYear();

        int currentYear =
                LocalDate.now(KOREA_ZONE)
                         .getYear();

        if (buildYear != null
                && (buildYear < 1800
                    || buildYear > currentYear)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 건축년도입니다."
            );
        }
    }
}