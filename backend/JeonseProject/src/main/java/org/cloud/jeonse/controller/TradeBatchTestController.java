package org.cloud.jeonse.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.cloud.jeonse.batch.TradeScheduler;

import org.cloud.jeonse.config.TradeBatchProperties;

import org.cloud.jeonse.dto.ApiResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/batch")
@RequiredArgsConstructor
public class TradeBatchTestController {

    private final TradeScheduler tradeScheduler;

    private final TradeBatchProperties properties;


    // 실거래가 배치 수동 실행
    @PostMapping("/run")
    public ApiResponse<Map<String, Object>> run() {

        Map<String, Object> result =
                tradeScheduler.runRefresh();

        return ApiResponse.success(
                "실거래가 배치 실행 결과",
                result
        );
    }


    // 배치 설정 및 실행 상태 조회
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> status() {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("enabled",
                properties.isEnabled());

        result.put("running",
                tradeScheduler.isRunning());

        result.put("cron",
                properties.getCron());

        result.put("zone",
                properties.getZone());

        result.put("sggCodes",
                properties.getSggCodes());

        result.put("refreshMonths",
                properties.getRefreshMonths());

        return ApiResponse.success(
                "실거래가 배치 상태 조회 완료",
                result
        );
    }
}