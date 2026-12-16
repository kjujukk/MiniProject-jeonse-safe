package org.cloud.jeonse.util;

public final class HouseTypeUtil {

    // 주택 유형
    public static final String APT = "APT";

    public static final String ROW_HOUSE = "ROW_HOUSE";


    // 주택 세부 유형
    public static final String ROW = "ROW";

    public static final String MULTI_FAMILY = "MULTI_FAMILY";

    public static final String UNKNOWN = "UNKNOWN";


    private HouseTypeUtil() {
    }


    // 건축물대장 용도코드 -> 주택 유형
    public static String fromPurposeCode(
            String purposeCode) {

        if (purposeCode == null) {
            return null;
        }

        return switch (purposeCode.trim()) {

            case "02001" -> APT;

            case "02002", "02003" -> ROW_HOUSE;

            default -> null;
        };
    }


    // 건축물대장 용도코드 -> 주택 세부 유형
    public static String subTypeFromPurposeCode(
            String purposeCode) {

        if (purposeCode == null) {
            return null;
        }

        return switch (purposeCode.trim()) {

            case "02002" -> ROW;

            case "02003" -> MULTI_FAMILY;

            default -> null;
        };
    }


    // 연립·다세대 실거래가 세부 유형 변환
    public static String normalizeRowSubType(
            String value) {

        if (value == null || value.isBlank()) {
            return UNKNOWN;
        }

        return switch (value.trim()) {

            case "연립", "연립주택", "ROW"
                    -> ROW;

            case "다세대", "다세대주택",
                 "MULTI", "MULTI_FAMILY"
                    -> MULTI_FAMILY;

            default -> UNKNOWN;
        };
    }


    // 기존 주택 유형 코드 정규화
    public static String normalizeHouseType(
            String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return switch (value.trim()) {

            case "APT", "아파트"
                    -> APT;

            case "RH", "ROW_HOUSE",
                 "연립", "연립주택",
                 "다세대", "다세대주택",
                 "연립다세대", "연립·다세대"
                    -> ROW_HOUSE;

            default -> null;
        };
    }


    // 주택 유형 및 세부 유형 조합 검증
    public static boolean isValid(
            String houseType,
            String houseSubType) {

        if (APT.equals(houseType)) {

            return houseSubType == null;
        }

        if (ROW_HOUSE.equals(houseType)) {

            return ROW.equals(houseSubType)
                    || MULTI_FAMILY.equals(houseSubType)
                    || UNKNOWN.equals(houseSubType);
        }

        return false;
    }


    // 진단 지원 대상 주택 여부
    public static boolean isSupported(
            String houseType) {

        return APT.equals(houseType)
                || ROW_HOUSE.equals(houseType);
    }
}