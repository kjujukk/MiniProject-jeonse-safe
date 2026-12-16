package org.cloud.jeonse.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.cloud.jeonse.dto.BatchJobLogDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BatchJobLogMapper;

import org.cloud.jeonse.service.BatchJobService;
import org.cloud.jeonse.service.TradeCollectService;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.cloud.jeonse.service.RegionStatsService;

@Slf4j
@Service
@RequiredArgsConstructor
public class BatchJobServiceImpl
        implements BatchJobService {

    private final BatchJobLogMapper batchJobLogMapper;

    private final TradeCollectService tradeCollectService;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final int MAX_RETRY_COUNT = 3;
    
    private final RegionStatsService regionStatsService;


    // 수집 작업 실행 및 이력 저장
    @Override
    public synchronized Map<String, Object> executeJob(
            String jobName,
            String sggCd,
            String targetYm,
            int retryCount,
            Supplier<Map<String, Object>> action) {

        BatchJobLogDTO job = new BatchJobLogDTO();

        job.setJobName(jobName);
        job.setSggCd(sggCd);
        job.setTargetYm(targetYm);

        job.setStatus("RUNNING");

        job.setFetchedCount(0);
        job.setSavedCount(0);
        job.setFailedCount(0);

        job.setRetryCount(retryCount);

        job.setStartedAt(
                LocalDateTime.now(KOREA_ZONE));

        // 1. 작업 시작 기록
        batchJobLogMapper.insertJob(job);

        log.info(
                "배치 작업 시작: ID={}, 작업={}, 지역={}, 년월={}",
                job.getBatchJobLogId(),
                jobName,
                sggCd,
                targetYm
        );

        Map<String, Object> collected;

        try {

            // 2. 기존 실거래가 수집 실행
            collected = action.get();

        } catch (RuntimeException e) {

            // 3. 실패 기록
            job.setStatus("FAILED");

            // 인증키 등이 노출되지 않도록
            // 예외 원문 대신 예외 종류 기록
            job.setErrorMessage(
                    "작업 실패: "
                    + e.getClass().getSimpleName()
            );

            job.setFinishedAt(
                    LocalDateTime.now(KOREA_ZONE));

            batchJobLogMapper.updateJob(job);

            log.error(
                    "배치 작업 실패: ID={}, 작업={}",
                    job.getBatchJobLogId(),
                    jobName
            );

            throw e;
        }

        // 4. 성공 기록
        job.setStatus("SUCCESS");

        if ("REGION_STATS".equals(jobName)) {

            int statsCount =
                    getCount(collected, "savedCount");

            job.setTotalCount(statsCount);
            job.setFetchedCount(0);
            job.setSavedCount(statsCount);
            job.setFailedCount(0);

        } else {

            job.setTotalCount(
                    getNullableCount(
                            collected, "totalCount"));

            job.setFetchedCount(
                    getCount(
                            collected, "fetchedCount"));

            job.setSavedCount(
                    getCount(
                            collected, "savedCount"));

            job.setFailedCount(
                    getCount(
                            collected, "failedCount"));
        }

        job.setFinishedAt(
                LocalDateTime.now(KOREA_ZONE));

        batchJobLogMapper.updateJob(job);

        log.info(
                "배치 작업 성공: ID={}, 저장={}건",
                job.getBatchJobLogId(),
                job.getSavedCount()
        );

        Map<String, Object> result =
                new LinkedHashMap<>(collected);

        result.put("batchJobLogId",
                job.getBatchJobLogId());

        result.put("jobName", jobName);

        result.put("status", "SUCCESS");

        result.put("retryCount", retryCount);

        return result;
    }


    // 최근 수집 이력 조회
    @Override
    public List<BatchJobLogDTO> getRecentJobs(
            int limit) {

        validateLimit(limit);

        return batchJobLogMapper
                .findRecentJobs(limit);
    }


    // 실패 이력 조회
    @Override
    public List<BatchJobLogDTO> getFailedJobs(
            int limit) {

        validateLimit(limit);

        return batchJobLogMapper
                .findFailedJobs(limit);
    }


    // 실패 작업 재실행
    @Override
    public synchronized Map<String, Object> retryJob(
            Long batchJobLogId) {

        if (batchJobLogId == null
                || batchJobLogId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 배치 작업 ID입니다."
            );
        }

        BatchJobLogDTO job =
                batchJobLogMapper.findById(
                        batchJobLogId);

        if (job == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "존재하지 않는 배치 작업입니다."
            );
        }

        if (!"FAILED".equals(job.getStatus())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "실패한 작업만 재실행할 수 있습니다."
            );
        }
        
     // 후속 실행 이력이 존재하는 경우 재실행 차단
        if (batchJobLogMapper.countLaterJobs(job) > 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "이미 후속 실행 이력이 존재합니다. 최신 작업 이력을 확인해 주세요."
            );
        }

        if (job.getRetryCount()
                >= MAX_RETRY_COUNT) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "최대 재시도 횟수를 초과했습니다."
            );
        }

        String sggCd = job.getSggCd();

        String targetYm = job.getTargetYm();

        int retryCount = job.getRetryCount() + 1;

        Supplier<Map<String, Object>> action;

        switch (job.getJobName()) {

        case "APT_SALE":

            action = () -> tradeCollectService
                    .collectAptSales(
                            sggCd, targetYm);

            break;

        case "APT_RENT":

            action = () -> tradeCollectService
                    .collectAptRents(
                            sggCd, targetYm);

            break;

        case "RH_SALE":

            action = () -> tradeCollectService
                    .collectRhSales(
                            sggCd, targetYm);

            break;

        case "RH_RENT":

            action = () -> tradeCollectService
                    .collectRhRents(
                            sggCd, targetYm);

            break;

        case "REGION_STATS":

            action = () -> regionStatsService
                    .calculateMonthlyStats(
                            sggCd, targetYm);

            break;

        default:

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "지원하지 않는 배치 작업입니다."
            );
    }

        return executeJob(
                job.getJobName(),
                sggCd,
                targetYm,
                retryCount,
                action
        );
    }


    // 조회 건수 검증
    private void validateLimit(int limit) {

        if (limit < 1 || limit > 500) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "조회 건수는 1~500이어야 합니다."
            );
        }
    }


    // 숫자 변환
    private Integer getNullableCount(
            Map<String, Object> data,
            String key) {

        Object value = data.get(key);

        if (value instanceof Number number) {

            return number.intValue();
        }

        return null;
    }


    private int getCount(
            Map<String, Object> data,
            String key) {

        Integer count =
                getNullableCount(data, key);

        return count == null ? 0 : count;
    }
}