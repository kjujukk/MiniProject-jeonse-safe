package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class PriceEstimateRequestDTO {

    private String fullCd;

    private String houseType;

    private String landType;

    private String jibunMain;

    private String jibunSub;

    private String buildingName;

    private String aptSeq;

    private BigDecimal exclusiveArea;

    private Integer buildYear;

    private Long officialPrice;
}