package org.cloud.jeonse.util;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import org.xml.sax.InputSource;

public final class TradeXmlUtil {

    private TradeXmlUtil() {
    }


    // XML 문자열 파싱
    public static Document parse(String xml) {

        try {

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    XMLConstants.FEATURE_SECURE_PROCESSING,
                    true
            );

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true
            );

            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_DTD,
                    ""
            );

            factory.setAttribute(
                    XMLConstants.ACCESS_EXTERNAL_SCHEMA,
                    ""
            );

            factory.setExpandEntityReferences(false);

            factory.setXIncludeAware(false);

            return factory.newDocumentBuilder()
                    .parse(
                        new InputSource(
                            new StringReader(xml)
                        )
                    );

        } catch (Exception e) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "실거래가 XML 응답을 파싱할 수 없습니다."
            );
        }
    }


    // XML 태그 문자열 조회
    public static String getText(
            Element element,
            String tagName) {

        NodeList nodes =
                element.getElementsByTagName(tagName);

        if (nodes.getLength() == 0) {
            return null;
        }

        String value = nodes.item(0)
                .getTextContent()
                .trim();

        return value.isEmpty() ? null : value;
    }


    // Integer 변환
    public static Integer getInteger(
            Element element,
            String tagName) {

        String value = getText(element, tagName);

        return value == null
                ? null
                : Integer.valueOf(
                        value.replace(",", ""));
    }


    // BigDecimal 변환
    public static BigDecimal getDecimal(
            Element element,
            String tagName) {

        String value = getText(element, tagName);

        return value == null
                ? null
                : new BigDecimal(
                        value.replace(",", ""));
    }


    // 만원 단위 -> 원 단위
    public static Long getMoneyWon(
            Element element,
            String tagName) {

        String value = getText(element, tagName);

        if (value == null) {
            return null;
        }

        long amount = Long.parseLong(
                value.replace(",", ""));

        return Math.multiplyExact(amount, 10000L);
    }


    // 날짜 변환
 // 날짜 변환
    public static LocalDate getDate(
            Element element,
            String tagName) {

        String value = getText(element, tagName);

        if (value == null) {
            return null;
        }

        // 구분자 통일
        value = value.replace('.', '-')
                     .replace('/', '-');

        // yyyyMMdd 형식
        if (value.matches("\\d{8}")) {

            return LocalDate.parse(
                    value,
                    DateTimeFormatter.BASIC_ISO_DATE
            );
        }

        // yy-MM-dd 형식
        if (value.matches("\\d{2}-\\d{2}-\\d{2}")) {

            value = "20" + value;
        }

        // yyyy-MM-dd 형식
        return LocalDate.parse(value);
    }


    // 지번 4자리 정규화
    public static String normalizeJibunPart(
            String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        if (!value.matches("\\d{1,4}")) {
            return null;
        }

        return String.format(
                "%04d",
                Integer.parseInt(value)
        );
    }

}