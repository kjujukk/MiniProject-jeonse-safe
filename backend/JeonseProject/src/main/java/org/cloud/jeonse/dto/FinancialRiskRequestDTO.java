package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class FinancialRiskRequestDTO {

    // 추정 매매가격 (원)
    private Long estimatedPrice;

    // 전세보증금 (원)
    private Long deposit;

    // 선순위채권 금액 (원)
    private Long seniorDebt;
}