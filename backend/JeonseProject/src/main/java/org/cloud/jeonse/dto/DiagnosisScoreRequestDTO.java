package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class DiagnosisScoreRequestDTO {

    // 전세가율
    private String jeonseRiskLevel;

    // 선순위채권 포함 위험
    private String debtRiskLevel;

    // 주변 전세 시세 비교
    private String marketRiskLevel;

    // 호실 주거용 여부
    private String purposeRiskLevel;

    // 위반건축물 여부
    private String violationRiskLevel;

    // 반환보증 참고 기준
    private String guaranteeRiskLevel;

    // 신축 건물 시세 불확실성
    private String newBuildingRiskLevel;
}