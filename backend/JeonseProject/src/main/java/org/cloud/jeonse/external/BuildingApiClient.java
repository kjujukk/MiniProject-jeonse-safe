package org.cloud.jeonse.external;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import org.cloud.jeonse.config.ExternalApiProperties;
import org.cloud.jeonse.dto.BuildingTitleApiResponse;
import org.cloud.jeonse.dto.BuildingUnitApiResponse;
import org.cloud.jeonse.dto.BuildingAreaApiResponse;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.util.AddressUtil;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class BuildingApiClient {

    private final ExternalApiClient externalApiClient;
    private final ExternalApiProperties properties;
    private final ObjectMapper objectMapper;

    private static final int PAGE_SIZE = 100;
    private static final int MAX_PAGES = 1000;

    // 공통 건축물대장 API 요청
    private <T> T request(
            String endpoint,
            String pnu,
            int pageNo,
            int numOfRows,
            Class<T> responseType) {

        AddressUtil.validatePnu(pnu);

        if (pageNo < 1
                || numOfRows < 1
                || numOfRows > 100) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "잘못된 페이징 요청입니다.");
        }

        String key = properties.getBuilding().getKey();

        if (key == null || key.isBlank()) {

            throw new BusinessException(
                    ErrorCode.SERVICE_UNAVAILABLE,
                    "건축물대장 API 인증키가 설정되지 않았습니다.");
        }

        String fullCd =
                AddressUtil.getFullCdFromPnu(pnu);

        Map<String, Object> params = Map.of(
                "serviceKey", key,
                "sigunguCd", AddressUtil.getSggCd(fullCd),
                "bjdongCd", AddressUtil.getUmdCd(fullCd),
                "platGbCd", AddressUtil.getPlatGbCdFromPnu(pnu),
                "bun", AddressUtil.getBunFromPnu(pnu),
                "ji", AddressUtil.getJiFromPnu(pnu),
                "numOfRows", numOfRows,
                "pageNo", pageNo,
                "_type", "json"
        );

        String url = properties.getBuilding()
                .getBaseUrl() + "/" + endpoint;

        String rawResponse =
                externalApiClient.get(url, params);

        try {

            JsonNode root =
                    objectMapper.readTree(rawResponse);

            JsonNode body =
                    root.path("response").path("body");

            // 조회 결과가 없을 때 items가 ""인 경우 처리
            if (body instanceof ObjectNode bodyObject) {

                JsonNode items = body.path("items");

                if (items.isString()
                        && items.asText().isBlank()
                        && "0".equals(
                            body.path("totalCount").asText())) {

                    bodyObject.remove("items");
                }
            }

            return objectMapper.treeToValue(
                    root, responseType);

        } catch (Exception e) {

            log.warn(
                "건축물대장 응답 변환 실패: endpoint={}",
                endpoint
            );

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "건축물대장 응답을 처리할 수 없습니다.");
        }
    }

    // 외부 API 응답 코드 검증
    private void validateHeader(
            BuildingTitleApiResponse.Header header) {

        if (header == null) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "건축물대장 응답이 올바르지 않습니다.");
        }

        if (!"00".equals(header.getResultCode())
                && !"0".equals(header.getResultCode())) {

            log.warn("건축물대장 API 오류: code={}",
                    header.getResultCode());

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "건축물대장 조회에 실패했습니다.");
        }
    }

    // 전체 데이터 개수 검증
    private void validateTotalCount(Integer totalCount) {

        if (totalCount == null || totalCount < 0) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "건축물대장 조회 결과가 올바르지 않습니다.");
        }
    }

    // 1. 표제부 조회
    public BuildingTitleApiResponse.Body getTitleInfo(
            String pnu, int pageNo, int numOfRows) {

        BuildingTitleApiResponse result = request(
                "getBrTitleInfo",
                pnu,
                pageNo,
                numOfRows,
                BuildingTitleApiResponse.class
        );

        if (result == null || result.getResponse() == null) {
            throw invalidResponse();
        }

        validateHeader(result.getResponse().getHeader());

        BuildingTitleApiResponse.Body body =
                result.getResponse().getBody();

        if (body == null) {
            throw invalidResponse();
        }

        validateTotalCount(body.getTotalCount());

        return body;
    }

    // 2. 전유부 조회
    public BuildingUnitApiResponse.Body getUnitInfo(
            String pnu, int pageNo, int numOfRows) {

        BuildingUnitApiResponse result = request(
                "getBrExposInfo",
                pnu,
                pageNo,
                numOfRows,
                BuildingUnitApiResponse.class
        );

        if (result == null || result.getResponse() == null) {
            throw invalidResponse();
        }

        validateHeader(result.getResponse().getHeader());

        BuildingUnitApiResponse.Body body =
                result.getResponse().getBody();

        if (body == null) {
            throw invalidResponse();
        }

        validateTotalCount(body.getTotalCount());

        return body;
    }

    // 3. 전유공용면적 조회
    public BuildingAreaApiResponse.Body getAreaInfo(
            String pnu, int pageNo, int numOfRows) {

        BuildingAreaApiResponse result = request(
                "getBrExposPubuseAreaInfo",
                pnu,
                pageNo,
                numOfRows,
                BuildingAreaApiResponse.class
        );

        if (result == null || result.getResponse() == null) {
            throw invalidResponse();
        }

        validateHeader(result.getResponse().getHeader());

        BuildingAreaApiResponse.Body body =
                result.getResponse().getBody();

        if (body == null) {
            throw invalidResponse();
        }

        validateTotalCount(body.getTotalCount());

        return body;
    }

    // 전체 페이지 수집용 내부 구조
    private record ApiPage<T>(
            Integer totalCount,
            Integer pageNo,
            List<T> items) {
    }

    // 전체 페이지 공통 수집
    private <T> List<T> collectAll(
            IntFunction<ApiPage<T>> fetcher) {

        List<T> result = new ArrayList<>();
        Set<List<T>> seenPages = new HashSet<>();

        Integer expectedTotal = null;

        for (int page = 1; page <= MAX_PAGES; page++) {

            ApiPage<T> data = fetcher.apply(page);

            validateTotalCount(data.totalCount());

            if (data.pageNo() == null
                    || data.pageNo() != page) {

                throw invalidResponse();
            }

            if (expectedTotal == null) {
                expectedTotal = data.totalCount();
            }

            // 수집 도중 전체 건수가 변경된 경우
            if (!expectedTotal.equals(data.totalCount())) {
                throw invalidResponse();
            }

            List<T> items = data.items() == null
                    ? List.of() : data.items();

            if (items.stream().anyMatch(item -> item == null)) {
                throw invalidResponse();
            }

            if (expectedTotal == 0) {

                if (!items.isEmpty()) {
                    throw invalidResponse();
                }

                return result;
            }

            if (items.isEmpty()
                    || !seenPages.add(List.copyOf(items))) {

                throw invalidResponse();
            }

            result.addAll(items);

            if (result.size() > expectedTotal) {
                throw invalidResponse();
            }

            if (result.size() == expectedTotal) {
                return result;
            }
        }

        throw new BusinessException(
                ErrorCode.EXTERNAL_API_ERROR,
                "건축물대장 조회 가능 범위를 초과했습니다.");
    }

    // 표제부 전체 조회
    public List<BuildingTitleApiResponse.Item>
            getAllTitleInfo(String pnu) {

        return collectAll(page -> {

            BuildingTitleApiResponse.Body body =
                    getTitleInfo(pnu, page, PAGE_SIZE);

            return new ApiPage<>(
                    body.getTotalCount(),
                    body.getPageNo(),
                    body.getItems() == null
                        ? null : body.getItems().getItem()
            );
        });
    }

    // 전유부 전체 조회
    public List<BuildingUnitApiResponse.Item>
            getAllUnitInfo(String pnu) {

        return collectAll(page -> {

            BuildingUnitApiResponse.Body body =
                    getUnitInfo(pnu, page, PAGE_SIZE);

            return new ApiPage<>(
                    body.getTotalCount(),
                    body.getPageNo(),
                    body.getItems() == null
                        ? null : body.getItems().getItem()
            );
        });
    }

    // 전유공용면적 전체 조회
    public List<BuildingAreaApiResponse.Item>
            getAllAreaInfo(String pnu) {

        return collectAll(page -> {

            BuildingAreaApiResponse.Body body =
                    getAreaInfo(pnu, page, PAGE_SIZE);

            return new ApiPage<>(
                    body.getTotalCount(),
                    body.getPageNo(),
                    body.getItems() == null
                        ? null : body.getItems().getItem()
            );
        });
    }

    private BusinessException invalidResponse() {

        return new BusinessException(
                ErrorCode.EXTERNAL_API_ERROR,
                "건축물대장 조회 결과가 올바르지 않습니다.");
    }
}