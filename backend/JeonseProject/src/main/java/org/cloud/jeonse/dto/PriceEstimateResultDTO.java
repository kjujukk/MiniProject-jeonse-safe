package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class PriceEstimateResultDTO {

    // 추정 매매가격 (원)
    private Long estimatedPrice;

    // 추정 방식
    private String estimationMethod;

    // 추정 신뢰도
    private String confidence;

    // 사용된 실거래가 표본 수
    private Integer sampleCount;

    // 적용된 추정 단계
    private Integer estimationStep;

    // 추정 근거 설명
    private String message;
}