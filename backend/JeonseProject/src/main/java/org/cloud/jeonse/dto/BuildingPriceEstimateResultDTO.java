package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BuildingPriceEstimateResultDTO {

    private Long buildingId;

    private Long unitId;

    private String pnu;

    private String buildingName;

    private String dongName;

    private String hoName;

    private String houseType;

    private String houseSubType;

    private BigDecimal exclusiveArea;

    private Integer buildYear;

    // 공시가격 정보
    private Long officialPrice;

    private Integer officialPriceYear;

    private Integer officialPriceMonth;

    private String officialPriceStatus;

    // 캐시 조회 방식
    private String buildingSource;

    private String officialPriceSource;

    // 추정 매매가격 결과
    private PriceEstimateResultDTO priceEstimate;
    
 // 법정동코드
    private String fullCd;

    // 호실 용도 코드
    private String purposeCd;

    // 호실 용도명
    private String purposeNm;

    // 위반건축물 여부
    private Boolean isViolation;

    // 사용승인일
    private LocalDate approvalDate;

}