package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.OfficialPriceDTO;

public interface OfficialPriceService {

    // 외부 API 원본 응답 조회
    String getRawOfficialPrices(String pnu);

    // 공시가격 데이터 가공 조회
    List<OfficialPriceDTO> getOfficialPrices(
            String pnu);

}