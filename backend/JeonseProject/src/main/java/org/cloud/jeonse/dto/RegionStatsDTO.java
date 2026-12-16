package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RegionStatsDTO {

    private Long regionStatsId;

    private String fullCd;

    private String houseType;

    private String statYm;

    // 매매 통계
    private BigDecimal avgSalePrice;

    private BigDecimal medianSalePrice;

    private BigDecimal avgSalePricePerM2;

    // 전세 통계
    private BigDecimal avgJeonseDeposit;

    private BigDecimal medianJeonseDeposit;

    private BigDecimal avgJeonsePricePerM2;

    // 지역 집계 전세가율
    private BigDecimal avgJeonseRatio;

    // 거래 건수
    private Integer saleCount;

    private Integer jeonseCount;

    // 집계 및 관리 시각
    private LocalDateTime calculatedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}