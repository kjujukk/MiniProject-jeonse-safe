package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.cloud.jeonse.dto.RentTradeDTO;

@Mapper
public interface RentTradeMapper {

    // 기존 수집 범위 삭제
    int deleteByPartition(
            @Param("sggCd") String sggCd,
            @Param("dealYm") String dealYm,
            @Param("houseType") String houseType
    );

    // 전월세 실거래가 일괄 저장
    int insertBatch(
            @Param("list") List<RentTradeDTO> list
    );

    // 저장된 거래 건수 확인
    int countByPartition(
            @Param("sggCd") String sggCd,
            @Param("dealYm") String dealYm,
            @Param("houseType") String houseType
    );
}