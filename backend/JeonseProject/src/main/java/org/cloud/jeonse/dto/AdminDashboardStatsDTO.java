package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminDashboardStatsDTO {

    // =====================================
    // 회원 통계
    // =====================================

    private Long totalMemberCount;

    private Long activeMemberCount;

    private Long deletedMemberCount;

    private Long adminMemberCount;

    // =====================================
    // 서비스 이용 통계
    // =====================================

    private Long diagnosisCount;

    private Long boardCount;

    private Long commentCount;

    private Long likeCount;

    private Long checklistItemCount;

    // =====================================
    // 공공데이터 통계
    // =====================================

    private Long saleTradeCount;

    private Long rentTradeCount;

    private Long regionStatsCount;

    // =====================================
    // 배치 실행 통계
    // =====================================

    private Long totalBatchCount;

    private Long successBatchCount;

    private Long failedBatchCount;

    private Long runningBatchCount;
}