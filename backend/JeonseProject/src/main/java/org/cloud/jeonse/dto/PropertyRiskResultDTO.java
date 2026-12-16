package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PropertyRiskResultDTO {

    // 호실 주거용 여부
    private String purposeCd;
    private String purposeNm;

    private String purposeRiskLevel;
    private String purposeMessage;


    // 위반건축물 여부
    private Boolean isViolation;

    private String violationRiskLevel;
    private String violationMessage;


    // 반환보증 참고 기준
    private Long officialPrice;

    private BigDecimal guaranteeLimit;
    private BigDecimal guaranteeRatio;

    private String guaranteeRiskLevel;
    private String guaranteeMessage;


    // 신축 건물 시세 불확실성
    private Boolean isNewBuilding;

    private String newBuildingRiskLevel;
    private String newBuildingMessage;
}