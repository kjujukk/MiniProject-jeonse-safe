package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.TradeInitResultDTO;

import org.cloud.jeonse.service.TradeInitService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/init")
@RequiredArgsConstructor
public class TradeInitTestController {

    private final TradeInitService tradeInitService;


    @PostMapping
    public ApiResponse<TradeInitResultDTO> collect(

            @RequestParam(
                    value = "sggCd",
                    defaultValue = "26410")
            String sggCd,

            @RequestParam(
                    value = "months",
                    defaultValue = "1")
            int months) {

        TradeInitResultDTO result =
                tradeInitService.collectRecentMonths(
                        sggCd,
                        months
                );

        String message =
                result.getFailedJobs() == 0

                ? "초기 실거래가 수집 완료"

                : "초기 실거래가 수집 종료 (일부 실패)";


        return ApiResponse.success(
                message,
                result
        );
    }
}