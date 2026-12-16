package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.RentTradeDTO;

import org.cloud.jeonse.service.AptRentService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/apt-rent")
@RequiredArgsConstructor
public class AptRentTestController {

    private final AptRentService aptRentService;


    // 원본 XML 조회
    @GetMapping("/raw")
    public ApiResponse<String> getRawAptRents(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        return ApiResponse.success(

                "아파트 전월세 원본 응답 조회 완료",

                aptRentService.getRawAptRents(
                        sggCd, dealYm)
        );
    }


    // 가공된 전체 거래 조회
    @GetMapping("/parsed")
    public ApiResponse<List<RentTradeDTO>> getAptRents(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<RentTradeDTO> trades =
                aptRentService.getAptRents(
                        sggCd, dealYm);


        // 순수 전세 거래 건수
        long jeonseCount =
                trades.stream()

                        .filter(trade ->
                                trade.getMonthlyRent() != null
                                && trade.getMonthlyRent() == 0L)

                        .count();


        // 월세 및 반전세 거래 건수
        long monthlyCount =
                trades.stream()

                        .filter(trade ->
                                trade.getMonthlyRent() != null
                                && trade.getMonthlyRent() > 0L)

                        .count();


        // 월세 정보 미제공 거래 건수
        long unknownCount =
                trades.size()
                - jeonseCount
                - monthlyCount;


        return ApiResponse.success(

                "아파트 전월세 실거래가 "
                + trades.size()
                + "건 조회 완료"

                + " (전세: " + jeonseCount
                + "건, 월세: " + monthlyCount
                + "건, 확인 불가: " + unknownCount
                + "건)",

                trades
        );
    }

}