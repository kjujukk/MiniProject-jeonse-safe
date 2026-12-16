package org.cloud.jeonse.service;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.AdminDataStatusDTO;
import org.cloud.jeonse.dto.AdminBatchSearchDTO;
import org.cloud.jeonse.dto.BatchJobLogDTO;

public interface AdminDataService {

    List<AdminDataStatusDTO> getDataStatus();

    Map<String, Object> getBatchJobs(
            AdminBatchSearchDTO search
    );

    BatchJobLogDTO getBatchJobDetail(
            Long jobId
    );

    void retryBatchJob(
            Long jobId
    );
}