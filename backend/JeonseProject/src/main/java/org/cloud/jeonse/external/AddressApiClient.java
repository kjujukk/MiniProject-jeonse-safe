package org.cloud.jeonse.external;

import java.util.Map;

import org.cloud.jeonse.config.ExternalApiProperties;
import org.cloud.jeonse.dto.JusoApiResponse;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AddressApiClient {

    private final ExternalApiClient externalApiClient;
    private final ExternalApiProperties properties;
    private final ObjectMapper objectMapper;

    public JusoApiResponse search(
            String keyword, int page, int size) {

        String key = properties.getAddress().getKey();

        if (key == null || key.isBlank()) {

            throw new BusinessException(
                    ErrorCode.SERVICE_UNAVAILABLE,
                    "도로명주소 API 인증키가 설정되지 않았습니다.");
        }

        Map<String, Object> params = Map.of(
                "confmKey", key,
                "keyword", keyword,
                "currentPage", page + 1,
                "countPerPage", size,
                "resultType", "json"
        );

        String response = externalApiClient.get(
                properties.getAddress().getUrl(),
                params
        );

        JusoApiResponse result;

        try {

            result = objectMapper.readValue(
                    response, JusoApiResponse.class);

        } catch (Exception e) {

            log.warn("도로명주소 API 응답 변환 실패");

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "주소 검색 응답을 처리할 수 없습니다.");
        }

        // 응답 구조 검증
        if (result == null
                || result.getResults() == null
                || result.getResults().getCommon() == null) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "주소 검색 응답이 올바르지 않습니다.");
        }

        // 외부 API 오류 코드 검증
        JusoApiResponse.Common common =
                result.getResults().getCommon();

        if (!"0".equals(common.getErrorCode())) {

            log.warn("도로명주소 API 오류: code={}",
                    common.getErrorCode());

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "도로명주소 검색에 실패했습니다.");
        }

        return result;
    }
}