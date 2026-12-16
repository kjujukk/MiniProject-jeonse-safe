package org.cloud.jeonse.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.cloud.jeonse.dto.OfficialPriceDTO;

@Mapper
public interface OfficialPriceMapper {

    // PNU 기준 유효한 최신 캐시 조회
    List<OfficialPriceDTO> findByPnu(

            @Param("pnu") String pnu,

            @Param("cutoff") LocalDateTime cutoff
    );

    // 공시가격 저장 및 갱신
    int upsertOfficialPrice(
            OfficialPriceDTO dto
    );

}