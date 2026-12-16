package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.ChecklistResponseDTO;
import org.cloud.jeonse.dto.ChecklistUpdateRequestDTO;
import org.cloud.jeonse.dto.ChecklistUpdateResponseDTO;
import org.cloud.jeonse.dto.ChecklistMergeRequestDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.ChecklistService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChecklistController {

    private final ChecklistService checklistService;


    // =====================================
    // 전체 체크리스트 조회 (비회원 가능)
    // =====================================

    @GetMapping("/checklists")
    public ApiResponse<List<ChecklistResponseDTO>> getChecklists() {

        return ApiResponse.success(
                "체크리스트 조회 완료",
                checklistService.getChecklists()
        );
    }


    // =====================================
    // 회원별 체크리스트 조회
    // =====================================

    @GetMapping("/members/me/checklists")
    public ApiResponse<List<ChecklistResponseDTO>> getMemberChecklists(
            @AuthenticationPrincipal Jwt jwt) {

        Long memberId = getMemberId(jwt);

        return ApiResponse.success(
                "회원 체크리스트 조회 완료",
                checklistService.getMemberChecklists(memberId)
        );
    }


    // =====================================
    // 개별 체크 상태 변경
    // =====================================

    @PutMapping("/members/me/checklists/{itemId}")
    public ApiResponse<ChecklistUpdateResponseDTO> updateChecklist(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("itemId") Long itemId,
            @RequestBody ChecklistUpdateRequestDTO request) {

        Long memberId = getMemberId(jwt);

        return ApiResponse.success(
                "체크 상태 변경 완료",
                checklistService.updateChecklist(
                        memberId,
                        itemId,
                        request.getCheckStatus()
                )
        );
    }


    // =====================================
    // 전체 체크 상태 저장 및 병합
    // =====================================

    @PutMapping("/members/me/checklists")
    public ApiResponse<List<ChecklistResponseDTO>> mergeChecklists(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody ChecklistMergeRequestDTO request) {

        Long memberId = getMemberId(jwt);

        return ApiResponse.success(
                "체크리스트 병합 완료",
                checklistService.mergeChecklists(
                        memberId,
                        request
                )
        );
    }


    // =====================================
    // 회원별 체크 상태 초기화
    // =====================================

    @DeleteMapping("/members/me/checklists")
    public ApiResponse<Void> resetChecklists(
            @AuthenticationPrincipal Jwt jwt) {

        Long memberId = getMemberId(jwt);

        checklistService.resetChecklists(memberId);

        return ApiResponse.success(
                "체크리스트 초기화 완료",
                null
        );
    }


    // =====================================
    // JWT에서 회원 ID 추출
    // =====================================

    private Long getMemberId(Jwt jwt) {

        if (jwt == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "로그인이 필요합니다."
            );
        }

        try {

            return Long.valueOf(jwt.getSubject());

        } catch (NumberFormatException e) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "유효하지 않은 회원 정보입니다."
            );
        }
    }
}