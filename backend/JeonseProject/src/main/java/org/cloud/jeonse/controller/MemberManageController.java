package org.cloud.jeonse.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.MemberNicknameUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberPasswordUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberWithdrawRequestDTO;

import org.cloud.jeonse.service.MemberManageService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/members/me")
@RequiredArgsConstructor
public class MemberManageController {

    private final MemberManageService memberManageService;

    // =====================================
    // 닉네임 변경
    // AUTH-API-07
    // =====================================

    @PatchMapping
    public ResponseEntity<ApiResponse<Void>>
            updateNickname(

                    @AuthenticationPrincipal Jwt jwt,

                    @Valid
                    @RequestBody
                    MemberNicknameUpdateRequestDTO request
            ) {

        Long memberId = getMemberId(jwt);

        memberManageService.updateNickname(
                memberId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "닉네임이 변경되었습니다.",
                        null
                )
        );
    }

    // =====================================
    // 비밀번호 변경
    // AUTH-API-08
    // =====================================

    @PatchMapping("/password")
    public ResponseEntity<ApiResponse<Void>>
            updatePassword(

                    @AuthenticationPrincipal Jwt jwt,

                    @Valid
                    @RequestBody
                    MemberPasswordUpdateRequestDTO request
            ) {

        Long memberId = getMemberId(jwt);

        memberManageService.updatePassword(
                memberId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "비밀번호가 변경되었습니다.",
                        null
                )
        );
    }

    // =====================================
    // 회원탈퇴
    // AUTH-API-09
    // =====================================

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>>
            withdrawMember(

                    @AuthenticationPrincipal Jwt jwt,

                    @Valid
                    @RequestBody
                    MemberWithdrawRequestDTO request
            ) {

        Long memberId = getMemberId(jwt);

        memberManageService.withdrawMember(
                memberId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "회원탈퇴가 완료되었습니다.",
                        null
                )
        );
    }

    // =====================================
    // JWT 회원 ID 추출
    // =====================================

    private Long getMemberId(Jwt jwt) {

        if (jwt == null) {
            return null;
        }

        return Long.valueOf(jwt.getSubject());
    }
}