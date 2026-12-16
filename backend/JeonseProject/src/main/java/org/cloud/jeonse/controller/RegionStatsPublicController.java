package org.cloud.jeonse.controller;

import java.util.List;
import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.RegionStatsOptionDTO;
import org.cloud.jeonse.dto.RegionStatsMonthViewDTO;
import org.cloud.jeonse.service.RegionStatsQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/region-stats")
@RequiredArgsConstructor
public class RegionStatsPublicController {

    private final RegionStatsQueryService service;

    @GetMapping("/regions")
    public ApiResponse<List<RegionStatsOptionDTO>> getRegions() {
        return ApiResponse.success(service.getRegions());
    }

    @GetMapping
    public ApiResponse<List<RegionStatsMonthViewDTO>> getMonthlyStats(
        @RequestParam("fullCd") String fullCd,
        @RequestParam(value = "houseType", defaultValue = "APT") String houseType,
        @RequestParam(value = "months", defaultValue = "12") int months
    ) {
        return ApiResponse.success(
            service.getMonthlyStats(fullCd, houseType, months)
        );
    }
}
