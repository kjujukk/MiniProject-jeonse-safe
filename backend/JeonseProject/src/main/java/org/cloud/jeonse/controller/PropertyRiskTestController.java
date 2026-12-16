package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.PropertyRiskRequestDTO;
import org.cloud.jeonse.dto.PropertyRiskResultDTO;

import org.cloud.jeonse.service.PropertyRiskService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/property-risk")
@RequiredArgsConstructor
public class PropertyRiskTestController {

    private final PropertyRiskService propertyRiskService;

    @PostMapping
    public ApiResponse<PropertyRiskResultDTO> calculate(
            @RequestBody PropertyRiskRequestDTO request) {

        PropertyRiskResultDTO result =
                propertyRiskService.calculate(request);

        return ApiResponse.success(
                "건축물 및 반환보증 관련 위험도 판정 완료",
                result
        );
    }
}