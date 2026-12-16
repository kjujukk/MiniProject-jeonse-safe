package org.cloud.jeonse.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RentCompareRequestDTO {

    private String fullCd;

    private String houseType;

    private BigDecimal exclusiveArea;

    private Integer buildYear;

    // 사용자 전세보증금 (원)
    private Long deposit;

}