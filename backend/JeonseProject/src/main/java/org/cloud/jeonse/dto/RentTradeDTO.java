package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class RentTradeDTO {

    private Long rentTradeId;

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

    private String roadAddressDetail;

    private BigDecimal excluUseAr;

    private Integer floor;

    private Integer buildYear;

    private Long deposit;

    private Long monthlyRent;

    private LocalDate dealDate;

    private String dealYm;

    private String contractType;

    private String contractTerm;

    private Long preDeposit;

    private Long preMonthlyRent;

    private String useRrRight;

    private String tradeHash;

}