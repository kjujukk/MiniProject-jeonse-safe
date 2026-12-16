package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class DiagnosisRequestDTO {

    // 주소 정보
    private String pnu;
    private String roadAddr;
    private String jibunAddr;
    private String bdMgtSn;

    // 건물 및 호실 정보
    private Long buildingId;
    private Long unitId;

    private String dongName;
    private String hoName;

    // 주택 유형
    private String houseType;
    private String houseSubType;

    // 전용면적
    private BigDecimal exclusiveArea;
    private String areaSource;

    // 계약 정보 (원)
    private Long deposit;
    private Long monthlyRent;
    private Long seniorClaim;
    
    // 직접 입력 시 건물명
    private String buildingName;
    // 직접 입력 시 건축년도
    private Integer buildYear;
    
}