package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DiagnosisResultDTO {

    // 임시 진단 결과 식별 토큰
    private String analysisToken;

    private LocalDateTime analyzedAt;

    // 진단 대상 정보
    private String address;
    private String pnu;

    private Long buildingId;
    private Long unitId;

    private String buildingName;
    private String dongName;
    private String hoName;

    private String houseType;
    private String houseSubType;

    private BigDecimal exclusiveArea;
    private String areaSource;

    private Integer buildYear;

    // 계약 정보
    private Long deposit;
    private Long monthlyRent;
    private Long seniorClaim;

    // 추정 매매가격
    private Long estimatedPrice;
    private String estimationMethod;
    private String estimationConfidence;
    private Integer estimationSampleCount;
    private Integer estimationStep;
    private String estimationMessage;

    // 공시가격
    private Long officialPrice;
    private Integer officialBaseYear;
    private Integer officialBaseMonth;
    private String officialPriceStatus;

    // 전세가율 및 채권비율
    private BigDecimal jeonseRatio;
    private BigDecimal debtRatio;

    // 주변 전세 시세
    private Long nearbyDeposit;
    private Integer nearbySampleCount;
    private BigDecimal nearbyRatio;

    // 반환보증 참고 기준
    private Long guaranteeLimit;
    private BigDecimal guaranteeRatio;

    // 종합 점수
    private BigDecimal totalScore;
    private Integer maxScore;
    private Integer evaluatedScore;
    private Integer unknownScore;
    private Integer totalDeduction;

    // 위험등급
    private String baseRiskLevel;
    private String riskLevel;
    private Boolean riskAdjusted;

    // 데이터 확인율
    private BigDecimal dataCoverage;

    // 진단 기준 버전
    private String ruleVersion;

    // 항목별 진단 결과
    private List<DiagnosisScoreItemDTO> items;

    // 경고 및 등급 보정 사유
    private List<String> warnings;
    private List<String> adjustmentReasons;
    
 // 진단 이력 저장용 추가 정보
    private String addressJibun;
    private String bdMgtSn;
    private String purposeNm;
    private LocalDate approvalDate;
    private Boolean isViolation;
}