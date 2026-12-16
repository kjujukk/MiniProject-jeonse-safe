package org.cloud.jeonse.service;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.RegionStatsDTO;

public interface RegionStatsService {

    // 특정 지역 및 계약년월 통계 산출
    Map<String, Object> calculateMonthlyStats(
            String sggCd,
            String statYm
    );

    // 최근 N개월 통계 산출
    Map<String, Object> calculateRecentMonths(
            String sggCd,
            int months
    );

    // 지역별 월간 통계 조회
    List<RegionStatsDTO> getMonthlyStats(
            String sggCd,
            String statYm
    );

    // 법정동 및 주택 유형별 시세 추이 조회
    List<RegionStatsDTO> getHistory(
            String fullCd,
            String houseType
    );
}