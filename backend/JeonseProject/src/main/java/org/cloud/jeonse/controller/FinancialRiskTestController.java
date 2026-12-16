package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.FinancialRiskRequestDTO;
import org.cloud.jeonse.dto.FinancialRiskResultDTO;

import org.cloud.jeonse.service.FinancialRiskService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/financial-risk")
@RequiredArgsConstructor
public class FinancialRiskTestController {

    private final FinancialRiskService
            financialRiskService;


    @PostMapping
    public ApiResponse<FinancialRiskResultDTO> calculate(
            @RequestBody FinancialRiskRequestDTO request) {

        FinancialRiskResultDTO result =
                financialRiskService.calculate(request);

        return ApiResponse.success(
                "전세가율 및 선순위채권 위험도 계산 완료",
                result
        );
    }
}