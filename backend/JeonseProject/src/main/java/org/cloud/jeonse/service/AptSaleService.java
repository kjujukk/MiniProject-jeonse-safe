package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.SaleTradeDTO;

public interface AptSaleService {

    // 원본 XML 응답 조회
    String getRawAptSales(
            String sggCd,
            String dealYm
    );


    // 전체 페이지 조회 및 데이터 가공
    List<SaleTradeDTO> getAptSales(
            String sggCd,
            String dealYm
    );

}