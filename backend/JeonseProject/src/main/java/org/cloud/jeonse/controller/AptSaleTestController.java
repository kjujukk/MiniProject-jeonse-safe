package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.SaleTradeDTO;

import org.cloud.jeonse.service.AptSaleService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/apt-sale")
@RequiredArgsConstructor
public class AptSaleTestController {

    private final AptSaleService aptSaleService;


    // 원본 XML 조회
    @GetMapping("/raw")
    public ApiResponse<String> getRawAptSales(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "아파트 매매 원본 응답 조회 완료",

                aptSaleService.getRawAptSales(
                        sggCd, dealYm)
        );
    }


    // 가공된 전체 거래 조회
    @GetMapping("/parsed")
    public ApiResponse<List<SaleTradeDTO>> getAptSales(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<SaleTradeDTO> trades =
                aptSaleService.getAptSales(
                        sggCd, dealYm);

        return ApiResponse.success(

                "아파트 매매 실거래가 "
                + trades.size()
                + "건 조회 완료",

                trades
        );
    }

}