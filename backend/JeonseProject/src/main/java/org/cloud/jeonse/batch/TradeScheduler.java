package org.cloud.jeonse.batch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import java.util.concurrent.atomic.AtomicBoolean;

import org.cloud.jeonse.config.TradeBatchProperties;

import org.cloud.jeonse.dto.TradeInitResultDTO;

import org.cloud.jeonse.service.TradeInitService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class TradeScheduler {

    private final TradeBatchProperties properties;

    private final TradeInitService tradeInitService;

    // 배치 중복 실행 방지
    private final AtomicBoolean running =
            new AtomicBoolean(false);


    // 자동 배치 실행
    @Scheduled(
        cron = "${batch.trade.cron}",
        zone = "${batch.trade.zone}"
    )
    public void scheduledRefresh() {

        if (!properties.isEnabled()) {

            log.debug("실거래가 자동 배치 비활성화 상태");

            return;
        }

        runRefresh();
    }


    // 실거래가 갱신 실행
    public Map<String, Object> runRefresh() {

        Map<String, Object> result =
                new LinkedHashMap<>();


        // 중복 실행 방지
        if (!running.compareAndSet(false, true)) {

            result.put("status", "SKIPPED");

            result.put("message",
                    "이미 실거래가 배치가 실행 중입니다.");

            return result;
        }


        int totalJobs = 0;
        
        long startTime =
                System.currentTimeMillis();

        int successJobs = 0;

        int failedJobs = 0;

        int failedRegions = 0;

        long totalSavedCount = 0;


        List<TradeInitResultDTO> regionResults =
                new ArrayList<>();

        List<Map<String, Object>> failures =
                new ArrayList<>();


        try {

            List<String> sggCodes =
                    properties.getSggCodes();

            int months =
                    properties.getRefreshMonths();


            if (sggCodes == null
                    || sggCodes.isEmpty()) {

                throw new IllegalStateException(
                        "수집 대상 지역이 설정되지 않았습니다.");
            }

            if (months < 1 || months > 24) {

                throw new IllegalStateException(
                        "수집 기간은 1~24개월이어야 합니다.");
            }


            log.info(
                    "실거래가 갱신 배치 시작: 지역={}, 기간={}개월",
                    sggCodes,
                    months
            );


            // 지역별 실거래가 갱신
            for (String sggCd : sggCodes) {

                try {

                    TradeInitResultDTO regionResult =
                            tradeInitService
                                .collectRecentMonths(
                                        sggCd,
                                        months
                                );

                    regionResults.add(regionResult);
                    totalJobs += regionResult.getTotalJobs();

                    successJobs +=
                            regionResult.getSuccessJobs();

                    failedJobs +=
                            regionResult.getFailedJobs();

                    totalSavedCount +=
                            regionResult.getTotalSavedCount();

                    failures.addAll(
                            regionResult.getFailures());


                } catch (Exception e) {

                    failedRegions++;

                    Map<String, Object> failure =
                            new LinkedHashMap<>();

                    failure.put("sggCd", sggCd);

                    failure.put("message",
                            "지역 수집 실행 실패");

                    failures.add(failure);

                    log.error(
                            "지역 수집 실패: {}",
                            sggCd
                    );
                }
            }


            // 실행 결과 생성
            String status;

            if (failedJobs == 0
                    && failedRegions == 0) {

                status = "SUCCESS";

            } else if (successJobs == 0) {

                status = "FAILED";

            } else {

                status = "PARTIAL";
            }


            result.put("status", status);

            result.put("sggCodes", sggCodes);

            result.put("refreshMonths", months);

            result.put("totalJobs", totalJobs);

            result.put("successJobs", successJobs);

            result.put("failedJobs", failedJobs);

            result.put("failedRegions", failedRegions);

            result.put("totalSavedCount",
                    totalSavedCount);

            result.put("regionResults",
                    regionResults);

            result.put("failures", failures);

            result.put("elapsedSeconds",
                    (System.currentTimeMillis()
                            - startTime) / 1000);


            log.info(
                    "실거래가 갱신 종료: 상태={}, 성공={}, 실패={}, 저장={}건",
                    status,
                    successJobs,
                    failedJobs,
                    totalSavedCount
            );

            return result;


        } finally {

            // 실행 종료 후 잠금 해제
            running.set(false);
        }
    }


    // 배치 실행 여부 확인
    public boolean isRunning() {

        return running.get();
    }
}