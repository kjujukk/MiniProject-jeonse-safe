package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.OfficialPriceDTO;
import org.cloud.jeonse.dto.OfficialPriceCacheDTO;

import org.cloud.jeonse.service.OfficialPriceService;
import org.cloud.jeonse.service.OfficialPriceCacheService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/official-price")
@RequiredArgsConstructor
public class OfficialPriceTestController {

    private final OfficialPriceService
            officialPriceService;

    private final OfficialPriceCacheService
            officialPriceCacheService;


    // 원본 API 응답 확인
    @GetMapping("/raw")
    public ApiResponse<String> getRawOfficialPrices(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "공시가격 원본 응답을 조회했습니다.",
                officialPriceService
                        .getRawOfficialPrices(pnu)
        );
    }


    // 가공된 공시가격 응답 확인
    @GetMapping("/parsed")
    public ApiResponse<List<OfficialPriceDTO>>
            getOfficialPrices(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "공시가격 데이터 조회가 완료되었습니다.",
                officialPriceService
                        .getOfficialPrices(pnu)
        );
    }


    // 공시가격 DB 저장 및 캐시 확인
    @GetMapping("/cache")
    public ApiResponse<OfficialPriceCacheDTO>
            getOfficialPriceCache(

            @RequestParam("pnu") String pnu) {

        return ApiResponse.success(
                "공시가격 캐시 조회가 완료되었습니다.",
                officialPriceCacheService
                        .getOfficialPriceCache(pnu)
        );
    }

}