package org.cloud.jeonse.external;

import java.util.HashMap;
import java.util.Map;

import org.cloud.jeonse.config.ExternalApiProperties;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OfficialPriceApiClient {

    private final ExternalApiClient externalApiClient;
    private final ExternalApiProperties properties;

    // 공동주택 공시가격 조회
    public String getOfficialPrices(
            String pnu,
            int pageNo,
            int numOfRows) {

        Map<String, Object> params = new HashMap<>();

        params.put("key",
                properties.getOfficialPrice().getKey());

        params.put("pnu", pnu);
        params.put("format", "json");
        params.put("pageNo", pageNo);
        params.put("numOfRows", numOfRows);
        
        params.put("domain", "http://localhost");
        
        return externalApiClient.get(
                properties.getOfficialPrice().getUrl(),
                params
        );
    }
}