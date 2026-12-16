package org.cloud.jeonse.service;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.cloud.jeonse.dto.BatchJobLogDTO;

public interface BatchJobService {

    // 수집 작업 실행 및 이력 저장
    Map<String, Object> executeJob(
            String jobName,
            String sggCd,
            String targetYm,
            int retryCount,
            Supplier<Map<String, Object>> action
    );

    // 최근 수집 이력 조회
    List<BatchJobLogDTO> getRecentJobs(int limit);

    // 실패 이력 조회
    List<BatchJobLogDTO> getFailedJobs(int limit);

    // 실패 작업 재실행
    Map<String, Object> retryJob(Long batchJobLogId);
}