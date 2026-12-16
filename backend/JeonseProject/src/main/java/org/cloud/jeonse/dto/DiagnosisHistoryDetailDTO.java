package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DiagnosisHistoryDetailDTO {

    private Long diagnosisId;

    private LocalDateTime createdAt;

    private DiagnosisResultDTO result;
}