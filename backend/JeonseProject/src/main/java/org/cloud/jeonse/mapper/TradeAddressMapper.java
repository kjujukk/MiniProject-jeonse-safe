package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.cloud.jeonse.dto.TradeAddressDTO;

@Mapper
public interface TradeAddressMapper {

    // 전체 법정동코드로 조회
    TradeAddressDTO findByFullCd(
            @Param("fullCd") String fullCd
    );

    // 시군구코드와 법정동명으로 조회
    List<TradeAddressDTO> findBySggCdAndUmdNm(
            @Param("sggCd") String sggCd,
            @Param("umdNm") String umdNm
    );

}