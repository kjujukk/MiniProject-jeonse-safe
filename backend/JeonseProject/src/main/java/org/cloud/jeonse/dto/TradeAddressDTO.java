package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class TradeAddressDTO {

    private String sggCd;

    private String umdCd;

    private String fullCd;

    private String umdNm;

    private String fullNm;

    private String landType;

    private String jibunRaw;

    private String jibunMain;

    private String jibunSub;

    private String pnu;

    private String matchStatus;

}