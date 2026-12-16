package org.cloud.jeonse.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RentCompareMapper {

    // 주변 유사 주택의 면적당 전세가격 조회
    List<BigDecimal> findSimilarJeonseUnitPrices(

            @Param("fullCd")
            String fullCd,

            @Param("houseType")
            String houseType,

            @Param("startDate")
            LocalDate startDate,

            @Param("endDate")
            LocalDate endDate,

            @Param("minArea")
            BigDecimal minArea,

            @Param("maxArea")
            BigDecimal maxArea,

            @Param("minYear")
            Integer minYear,

            @Param("maxYear")
            Integer maxYear
    );

}