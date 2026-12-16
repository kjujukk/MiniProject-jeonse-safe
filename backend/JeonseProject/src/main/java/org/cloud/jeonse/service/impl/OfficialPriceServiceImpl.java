package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.cloud.jeonse.dto.OfficialPriceDTO;
import org.cloud.jeonse.external.OfficialPriceApiClient;
import org.cloud.jeonse.service.OfficialPriceService;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OfficialPriceServiceImpl
        implements OfficialPriceService {

    private final OfficialPriceApiClient
            officialPriceApiClient;

    private final ObjectMapper objectMapper;

    private static final int PAGE_SIZE = 100;


    // 원본 API 응답 조회
    @Override
    public String getRawOfficialPrices(String pnu) {

        validatePnu(pnu);

        return officialPriceApiClient
                .getOfficialPrices(pnu, 1, PAGE_SIZE);
    }


    // 공시가격 데이터 조회 및 가공
    @Override
    public List<OfficialPriceDTO> getOfficialPrices(
            String pnu) {

        validatePnu(pnu);

        Map<List<Object>, OfficialPriceDTO> result =
                new LinkedHashMap<>();

        int pageNo = 1;
        int receivedCount = 0;
        int totalCount = -1;

        while (true) {

            String response = officialPriceApiClient
                    .getOfficialPrices(
                            pnu, pageNo, PAGE_SIZE);

            JsonNode root =
                    objectMapper.readTree(response);

            JsonNode body =
                    root.path("apartHousingPrices");

            if (body.isMissingNode() || body.isNull()) {

                throw new IllegalStateException(
                        "공시가격 API 응답 형식이 올바르지 않습니다.");
            }

            JsonNode countNode = body.path("totalCount");

            if (countNode.isMissingNode()
                    || countNode.isNull()) {

                throw new IllegalStateException(
                        "공시가격 전체 건수를 확인할 수 없습니다.");
            }

            int currentTotal = Integer.parseInt(
                    countNode.asText());

            if (totalCount == -1) {
                totalCount = currentTotal;
            } else if (totalCount != currentTotal) {
                throw new IllegalStateException(
                        "조회 중 공시가격 전체 건수가 변경되었습니다.");
            }

            if (totalCount < 0) {
                throw new IllegalStateException(
                        "공시가격 전체 건수가 올바르지 않습니다.");
            }

            if (totalCount == 0) {
                return new ArrayList<>();
            }

            JsonNode fields = body.path("field");

            if (!fields.isArray() || fields.isEmpty()) {

                throw new IllegalStateException(
                        "공시가격 데이터가 누락되었습니다.");
            }

            for (JsonNode field : fields) {

                OfficialPriceDTO dto = toDTO(field);

                if (!pnu.equals(dto.getPnu())) {

                    throw new IllegalStateException(
                            "요청 PNU와 응답 PNU가 일치하지 않습니다.");
                }

                List<Object> key = createKey(dto);

                OfficialPriceDTO old = result.get(key);

                if (old == null || isNewer(dto, old)) {
                    result.put(key, dto);
                } else if (Objects.equals(
                            dto.getSourceUpdatedDate(),
                            old.getSourceUpdatedDate())
                        && !Objects.equals(
                            dto.getPriceWon(),
                            old.getPriceWon())) {

                    throw new IllegalStateException(
                            "동일 기준의 공시가격이 서로 다릅니다.");
                }
            }

            receivedCount += fields.size();

            if (receivedCount >= totalCount) {
                break;
            }

            pageNo++;
        }

        if (receivedCount != totalCount) {

            throw new IllegalStateException(
                    "공시가격 수집 건수가 일치하지 않습니다.");
        }

        return new ArrayList<>(result.values());
    }


    // JSON -> DTO 변환
 // JSON -> DTO 변환
    private OfficialPriceDTO toDTO(JsonNode node) {

        OfficialPriceDTO dto = new OfficialPriceDTO();

        String pnu = getText(node, "pnu");

        validatePnu(pnu);

        dto.setPnu(pnu);

        // PNU 기반 주소 정보 분리
        dto.setFullCd(pnu.substring(0, 10));
        dto.setLandType(pnu.substring(10, 11));
        dto.setJibunMain(pnu.substring(11, 15));
        dto.setJibunSub(pnu.substring(15, 19));

        dto.setBaseYear(
                getInteger(node, "stdrYear"));

        dto.setBaseMonth(
                getInteger(node, "stdrMt"));

        dto.setAphusCode(
                getText(node, "aphusCode"));

        dto.setHouseTypeCd(
                getText(node, "aphusSeCode"));

        dto.setHouseTypeNm(
                getText(node, "aphusSeCodeNm"));

        dto.setFloorNm(
                getText(node, "floorNm"));

        dto.setRegistryTypeCd(
                getText(node, "regstrSeCode"));

        dto.setBuildingNm(
                getText(node, "aphusNm"));

        String dong = normalizeDong(
                getText(node, "dongNm"));

        dto.setBuildingDong(
                dong == null ? "" : dong);

        dto.setUnitHo(
                normalizeHo(getText(node, "hoNm")));

        dto.setExcluUseAr(
                getDecimal(node, "prvuseAr"));

        dto.setPriceWon(
                getLong(node, "pblntfPc"));

        dto.setSourceUpdatedDate(
                getDate(node, "lastUpdtDt"));

        return dto;
    }

    // 중복 데이터 식별 기준
    private List<Object> createKey(
            OfficialPriceDTO dto) {

        List<Object> key = new ArrayList<>();

        key.add(dto.getPnu());
        key.add(dto.getAphusCode());
        key.add(dto.getBuildingDong());
        key.add(dto.getUnitHo());
        key.add(dto.getBaseYear());
        key.add(dto.getBaseMonth());
        key.add(dto.getRegistryTypeCd());

        return key;
    }


    // 최신 데이터 여부 확인
    private boolean isNewer(
            OfficialPriceDTO current,
            OfficialPriceDTO old) {

        if (current.getSourceUpdatedDate() == null) {
            return false;
        }

        if (old.getSourceUpdatedDate() == null) {
            return true;
        }

        return current.getSourceUpdatedDate()
                .isAfter(old.getSourceUpdatedDate());
    }


    // 문자열 변환
    private String getText(
            JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (value.isMissingNode() || value.isNull()) {
            return null;
        }

        String text = value.asText().trim();

        return text.isEmpty() ? null : text;
    }


    // Integer 변환
    private Integer getInteger(
            JsonNode node, String field) {

        String value = getText(node, field);

        return value == null
                ? null : Integer.valueOf(value);
    }


    // Long 변환
    private Long getLong(
            JsonNode node, String field) {

        String value = getText(node, field);

        return value == null
                ? null
                : Long.valueOf(value.replace(",", ""));
    }


    // BigDecimal 변환
    private BigDecimal getDecimal(
            JsonNode node, String field) {

        String value = getText(node, field);

        return value == null
                ? null
                : new BigDecimal(value.replace(",", ""));
    }


    // 날짜 변환
    private LocalDate getDate(
            JsonNode node, String field) {

        String value = getText(node, field);

        if (value == null) {
            return null;
        }

        if (value.matches("\\d{8}")) {

            return LocalDate.parse(
                    value,
                    DateTimeFormatter.BASIC_ISO_DATE);
        }

        return LocalDate.parse(value);
    }


    // 동 명칭 정규화
    private String normalizeDong(String value) {

        if (value == null) {
            return null;
        }

        String result = value.trim()
                .replaceFirst("동$", "")
                .trim();

        return result.isEmpty() ? null : result;
    }


    // 호 명칭 정규화
    private String normalizeHo(String value) {

        if (value == null) {
            return null;
        }

        String result = value.trim()
                .replaceFirst("호$", "")
                .trim();

        return result.isEmpty() ? null : result;
    }


    // PNU 검증
    private void validatePnu(String pnu) {

        if (pnu == null
                || !pnu.matches("\\d{19}")) {

            throw new IllegalArgumentException(
                    "PNU는 19자리 숫자여야 합니다.");
        }
    }

}