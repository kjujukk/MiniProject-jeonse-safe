package org.cloud.jeonse.controller;

import java.util.List;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.TradeAddressDTO;
import org.cloud.jeonse.dto.SaleTradeDTO;
import org.cloud.jeonse.dto.RentTradeDTO;

import org.cloud.jeonse.service.TradeAddressService;
import org.cloud.jeonse.service.AptSaleService;
import org.cloud.jeonse.service.AptRentService;
import org.cloud.jeonse.service.RhSaleService;
import org.cloud.jeonse.service.RhRentService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/trades/address")
@RequiredArgsConstructor
public class TradeAddressTestController {

    private final TradeAddressService tradeAddressService;

    private final AptSaleService aptSaleService;

    private final AptRentService aptRentService;

    private final RhSaleService rhSaleService;

    private final RhRentService rhRentService;


    // 주소 정규화 단독 테스트
    @GetMapping("/normalize")
    public ApiResponse<TradeAddressDTO> normalize(

            @RequestParam("sggCd")
            String sggCd,

            @RequestParam(
                    value = "umdCd",
                    required = false)
            String umdCd,

            @RequestParam(
                    value = "fullCd",
                    required = false)
            String fullCd,

            @RequestParam(
                    value = "umdNm",
                    required = false)
            String umdNm,

            @RequestParam(
                    value = "landType",
                    required = false)
            String landType,

            @RequestParam(
                    value = "jibun",
                    required = false)
            String jibun) {

        TradeAddressDTO result =
                tradeAddressService.normalize(

                        sggCd,
                        umdCd,
                        fullCd,
                        umdNm,
                        landType,
                        jibun,
                        null,
                        null
                );

        return ApiResponse.success(
                "주소 정규화 처리 완료",
                result
        );
    }


    // 아파트 매매 주소 정규화
    @GetMapping("/apt-sale")
    public ApiResponse<List<SaleTradeDTO>> aptSale(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<SaleTradeDTO> trades =
                aptSaleService.getAptSales(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeSale);

        return ApiResponse.success(
                "아파트 매매 주소 정규화 완료",
                trades
        );
    }


    // 아파트 전월세 주소 정규화
    @GetMapping("/apt-rent")
    public ApiResponse<List<RentTradeDTO>> aptRent(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<RentTradeDTO> trades =
                aptRentService.getAptRents(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeRent);

        return ApiResponse.success(
                "아파트 전월세 주소 정규화 완료",
                trades
        );
    }


    // 연립·다세대 매매 주소 정규화
    @GetMapping("/rh-sale")
    public ApiResponse<List<SaleTradeDTO>> rhSale(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<SaleTradeDTO> trades =
                rhSaleService.getRhSales(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeSale);

        return ApiResponse.success(
                "연립·다세대 매매 주소 정규화 완료",
                trades
        );
    }


    // 연립·다세대 전월세 주소 정규화
    @GetMapping("/rh-rent")
    public ApiResponse<List<RentTradeDTO>> rhRent(

            @RequestParam("sggCd") String sggCd,

            @RequestParam("dealYm") String dealYm) {

        List<RentTradeDTO> trades =
                rhRentService.getRhRents(
                        sggCd, dealYm);

        trades.forEach(
                tradeAddressService::normalizeRent);

        return ApiResponse.success(
                "연립·다세대 전월세 주소 정규화 완료",
                trades
        );
    }
}