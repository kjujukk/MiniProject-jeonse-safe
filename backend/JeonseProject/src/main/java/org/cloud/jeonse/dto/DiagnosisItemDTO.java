package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DiagnosisItemDTO {

    private Long diagnosisItemId;

    private Long diagnosisId;

    private String itemCode;

    private String itemName;

    private String measuredValue;

    private String riskLevel;

    private Integer score;

    private Integer maxScore;

    private String description;

    private String recommendation;

    private Integer sortOrder;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}