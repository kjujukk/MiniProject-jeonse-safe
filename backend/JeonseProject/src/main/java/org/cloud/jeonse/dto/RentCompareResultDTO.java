package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RentCompareResultDTO {

    // 사용자 전세보증금
    private Long deposit;

    // 주변 비교 전세가격
    private Long nearbyDeposit;

    // 비교 거래 표본 수
    private Integer nearbySampleCount;

    // 시세 비교 비율 (%)
    private BigDecimal marketRatio;

    // SAFE / CAUTION / DANGER / UNKNOWN
    private String riskLevel;

    // 감점
    private Integer deductionScore;

    // 결과 설명
    private String message;

}