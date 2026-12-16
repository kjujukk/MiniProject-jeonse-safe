package org.cloud.jeonse.controller;

import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.service.TradeCollectService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/collect")
@RequiredArgsConstructor
public class TradeCollectTestController {

    private final TradeCollectService tradeCollectService;


    // 아파트 매매 수집
    @PostMapping("/apt-sale")
    public ApiResponse<Map<String, Object>> aptSale(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "아파트 매매 실거래가 저장 완료",

                tradeCollectService.collectAptSales(
                        sggCd, dealYm)
        );
    }


    // 아파트 전월세 수집
    @PostMapping("/apt-rent")
    public ApiResponse<Map<String, Object>> aptRent(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "아파트 전월세 실거래가 저장 완료",

                tradeCollectService.collectAptRents(
                        sggCd, dealYm)
        );
    }


    // 연립·다세대 매매 수집
    @PostMapping("/rh-sale")
    public ApiResponse<Map<String, Object>> rhSale(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "연립·다세대 매매 실거래가 저장 완료",

                tradeCollectService.collectRhSales(
                        sggCd, dealYm)
        );
    }


    // 연립·다세대 전월세 수집
    @PostMapping("/rh-rent")
    public ApiResponse<Map<String, Object>> rhRent(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "연립·다세대 전월세 실거래가 저장 완료",

                tradeCollectService.collectRhRents(
                        sggCd, dealYm)
        );
    }
}