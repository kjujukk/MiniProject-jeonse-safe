package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.List;

import org.cloud.jeonse.dto.PriceEstimateRequestDTO;
import org.cloud.jeonse.dto.PriceEstimateResultDTO;
import org.cloud.jeonse.dto.PriceEstimateTradeDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.PriceEstimateMapper;

import org.cloud.jeonse.service.PriceEstimateService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PriceEstimateServiceImpl
        implements PriceEstimateService {

    private final PriceEstimateMapper priceEstimateMapper;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final BigDecimal AREA_90 =
            new BigDecimal("0.9");

    private static final BigDecimal AREA_110 =
            new BigDecimal("1.1");

    private static final BigDecimal AREA_80 =
            new BigDecimal("0.8");

    private static final BigDecimal AREA_120 =
            new BigDecimal("1.2");

    private static final BigDecimal OFFICIAL_MULTIPLIER =
            new BigDecimal("1.4");

    private static final BigDecimal TWO =
            new BigDecimal("2");


    // 추정 매매가격 산출
    @Override
    @Transactional(readOnly = true)
    public PriceEstimateResultDTO estimatePrice(
            PriceEstimateRequestDTO request) {

        validateInput(request);

        LocalDate today =
                LocalDate.now(KOREA_ZONE);

        LocalDate start12Months =
                today.minusMonths(12);

        LocalDate start24Months =
                today.minusMonths(24);

        BigDecimal area =
                request.getExclusiveArea();


        // =====================================
        // STEP 1. 동일 건물 유사 면적
        // =====================================

        List<PriceEstimateTradeDTO> step1Trades =
                priceEstimateMapper.findSameBuildingArea(

                        request,

                        start12Months,

                        today,

                        area.multiply(AREA_90),

                        area.multiply(AREA_110)
                );

        if (!step1Trades.isEmpty()) {

            List<BigDecimal> prices =
                    step1Trades.stream()
                            .map(trade ->
                                    BigDecimal.valueOf(
                                            trade.getDealAmount()
                                    ))
                            .toList();

            BigDecimal median =
                    calculateMedian(prices);

            String confidence =
                    step1Trades.size() >= 3
                    ? "HIGH"
                    : "MEDIUM";

            return createResult(

                    median,

                    "SAME_BUILDING_AREA",

                    confidence,

                    step1Trades.size(),

                    1,

                    "동일 건물의 최근 12개월 유사 면적 "
                    + "매매 실거래가 중앙값을 적용했습니다."
            );
        }


        // =====================================
        // STEP 2. 동일 건물 전체 면적
        // =====================================

        List<PriceEstimateTradeDTO> step2Trades =
                priceEstimateMapper.findSameBuildingTrades(

                        request,

                        start24Months,

                        today
                );

        if (!step2Trades.isEmpty()) {

            BigDecimal estimatedPrice =
                    calculateUnitPriceEstimate(
                            step2Trades, area
                    );

            return createResult(

                    estimatedPrice,

                    "SAME_BUILDING_UNIT_PRICE",

                    "MEDIUM",

                    step2Trades.size(),

                    2,

                    "동일 건물의 최근 24개월 면적당 "
                    + "매매가격 중앙값을 적용했습니다."
            );
        }


        // =====================================
        // STEP 3. 주변 유사 주택
        // =====================================

        if (request.getBuildYear() != null) {

            int buildYear =
                    request.getBuildYear();

            List<PriceEstimateTradeDTO> step3Trades =
                    priceEstimateMapper.findSimilarTrades(

                            request,

                            start12Months,

                            today,

                            area.multiply(AREA_80),

                            area.multiply(AREA_120),

                            buildYear - 5,

                            buildYear + 5
                    );

            // 최소 3건 이상 존재하는 경우
            if (step3Trades.size() >= 3) {

                BigDecimal estimatedPrice =
                        calculateUnitPriceEstimate(
                                step3Trades, area
                        );

                return createResult(

                        estimatedPrice,

                        "SIMILAR_IN_DONG",

                        "LOW",

                        step3Trades.size(),

                        3,

                        "동일 법정동 내 유사 주택의 "
                        + "면적당 매매가격 중앙값을 적용했습니다."
                );
            }
        }


        // =====================================
        // STEP 4. 공시가격 기반 추정
        // =====================================

        Long officialPrice =
                request.getOfficialPrice();

        if (officialPrice != null
                && officialPrice > 0) {

            BigDecimal estimatedPrice =
                    BigDecimal.valueOf(officialPrice)
                            .multiply(OFFICIAL_MULTIPLIER);

            return createResult(

                    estimatedPrice,

                    "OFFICIAL_PRICE",

                    "REFERENCE",

                    0,

                    4,

                    "해당 호실의 공시가격에 "
                    + "프로젝트 추정 계수 1.4를 적용했습니다."
            );
        }


        // =====================================
        // 모든 단계에서 추정 실패
        // =====================================

        PriceEstimateResultDTO result =
                new PriceEstimateResultDTO();

        result.setEstimatedPrice(null);

        result.setEstimationMethod("NONE");

        result.setConfidence("UNKNOWN");

        result.setSampleCount(0);

        result.setEstimationStep(null);

        result.setMessage(
                "충분한 실거래가 및 공시가격 정보가 없어 "
                + "매매가격을 추정할 수 없습니다."
        );

        return result;
    }


    // 면적당 가격 중앙값 × 대상 면적
    private BigDecimal calculateUnitPriceEstimate(

            List<PriceEstimateTradeDTO> trades,

            BigDecimal targetArea) {

        List<BigDecimal> unitPrices =
                trades.stream()
                        .map(trade ->
                                BigDecimal.valueOf(
                                        trade.getDealAmount()
                                ).divide(

                                        trade.getExcluUseAr(),

                                        8,

                                        RoundingMode.HALF_UP
                                )
                        )
                        .toList();

        BigDecimal medianUnitPrice =
                calculateMedian(unitPrices);

        return medianUnitPrice.multiply(targetArea);
    }


    // 중앙값 계산
    private BigDecimal calculateMedian(
            List<BigDecimal> values) {

        if (values == null || values.isEmpty()) {

            throw new IllegalArgumentException(
                    "중앙값을 계산할 데이터가 없습니다."
            );
        }

        List<BigDecimal> sorted =
                values.stream()
                        .sorted()
                        .toList();

        int size = sorted.size();

        int middle = size / 2;

        // 홀수 개
        if (size % 2 == 1) {

            return sorted.get(middle);
        }

        // 짝수 개
        return sorted.get(middle - 1)
                .add(sorted.get(middle))
                .divide(TWO);
    }


    // 추정 결과 생성
    private PriceEstimateResultDTO createResult(

            BigDecimal price,

            String method,

            String confidence,

            int sampleCount,

            int step,

            String message) {

        PriceEstimateResultDTO result =
                new PriceEstimateResultDTO();

        result.setEstimatedPrice(
                price.setScale(
                        0,
                        RoundingMode.HALF_UP
                ).longValueExact()
        );

        result.setEstimationMethod(method);

        result.setConfidence(confidence);

        result.setSampleCount(sampleCount);

        result.setEstimationStep(step);

        result.setMessage(message);

        log.info(
                "매매가격 추정 완료: 단계={}, 방식={}, 가격={}, 표본={}",
                step,
                method,
                result.getEstimatedPrice(),
                sampleCount
        );

        return result;
    }


    // 입력값 검증
    private void validateInput(
            PriceEstimateRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "추정 요청 정보가 필요합니다."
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
                          .compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전용면적은 0보다 커야 합니다."
            );
        }

        Integer buildYear =
                request.getBuildYear();

        int currentYear =
                LocalDate.now(KOREA_ZONE).getYear();

        if (buildYear != null
                && (buildYear < 1800
                    || buildYear > currentYear)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 건축년도입니다."
            );
        }

        if (request.getOfficialPrice() != null
                && request.getOfficialPrice() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "공시가격은 음수일 수 없습니다."
            );
        }
    }
}