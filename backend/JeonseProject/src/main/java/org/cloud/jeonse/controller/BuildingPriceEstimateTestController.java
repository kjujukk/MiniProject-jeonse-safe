package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;

import org.cloud.jeonse.dto.BuildingPriceEstimateRequestDTO;
import org.cloud.jeonse.dto.BuildingPriceEstimateResultDTO;

import org.cloud.jeonse.service.BuildingPriceEstimateService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test/building-price-estimate")
public class BuildingPriceEstimateTestController {

    private final BuildingPriceEstimateService
            buildingPriceEstimateService;

    @PostMapping
    public ApiResponse<BuildingPriceEstimateResultDTO>
            estimatePrice(
                    @RequestBody
                    BuildingPriceEstimateRequestDTO request) {

        BuildingPriceEstimateResultDTO result =
                buildingPriceEstimateService
                        .estimatePrice(request);

        return ApiResponse.success(
                "건물 및 호실 기반 매매가격 추정 완료",
                result
        );
    }
}