package org.cloud.jeonse.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildingAreaApiResponse {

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

        private String mgmBldrgstPk;

        private String bldNm;
        private String dongNm;
        private String hoNm;

        // 전유·공용 구분
        private String exposPubuseGbCd;
        private String exposPubuseGbCdNm;

        // 주용도
        private String mainPurpsCd;
        private String mainPurpsCdNm;
        private String etcPurps;

        // 면적
        private BigDecimal area;

        private String crtnDay;

    }
}