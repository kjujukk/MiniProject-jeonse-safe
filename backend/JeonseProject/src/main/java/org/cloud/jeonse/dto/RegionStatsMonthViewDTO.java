package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class RegionStatsMonthViewDTO {
    private String statYm;
    private BigDecimal avgSalePrice;
    private BigDecimal medianSalePrice;
    private BigDecimal avgSalePricePerM2;
    private BigDecimal avgJeonseDeposit;
    private BigDecimal medianJeonseDeposit;
    private BigDecimal avgJeonsePricePerM2;
    private BigDecimal avgJeonseRatio;
    private int saleCount;
    private int jeonseCount;
    private LocalDateTime calculatedAt;
}
