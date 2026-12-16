package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.SaleTradeDTO;

public interface RhSaleService {

    // 원본 XML 조회
    String getRawRhSales(
            String sggCd,
            String dealYm
    );

    // 전체 페이지 조회 및 가공
    List<SaleTradeDTO> getRhSales(
            String sggCd,
            String dealYm
    );

}