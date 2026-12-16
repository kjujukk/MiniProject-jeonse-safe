package org.cloud.jeonse.util;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

public final class AddressUtil {

    private AddressUtil() {
    }

    // 법정동코드 검증
    public static void validateFullCd(String fullCd) {

        if (fullCd == null
                || !fullCd.matches("[0-9]{10}")) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "법정동코드가 올바르지 않습니다.");
        }
    }

    // 시군구코드 추출
    public static String getSggCd(String fullCd) {

        validateFullCd(fullCd);

        return fullCd.substring(0, 5);
    }

    // 읍면동코드 부분 추출
    public static String getUmdCd(String fullCd) {

        validateFullCd(fullCd);

        return fullCd.substring(5, 10);
    }

    // 지번을 4자리로 변환
    public static String normalizeNumber(String value) {

        if (value == null
                || !value.matches("[0-9]{1,4}")) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "지번 정보가 올바르지 않습니다.");
        }

        return String.format(
                "%04d", Integer.parseInt(value));
    }

    // PNU 생성
    public static String createPnu(
            String fullCd,
            String mtYn,
            String bun,
            String ji) {

        validateFullCd(fullCd);

        String landType;

        if ("0".equals(mtYn)) {
            landType = "1";
        } else if ("1".equals(mtYn)) {
            landType = "2";
        } else {
            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "토지 구분 정보가 올바르지 않습니다.");
        }

        return fullCd
                + landType
                + normalizeNumber(bun)
                + normalizeNumber(ji);
    }
    
 // PNU 유효성 검증
    public static void validatePnu(String pnu) {

        if (pnu == null
                || !pnu.matches("[0-9]{10}[12][0-9]{8}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "PNU 정보가 올바르지 않습니다.");
        }
    }

    // PNU에서 법정동코드 추출
    public static String getFullCdFromPnu(String pnu) {

        validatePnu(pnu);

        return pnu.substring(0, 10);
    }

    // PNU에서 대지구분코드 추출
    public static String getPlatGbCdFromPnu(String pnu) {

        validatePnu(pnu);

        return "1".equals(pnu.substring(10, 11))
                ? "0" : "1";
    }

    // PNU에서 본번 추출
    public static String getBunFromPnu(String pnu) {

        validatePnu(pnu);

        return pnu.substring(11, 15);
    }

    // PNU에서 부번 추출
    public static String getJiFromPnu(String pnu) {

        validatePnu(pnu);

        return pnu.substring(15, 19);
    }
}