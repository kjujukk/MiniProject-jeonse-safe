package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class FinancialRiskResultDTO {

    // 입력 금액
    private Long estimatedPrice;
    private Long deposit;
    private Long seniorDebt;


    // 전세가율
    private BigDecimal jeonseRatio;

    // 전세가율 위험등급
    private String jeonseRiskLevel;

    // 전세가율 판정 메시지
    private String jeonseMessage;


    // 보증금 + 선순위채권
    private BigDecimal totalDebt;

    // 선순위채권 포함 비율
    private BigDecimal debtRatio;

    // 선순위채권 포함 위험등급
    private String debtRiskLevel;

    // 선순위채권 판정 메시지
    private String debtMessage;
}