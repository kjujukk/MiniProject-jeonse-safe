package org.cloud.jeonse.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class TradeInitResultDTO {

    private String sggCd;

    private String startYm;

    private String endYm;

    private int totalJobs;

    private int successJobs;

    private int failedJobs;

    private long totalSavedCount;

    private long elapsedSeconds;

    private List<Map<String, Object>> results
            = new ArrayList<>();

    private List<Map<String, Object>> failures
            = new ArrayList<>();
}