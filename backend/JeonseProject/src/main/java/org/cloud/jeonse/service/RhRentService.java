package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.RentTradeDTO;

public interface RhRentService {

    // 원본 XML 조회
    String getRawRhRents(
            String sggCd,
            String dealYm
    );

    // 전체 페이지 조회 및 가공
    List<RentTradeDTO> getRhRents(
            String sggCd,
            String dealYm
    );
}