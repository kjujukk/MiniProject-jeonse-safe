package org.cloud.jeonse.service.impl;

import java.util.List;

import org.cloud.jeonse.dto.RentTradeDTO;
import org.cloud.jeonse.dto.SaleTradeDTO;
import org.cloud.jeonse.dto.TradeAddressDTO;

import org.cloud.jeonse.mapper.TradeAddressMapper;
import org.cloud.jeonse.service.TradeAddressService;
import org.cloud.jeonse.util.TradeXmlUtil;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TradeAddressServiceImpl
        implements TradeAddressService {

    private final TradeAddressMapper tradeAddressMapper;


    // 공통 주소 정규화
    @Override
    public TradeAddressDTO normalize(
            String sggCd,
            String umdCd,
            String fullCd,
            String umdNm,
            String landType,
            String jibunRaw,
            String jibunMain,
            String jibunSub) {

        TradeAddressDTO result = new TradeAddressDTO();

        result.setSggCd(clean(sggCd));
        result.setUmdNm(clean(umdNm));

        result.setJibunRaw(clean(jibunRaw));

        result.setLandType(
                normalizeLandType(landType));

        result.setJibunMain(
                TradeXmlUtil.normalizeJibunPart(
                        clean(jibunMain)));

        result.setJibunSub(
                TradeXmlUtil.normalizeJibunPart(
                        clean(jibunSub)));


        // 1. 지번 정규화
        applyJibun(result);


        // 2. 법정동코드 매칭
        matchLegalDong(
                result,
                clean(umdCd),
                clean(fullCd)
        );


        // 3. PNU 생성
        applyPnu(result);

        return result;
    }


    // 법정동코드 매칭
    private void matchLegalDong(
            TradeAddressDTO result,
            String umdCd,
            String fullCd) {

        String sggCd = result.getSggCd();

        String umdNm = result.getUmdNm();


        // 시군구코드 검증
        if (sggCd == null
                || !sggCd.matches("\\d{5}")) {

            result.setMatchStatus("INVALID_INPUT");

            return;
        }


        // 읍면동코드 형식 검증
        if (umdCd != null
                && !umdCd.matches("\\d{5}")) {

            result.setMatchStatus("INVALID_CODE");

            return;
        }


        // 전체 법정동코드가 없는 경우 생성
        if (fullCd == null && umdCd != null) {

            fullCd = sggCd + umdCd;
        }


        // 1. API에서 법정동코드를 제공한 경우
        if (fullCd != null) {

            if (!fullCd.matches("\\d{10}")
                    || !fullCd.startsWith(sggCd)
                    || (umdCd != null
                        && !fullCd.substring(5)
                                  .equals(umdCd))) {

                result.setMatchStatus("INVALID_CODE");

                return;
            }


            TradeAddressDTO matched =
                    tradeAddressMapper.findByFullCd(
                            fullCd);


            if (matched == null) {

                result.setMatchStatus("NOT_FOUND");

                return;
            }


            // 제공된 법정동명과 마스터 비교
            if (umdNm != null
                    && !umdNm.equals(
                            clean(matched.getUmdNm()))) {

                result.setMatchStatus("INVALID_CODE");

                return;
            }


            applyMatchedCode(result, matched);

            return;
        }


        // 2. API에서 법정동코드를 제공하지 않은 경우
        if (umdNm == null) {

            result.setMatchStatus("INVALID_INPUT");

            return;
        }


        List<TradeAddressDTO> matches =
                tradeAddressMapper
                        .findBySggCdAndUmdNm(
                                sggCd,
                                umdNm
                        );


        // 검색 결과 없음
        if (matches.isEmpty()) {

            result.setMatchStatus("NOT_FOUND");

            return;
        }


        // 검색 결과 여러 건
        if (matches.size() > 1) {

            result.setMatchStatus("AMBIGUOUS");

            return;
        }


        // 검색 결과 한 건
        applyMatchedCode(
                result,
                matches.get(0)
        );
    }


    // 매칭 성공한 법정동코드 적용
    private void applyMatchedCode(
            TradeAddressDTO result,
            TradeAddressDTO matched) {

        result.setSggCd(matched.getSggCd());

        result.setUmdCd(matched.getUmdCd());

        result.setFullCd(matched.getFullCd());

        result.setUmdNm(matched.getUmdNm());

        result.setFullNm(matched.getFullNm());

        result.setMatchStatus("MATCHED");
    }


    // 지번 정규화
    private void applyJibun(
            TradeAddressDTO result) {

        String jibun = result.getJibunRaw();

        if (jibun == null) {
            return;
        }

        String normalized =
                jibun.replaceAll("\\s+", "");

        boolean mountain =
                normalized.startsWith("산");

        if (mountain) {

            normalized = normalized.substring(1);
        }


        // 지번 형식 확인
        if (!normalized.matches(
                "\\d{1,4}(-\\d{1,4})?")) {

            return;
        }


        String[] parts = normalized.split("-");

        String main =
                TradeXmlUtil.normalizeJibunPart(
                        parts[0]);

        String sub =
                parts.length == 2
                ? TradeXmlUtil.normalizeJibunPart(
                        parts[1])
                : "0000";


        // 원본 지번과 기존 본번·부번이 충돌하면
        // 정확한 지번을 확정하지 않음
        if ((result.getJibunMain() != null
                && !result.getJibunMain().equals(main))

                || (result.getJibunSub() != null
                && !result.getJibunSub().equals(sub))) {

            result.setJibunMain(null);
            result.setJibunSub(null);

            return;
        }


        result.setJibunMain(main);

        result.setJibunSub(sub);


        // 산 지번 처리
        if (mountain) {

            if ("1".equals(result.getLandType())) {

                // 토지구분 정보가 서로 충돌함
                result.setLandType(null);

            } else {

                result.setLandType("2");
            }
        }
    }


    // 토지구분 정규화
    private String normalizeLandType(
            String value) {

        value = clean(value);

        if ("1".equals(value)
                || "2".equals(value)) {

            return value;
        }

        return null;
    }


    // PNU 생성
    private void applyPnu(
            TradeAddressDTO result) {

        if (!"MATCHED".equals(
                result.getMatchStatus())) {

            return;
        }


        if (result.getFullCd() == null
                || result.getLandType() == null
                || result.getJibunMain() == null
                || result.getJibunSub() == null) {

            return;
        }


        if (!result.getFullCd().matches("\\d{10}")
                || !result.getJibunMain().matches("\\d{4}")
                || !result.getJibunSub().matches("\\d{4}")
                || "0000".equals(result.getJibunMain())) {

            return;
        }


        String pnu =
                result.getFullCd()
                + result.getLandType()
                + result.getJibunMain()
                + result.getJibunSub();

        result.setPnu(pnu);
    }


    // 매매 실거래가 주소 정규화
    @Override
    public SaleTradeDTO normalizeSale(
            SaleTradeDTO dto) {

        TradeAddressDTO address = normalize(

                dto.getSggCd(),
                dto.getUmdCd(),
                dto.getFullCd(),
                dto.getUmdNm(),

                dto.getLandType(),
                dto.getJibunRaw(),
                dto.getJibunMain(),
                dto.getJibunSub()
        );


        dto.setSggCd(address.getSggCd());

        dto.setUmdCd(address.getUmdCd());

        dto.setFullCd(address.getFullCd());

        dto.setUmdNm(address.getUmdNm());

        dto.setLandType(address.getLandType());

        dto.setJibunMain(address.getJibunMain());

        dto.setJibunSub(address.getJibunSub());

        return dto;
    }


    // 전월세 실거래가 주소 정규화
    @Override
    public RentTradeDTO normalizeRent(
            RentTradeDTO dto) {

        TradeAddressDTO address = normalize(

                dto.getSggCd(),
                dto.getUmdCd(),
                dto.getFullCd(),
                dto.getUmdNm(),

                dto.getLandType(),
                dto.getJibunRaw(),
                dto.getJibunMain(),
                dto.getJibunSub()
        );


        dto.setSggCd(address.getSggCd());

        dto.setUmdCd(address.getUmdCd());

        dto.setFullCd(address.getFullCd());

        dto.setUmdNm(address.getUmdNm());

        dto.setLandType(address.getLandType());

        dto.setJibunMain(address.getJibunMain());

        dto.setJibunSub(address.getJibunSub());

        return dto;
    }


    // 문자열 공백 처리
    private String clean(String value) {

        if (value == null || value.isBlank()) {

            return null;
        }

        return value.trim();
    }
}