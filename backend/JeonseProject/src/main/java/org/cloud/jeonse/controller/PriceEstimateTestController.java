package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.PriceEstimateRequestDTO;
import org.cloud.jeonse.dto.PriceEstimateResultDTO;

import org.cloud.jeonse.service.PriceEstimateService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test/price-estimate")
public class PriceEstimateTestController {

    private final PriceEstimateService priceEstimateService;

    @PostMapping
    public ApiResponse<PriceEstimateResultDTO> estimatePrice(
            @RequestBody PriceEstimateRequestDTO request) {

        PriceEstimateResultDTO result =
                priceEstimateService.estimatePrice(request);

        return ApiResponse.success(
                "추정 매매가격 산출 완료",
                result
        );
    }
}