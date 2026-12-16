package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class DiagnosisScoreResultDTO {

    // 종합 점수
    private BigDecimal totalScore;

    // 전체 최대 배점
    private Integer maxScore;

    // 확인 가능한 배점
    private Integer evaluatedScore;

    // 미확인 배점
    private Integer unknownScore;

    // 총 감점
    private Integer totalDeduction;

    // 데이터 확인율
    private BigDecimal dataCoverage;

    // 전체 진단 항목 수
    private Integer totalItemCount;

    // 확인된 항목 수
    private Integer evaluatedItemCount;

    // 미확인 항목 수
    private Integer unknownItemCount;

    // 점수 기준 위험등급
    private String baseRiskLevel;

    // 보정 후 최종 위험등급
    private String riskLevel;

    // 등급 보정 여부
    private Boolean riskAdjusted;

    // 등급 보정 사유
    private List<String> adjustmentReasons;

    // 주요 경고
    private List<String> warnings;

    // 항목별 진단 결과
    private List<DiagnosisScoreItemDTO> items;
}