package org.cloud.jeonse.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class JusoApiResponse {

    private Results results;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Results {

        private Common common;
        private List<Juso> juso;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Common {

        private String totalCount;
        private String currentPage;
        private String countPerPage;
        private String errorCode;
        private String errorMessage;

    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Juso {

        private String roadAddr;
        private String roadAddrPart1;
        private String jibunAddr;

        private String admCd;
        private String mtYn;
        private String lnbrMnnm;
        private String lnbrSlno;

        private String bdNm;
        private String bdMgtSn;
        private String zipNo;

    }
}