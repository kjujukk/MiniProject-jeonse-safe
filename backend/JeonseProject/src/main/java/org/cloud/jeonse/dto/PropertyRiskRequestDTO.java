package org.cloud.jeonse.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class PropertyRiskRequestDTO {

    // 호실 용도 코드
    private String purposeCd;

    // 호실 용도명
    private String purposeNm;

    // 위반건축물 여부
    private Boolean isViolation;

    // 사용승인일
    private LocalDate approvalDate;

    // 공시가격 (원)
    private Long officialPrice;

    // 전세보증금 (원)
    private Long deposit;

    // 추정 매매가격 신뢰도
    private String estimationConfidence;

    // 추정 매매가격 표본 수
    private Integer estimationSampleCount;
}