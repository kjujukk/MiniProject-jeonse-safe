package org.cloud.jeonse.controller;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.RegionStatsDTO;

import org.cloud.jeonse.service.RegionStatsService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/region-stats")
@RequiredArgsConstructor
public class RegionStatsTestController {

    private final RegionStatsService regionStatsService;


    // 특정 월 통계 산출
    @PostMapping("/calculate")
    public ApiResponse<Map<String, Object>> calculate(

            @RequestParam("sggCd")
            String sggCd,

            @RequestParam("statYm")
            String statYm) {

        return ApiResponse.success(
                "지역별 월간 통계 산출 완료",
                regionStatsService.calculateMonthlyStats(
                        sggCd, statYm)
        );
    }


    // 최근 N개월 통계 산출
    @PostMapping("/init")
    public ApiResponse<Map<String, Object>> init(

            @RequestParam(
                    value = "sggCd",
                    defaultValue = "26410")
            String sggCd,

            @RequestParam(
                    value = "months",
                    defaultValue = "1")
            int months) {

        return ApiResponse.success(
                "지역별 통계 일괄 집계 결과",
                regionStatsService.calculateRecentMonths(
                        sggCd, months)
        );
    }


    // 지역별 월간 통계 조회
    @GetMapping
    public ApiResponse<List<RegionStatsDTO>> getStats(

            @RequestParam("sggCd")
            String sggCd,

            @RequestParam("statYm")
            String statYm) {

        return ApiResponse.success(
                "지역별 월간 통계 조회 완료",
                regionStatsService.getMonthlyStats(
                        sggCd, statYm)
        );
    }


    // 법정동별 시세 추이 조회
    @GetMapping("/history")
    public ApiResponse<List<RegionStatsDTO>> getHistory(

            @RequestParam("fullCd")
            String fullCd,

            @RequestParam("houseType")
            String houseType) {

        return ApiResponse.success(
                "법정동별 시세 추이 조회 완료",
                regionStatsService.getHistory(
                        fullCd, houseType)
        );
    }
}