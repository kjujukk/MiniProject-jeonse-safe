package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.RentTradeDTO;
import org.cloud.jeonse.dto.SaleTradeDTO;
import org.cloud.jeonse.dto.TradeAddressDTO;

public interface TradeAddressService {

    // 공통 주소 정규화
    TradeAddressDTO normalize(
            String sggCd,
            String umdCd,
            String fullCd,
            String umdNm,
            String landType,
            String jibunRaw,
            String jibunMain,
            String jibunSub
    );

    // 매매 실거래가 주소 정규화
    SaleTradeDTO normalizeSale(
            SaleTradeDTO dto
    );

    // 전월세 실거래가 주소 정규화
    RentTradeDTO normalizeRent(
            RentTradeDTO dto
    );

}