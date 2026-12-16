package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.SaleTradeDTO;

import org.cloud.jeonse.service.RhSaleService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/rh-sale")
@RequiredArgsConstructor
public class RhSaleTestController {

    private final RhSaleService rhSaleService;


    // 원본 XML 조회
    @GetMapping("/raw")
    public ApiResponse<String> getRawRhSales(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "연립·다세대 매매 원본 응답 조회 완료",

                rhSaleService.getRawRhSales(
                        sggCd, dealYm)
        );
    }


    // 가공된 전체 거래 조회
    @GetMapping("/parsed")
    public ApiResponse<List<SaleTradeDTO>> getRhSales(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<SaleTradeDTO> trades =
                rhSaleService.getRhSales(
                        sggCd, dealYm);


        // 연립주택 거래 건수
        long rowCount =
                trades.stream()

                        .filter(trade ->
                                "ROW".equals(
                                        trade.getHouseSubType()))

                        .count();


        // 다세대주택 거래 건수
        long multiCount =
                trades.stream()

                        .filter(trade ->
                                "MULTI_FAMILY".equals(
                                        trade.getHouseSubType()))

                        .count();


        // 세부 유형 미확인 건수
        long unknownCount =
                trades.size()
                - rowCount
                - multiCount;


        // 계약 해제 건수
        long canceledCount =
                trades.stream()

                        .filter(trade ->
                                Boolean.TRUE.equals(
                                        trade.getIsCanceled()))

                        .count();


        return ApiResponse.success(

                "연립·다세대 매매 실거래가 "
                + trades.size()
                + "건 조회 완료"

                + " (연립: " + rowCount
                + "건, 다세대: " + multiCount
                + "건, 미확인: " + unknownCount
                + "건, 계약해제: " + canceledCount
                + "건)",

                trades
        );
    }

}