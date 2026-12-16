package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminDataStatusDTO {

    private String dataCode;

    private String dataName;

    private Long totalCount;

    private String earliestPeriod;

    private String latestPeriod;

    private String lastUpdatedAt;
}