package org.cloud.jeonse.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;

@RestController
@RequestMapping("/api/admin/test")
public class AdminTestController {

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            checkAdmin(

                    @AuthenticationPrincipal Jwt jwt
            ) {

        Map<String, Object> result = Map.of(
                "memberId",
                Long.valueOf(jwt.getSubject()),
                "role",
                "ADMIN"
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "관리자 권한 확인에 성공했습니다.",
                        result
                )
        );
    }
}