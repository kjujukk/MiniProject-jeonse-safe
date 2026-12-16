package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class PriceEstimateTradeDTO {

    private Long saleTradeId;

    private Long dealAmount;

    private BigDecimal excluUseAr;

    private LocalDate dealDate;
}