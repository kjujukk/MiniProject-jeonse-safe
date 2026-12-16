package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminBatchSearchDTO {

    private String jobName;

    private String status;

    private String sggCd;

    private String targetYm;

    private Integer page = 0;

    private Integer size = 10;

    private Long offset = 0L;
}