package org.cloud.jeonse.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "batch.trade")
public class TradeBatchProperties {

    // 자동 수집 활성화 여부
    private boolean enabled = false;

    // 실행 시간
    private String cron = "0 0 3 * * *";

    // 시간대
    private String zone = "Asia/Seoul";

    // 수집 대상 지역
    private List<String> sggCodes =
            new ArrayList<>();

    // 갱신 대상 개월 수
    private int refreshMonths = 3;
}