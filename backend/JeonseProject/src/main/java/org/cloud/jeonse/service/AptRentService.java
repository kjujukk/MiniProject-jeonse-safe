package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.RentTradeDTO;

public interface AptRentService {

    // 원본 XML 조회
    String getRawAptRents(
            String sggCd,
            String dealYm
    );

    // 전체 페이지 조회 및 가공
    List<RentTradeDTO> getAptRents(
            String sggCd,
            String dealYm
    );

}