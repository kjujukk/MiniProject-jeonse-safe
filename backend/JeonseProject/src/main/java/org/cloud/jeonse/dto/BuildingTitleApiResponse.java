package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildingTitleApiResponse {

    private Response response;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Response {

        private Header header;
        private Body body;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Header {

        private String resultCode;
        private String resultMsg;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Body {

        private Items items;
        private Integer numOfRows;
        private Integer pageNo;
        private Integer totalCount;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Items {

        @JsonFormat(
            with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY
        )
        private List<Item> item;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {

        // 건축물대장 식별 정보
        private String mgmBldrgstPk;
        private String regstrGbCd;
        private String regstrGbCdNm;
        private String regstrKindCd;
        private String regstrKindCdNm;

        // 주소 정보
        private String platPlc;
        private String newPlatPlc;
        private String sigunguCd;
        private String bjdongCd;
        private String platGbCd;
        private String bun;
        private String ji;

        // 건물 정보
        private String bldNm;
        private String dongNm;
        private String mainPurpsCd;
        private String mainPurpsCdNm;
        private String etcPurps;

        // 건물 구조 및 면적
        private String strctCd;
        private String strctCdNm;
        private String roofCdNm;
        private BigDecimal totArea;
        private BigDecimal heit;

        // 층수 및 세대 정보
        private Integer grndFlrCnt;
        private Integer ugrndFlrCnt;
        private Integer hhldCnt;
        private Integer hoCnt;

        // 사용승인일
        private String useAprDay;
        
        private String mainAtchGbCd;

        private BigDecimal platArea;
        private BigDecimal archArea;

        private String crtnDay;

    }
}