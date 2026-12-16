package org.cloud.jeonse.service.impl;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.SaleTradeDTO;
import org.cloud.jeonse.dto.RentTradeDTO;

import org.cloud.jeonse.service.AptSaleService;
import org.cloud.jeonse.service.AptRentService;
import org.cloud.jeonse.service.RhSaleService;
import org.cloud.jeonse.service.RhRentService;
import org.cloud.jeonse.service.TradeAddressService;
import org.cloud.jeonse.service.TradeCollectService;

import org.cloud.jeonse.util.HouseTypeUtil;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TradeCollectServiceImpl
        implements TradeCollectService {

    private final AptSaleService aptSaleService;

    private final AptRentService aptRentService;

    private final RhSaleService rhSaleService;

    private final RhRentService rhRentService;

    private final TradeAddressService tradeAddressService;

    private final TradeSaveService tradeSaveService;


    // 아파트 매매 수집 및 저장
    @Override
    public synchronized Map<String, Object> collectAptSales(
            String sggCd,
            String dealYm) {

        // 1. 외부 API 전체 데이터 조회
        List<SaleTradeDTO> trades =
                aptSaleService.getAptSales(
                        sggCd, dealYm);


        // 2. 주소 정규화
        trades.forEach(
                tradeAddressService::normalizeSale);


        // 3. DB 저장
        return tradeSaveService.saveSales(
                sggCd,
                dealYm,
                HouseTypeUtil.APT,
                trades
        );
    }


    // 아파트 전월세 수집 및 저장
    @Override
    public synchronized Map<String, Object> collectAptRents(
            String sggCd,
            String dealYm) {

        List<RentTradeDTO> trades =
                aptRentService.getAptRents(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeRent);

        return tradeSaveService.saveRents(
                sggCd,
                dealYm,
                HouseTypeUtil.APT,
                trades
        );
    }


    // 연립·다세대 매매 수집 및 저장
    @Override
    public synchronized Map<String, Object> collectRhSales(
            String sggCd,
            String dealYm) {

        List<SaleTradeDTO> trades =
                rhSaleService.getRhSales(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeSale);

        return tradeSaveService.saveSales(
                sggCd,
                dealYm,
                HouseTypeUtil.ROW_HOUSE,
                trades
        );
    }


    // 연립·다세대 전월세 수집 및 저장
    @Override
    public synchronized Map<String, Object> collectRhRents(
            String sggCd,
            String dealYm) {

        List<RentTradeDTO> trades =
                rhRentService.getRhRents(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeRent);

        return tradeSaveService.saveRents(
                sggCd,
                dealYm,
                HouseTypeUtil.ROW_HOUSE,
                trades
        );
    }
}