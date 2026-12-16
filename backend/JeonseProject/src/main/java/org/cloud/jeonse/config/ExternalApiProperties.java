package org.cloud.jeonse.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "external.api")
public class ExternalApiProperties {

    private Address address = new Address();
    private Trade trade = new Trade();
    private Building building = new Building();
    private OfficialPrice officialPrice = new OfficialPrice();

    private int connectTimeout = 5000;
    private int readTimeout = 15000;

    // 도로명주소 API
    @Getter
    @Setter
    public static class Address {
        private String url;
        private String key;
    }

    // 실거래가 API
    @Getter
    @Setter
    public static class Trade {
        private String baseUrl;
        private String aptSaleKey;
        private String aptRentKey;
        private String rhSaleKey;
        private String rhRentKey;
    }

    // 건축물대장 API
    @Getter
    @Setter
    public static class Building {
        private String baseUrl;
        private String key;
    }

    // 공동주택 공시가격 API
    @Getter
    @Setter
    public static class OfficialPrice {
        private String url;
        private String key;
    }
}