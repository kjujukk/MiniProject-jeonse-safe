package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.BuildingResponseDTO;
import org.cloud.jeonse.dto.BuildingUnitResponseDTO;

import org.cloud.jeonse.service.BuildingService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
public class BuildingController {

    private final BuildingService buildingService;

    // 건물 정보 조회
    @GetMapping
    public ApiResponse<List<BuildingResponseDTO>>
            getBuildings(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "건물 정보 조회가 완료되었습니다.",
                buildingService.getBuildings(pnu)
        );
    }

    // 건물별 호실 조회
    @GetMapping("/{buildingId}/units")
    public ApiResponse<List<BuildingUnitResponseDTO>>
            getBuildingUnits(

            @PathVariable("buildingId")
            Long buildingId) {

        return ApiResponse.success(
                "호실 정보 조회가 완료되었습니다.",
                buildingService.getBuildingUnits(
                        buildingId)
        );
    }
}