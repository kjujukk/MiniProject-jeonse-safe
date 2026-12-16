package org.cloud.jeonse.service.impl;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminDashboardStatsDTO;
import org.cloud.jeonse.dto.AdminDashboardResponseDTO;
import org.cloud.jeonse.dto.BatchJobLogDTO;

import org.cloud.jeonse.mapper.AdminDashboardMapper;
import org.cloud.jeonse.mapper.BatchJobLogMapper;

import org.cloud.jeonse.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl
        implements AdminDashboardService {

    private final AdminDashboardMapper adminDashboardMapper;

    private final BatchJobLogMapper batchJobMapper;

    private static final int RECENT_BATCH_LIMIT = 5;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    // =====================================
    // 관리자 대시보드 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponseDTO getDashboard() {

        // 전체 통계 조회

        AdminDashboardStatsDTO stats =
                adminDashboardMapper.findDashboardStats();

        // 최근 배치 실행 이력 조회

        List<BatchJobLogDTO> recentBatchJobs =
                batchJobMapper.findRecentJobs(
                        RECENT_BATCH_LIMIT
                );

        // 응답 DTO 구성

        AdminDashboardResponseDTO response =
                new AdminDashboardResponseDTO();

        response.setStats(stats);

        response.setRecentBatchJobs(recentBatchJobs);

        response.setGeneratedAt(
                OffsetDateTime.now(KOREA_ZONE)
        );

        return response;
    }
}