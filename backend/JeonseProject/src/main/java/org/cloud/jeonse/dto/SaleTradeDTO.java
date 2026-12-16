package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class SaleTradeDTO {

    private Long saleTradeId;

    private String houseType;

    private String houseSubType;

    private String sggCd;

    private String umdCd;

    private String fullCd;

    private String umdNm;

    private String landType;

    private String jibunRaw;

    private String jibunMain;

    private String jibunSub;

    private String aptSeq;

    private String buildingNm;

    private String buildingDong;

    private BigDecimal excluUseAr;

    private BigDecimal landAr;

    private Integer floor;

    private Integer buildYear;

    private Long dealAmount;

    private LocalDate dealDate;

    private String dealYm;

    private String dealingGbn;

    private String landLeaseholdGbn;

    private Boolean isCanceled;

    private LocalDate canceledDate;

    private String tradeHash;

}