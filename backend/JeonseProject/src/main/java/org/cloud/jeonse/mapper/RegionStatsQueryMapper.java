package org.cloud.jeonse.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.cloud.jeonse.dto.RegionStatsOptionDTO;
import org.cloud.jeonse.dto.RegionStatsMonthViewDTO;

@Mapper
public interface RegionStatsQueryMapper {

    // 집계 이력이 있는 법정동만 조회
    @Select("""
        SELECT d.full_cd AS fullCd,
               d.full_nm AS fullNm,
               d.sido_nm AS sidoNm,
               d.sigungu_nm AS sigunguNm,
               d.umd_nm AS umdNm
        FROM legal_dong_code d
        WHERE EXISTS (
            SELECT 1 FROM region_stats r
            WHERE r.full_cd = d.full_cd
        )
        ORDER BY d.sido_nm, d.sigungu_nm, d.umd_nm, d.full_cd
        """)
    List<RegionStatsOptionDTO> findRegions();

    @Select("""
        SELECT MAX(stat_ym)
        FROM region_stats
        WHERE full_cd = #{fullCd} AND house_type = #{houseType}
        """)
    String findLatestMonth(
        @Param("fullCd") String fullCd,
        @Param("houseType") String houseType
    );

    @Select("""
        SELECT stat_ym AS statYm,
               avg_sale_price AS avgSalePrice,
               median_sale_price AS medianSalePrice,
               avg_sale_price_per_m2 AS avgSalePricePerM2,
               avg_jeonse_deposit AS avgJeonseDeposit,
               median_jeonse_deposit AS medianJeonseDeposit,
               avg_jeonse_price_per_m2 AS avgJeonsePricePerM2,
               avg_jeonse_ratio AS avgJeonseRatio,
               sale_count AS saleCount,
               jeonse_count AS jeonseCount,
               calculated_at AS calculatedAt
        FROM region_stats
        WHERE full_cd = #{fullCd}
          AND house_type = #{houseType}
          AND stat_ym BETWEEN #{startYm} AND #{endYm}
        ORDER BY stat_ym ASC
        """)
    List<RegionStatsMonthViewDTO> findMonthlyStats(
        @Param("fullCd") String fullCd,
        @Param("houseType") String houseType,
        @Param("startYm") String startYm,
        @Param("endYm") String endYm
    );
}
