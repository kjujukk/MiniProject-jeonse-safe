package org.cloud.jeonse.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.cloud.jeonse.dto.SaleTradeDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.external.RhSaleApiClient;

import org.cloud.jeonse.service.RhSaleService;

import org.cloud.jeonse.util.TradeHashUtil;
import org.cloud.jeonse.util.TradeXmlUtil;

import org.springframework.stereotype.Service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.cloud.jeonse.util.HouseTypeUtil;

@Slf4j
@Service
@RequiredArgsConstructor
public class RhSaleServiceImpl
        implements RhSaleService {

    private final RhSaleApiClient rhSaleApiClient;

    private static final int PAGE_SIZE = 100;

    private static final DateTimeFormatter YM_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMM");


    // 원본 XML 조회
    @Override
    public String getRawRhSales(
            String sggCd,
            String dealYm) {

        validateInput(sggCd, dealYm);

        return rhSaleApiClient.getRhSales(
                sggCd,
                dealYm,
                1,
                PAGE_SIZE
        );
    }


    // 전체 페이지 조회 및 가공
    @Override
    public List<SaleTradeDTO> getRhSales(
            String sggCd,
            String dealYm) {

        validateInput(sggCd, dealYm);

        List<SaleTradeDTO> result =
                new ArrayList<>();

        int pageNo = 1;

        int totalCount = -1;


        while (true) {

            String xml =
                    rhSaleApiClient.getRhSales(
                            sggCd,
                            dealYm,
                            pageNo,
                            PAGE_SIZE
                    );

            Document document =
                    TradeXmlUtil.parse(xml);

            Element root =
                    document.getDocumentElement();


            // 1. API 응답 코드 검증
            String resultCode =
                    TradeXmlUtil.getText(
                            root, "resultCode");

            if (!"000".equals(resultCode)
                    && !"00".equals(resultCode)) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "연립·다세대 매매 API 오류: "
                        + TradeXmlUtil.getText(
                                root, "resultMsg")
                );
            }


            // 2. 전체 거래 건수 확인
            Integer currentTotal =
                    TradeXmlUtil.getInteger(
                            root, "totalCount");

            if (currentTotal == null
                    || currentTotal < 0) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "전체 거래 건수를 확인할 수 없습니다."
                );
            }

            if (totalCount == -1) {

                totalCount = currentTotal;

            } else if (totalCount != currentTotal) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "조회 중 전체 거래 건수가 변경되었습니다."
                );
            }


            // 3. 응답 페이지 검증
            Integer responsePage =
                    TradeXmlUtil.getInteger(
                            root, "pageNo");

            if (responsePage == null
                    || responsePage != pageNo) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "응답 페이지 번호가 일치하지 않습니다."
                );
            }


            // 4. 거래 목록 추출
            NodeList items =
                    root.getElementsByTagName("item");


            // 거래가 없는 경우
            if (totalCount == 0) {

                if (items.getLength() != 0) {

                    throw new BusinessException(
                            ErrorCode.EXTERNAL_API_ERROR,
                            "전체 거래 건수와 응답이 일치하지 않습니다."
                    );
                }

                return result;
            }


            // 데이터 누락 확인
            if (items.getLength() == 0) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "매매 실거래가 데이터가 누락되었습니다."
                );
            }


            // 5. XML -> DTO 변환
            for (int i = 0;
                    i < items.getLength(); i++) {

                Element item =
                        (Element) items.item(i);

                try {

                    SaleTradeDTO dto =
                            toDTO(item, sggCd, dealYm);

                    result.add(dto);

                } catch (BusinessException e) {

                    throw e;

                } catch (RuntimeException e) {

                    log.error(
                            "연립·다세대 매매 변환 실패: page={}, index={}",
                            pageNo, i, e
                    );

                    throw new BusinessException(
                            ErrorCode.EXTERNAL_API_ERROR,
                            "연립·다세대 매매 데이터 변환에 실패했습니다."
                    );
                }
            }


            // 전체 데이터 수집 완료
            if (result.size() >= totalCount) {
                break;
            }

            pageNo++;
        }


        // 6. 최종 수집 건수 검증
        if (result.size() != totalCount) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "매매 실거래가 수집 건수가 일치하지 않습니다."
            );
        }

        return result;
    }


    // XML -> DTO 변환
    private SaleTradeDTO toDTO(
            Element item,
            String sggCd,
            String dealYm) {

        SaleTradeDTO dto = new SaleTradeDTO();


        // 1. 주택 유형
        dto.setHouseType(HouseTypeUtil.ROW_HOUSE);

        dto.setHouseSubType(
                HouseTypeUtil.normalizeRowSubType(
                        TradeXmlUtil.getText(
                                item, "houseType")
                )
        );


        // 2. 시군구코드
        String responseSggCd =
                TradeXmlUtil.getText(item, "sggCd");

        if (responseSggCd != null
                && !sggCd.equals(responseSggCd)) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "요청 지역과 응답 지역이 일치하지 않습니다."
            );
        }

        dto.setSggCd(sggCd);


        // 3. 법정동 정보
        dto.setUmdNm(
                TradeXmlUtil.getText(item, "umdNm"));

        // 연립·다세대 API 미제공 필드
        dto.setUmdCd(null);

        dto.setFullCd(null);


        // 4. 토지구분 및 지번
        dto.setLandType(null);

        dto.setJibunRaw(
                TradeXmlUtil.getText(item, "jibun"));

        applyJibun(dto);


        // 5. 건물 정보
        dto.setBuildingNm(
                TradeXmlUtil.getText(
                        item, "mhouseNm"));

        dto.setAptSeq(null);

        dto.setBuildingDong(null);


        // 6. 전용면적
        dto.setExcluUseAr(
                TradeXmlUtil.getDecimal(
                        item, "excluUseAr"));


        // 7. 대지권 면적
        dto.setLandAr(
                TradeXmlUtil.getDecimal(
                        item, "landAr"));


        // 8. 층수 및 건축년도
        dto.setFloor(
                TradeXmlUtil.getInteger(
                        item, "floor"));

        dto.setBuildYear(
                TradeXmlUtil.getInteger(
                        item, "buildYear"));


        // 9. 매매금액
        dto.setDealAmount(
                TradeXmlUtil.getMoneyWon(
                        item, "dealAmount"));


        // 10. 계약일
        Integer year =
                TradeXmlUtil.getInteger(
                        item, "dealYear");

        Integer month =
                TradeXmlUtil.getInteger(
                        item, "dealMonth");

        Integer day =
                TradeXmlUtil.getInteger(
                        item, "dealDay");

        if (year == null
                || month == null
                || day == null) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "계약일 정보가 누락되었습니다."
            );
        }

        LocalDate dealDate =
                LocalDate.of(year, month, day);

        dto.setDealDate(dealDate);

        dto.setDealYm(
                dealDate.format(YM_FORMAT));

        if (!dealYm.equals(dto.getDealYm())) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "요청 계약년월과 응답 계약년월이 일치하지 않습니다."
            );
        }


        // 11. 거래 유형
        dto.setDealingGbn(
                TradeXmlUtil.getText(
                        item, "dealingGbn"));


        // 12. 토지임대부 여부
        // 연립·다세대 API 미제공
        dto.setLandLeaseholdGbn(null);


        // 13. 계약 해제 정보
        String cancelType =
                TradeXmlUtil.getText(
                        item, "cdealType");

        LocalDate canceledDate =
                TradeXmlUtil.getDate(
                        item, "cdealDay");

        dto.setCanceledDate(canceledDate);

        if (cancelType != null
                && !"O".equalsIgnoreCase(cancelType)
                && !"해제".equals(cancelType)) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "알 수 없는 계약 해제 구분입니다."
            );
        }

        boolean canceled =
                "O".equalsIgnoreCase(cancelType)
                || "해제".equals(cancelType)
                || canceledDate != null;

        dto.setIsCanceled(canceled);


        // 14. 필수 데이터 검증
        validateTrade(dto);


        // 15. 거래 식별용 해시 생성
        dto.setTradeHash(
                TradeHashUtil.generate(

                        dto.getHouseType(),

                        dto.getHouseSubType(),

                        dto.getSggCd(),

                        dto.getUmdCd(),

                        dto.getUmdNm(),

                        dto.getLandType(),

                        dto.getJibunRaw(),

                        dto.getJibunMain(),

                        dto.getJibunSub(),

                        dto.getBuildingNm(),

                        dto.getExcluUseAr(),

                        dto.getLandAr(),

                        dto.getFloor(),

                        dto.getBuildYear(),

                        dto.getDealAmount(),

                        dto.getDealDate(),

                        dto.getDealingGbn(),

                        dto.getIsCanceled(),

                        dto.getCanceledDate()
                )
        );

        return dto;
    }


    // 지번 원본을 이용한 본번·부번 추출
    private void applyJibun(SaleTradeDTO dto) {

        String jibun = dto.getJibunRaw();

        if (jibun == null || jibun.isBlank()) {
            return;
        }

        jibun = jibun.replaceAll("\\s+", "");

        boolean mountain = jibun.startsWith("산");

        if (mountain) {

            jibun = jibun.substring(1);
        }

        if (!jibun.matches("\\d{1,4}(-\\d{1,4})?")) {
            return;
        }

        String[] parts = jibun.split("-");

        String main =
                TradeXmlUtil.normalizeJibunPart(
                        parts[0]);

        String sub = parts.length == 2
                ? TradeXmlUtil.normalizeJibunPart(
                        parts[1])
                : "0000";

        dto.setJibunMain(main);

        dto.setJibunSub(sub);

        if (mountain) {
            dto.setLandType("2");
        }
    }


    // 요청 파라미터 검증
    private void validateInput(
            String sggCd,
            String dealYm) {

        if (sggCd == null
                || !sggCd.matches("\\d{5}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "시군구코드는 5자리 숫자여야 합니다."
            );
        }

        if (dealYm == null
                || !dealYm.matches("\\d{6}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "계약년월은 YYYYMM 형식이어야 합니다."
            );
        }

        try {

            YearMonth yearMonth =
                    YearMonth.parse(dealYm, YM_FORMAT);

            if (yearMonth.isAfter(YearMonth.now())) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "미래 계약년월은 조회할 수 없습니다."
                );
            }

        } catch (java.time.DateTimeException e) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "계약년월이 올바르지 않습니다."
            );
        }
    }


    // 거래 데이터 검증
    private void validateTrade(SaleTradeDTO dto) {

    	if (!HouseTypeUtil.isValid(
    	        dto.getHouseType(),
    	        dto.getHouseSubType())) {

    	    throw new BusinessException(
    	            ErrorCode.EXTERNAL_API_ERROR,
    	            "주택 유형 정보가 올바르지 않습니다."
    	    );
    	}
    	
        if (dto.getExcluUseAr() == null
                || dto.getExcluUseAr().signum() <= 0
                || dto.getDealAmount() == null
                || dto.getDealAmount() <= 0L
                || dto.getDealDate() == null) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "필수 매매 데이터가 올바르지 않습니다."
            );
        }

        if (dto.getLandAr() != null
                && dto.getLandAr().signum() < 0) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "대지권 면적이 올바르지 않습니다."
            );
        }
    }

}