package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.SaleTradeDTO;
import org.cloud.jeonse.dto.RentTradeDTO;

import org.cloud.jeonse.mapper.SaleTradeMapper;
import org.cloud.jeonse.mapper.RentTradeMapper;

import org.cloud.jeonse.util.HouseTypeUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TradeSaveService {

    private final SaleTradeMapper saleTradeMapper;

    private final RentTradeMapper rentTradeMapper;

    // 한 번에 INSERT할 거래 건수
    private static final int BATCH_SIZE = 500;


    // 매매 실거래가 저장
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveSales(

            String sggCd,
            String dealYm,
            String houseType,
            List<SaleTradeDTO> trades) {

        // 삭제 전에 저장 대상 검증
        validatePartition(sggCd, dealYm, houseType);

        if (trades == null) {
            throw new IllegalArgumentException(
                    "매매 거래 목록이 없습니다.");
        }

        for (SaleTradeDTO trade : trades) {

            if (trade == null
                    || !sggCd.equals(trade.getSggCd())
                    || !dealYm.equals(trade.getDealYm())
                    || !houseType.equals(trade.getHouseType())
                    || !HouseTypeUtil.isValid(
                            trade.getHouseType(),
                            trade.getHouseSubType())) {

                throw new IllegalArgumentException(
                        "매매 거래의 저장 범위가 올바르지 않습니다.");
            }
        }


        // 1. 기존 데이터 삭제
        int deletedCount =
                saleTradeMapper.deleteByPartition(
                        sggCd, dealYm, houseType);


        // 2. 신규 데이터 일괄 저장
        int insertedCount = 0;

        for (int i = 0;
                i < trades.size();
                i += BATCH_SIZE) {

            int end = Math.min(
                    i + BATCH_SIZE,
                    trades.size());

            insertedCount +=
                    saleTradeMapper.insertBatch(
                            trades.subList(i, end));
        }


        // 3. 실제 저장 건수 확인
        int savedCount =
                saleTradeMapper.countByPartition(
                        sggCd, dealYm, houseType);


        // 4. 저장 건수 검증
        if (insertedCount != trades.size()
                || savedCount != trades.size()) {

            throw new IllegalStateException(
                    "매매 실거래가 저장 건수가 일치하지 않습니다.");
        }


        // 5. 결과 반환
        return createResult(
                "SALE",
                sggCd,
                dealYm,
                houseType,
                trades.size(),
                deletedCount,
                insertedCount,
                savedCount
        );
    }


    // 전월세 실거래가 저장
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveRents(

            String sggCd,
            String dealYm,
            String houseType,
            List<RentTradeDTO> trades) {

        // 삭제 전에 저장 대상 검증
        validatePartition(sggCd, dealYm, houseType);

        if (trades == null) {
            throw new IllegalArgumentException(
                    "전월세 거래 목록이 없습니다.");
        }

        for (RentTradeDTO trade : trades) {

            if (trade == null
                    || !sggCd.equals(trade.getSggCd())
                    || !dealYm.equals(trade.getDealYm())
                    || !houseType.equals(trade.getHouseType())
                    || !HouseTypeUtil.isValid(
                            trade.getHouseType(),
                            trade.getHouseSubType())) {

                throw new IllegalArgumentException(
                        "전월세 거래의 저장 범위가 올바르지 않습니다.");
            }
        }


        // 1. 기존 데이터 삭제
        int deletedCount =
                rentTradeMapper.deleteByPartition(
                        sggCd, dealYm, houseType);


        // 2. 신규 데이터 일괄 저장
        int insertedCount = 0;

        for (int i = 0;
                i < trades.size();
                i += BATCH_SIZE) {

            int end = Math.min(
                    i + BATCH_SIZE,
                    trades.size());

            insertedCount +=
                    rentTradeMapper.insertBatch(
                            trades.subList(i, end));
        }


        // 3. 실제 저장 건수 확인
        int savedCount =
                rentTradeMapper.countByPartition(
                        sggCd, dealYm, houseType);


        // 4. 저장 건수 검증
        if (insertedCount != trades.size()
                || savedCount != trades.size()) {

            throw new IllegalStateException(
                    "전월세 실거래가 저장 건수가 일치하지 않습니다.");
        }


        // 5. 결과 반환
        return createResult(
                "RENT",
                sggCd,
                dealYm,
                houseType,
                trades.size(),
                deletedCount,
                insertedCount,
                savedCount
        );
    }


    // 저장 범위 검증
    private void validatePartition(
            String sggCd,
            String dealYm,
            String houseType) {

        if (sggCd == null
                || !sggCd.matches("\\d{5}")
                || dealYm == null
                || !dealYm.matches("\\d{6}")
                || !HouseTypeUtil.isSupported(houseType)) {

            throw new IllegalArgumentException(
                    "실거래가 저장 범위가 올바르지 않습니다.");
        }

        java.time.YearMonth.parse(
                dealYm,
                java.time.format.DateTimeFormatter
                        .ofPattern("uuuuMM"));
    }


    // 공통 저장 결과 생성
    private Map<String, Object> createResult(

            String tradeType,
            String sggCd,
            String dealYm,
            String houseType,
            int fetchedCount,
            int deletedCount,
            int insertedCount,
            int savedCount) {

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("tradeType", tradeType);

        result.put("sggCd", sggCd);

        result.put("dealYm", dealYm);

        result.put("houseType", houseType);

        result.put("fetchedCount", fetchedCount);

        result.put("deletedCount", deletedCount);

        result.put("insertedCount", insertedCount);

        result.put("savedCount", savedCount);

        return result;
    }
}