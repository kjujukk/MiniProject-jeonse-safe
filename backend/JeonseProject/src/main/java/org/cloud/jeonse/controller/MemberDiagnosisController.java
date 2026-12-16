package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.DiagnosisHistoryPageDTO;

import org.cloud.jeonse.service.DiagnosisHistoryService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/members/me/diagnoses")
@RequiredArgsConstructor
public class MemberDiagnosisController {

    private final DiagnosisHistoryService
            diagnosisHistoryService;

    // =====================================
    // 본인의 진단 이력 목록 조회
    // =====================================

    @GetMapping
    public ApiResponse<DiagnosisHistoryPageDTO>
            getDiagnosisHistory(

            @AuthenticationPrincipal Jwt jwt,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size) {

        Long memberId =
                Long.valueOf(jwt.getSubject());

        DiagnosisHistoryPageDTO result =
                diagnosisHistoryService
                        .getDiagnosisHistory(
                                memberId,
                                page,
                                size
                        );

        return ApiResponse.success(
                "진단 이력 조회 완료",
                result
        );
    }
}