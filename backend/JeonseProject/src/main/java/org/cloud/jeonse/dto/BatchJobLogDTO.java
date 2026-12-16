package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BatchJobLogDTO {

    private Long batchJobLogId;

    private String jobName;

    private String sggCd;

    private String targetYm;

    private String status;

    private Integer totalCount;

    private Integer fetchedCount;

    private Integer savedCount;

    private Integer failedCount;

    private Integer retryCount;

    private String errorMessage;

    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}