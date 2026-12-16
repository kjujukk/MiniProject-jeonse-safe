package org.cloud.jeonse.external;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalApiClient {

    private final RestClient externalRestClient;

    public String get(
            String url,
            Map<String, ?> params) {

        UriComponentsBuilder builder =
                UriComponentsBuilder.fromUriString(url);

        Map<String, Object> variables = new HashMap<>();

        int index = 0;

        for (Map.Entry<String, ?> entry : params.entrySet()) {

            if (entry.getValue() == null) {
                continue;
            }

            String variableName = "param" + index++;

            builder.queryParam(
                    entry.getKey(),
                    "{" + variableName + "}");

            variables.put(variableName, entry.getValue());
        }

        URI uri = builder
                .encode()
                .buildAndExpand(variables)
                .toUri();

        try {

            String response = externalRestClient
                    .get()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);

            if (response == null || response.isBlank()) {
                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "외부 API 응답 데이터가 없습니다.");
            }

            return response;

        } catch (RestClientResponseException e) {

        	e.printStackTrace();
        	
            log.warn("외부 API HTTP 오류: status={}",
                    e.getStatusCode());

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "외부 API 요청에 실패했습니다.");

        } catch (ResourceAccessException e) {

            log.warn("외부 API 연결 또는 응답 오류");

            throw new BusinessException(
                    ErrorCode.SERVICE_UNAVAILABLE,
                    "외부 API에 연결할 수 없습니다.");

        } catch (RestClientException e) {

            log.warn("외부 API 통신 오류");

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR);
        }
    }
}