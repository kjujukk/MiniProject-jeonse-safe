package org.cloud.jeonse.controller;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.LegalDongDTO;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.service.LegalDongService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class DbTestController {

    private final LegalDongService legalDongService;

    // 법정동코드 조회
    @GetMapping("/legal-dongs")
    public ApiResponse<List<LegalDongDTO>> findBySggCd(
            @RequestParam("sggCd") String sggCd) {

        if (!sggCd.matches("[0-9]{5}")) {
            throw new BusinessException(
                ErrorCode.INVALID_INPUT,
                "시군구코드는 숫자 5자리여야 합니다."
            );
        }

        return ApiResponse.success(
            "조회가 완료되었습니다.",
            legalDongService.findBySggCd(sggCd)
        );
    }

    // 전체 법정동코드 개수 조회
    @GetMapping("/legal-dongs/count")
    public ApiResponse<Map<String, Integer>> countAll() {

        return ApiResponse.success(
            "조회가 완료되었습니다.",
            Map.of("count", legalDongService.countAll())
        );
    }

    // 서버 내부 오류 테스트
    @GetMapping("/error")
    public ApiResponse<Void> testError() {

        throw new RuntimeException("테스트 오류");
    }
}