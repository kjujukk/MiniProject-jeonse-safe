package org.cloud.jeonse.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.AdminDashboardResponseDTO;

import org.cloud.jeonse.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    // =====================================
    // 관리자 대시보드 조회
    // ADMIN-API-01
    // =====================================

    @GetMapping
    public ResponseEntity<
            ApiResponse<AdminDashboardResponseDTO>
    > getDashboard() {

        AdminDashboardResponseDTO result =
                adminDashboardService.getDashboard();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "관리자 대시보드 조회에 성공했습니다.",
                        result
                )
        );
    }
}