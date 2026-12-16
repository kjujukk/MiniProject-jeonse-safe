package org.cloud.jeonse.controller;

import java.util.UUID;

import jakarta.servlet.http.HttpSession;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.DiagnosisRequestDTO;
import org.cloud.jeonse.dto.DiagnosisResultDTO;
import org.cloud.jeonse.dto.DiagnosisSaveRequestDTO;
import org.cloud.jeonse.dto.DiagnosisSaveResultDTO;

import org.cloud.jeonse.service.DiagnosisService;
import org.cloud.jeonse.service.DiagnosisTokenService;
import org.cloud.jeonse.service.DiagnosisHistoryService;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import org.cloud.jeonse.dto.DiagnosisHistoryDetailDTO;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/diagnoses")
@RequiredArgsConstructor
public class DiagnosisController {

    private final DiagnosisService diagnosisService;

    private final DiagnosisTokenService diagnosisTokenService;

    private final DiagnosisHistoryService diagnosisHistoryService;

    public static final String OWNER_KEY =
            "DIAGNOSIS_OWNER_KEY";

	 // =====================================
	 // 본인의 진단 이력 상세 조회
	 // =====================================
	
	 @GetMapping("/{diagnosisId}")
	 public ApiResponse<DiagnosisHistoryDetailDTO>
	         getDiagnosisDetail(
	
	         @PathVariable("diagnosisId")
	         Long diagnosisId,
	
	         @AuthenticationPrincipal Jwt jwt) {
	
	     Long memberId =
	             Long.valueOf(jwt.getSubject());
	
	     DiagnosisHistoryDetailDTO result =
	             diagnosisHistoryService
	                     .getDiagnosisDetail(
	                             memberId,
	                             diagnosisId
	                     );
	
	     return ApiResponse.success(
	             "진단 상세 결과 조회 완료",
	             result
	     );
	 }

	// =====================================
	// 전세 안전 진단 실행
	// =====================================

	@PostMapping("/analyze")
	public ApiResponse<DiagnosisResultDTO> analyze(
	        @RequestBody DiagnosisRequestDTO request,
	        @AuthenticationPrincipal Jwt jwt,
	        HttpSession session) {

	    // 1. 로그인 회원 ID 확인
	    Long memberId = jwt == null
	            ? null
	            : Long.valueOf(jwt.getSubject());

	    // 2. 종합 진단 실행
	    DiagnosisResultDTO result =
	            diagnosisService.analyze(request);

	    // 3. 사용자 세션 식별값 조회
	    String ownerKey;

	    synchronized (session) {

	        ownerKey = (String)
	                session.getAttribute(OWNER_KEY);

	        if (ownerKey == null) {

	            ownerKey =
	                    UUID.randomUUID().toString();

	            session.setAttribute(
	                    OWNER_KEY, ownerKey);
	        }
	    }

	    // 4. 임시 결과 저장 및 토큰 발급
	    String analysisToken =
	            diagnosisTokenService.createToken(
	                    ownerKey,
	                    memberId,
	                    result
	            );

	    result.setAnalysisToken(analysisToken);

	    // 5. 진단 결과 반환
	    return ApiResponse.success(
	            "전세 안전 진단 완료",
	            result
	    );
	}

    // =====================================
    // 회원 진단 결과 저장
    // =====================================

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DiagnosisSaveResultDTO> save(
            @RequestBody DiagnosisSaveRequestDTO request,
            @AuthenticationPrincipal Jwt jwt,
            HttpSession session) {

        // 1. 회원 인증 확인
        if (jwt == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "로그인이 필요합니다.");
        }

        Long memberId =
                Long.valueOf(jwt.getSubject());

        // 2. 진단 결과 소유자 확인
        String ownerKey = (String)
                session.getAttribute(OWNER_KEY);

        if (ownerKey == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재 세션에서 실행한 진단 결과가 없습니다.");
        }

        // 3. 진단 결과 저장
        DiagnosisSaveResultDTO result =
                diagnosisHistoryService.saveDiagnosis(
                        memberId,
                        ownerKey,
                        request.getAnalysisToken()
                );

        // 4. 저장 결과 반환
        return ApiResponse.success(
                "진단 결과가 저장되었습니다.",
                result
        );
    }
}