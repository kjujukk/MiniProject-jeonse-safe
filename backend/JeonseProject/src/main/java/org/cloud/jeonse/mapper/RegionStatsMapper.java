package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.RegionStatsDTO;

@Mapper
public interface RegionStatsMapper {

    // 기존 지역별 월간 통계 삭제
    int deleteByRegionAndMonth(
            @Param("sggCd") String sggCd,
            @Param("statYm") String statYm
    );

    // 지역별 월간 통계 산출 및 저장
    int insertMonthlyStats(
            @Param("sggCd") String sggCd,
            @Param("statYm") String statYm
    );

    // 시군구별 월간 통계 조회
    List<RegionStatsDTO> findByRegionAndMonth(
            @Param("sggCd") String sggCd,
            @Param("statYm") String statYm
    );

    // 특정 법정동 및 주택 유형의 시세 추이 조회
    List<RegionStatsDTO> findByFullCdAndHouseType(
            @Param("fullCd") String fullCd,
            @Param("houseType") String houseType
    );
}