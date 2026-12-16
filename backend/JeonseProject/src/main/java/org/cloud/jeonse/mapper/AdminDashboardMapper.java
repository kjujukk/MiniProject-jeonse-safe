package org.cloud.jeonse.mapper;

import org.apache.ibatis.annotations.Mapper;

import org.cloud.jeonse.dto.AdminDashboardStatsDTO;

@Mapper
public interface AdminDashboardMapper {

    // 관리자 대시보드 전체 통계 조회
    AdminDashboardStatsDTO findDashboardStats();
}