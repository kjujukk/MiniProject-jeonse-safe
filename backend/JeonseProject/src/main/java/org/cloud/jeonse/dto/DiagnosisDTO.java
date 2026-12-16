package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DiagnosisDTO {

    // 기본 식별 정보
    private Long diagnosisId;
    private Long memberId;
    private String analysisTokenHash;

    // 건물 및 호실 식별 정보
    private Long buildingId;
    private Long buildingUnitId;

    // 주소 정보
    private String addressRoad;
    private String addressJibun;
    private String bdMgtSn;

    private String fullCd;
    private String sggCd;
    private String umdNm;

    private String landType;
    private String jibunMain;
    private String jibunSub;
    private String pnu;

    // 주택 정보
    private String buildingNm;
    private String buildingDong;
    private String unitHo;

    private String houseType;
    private String houseSubType;

    private BigDecimal excluUseAr;
    private String areaSource;

    // 계약 정보
    private Long deposit;
    private Long monthlyRent;
    private Long seniorClaim;

    // 추정 매매가격
    private Long estimatedSalePrice;
    private String estimationMethod;
    private Integer estimationSampleCount;
    private String estimationConfidence;

    // 전세가율 및 채권비율
    private BigDecimal jeonseRatio;
    private BigDecimal debtRatio;

    // 주변 전세 시세
    private Long nearbyDeposit;
    private Integer nearbySampleCount;
    private BigDecimal nearbyRatio;

    // 공시가격 및 반환보증
    private Long officialPriceWon;
    private Integer officialBaseYear;
    private Integer officialBaseMonth;
    private Long guaranteeLimit;

    // 건축물대장 정보
    private String purposeNm;
    private LocalDate approvalDate;
    private Boolean isViolation;

    // 종합 진단 결과
    private BigDecimal totalScore;
    private BigDecimal maxScore;
    private String riskGrade;
    private BigDecimal dataCoverage;
    private String ruleVersion;

    // 진단 당시 상세 데이터
    private String evidenceJson;

    // 날짜 정보
    private LocalDateTime analyzedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}