package org.cloud.jeonse.dto;

import java.util.Map;

import lombok.Data;

@Data
public class DiagnosisScoreItemDTO {

    private String itemCode;

    private String itemName;

    private String measuredValue;

    private String riskLevel;

    private Integer score;

    private Integer maxScore;

    private String description;

    private String recommendation;

    private Integer sortOrder;

    private Map<String, Object> evidence;
}