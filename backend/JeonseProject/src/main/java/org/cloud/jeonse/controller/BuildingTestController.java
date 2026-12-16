package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.BuildingTitleApiResponse;
import org.cloud.jeonse.dto.BuildingUnitApiResponse;
import org.cloud.jeonse.dto.BuildingAreaApiResponse;
import org.cloud.jeonse.dto.BuildingUnitDTO;

import org.cloud.jeonse.external.BuildingApiClient;
import org.cloud.jeonse.service.BuildingService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import org.cloud.jeonse.dto.BuildingCacheDTO;
import org.cloud.jeonse.service.BuildingCacheService;

@RestController
@RequestMapping("/api/test/external/building")
@RequiredArgsConstructor
public class BuildingTestController {

    private final BuildingApiClient buildingApiClient;
    private final BuildingService buildingService;
    private final BuildingCacheService buildingCacheService;

    // 1. 표제부 조회
    @GetMapping
    public ApiResponse<BuildingTitleApiResponse.Body>
            getTitleInfo(

            @RequestParam("pnu") String pnu,

            @RequestParam(
                value = "pageNo",
                defaultValue = "1") int pageNo,

            @RequestParam(
                value = "numOfRows",
                defaultValue = "100") int numOfRows) {

        return ApiResponse.success(
                "건축물대장 표제부 조회가 완료되었습니다.",
                buildingApiClient.getTitleInfo(
                    pnu, pageNo, numOfRows)
        );
    }

    // 2. 전유부 조회
    @GetMapping("/units")
    public ApiResponse<BuildingUnitApiResponse.Body>
            getUnitInfo(

            @RequestParam("pnu") String pnu,

            @RequestParam(
                value = "pageNo",
                defaultValue = "1") int pageNo,

            @RequestParam(
                value = "numOfRows",
                defaultValue = "100") int numOfRows) {

        return ApiResponse.success(
                "건축물대장 전유부 조회가 완료되었습니다.",
                buildingApiClient.getUnitInfo(
                    pnu, pageNo, numOfRows)
        );
    }

    // 3. 전유공용면적 조회
    @GetMapping("/areas")
    public ApiResponse<BuildingAreaApiResponse.Body>
            getAreaInfo(

            @RequestParam("pnu") String pnu,

            @RequestParam(
                value = "pageNo",
                defaultValue = "1") int pageNo,

            @RequestParam(
                value = "numOfRows",
                defaultValue = "100") int numOfRows) {

        return ApiResponse.success(
                "전유공용면적 조회가 완료되었습니다.",
                buildingApiClient.getAreaInfo(
                    pnu, pageNo, numOfRows)
        );
    }

    // 4. 호실 정보 통합 조회
    @GetMapping("/unit-details")
    public ApiResponse<List<BuildingUnitDTO>>
            getUnitDetails(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "호실 정보 조회가 완료되었습니다.",
                buildingService.getUnitsByPnu(pnu)
        );
    }
    
 // 건축물대장 캐시 조회 테스트
    @GetMapping("/cache")
    public ApiResponse<BuildingCacheDTO> getBuildingCache(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "건축물대장 캐시 조회가 완료되었습니다.",
                buildingCacheService.getBuildingCache(pnu)
        );
    }
}