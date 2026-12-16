package org.cloud.jeonse.service.impl;

import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.RegionStatsDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.RegionStatsMapper;

import org.cloud.jeonse.service.RegionStatsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class RegionStatsServiceImpl
        implements RegionStatsService {

    private final RegionStatsMapper regionStatsMapper;

    private final TransactionTemplate transactionTemplate;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final DateTimeFormatter YM_FORMAT =
            DateTimeFormatter.ofPattern("uuuuMM");
    


    // 특정 월 통계 산출
    @Override
    public synchronized Map<String, Object> calculateMonthlyStats(
            String sggCd,
            String statYm) {

        validateSggCd(sggCd);
        validateStatYm(statYm);

        return calculateOneMonth(sggCd, statYm);
    }


    // 개별 월 통계 산출 및 트랜잭션 처리
    private Map<String, Object> calculateOneMonth(
            String sggCd,
            String statYm) {

        return transactionTemplate.execute(transactionStatus -> {

            int deletedCount =
                    regionStatsMapper
                        .deleteByRegionAndMonth(
                                sggCd, statYm);

            int insertedCount =
                    regionStatsMapper
                        .insertMonthlyStats(
                                sggCd, statYm);

            Map<String, Object> result =
                    new LinkedHashMap<>();

            result.put("sggCd", sggCd);
            result.put("statYm", statYm);
            result.put("deletedCount", deletedCount);
            result.put("insertedCount", insertedCount);
            result.put("savedCount", insertedCount);
            result.put("status", "SUCCESS");

            log.info(
                    "지역 통계 집계 완료: 지역={}, 년월={}, 저장={}건",
                    sggCd,
                    statYm,
                    insertedCount
            );

            return result;
        });
    }


    // 최근 N개월 통계 산출
    @Override
    public synchronized Map<String, Object> calculateRecentMonths(
            String sggCd,
            int months) {

        validateSggCd(sggCd);

        if (months < 1 || months > 24) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "집계 기간은 1~24개월이어야 합니다."
            );
        }

        long startTime = System.currentTimeMillis();

        YearMonth endMonth =
                YearMonth.now(KOREA_ZONE);

        YearMonth startMonth =
                endMonth.minusMonths(months - 1);

        int successJobs = 0;
        int failedJobs = 0;
        int totalSavedCount = 0;

        List<Map<String, Object>> results =
                new ArrayList<>();

        List<Map<String, Object>> failures =
                new ArrayList<>();

        for (int i = 0; i < months; i++) {

            String statYm =
                    startMonth.plusMonths(i)
                              .format(YM_FORMAT);

            try {

                Map<String, Object> monthlyResult =
                        calculateOneMonth(
                                sggCd, statYm);

                results.add(monthlyResult);

                successJobs++;

                Number savedCount =
                        (Number) monthlyResult
                            .get("savedCount");

                totalSavedCount +=
                        savedCount.intValue();

            } catch (RuntimeException e) {

                failedJobs++;

                Map<String, Object> failure =
                        new LinkedHashMap<>();

                failure.put("sggCd", sggCd);
                failure.put("statYm", statYm);
                failure.put("status", "FAILED");
                failure.put("message", "지역 통계 집계 실패");

                failures.add(failure);

                log.error(
                        "지역 통계 집계 실패: 지역={}, 년월={}",
                        sggCd,
                        statYm,
                        e
                );
            }
        }

        Map<String, Object> result =
                new LinkedHashMap<>();

        String status;

        if (failedJobs == 0) {

            status = "SUCCESS";

        } else if (successJobs == 0) {

            status = "FAILED";

        } else {

            status = "PARTIAL";
        }

        result.put("status", status);
        result.put("sggCd", sggCd);
        result.put("startYm", startMonth.format(YM_FORMAT));
        result.put("endYm", endMonth.format(YM_FORMAT));
        result.put("totalJobs", months);
        result.put("successJobs", successJobs);
        result.put("failedJobs", failedJobs);
        result.put("totalSavedCount", totalSavedCount);
        result.put("results", results);
        result.put("failures", failures);

        result.put(
                "elapsedSeconds",
                (System.currentTimeMillis() - startTime) / 1000
        );

        return result;
    }


    // 지역별 월간 통계 조회
    @Override
    public List<RegionStatsDTO> getMonthlyStats(
            String sggCd,
            String statYm) {

        validateSggCd(sggCd);
        validateStatYm(statYm);

        return regionStatsMapper
                .findByRegionAndMonth(
                        sggCd, statYm);
    }


    // 법정동별 시세 추이 조회
    @Override
    public List<RegionStatsDTO> getHistory(
            String fullCd,
            String houseType) {

        if (fullCd == null
                || !fullCd.matches("\\d{10}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전체 법정동코드는 10자리여야 합니다."
            );
        }

        if (!"APT".equals(houseType)
                && !"ROW_HOUSE".equals(houseType)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "지원하지 않는 주택 유형입니다."
            );
        }

        return regionStatsMapper
                .findByFullCdAndHouseType(
                        fullCd, houseType);
    }


    // 시군구코드 검증
    private void validateSggCd(String sggCd) {

        if (sggCd == null
                || !sggCd.matches("\\d{5}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "시군구코드는 5자리여야 합니다."
            );
        }
    }


    // 집계년월 검증
    private void validateStatYm(String statYm) {

        if (statYm == null
                || !statYm.matches("\\d{6}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "집계년월은 YYYYMM 형식이어야 합니다."
            );
        }

        try {

            YearMonth month =
                    YearMonth.parse(statYm, YM_FORMAT);

            if (month.isAfter(
                    YearMonth.now(KOREA_ZONE))) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "미래 계약년월은 집계할 수 없습니다."
                );
            }

        } catch (DateTimeParseException e) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 집계년월입니다."
            );
        }
    }
}