package org.cloud.jeonse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient externalRestClient(
            ExternalApiProperties properties) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(
                properties.getConnectTimeout());

        factory.setReadTimeout(
                properties.getReadTimeout());

        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }
}