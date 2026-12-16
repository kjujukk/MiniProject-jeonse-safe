package org.cloud.jeonse.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.PriceEstimateRequestDTO;
import org.cloud.jeonse.dto.PriceEstimateTradeDTO;

@Mapper
public interface PriceEstimateMapper {

    // STEP 1. 동일 건물 유사 면적
    List<PriceEstimateTradeDTO> findSameBuildingArea(

            @Param("request")
            PriceEstimateRequestDTO request,

            @Param("startDate")
            LocalDate startDate,

            @Param("endDate")
            LocalDate endDate,

            @Param("minArea")
            BigDecimal minArea,

            @Param("maxArea")
            BigDecimal maxArea
    );


    // STEP 2. 동일 건물 전체 면적
    List<PriceEstimateTradeDTO> findSameBuildingTrades(

            @Param("request")
            PriceEstimateRequestDTO request,

            @Param("startDate")
            LocalDate startDate,

            @Param("endDate")
            LocalDate endDate
    );


    // STEP 3. 주변 유사 주택
    List<PriceEstimateTradeDTO> findSimilarTrades(

            @Param("request")
            PriceEstimateRequestDTO request,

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