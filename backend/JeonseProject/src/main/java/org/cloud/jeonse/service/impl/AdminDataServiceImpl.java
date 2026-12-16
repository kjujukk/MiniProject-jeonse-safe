package org.cloud.jeonse.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminDataStatusDTO;
import org.cloud.jeonse.dto.AdminBatchSearchDTO;
import org.cloud.jeonse.dto.BatchJobLogDTO;

import org.cloud.jeonse.mapper.AdminDataMapper;

import org.cloud.jeonse.service.AdminDataService;
import org.cloud.jeonse.service.BatchJobService;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDataServiceImpl
        implements AdminDataService {

    private final AdminDataMapper adminDataMapper;

    private final BatchJobService batchJobService;


    private static final Set<String> VALID_STATUSES =
            Set.of(
                "RUNNING",
                "SUCCESS",
                "FAILED"
            );

    private static final Set<String> VALID_JOB_NAMES =
            Set.of(
                "APT_SALE",
                "APT_RENT",
                "RH_SALE",
                "RH_RENT",
                "REGION_STATS"
            );


    // =====================================
    // 외부 데이터 적재 현황
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<AdminDataStatusDTO> getDataStatus() {

        return adminDataMapper.findDataStatus();
    }


    // =====================================
    // 배치 실행 목록
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBatchJobs(
            AdminBatchSearchDTO search) {

        validateSearch(search);

        long totalElements =
                adminDataMapper.countBatchJobs(search);

        List<BatchJobLogDTO> content =
                adminDataMapper.findBatchJobs(search);

        long totalPages =
                (totalElements + search.getSize() - 1)
                / search.getSize();

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("content", content);

        result.put("page", search.getPage());

        result.put("size", search.getSize());

        result.put("totalElements", totalElements);

        result.put("totalPages", totalPages);

        return result;
    }


    // =====================================
    // 배치 실행 상세
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public BatchJobLogDTO getBatchJobDetail(
            Long jobId) {

        return findJob(jobId);
    }


    // =====================================
    // 실패한 배치 재실행
    // =====================================

    @Override
    public void retryBatchJob(
            Long jobId) {

        BatchJobLogDTO job = findJob(jobId);

        if (!"FAILED".equals(job.getStatus())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "실패한 배치 작업만 재실행할 수 있습니다."
            );
        }

        // 기존 재시도 로직 재사용
        // 최대 재시도 횟수 및 후속 작업 여부는
        // BatchJobService에서 최종 검증

        batchJobService.retryJob(jobId);
    }


    // =====================================
    // 배치 실행 조회
    // =====================================

    private BatchJobLogDTO findJob(
            Long jobId) {

        if (jobId == null || jobId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 배치 작업 ID입니다."
            );
        }

        BatchJobLogDTO job =
                adminDataMapper.findBatchJobById(jobId);

        if (job == null) {

            throw new BusinessException(
                    ErrorCode.BATCH_JOB_NOT_FOUND,
                    "존재하지 않는 배치 작업입니다."
            );
        }

        return job;
    }


    // =====================================
    // 검색 조건 검증
    // =====================================

    private void validateSearch(
            AdminBatchSearchDTO search) {

        if (search.getPage() == null) {

            search.setPage(0);
        }

        if (search.getSize() == null) {

            search.setSize(10);
        }

        if (search.getPage() < 0
                || search.getSize() < 1
                || search.getSize() > 100) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 페이지 요청입니다."
            );
        }

        String jobName =
                normalize(search.getJobName());

        String status =
                normalize(search.getStatus());

        String sggCd =
                normalize(search.getSggCd());

        String targetYm =
                normalize(search.getTargetYm());


        if (jobName != null
                && !VALID_JOB_NAMES.contains(jobName)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 배치 작업 유형입니다."
            );
        }

        if (status != null
                && !VALID_STATUSES.contains(status)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 배치 상태입니다."
            );
        }

        if (sggCd != null
                && !sggCd.matches("[0-9]{5}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "시군구 코드는 5자리 숫자여야 합니다."
            );
        }

        if (targetYm != null
                && !targetYm.matches(
                    "[0-9]{4}(0[1-9]|1[0-2])")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "대상 연월은 YYYYMM 형식이어야 합니다."
            );
        }

        search.setJobName(jobName);

        search.setStatus(status);

        search.setSggCd(sggCd);

        search.setTargetYm(targetYm);

        search.setOffset(
                (long) search.getPage()
                * search.getSize()
        );
    }


    private String normalize(String value) {

        if (value == null) {

            return null;
        }

        String normalized = value.trim();

        if (normalized.isEmpty()
                || "ALL".equalsIgnoreCase(normalized)) {

            return null;
        }

        return normalized;
    }
}