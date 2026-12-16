package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class OfficialPriceDTO {

    private Long officialPriceId;

    private String pnu;

    private String fullCd;

    private String landType;

    private String jibunMain;

    private String jibunSub;

    private String buildingNm;

    private String buildingDong;

    private String unitHo;

    private BigDecimal excluUseAr;

    private Integer baseYear;

    private Integer baseMonth;

    private Long priceWon;

    private LocalDateTime fetchedAt;

    private String aphusCode;

    private String houseTypeCd;

    private String houseTypeNm;

    private String floorNm;

    private String registryTypeCd;

    private LocalDate sourceUpdatedDate;

}