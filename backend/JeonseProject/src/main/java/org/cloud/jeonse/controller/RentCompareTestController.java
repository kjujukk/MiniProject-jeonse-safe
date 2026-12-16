package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.RentCompareRequestDTO;
import org.cloud.jeonse.dto.RentCompareResultDTO;

import org.cloud.jeonse.service.RentCompareService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/test/rent-compare")
public class RentCompareTestController {

    private final RentCompareService rentCompareService;

    @PostMapping
    public ApiResponse<RentCompareResultDTO> compareRent(
            @RequestBody RentCompareRequestDTO request) {

        RentCompareResultDTO result =
                rentCompareService.compareRent(request);

        return ApiResponse.success(
                "주변 전세 시세 비교 완료",
                result
        );
    }

}