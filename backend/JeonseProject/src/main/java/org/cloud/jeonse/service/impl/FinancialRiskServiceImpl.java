package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.cloud.jeonse.dto.FinancialRiskRequestDTO;
import org.cloud.jeonse.dto.FinancialRiskResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.FinancialRiskService;

import org.springframework.stereotype.Service;

@Service
public class FinancialRiskServiceImpl
        implements FinancialRiskService {

    // 비율 계산용 상수
    private static final BigDecimal HUNDRED =
            BigDecimal.valueOf(100);

    // 위험도 판정 기준
    private static final BigDecimal SAFE_LIMIT =
            BigDecimal.valueOf(70);

    private static final BigDecimal CAUTION_LIMIT =
            BigDecimal.valueOf(80);


    // =====================================
    // 전세가율 및 선순위채권 위험도 계산
    // =====================================

    @Override
    public FinancialRiskResultDTO calculate(
            FinancialRiskRequestDTO request) {

        validateRequest(request);

        Long estimatedPrice =
                request.getEstimatedPrice();

        Long deposit =
                request.getDeposit();

        Long seniorDebt =
                request.getSeniorDebt();


        FinancialRiskResultDTO result =
                new FinancialRiskResultDTO();

        result.setEstimatedPrice(estimatedPrice);
        result.setDeposit(deposit);
        result.setSeniorDebt(seniorDebt);


        BigDecimal depositAmount =
                BigDecimal.valueOf(deposit);


        // 보증금 + 선순위채권
        if (seniorDebt != null) {

            BigDecimal totalDebt =
                    depositAmount.add(
                            BigDecimal.valueOf(seniorDebt)
                    );

            result.setTotalDebt(totalDebt);
        }


        // =================================
        // 1. 추정 매매가격 확인
        // =================================

        if (estimatedPrice == null) {

            result.setJeonseRiskLevel("UNKNOWN");

            result.setJeonseMessage(
                    "추정 매매가격이 없어 "
                    + "전세가율을 계산할 수 없습니다."
            );

            result.setDebtRiskLevel("UNKNOWN");

            result.setDebtMessage(
                    "추정 매매가격이 없어 "
                    + "선순위채권 포함 비율을 "
                    + "계산할 수 없습니다."
            );

            return result;
        }


        BigDecimal price =
                BigDecimal.valueOf(estimatedPrice);


        // =================================
        // 2. 전세가율 계산
        // =================================

        BigDecimal jeonseRatio =
                calculateRatio(depositAmount, price);

        String jeonseRiskLevel =
                determineRiskLevel(depositAmount, price);

        result.setJeonseRatio(jeonseRatio);

        result.setJeonseRiskLevel(jeonseRiskLevel);

        result.setJeonseMessage(
                createJeonseMessage(jeonseRiskLevel)
        );


        // =================================
        // 3. 선순위채권 확인
        // =================================

        if (seniorDebt == null) {

            result.setDebtRiskLevel("UNKNOWN");

            result.setDebtMessage(
                    "선순위채권 금액을 확인하지 못했습니다. "
                    + "등기사항증명서 및 관련 자료를 "
                    + "확인해 주세요."
            );

            return result;
        }


        // =================================
        // 4. 선순위채권 포함 비율 계산
        // =================================

        BigDecimal totalDebt =
                result.getTotalDebt();

        BigDecimal debtRatio =
                calculateRatio(totalDebt, price);

        String debtRiskLevel =
                determineRiskLevel(totalDebt, price);

        result.setDebtRatio(debtRatio);

        result.setDebtRiskLevel(debtRiskLevel);

        result.setDebtMessage(
                createDebtMessage(debtRiskLevel)
        );


        return result;
    }


    // =====================================
    // 비율 계산
    // =====================================

    private BigDecimal calculateRatio(
            BigDecimal amount,
            BigDecimal price) {

        return amount
                .multiply(HUNDRED)
                .divide(
                        price,
                        2,
                        RoundingMode.HALF_UP
                );
    }


    // =====================================
    // 위험등급 판정
    // =====================================

    private String determineRiskLevel(
            BigDecimal amount,
            BigDecimal price) {

        BigDecimal numerator =
                amount.multiply(HUNDRED);


        // 70% 이하
        if (numerator.compareTo(
                price.multiply(SAFE_LIMIT)) <= 0) {

            return "SAFE";
        }


        // 80% 이하
        if (numerator.compareTo(
                price.multiply(CAUTION_LIMIT)) <= 0) {

            return "CAUTION";
        }


        // 80% 초과
        return "DANGER";
    }


    // =====================================
    // 전세가율 판정 메시지
    // =====================================

    private String createJeonseMessage(
            String riskLevel) {

        return switch (riskLevel) {

            case "SAFE" ->
                "전세가율이 70% 이하로 "
                + "서비스의 안전 기준에 해당합니다.";

            case "CAUTION" ->
                "전세가율이 70%를 초과하여 "
                + "보증금 회수 위험에 주의해야 합니다.";

            case "DANGER" ->
                "전세가율이 80%를 초과하여 "
                + "보증금 회수 위험이 높을 수 있습니다.";

            default ->
                "전세가율을 판정할 수 없습니다.";
        };
    }


    // =====================================
    // 선순위채권 판정 메시지
    // =====================================

    private String createDebtMessage(
            String riskLevel) {

        return switch (riskLevel) {

            case "SAFE" ->
                "보증금과 선순위채권의 합계가 "
                + "추정 매매가격의 70% 이하입니다.";

            case "CAUTION" ->
                "보증금과 선순위채권의 합계가 "
                + "추정 매매가격의 70%를 초과합니다.";

            case "DANGER" ->
                "보증금과 선순위채권의 합계가 "
                + "추정 매매가격의 80%를 초과하여 "
                + "보증금 회수 위험이 높을 수 있습니다.";

            default ->
                "선순위채권 위험도를 "
                + "판정할 수 없습니다.";
        };
    }


    // =====================================
    // 입력값 검증
    // =====================================

    private void validateRequest(
            FinancialRiskRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "진단 요청 정보가 없습니다."
            );
        }


        if (request.getEstimatedPrice() != null
                && request.getEstimatedPrice() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "추정 매매가격은 "
                    + "0원보다 커야 합니다."
            );
        }


        if (request.getDeposit() == null
                || request.getDeposit() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전세보증금은 "
                    + "0원보다 커야 합니다."
            );
        }


        if (request.getSeniorDebt() != null
                && request.getSeniorDebt() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선순위채권 금액은 "
                    + "음수일 수 없습니다."
            );
        }
    }
}