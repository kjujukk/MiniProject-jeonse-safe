package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DiagnosisHistoryListDTO {

    private Long diagnosisId;

    private String address;

    private String buildingName;

    private String dongName;

    private String hoName;

    private String houseType;

    private String houseSubType;

    private BigDecimal exclusiveArea;

    private Long deposit;

    private Long estimatedPrice;

    private BigDecimal totalScore;

    private BigDecimal maxScore;

    private String riskLevel;

    private BigDecimal dataCoverage;

    private LocalDateTime analyzedAt;

    private LocalDateTime createdAt;
}