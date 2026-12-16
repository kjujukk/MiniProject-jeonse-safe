package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.FinancialRiskRequestDTO;
import org.cloud.jeonse.dto.FinancialRiskResultDTO;

public interface FinancialRiskService {

    // 전세가율 및 선순위채권 위험도 계산
    FinancialRiskResultDTO calculate(
            FinancialRiskRequestDTO request
    );
}