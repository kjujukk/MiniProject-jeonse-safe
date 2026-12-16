package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.DiagnosisScoreRequestDTO;
import org.cloud.jeonse.dto.DiagnosisScoreResultDTO;

import org.cloud.jeonse.service.DiagnosisScoreService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/diagnosis-score")
@RequiredArgsConstructor
public class DiagnosisScoreTestController {

    private final DiagnosisScoreService
            diagnosisScoreService;

    @PostMapping
    public ApiResponse<DiagnosisScoreResultDTO> calculate(
            @RequestBody DiagnosisScoreRequestDTO request) {

        DiagnosisScoreResultDTO result =
                diagnosisScoreService.calculate(request);

        return ApiResponse.success(
                "종합 진단 점수 산출 완료",
                result
        );
    }
}