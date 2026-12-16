package org.cloud.jeonse.controller;

import java.util.Map;

import org.cloud.jeonse.config.ExternalApiProperties;
import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.external.ExternalApiClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/external")
@RequiredArgsConstructor
public class ExternalApiTestController {

    private final ExternalApiClient externalApiClient;
    private final ExternalApiProperties properties;

    @GetMapping("/address")
    public ApiResponse<String> testAddress(
            @RequestParam("keyword") String keyword) {

        String key = properties.getAddress().getKey();

        if (key == null || key.isBlank()) {
            throw new BusinessException(
                    ErrorCode.SERVICE_UNAVAILABLE,
                    "도로명주소 API 인증키가 설정되지 않았습니다.");
        }

        Map<String, Object> params = Map.of(
                "confmKey", key,
                "currentPage", 1,
                "countPerPage", 10,
                "keyword", keyword,
                "resultType", "json"
        );

        String response = externalApiClient.get(
                properties.getAddress().getUrl(),
                params
        );

        return ApiResponse.success(
                "외부 API 응답을 수신했습니다.",
                response
        );
    }
}