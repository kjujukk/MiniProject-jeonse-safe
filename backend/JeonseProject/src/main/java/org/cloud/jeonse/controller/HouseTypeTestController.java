package org.cloud.jeonse.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.util.HouseTypeUtil;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test/house-type")
public class HouseTypeTestController {


    // 건축물대장 용도코드 변환 테스트
    @GetMapping("/purpose")
    public ApiResponse<Map<String, Object>> purpose(

            @RequestParam("code") String code) {

        String houseType =
                HouseTypeUtil.fromPurposeCode(code);

        String houseSubType =
                HouseTypeUtil.subTypeFromPurposeCode(code);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("purposeCode", code);

        result.put("houseType", houseType);

        result.put("houseSubType", houseSubType);

        result.put("supported",
                HouseTypeUtil.isSupported(houseType));

        result.put("valid",
                HouseTypeUtil.isValid(
                        houseType, houseSubType));

        return ApiResponse.success(
                "건축물대장 주택 유형 변환 완료",
                result
        );
    }


    // 연립·다세대 세부 유형 변환 테스트
    @GetMapping("/row")
    public ApiResponse<Map<String, Object>> row(

            @RequestParam(
                    value = "value",
                    required = false)
            String value) {

        String houseType =
                HouseTypeUtil.ROW_HOUSE;

        String houseSubType =
                HouseTypeUtil.normalizeRowSubType(value);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("originalValue", value);

        result.put("houseType", houseType);

        result.put("houseSubType", houseSubType);

        result.put("valid",
                HouseTypeUtil.isValid(
                        houseType, houseSubType));

        return ApiResponse.success(
                "연립·다세대 주택 유형 변환 완료",
                result
        );
    }


    // 기존 주택 유형 코드 변환 테스트
    @GetMapping("/normalize")
    public ApiResponse<Map<String, Object>> normalize(

            @RequestParam("value") String value) {

        String houseType =
                HouseTypeUtil.normalizeHouseType(value);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("originalValue", value);

        result.put("houseType", houseType);

        result.put("supported",
                HouseTypeUtil.isSupported(houseType));

        return ApiResponse.success(
                "주택 유형 정규화 완료",
                result
        );
    }
}