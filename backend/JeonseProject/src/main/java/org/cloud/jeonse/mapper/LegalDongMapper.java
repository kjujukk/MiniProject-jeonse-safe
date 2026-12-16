package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.cloud.jeonse.dto.LegalDongDTO;

@Mapper
public interface LegalDongMapper {

    List<LegalDongDTO> findBySggCd(
            @Param("sggCd") String sggCd
    );

    int countAll();

    // 법정동코드 기반 읍면동명 조회
    String findUmdNmByFullCd(
            @Param("fullCd") String fullCd
    );
}