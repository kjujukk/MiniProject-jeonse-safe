package org.cloud.jeonse.service.impl;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.cloud.jeonse.dto.TradeInitResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.TradeCollectService;
import org.cloud.jeonse.service.TradeInitService;
import org.cloud.jeonse.service.BatchJobService;
import org.cloud.jeonse.service.RegionStatsService;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeInitServiceImpl
        implements TradeInitService {

    private final TradeCollectService tradeCollectService;

    private final BatchJobService batchJobService;

    private final RegionStatsService regionStatsService;

    private static final DateTimeFormatter YM_FORMAT =
            DateTimeFormatter.ofPattern("uuuuMM");

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");


    // 최근 N개월 실거래가 수집 및 지역 통계 집계
    @Override
    public synchronized TradeInitResultDTO collectRecentMonths(
            String sggCd,
            int months) {

        validateInput(sggCd, months);

        long startTime = System.currentTimeMillis();

        YearMonth endMonth =
                YearMonth.now(KOREA_ZONE);

        YearMonth startMonth =
                endMonth.minusMonths(months - 1);

        TradeInitResultDTO result =
                new TradeInitResultDTO();

        result.setSggCd(sggCd);

        result.setStartYm(
                startMonth.format(YM_FORMAT));

        result.setEndYm(
                endMonth.format(YM_FORMAT));

        // 실거래가 4종 + 지역 통계 1종
        result.setTotalJobs(months * 5);

        log.info(
                "실거래가 수집 시작: 지역={}, 기간={}~{}",
                sggCd,
                result.getStartYm(),
                result.getEndYm()
        );


        // 오래된 계약년월부터 순차적으로 실행
        for (int i = 0; i < months; i++) {

            String dealYm =
                    startMonth.plusMonths(i)
                              .format(YM_FORMAT);


            // 1. 아파트 매매
            boolean aptSaleSuccess = executeJob(
                    result,
                    "APT_SALE",
                    dealYm,
                    () -> tradeCollectService
                            .collectAptSales(
                                    sggCd, dealYm)
            );


            // 2. 아파트 전월세
            boolean aptRentSuccess = executeJob(
                    result,
                    "APT_RENT",
                    dealYm,
                    () -> tradeCollectService
                            .collectAptRents(
                                    sggCd, dealYm)
            );


            // 3. 연립·다세대 매매
            boolean rhSaleSuccess = executeJob(
                    result,
                    "RH_SALE",
                    dealYm,
                    () -> tradeCollectService
                            .collectRhSales(
                                    sggCd, dealYm)
            );


            // 4. 연립·다세대 전월세
            boolean rhRentSuccess = executeJob(
                    result,
                    "RH_RENT",
                    dealYm,
                    () -> tradeCollectService
                            .collectRhRents(
                                    sggCd, dealYm)
            );


            // 5. 실거래가 4종이 모두 성공한 경우
            // 지역별 시세 통계 산출
            if (aptSaleSuccess
                    && aptRentSuccess
                    && rhSaleSuccess
                    && rhRentSuccess) {

                executeJob(
                        result,
                        "REGION_STATS",
                        dealYm,
                        () -> regionStatsService
                                .calculateMonthlyStats(
                                        sggCd, dealYm)
                );

            } else {

                // 선행 수집 실패로 통계 집계 생략
                Map<String, Object> skipped =
                        new LinkedHashMap<>();

                skipped.put("jobType", "REGION_STATS");
                skipped.put("sggCd", sggCd);
                skipped.put("dealYm", dealYm);
                skipped.put("status", "SKIPPED");
                skipped.put(
                        "message",
                        "실거래가 수집 실패로 통계 집계를 생략했습니다."
                );

                result.getResults().add(skipped);

                // 실제 실행하지 않은 작업은 전체 작업 수에서 제외
                result.setTotalJobs(
                        result.getTotalJobs() - 1
                );

                log.warn(
                        "지역 통계 집계 생략: 지역={}, 년월={}",
                        sggCd,
                        dealYm
                );
            }
        }


        result.setElapsedSeconds(
                (System.currentTimeMillis()
                        - startTime) / 1000
        );

        log.info(
                "배치 종료: 성공={}, 실패={}, 거래 저장={}건, 소요={}초",
                result.getSuccessJobs(),
                result.getFailedJobs(),
                result.getTotalSavedCount(),
                result.getElapsedSeconds()
        );

        return result;
    }


    // 개별 배치 작업 실행
    private boolean executeJob(

            TradeInitResultDTO result,

            String jobType,

            String dealYm,

            Supplier<Map<String, Object>> action) {

        int currentJob =
                result.getSuccessJobs()
                + result.getFailedJobs()
                + 1;

        log.info(
                "[{}/{}] 작업 시작: {}, {}",
                currentJob,
                result.getTotalJobs(),
                jobType,
                dealYm
        );

        try {

            Map<String, Object> saved =
                    batchJobService.executeJob(
                            jobType,
                            result.getSggCd(),
                            dealYm,
                            0,
                            action
                    );

            Number savedCount =
                    (Number) saved.get("savedCount");

            long count =
                    savedCount == null
                    ? 0
                    : savedCount.longValue();

            Map<String, Object> jobResult =
                    new LinkedHashMap<>(saved);

            jobResult.put("jobType", jobType);
            jobResult.put("status", "SUCCESS");

            result.getResults().add(jobResult);

            result.setSuccessJobs(
                    result.getSuccessJobs() + 1
            );

            // 실거래가 저장 건수와 통계 행 수는 구분
            if (!"REGION_STATS".equals(jobType)) {

                result.setTotalSavedCount(
                        result.getTotalSavedCount()
                        + count
                );
            }

            log.info(
                    "[{}/{}] 작업 성공: {}, {}, {}건",
                    currentJob,
                    result.getTotalJobs(),
                    jobType,
                    dealYm,
                    count
            );

            return true;

        } catch (Exception e) {

            Map<String, Object> failure =
                    new LinkedHashMap<>();

            failure.put("jobType", jobType);
            failure.put("sggCd", result.getSggCd());
            failure.put("dealYm", dealYm);
            failure.put("status", "FAILED");

            failure.put(
                    "message",
                    "배치 작업 실패: "
                    + e.getClass().getSimpleName()
            );

            result.getFailures().add(failure);

            result.setFailedJobs(
                    result.getFailedJobs() + 1
            );

            log.error(
                    "작업 실패: {}, {}, {}",
                    jobType,
                    dealYm,
                    e.getClass().getSimpleName()
            );

            return false;
        }
    }


    // 입력값 검증
    private void validateInput(
            String sggCd,
            int months) {

        if (sggCd == null
                || !sggCd.matches("\\d{5}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "시군구코드는 5자리여야 합니다."
            );
        }

        if (months < 1 || months > 24) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "수집 기간은 1~24개월이어야 합니다."
            );
        }
    }
}