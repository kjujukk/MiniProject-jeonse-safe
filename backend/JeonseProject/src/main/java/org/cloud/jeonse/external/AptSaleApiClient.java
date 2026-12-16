package org.cloud.jeonse.external;

import java.util.HashMap;
import java.util.Map;

import org.cloud.jeonse.config.ExternalApiProperties;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AptSaleApiClient {

    private final ExternalApiClient externalApiClient;

    private final ExternalApiProperties properties;

    private static final String API_PATH =
            "/RTMSDataSvcAptTradeDev/getRTMSDataSvcAptTradeDev";


    public String getAptSales(
            String sggCd,
            String dealYm,
            int pageNo,
            int numOfRows) {

        String url =
                properties.getTrade().getBaseUrl()
                + API_PATH;

        Map<String, Object> params = new HashMap<>();

        params.put(
                "serviceKey",
                properties.getTrade().getAptSaleKey()
        );

        params.put("LAWD_CD", sggCd);

        params.put("DEAL_YMD", dealYm);

        params.put("pageNo", pageNo);

        params.put("numOfRows", numOfRows);

        return externalApiClient.get(url, params);
    }

}