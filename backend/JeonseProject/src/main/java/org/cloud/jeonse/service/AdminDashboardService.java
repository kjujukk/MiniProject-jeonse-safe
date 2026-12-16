package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.AdminDashboardResponseDTO;

public interface AdminDashboardService {

    // 관리자 대시보드 조회
    AdminDashboardResponseDTO getDashboard();
}