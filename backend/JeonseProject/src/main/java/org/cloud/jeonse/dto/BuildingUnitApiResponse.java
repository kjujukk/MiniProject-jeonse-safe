package org.cloud.jeonse.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildingUnitApiResponse {

    private Response response;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Response {

        private BuildingTitleApiResponse.Header header;
        private Body body;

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
        private String regstrKindCd;

        // 주소 정보
        private String platPlc;
        private String newPlatPlc;
        private String sigunguCd;
        private String bjdongCd;
        private String platGbCd;
        private String bun;
        private String ji;

        // 건물 및 호실 정보
        private String bldNm;
        private String dongNm;
        private String hoNm;

        // 층 정보
        private String flrGbCd;
        private String flrGbCdNm;
        private Integer flrNo;

        private String crtnDay;

    }
}