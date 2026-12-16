package org.cloud.jeonse.controller;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.LoginRequestDTO;
import org.cloud.jeonse.dto.LoginResponseDTO;
import org.cloud.jeonse.dto.MemberResponseDTO;
import org.cloud.jeonse.dto.SignupRequestDTO;

import org.cloud.jeonse.service.MemberService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;


    // 회원가입
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<MemberResponseDTO>>
            signup(
                    @Valid
                    @RequestBody SignupRequestDTO request) {

        MemberResponseDTO result =
                memberService.signup(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "회원가입이 완료되었습니다.",
                        result
                ));
    }


    // 로그인
    @PostMapping("/login")
    public ApiResponse<LoginResponseDTO> login(
            @Valid
            @RequestBody LoginRequestDTO request) {

        return ApiResponse.success(
                "로그인에 성공하였습니다.",
                memberService.login(request)
        );
    }


    // 로그인 회원 정보 조회
    @GetMapping("/me")
    public ApiResponse<MemberResponseDTO> getMyInfo(
            @AuthenticationPrincipal Jwt jwt) {

        Long memberId =
                Long.valueOf(jwt.getSubject());

        return ApiResponse.success(
                "회원 정보 조회 완료",
                memberService.getMyInfo(memberId)
        );
    }


    // 로그아웃
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {

        return ApiResponse.success(
                "로그아웃이 완료되었습니다.",
                null
        );
    }
}