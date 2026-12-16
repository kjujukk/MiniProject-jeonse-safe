package org.cloud.jeonse.service.impl;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.cloud.jeonse.dto.SaleTradeDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.external.AptSaleApiClient;

import org.cloud.jeonse.service.AptSaleService;

import org.cloud.jeonse.util.TradeHashUtil;
import org.cloud.jeonse.util.TradeXmlUtil;

import org.springframework.stereotype.Service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import lombok.RequiredArgsConstructor;
import org.cloud.jeonse.util.HouseTypeUtil;

@Service
@RequiredArgsConstructor
public class AptSaleServiceImpl
        implements AptSaleService {

    private final AptSaleApiClient aptSaleApiClient;

    private static final int PAGE_SIZE = 100;

    private static final DateTimeFormatter YM_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMM");


    // 원본 XML 조회
    @Override
    public String getRawAptSales(
            String sggCd,
            String dealYm) {

        validateInput(sggCd, dealYm);

        return aptSaleApiClient.getAptSales(
                sggCd,
                dealYm,
                1,
                PAGE_SIZE
        );
    }


    // 전체 페이지 조회 및 가공
    @Override
    public List<SaleTradeDTO> getAptSales(
            String sggCd,
            String dealYm) {

        validateInput(sggCd, dealYm);

        List<SaleTradeDTO> result =
                new ArrayList<>();

        int pageNo = 1;

        int totalCount = -1;


        while (true) {

            String xml =
                    aptSaleApiClient.getAptSales(
                            sggCd,
                            dealYm,
                            pageNo,
                            PAGE_SIZE
                    );

            Document document =
                    TradeXmlUtil.parse(xml);

            Element root =
                    document.getDocumentElement();


            // API 응답 코드 확인
            String resultCode =
                    TradeXmlUtil.getText(
                            root, "resultCode");

            if (!"000".equals(resultCode)
                    && !"00".equals(resultCode)) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,

                        "아파트 매매 API 오류: "
                        + TradeXmlUtil.getText(
                                root, "resultMsg")
                );
            }


            // 전체 거래 건수 확인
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


            // 페이지 번호 확인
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


            // 거래 목록 추출
            NodeList items =
                    root.getElementsByTagName("item");

            if (totalCount == 0) {

                if (items.getLength() != 0) {

                    throw new BusinessException(
                            ErrorCode.EXTERNAL_API_ERROR,
                            "전체 거래 건수와 응답이 일치하지 않습니다."
                    );
                }

                return result;
            }

            if (items.getLength() == 0) {

                throw new BusinessException(
                        ErrorCode.EXTERNAL_API_ERROR,
                        "실거래가 데이터가 누락되었습니다."
                );
            }


            // XML -> DTO 변환
            for (int i = 0;
                    i < items.getLength(); i++) {

                Element item =
                        (Element) items.item(i);

                SaleTradeDTO dto;

                try {

                    dto = toDTO(item, sggCd, dealYm);

                } catch (BusinessException e) {

                    throw e;

                } catch (RuntimeException e) {

                    e.printStackTrace();

                    throw new BusinessException(
                            ErrorCode.EXTERNAL_API_ERROR,
                            "실거래가 데이터 변환에 실패했습니다: "
                            + e.getMessage()
                    );
                }

                result.add(dto);
            }


            if (result.size() >= totalCount) {
                break;
            }

            pageNo++;
        }


        // 전체 수집 건수 검증
        if (result.size() != totalCount) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "실거래가 수집 건수가 일치하지 않습니다."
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
        dto.setHouseType(HouseTypeUtil.APT);
        dto.setHouseSubType(null);


        // 2. 법정동코드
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

        String umdCd =
                TradeXmlUtil.getText(item, "umdCd");

        if (umdCd != null
                && umdCd.matches("\\d{5}")) {

            dto.setUmdCd(umdCd);

            dto.setFullCd(sggCd + umdCd);
        }

        dto.setUmdNm(
                TradeXmlUtil.getText(item, "umdNm"));


        // 3. 토지구분
        String landCd =
                TradeXmlUtil.getText(item, "landCd");

        if ("1".equals(landCd)
                || "2".equals(landCd)) {

            dto.setLandType(landCd);
        }


        // 4. 지번
        dto.setJibunRaw(
                TradeXmlUtil.getText(item, "jibun"));

        dto.setJibunMain(
                TradeXmlUtil.normalizeJibunPart(
                    TradeXmlUtil.getText(
                            item, "bonbun")
                )
        );

        dto.setJibunSub(
                TradeXmlUtil.normalizeJibunPart(
                    TradeXmlUtil.getText(
                            item, "bubun")
                )
        );


        // 5. 아파트 정보
        dto.setAptSeq(
                TradeXmlUtil.getText(item, "aptSeq"));

        dto.setBuildingNm(
                TradeXmlUtil.getText(item, "aptNm"));

        dto.setBuildingDong(
                TradeXmlUtil.getText(item, "aptDong"));


        // 6. 면적 및 층수
        dto.setExcluUseAr(
                TradeXmlUtil.getDecimal(
                        item, "excluUseAr"));

        dto.setFloor(
                TradeXmlUtil.getInteger(item, "floor"));

        dto.setBuildYear(
                TradeXmlUtil.getInteger(
                        item, "buildYear"));


        // 7. 매매금액 (만원 -> 원)
        dto.setDealAmount(
                TradeXmlUtil.getMoneyWon(
                        item, "dealAmount"));


        // 8. 계약일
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


        // 9. 거래 유형
        dto.setDealingGbn(
                TradeXmlUtil.getText(
                        item, "dealingGbn"));


        // 10. 토지임대부 여부
        String leasehold =
                TradeXmlUtil.getText(
                        item, "landLeaseholdGbn");

        if ("Y".equals(leasehold)
                || "N".equals(leasehold)) {

            dto.setLandLeaseholdGbn(leasehold);
        }


        // 11. 계약 해제 정보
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


        // 12. 필수 데이터 검증
        validateTrade(dto);


        // 13. 거래 식별용 해시 생성
        dto.setTradeHash(
                TradeHashUtil.generate(

                        dto.getHouseType(),

                        dto.getSggCd(),

                        dto.getUmdCd(),

                        dto.getUmdNm(),

                        dto.getLandType(),

                        dto.getJibunMain(),

                        dto.getJibunSub(),

                        dto.getJibunRaw(),

                        dto.getAptSeq(),

                        dto.getBuildingNm(),

                        dto.getBuildingDong(),

                        dto.getExcluUseAr(),

                        dto.getFloor(),

                        dto.getBuildYear(),

                        dto.getDealAmount(),

                        dto.getDealDate(),

                        dto.getDealingGbn(),

                        dto.getLandLeaseholdGbn(),

                        dto.getIsCanceled(),

                        dto.getCanceledDate()
                )
        );

        return dto;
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

                || dto.getDealAmount() <= 0

                || dto.getDealDate() == null) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "필수 실거래가 데이터가 올바르지 않습니다."
            );
        }
    }

}