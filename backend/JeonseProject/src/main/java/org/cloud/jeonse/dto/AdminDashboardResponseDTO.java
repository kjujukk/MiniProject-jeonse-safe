package org.cloud.jeonse.dto;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.Data;

@Data
public class AdminDashboardResponseDTO {

    // 전체 통계
    private AdminDashboardStatsDTO stats;

    // 최근 배치 실행 이력
    private List<BatchJobLogDTO> recentBatchJobs;

    // 통계 조회 시각
    private OffsetDateTime generatedAt;
}