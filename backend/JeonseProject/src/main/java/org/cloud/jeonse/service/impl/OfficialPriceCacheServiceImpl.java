package org.cloud.jeonse.service.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.cloud.jeonse.dto.OfficialPriceCacheDTO;
import org.cloud.jeonse.dto.OfficialPriceDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.OfficialPriceMapper;

import org.cloud.jeonse.service.OfficialPriceCacheService;
import org.cloud.jeonse.service.OfficialPriceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OfficialPriceCacheServiceImpl
        implements OfficialPriceCacheService {

    private final OfficialPriceMapper
            officialPriceMapper;

    private final OfficialPriceService
            officialPriceService;

    private static final int CACHE_DAYS = 30;


    @Override
    @Transactional
    public OfficialPriceCacheDTO getOfficialPriceCache(
            String pnu) {

        validatePnu(pnu);

        LocalDateTime now = LocalDateTime.now()
                .truncatedTo(ChronoUnit.SECONDS);

        LocalDateTime cutoff =
                now.minusDays(CACHE_DAYS);


        // 1. DB 캐시 조회
        List<OfficialPriceDTO> cachedPrices =
                officialPriceMapper.findByPnu(
                        pnu, cutoff);


        // 2. 유효한 캐시가 존재하면 DB 데이터 반환
        if (!cachedPrices.isEmpty()) {

            return new OfficialPriceCacheDTO(
                    pnu,
                    "CACHE",
                    cachedPrices
            );
        }


        // 3. 캐시가 없거나 만료되면 외부 API 호출
        List<OfficialPriceDTO> apiPrices =
                officialPriceService
                        .getOfficialPrices(pnu);


        // 4. 공시가격 데이터가 없는 경우
        if (apiPrices.isEmpty()) {

            return new OfficialPriceCacheDTO(
                    pnu,
                    "API",
                    apiPrices
            );
        }


        // 5. 저장 전 전체 데이터 검증
        for (OfficialPriceDTO price : apiPrices) {

            validatePrice(price, pnu);
        }


        // 6. 공시가격 저장 및 갱신
        for (OfficialPriceDTO price : apiPrices) {

            price.setFetchedAt(now);

            officialPriceMapper
                    .upsertOfficialPrice(price);
        }


        // 7. 저장된 데이터 다시 조회
        List<OfficialPriceDTO> savedPrices =
                officialPriceMapper.findByPnu(
                        pnu, cutoff);


        // 8. API 데이터와 저장 데이터 개수 확인
        if (savedPrices.size() != apiPrices.size()) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "공시가격 저장 건수가 일치하지 않습니다."
            );
        }


        // 9. 최종 결과 반환
        return new OfficialPriceCacheDTO(
                pnu,
                "API",
                savedPrices
        );
    }


    // PNU 검증
    private void validatePnu(String pnu) {

        if (pnu == null
                || !pnu.matches("\\d{10}[12]\\d{8}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "PNU 형식이 올바르지 않습니다."
            );
        }
    }


    // 공시가격 필수 데이터 검증
    private void validatePrice(
            OfficialPriceDTO price,
            String pnu) {

        if (!pnu.equals(price.getPnu())

                || isBlank(price.getAphusCode())

                || isBlank(price.getUnitHo())

                || isBlank(price.getRegistryTypeCd())

                || price.getBaseYear() == null

                || price.getBaseYear() <= 0

                || price.getBaseMonth() == null

                || price.getBaseMonth() < 1

                || price.getBaseMonth() > 12

                || price.getPriceWon() == null

                || price.getPriceWon() <= 0) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "공시가격 필수 데이터가 올바르지 않습니다."
            );
        }
    }


    private boolean isBlank(String value) {

        return value == null || value.isBlank();
    }

}