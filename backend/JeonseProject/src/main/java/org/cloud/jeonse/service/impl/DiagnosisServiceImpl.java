package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.cloud.jeonse.dto.*;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.*;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiagnosisServiceImpl
        implements DiagnosisService {

    private final BuildingPriceEstimateService
            buildingPriceEstimateService;

    private final RentCompareService
            rentCompareService;

    private final FinancialRiskService
            financialRiskService;

    private final PropertyRiskService
            propertyRiskService;

    private final DiagnosisScoreService
            diagnosisScoreService;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final String RULE_VERSION = "1.0";
    
    private final PriceEstimateService priceEstimateService;


    // =====================================
    // 종합 전세 안전 진단
    // =====================================

    @Override
    public DiagnosisResultDTO analyze(
            DiagnosisRequestDTO request) {

        validateRequest(request);


        // 1. 건물 및 추정 매매가격 조회
        BuildingPriceEstimateResultDTO building;

        if ("USER_INPUT".equals(request.getAreaSource())) {

            building = estimateManualBuilding(request);

        } else {

            BuildingPriceEstimateRequestDTO buildingRequest =
                    new BuildingPriceEstimateRequestDTO();

            buildingRequest.setBuildingId(
                    request.getBuildingId());

            buildingRequest.setUnitId(
                    request.getUnitId());

            building = buildingPriceEstimateService
                    .estimatePrice(buildingRequest);

            validateBuilding(request, building);
        }

        PriceEstimateResultDTO price =
                building.getPriceEstimate();

        if (price == null) {
            price = new PriceEstimateResultDTO();
        }


        // 2. 주변 전세 시세 비교
        RentCompareRequestDTO rentRequest =
                new RentCompareRequestDTO();

        rentRequest.setFullCd(
                building.getFullCd());

        rentRequest.setHouseType(
                building.getHouseType());

        rentRequest.setExclusiveArea(
                building.getExclusiveArea());

        rentRequest.setBuildYear(
                building.getBuildYear());

        rentRequest.setDeposit(
                request.getDeposit());

        RentCompareResultDTO rent =
                rentCompareService
                        .compareRent(rentRequest);


        // 3. 전세가율 및 선순위채권 위험
        FinancialRiskRequestDTO financialRequest =
                new FinancialRiskRequestDTO();

        financialRequest.setEstimatedPrice(
                price.getEstimatedPrice());

        financialRequest.setDeposit(
                request.getDeposit());

        financialRequest.setSeniorDebt(
                request.getSeniorClaim());

        FinancialRiskResultDTO financial =
                financialRiskService
                        .calculate(financialRequest);


        // 4. 건축물 및 반환보증 위험
        PropertyRiskRequestDTO propertyRequest =
                new PropertyRiskRequestDTO();

        propertyRequest.setPurposeCd(
                building.getPurposeCd());

        propertyRequest.setPurposeNm(
                building.getPurposeNm());

        propertyRequest.setIsViolation(
                building.getIsViolation());

        propertyRequest.setApprovalDate(
                building.getApprovalDate());

        propertyRequest.setOfficialPrice(
                building.getOfficialPrice());

        propertyRequest.setDeposit(
                request.getDeposit());

        propertyRequest.setEstimationConfidence(
                price.getConfidence());

        propertyRequest.setEstimationSampleCount(
                price.getSampleCount());

        PropertyRiskResultDTO property =
                propertyRiskService
                        .calculate(propertyRequest);


        // 5. 종합 점수 산출
        DiagnosisScoreRequestDTO scoreRequest =
                new DiagnosisScoreRequestDTO();

        scoreRequest.setJeonseRiskLevel(
                financial.getJeonseRiskLevel());

        scoreRequest.setDebtRiskLevel(
                financial.getDebtRiskLevel());

        scoreRequest.setMarketRiskLevel(
                rent.getRiskLevel());

        scoreRequest.setPurposeRiskLevel(
                property.getPurposeRiskLevel());

        scoreRequest.setViolationRiskLevel(
                property.getViolationRiskLevel());

        scoreRequest.setGuaranteeRiskLevel(
                property.getGuaranteeRiskLevel());

        scoreRequest.setNewBuildingRiskLevel(
                property.getNewBuildingRiskLevel());

        DiagnosisScoreResultDTO score =
                diagnosisScoreService
                        .calculate(scoreRequest);


        // 6. 항목별 판정 근거 추가
        enrichItems(
                score.getItems(),
                building,
                price,
                rent,
                financial,
                property
        );


        // 7. 최종 응답 구성
        DiagnosisResultDTO result =
                new DiagnosisResultDTO();

        result.setAnalyzedAt(
                LocalDateTime.now(KOREA_ZONE));

        result.setRuleVersion(RULE_VERSION);


     // 진단 대상 정보
        result.setAddress(
                request.getRoadAddr());

        result.setAddressJibun(
                request.getJibunAddr());

        result.setBdMgtSn(
                request.getBdMgtSn());

        result.setPnu(
                building.getPnu());

        result.setBuildingId(
                building.getBuildingId());

        result.setUnitId(
                building.getUnitId());

        result.setBuildingName(
                building.getBuildingName());

        result.setDongName(
                building.getDongName());

        result.setHoName(
                building.getHoName());

        result.setHouseType(
                building.getHouseType());

        result.setHouseSubType(
                building.getHouseSubType());

        result.setExclusiveArea(
                building.getExclusiveArea());

        result.setAreaSource(
                request.getAreaSource());

        result.setBuildYear(
                building.getBuildYear());

        // 건축물대장 정보
        result.setPurposeNm(
                building.getPurposeNm());

        result.setApprovalDate(
                building.getApprovalDate());

        result.setIsViolation(
                building.getIsViolation());

        // 계약 정보
        result.setDeposit(
                request.getDeposit());

        result.setMonthlyRent(
                request.getMonthlyRent());

        result.setSeniorClaim(
                request.getSeniorClaim());


        // 추정 매매가격
        result.setEstimatedPrice(
                price.getEstimatedPrice());

        result.setEstimationMethod(
                price.getEstimationMethod());

        result.setEstimationConfidence(
                price.getConfidence());

        result.setEstimationSampleCount(
                price.getSampleCount());

        result.setEstimationStep(
                price.getEstimationStep());

        result.setEstimationMessage(
                price.getMessage());


        // 공시가격
        result.setOfficialPrice(
                building.getOfficialPrice());

        result.setOfficialBaseYear(
                building.getOfficialPriceYear());

        result.setOfficialBaseMonth(
                building.getOfficialPriceMonth());

        result.setOfficialPriceStatus(
                building.getOfficialPriceStatus());


        // 금전적 위험
        result.setJeonseRatio(
                financial.getJeonseRatio());

        result.setDebtRatio(
                financial.getDebtRatio());


        // 주변 전세 시세
        result.setNearbyDeposit(
                rent.getNearbyDeposit());

        result.setNearbySampleCount(
                rent.getNearbySampleCount());

        result.setNearbyRatio(
                rent.getMarketRatio());


        // 반환보증 참고 기준
        if (property.getGuaranteeLimit() != null) {

            result.setGuaranteeLimit(
                    property.getGuaranteeLimit()
                            .longValueExact());
        }

        result.setGuaranteeRatio(
                property.getGuaranteeRatio());


        // 종합 점수 및 위험등급
        result.setTotalScore(
                score.getTotalScore());

        result.setMaxScore(
                score.getMaxScore());

        result.setEvaluatedScore(
                score.getEvaluatedScore());

        result.setUnknownScore(
                score.getUnknownScore());

        result.setTotalDeduction(
                score.getTotalDeduction());

        result.setBaseRiskLevel(
                score.getBaseRiskLevel());

        result.setRiskLevel(
                score.getRiskLevel());

        result.setRiskAdjusted(
                score.getRiskAdjusted());

        result.setDataCoverage(
                score.getDataCoverage());

        result.setItems(
                score.getItems());

        result.setAdjustmentReasons(
                score.getAdjustmentReasons());


        // 추가 경고 생성
        List<String> warnings =
                new ArrayList<>(score.getWarnings());

        if ("LOW".equals(price.getConfidence())) {

            warnings.add(
                    "추정 매매가격의 신뢰도가 낮습니다. "
                    + "실제 매매 시세를 추가로 확인해 주세요.");
        }

        if (building.getOfficialPrice() == null) {

            warnings.add(
                    "해당 호실의 공시가격을 "
                    + "확인하지 못했습니다.");
        }

        warnings.add(
                "본 진단은 참고용이며 "
                + "실제 보증금 반환을 보장하지 않습니다.");
        
        if ("USER_INPUT".equals(request.getAreaSource())) {

            warnings.add(
                    "사용자가 직접 입력한 주택 정보를 "
                    + "기반으로 진단했습니다.");

            warnings.add(
                    "건축물대장을 직접 열람하여 "
                    + "전용면적, 주택 용도 및 "
                    + "사용승인일을 확인해 주세요.");
        }

        result.setWarnings(warnings);

        return result;
    }


    // =====================================
    // 항목별 판정 근거 구성
    // =====================================

    private void enrichItems(
            List<DiagnosisScoreItemDTO> items,
            BuildingPriceEstimateResultDTO building,
            PriceEstimateResultDTO price,
            RentCompareResultDTO rent,
            FinancialRiskResultDTO financial,
            PropertyRiskResultDTO property) {

        for (DiagnosisScoreItemDTO item : items) {

            Map<String, Object> evidence =
                    new LinkedHashMap<>();

            switch (item.getItemCode()) {

                case "JEONSE_RATIO":

                    item.setMeasuredValue(
                            formatPercent(
                                    financial.getJeonseRatio()));

                    item.setDescription(
                            financial.getJeonseMessage());

                    item.setRecommendation(
                            "실제 매매가격과 전세보증금을 "
                            + "비교하여 확인하세요.");

                    evidence.put(
                            "estimatedPrice",
                            price.getEstimatedPrice());

                    evidence.put(
                            "deposit",
                            financial.getDeposit());

                    evidence.put(
                            "jeonseRatio",
                            financial.getJeonseRatio());

                    break;


                case "DEBT_RATIO":

                    item.setMeasuredValue(
                            formatPercent(
                                    financial.getDebtRatio()));

                    item.setDescription(
                            financial.getDebtMessage());

                    item.setRecommendation(
                            "등기부등본과 선순위 임차보증금 "
                            + "등을 확인하세요.");

                    evidence.put(
                            "seniorClaim",
                            financial.getSeniorDebt());

                    evidence.put(
                            "totalDebt",
                            financial.getTotalDebt());

                    evidence.put(
                            "debtRatio",
                            financial.getDebtRatio());

                    break;


                case "MARKET_COMPARE":

                    item.setMeasuredValue(
                            formatPercent(
                                    rent.getMarketRatio()));

                    item.setDescription(
                            rent.getMessage());

                    item.setRecommendation(
                            "주변 유사 주택의 전세 실거래가를 "
                            + "추가로 확인하세요.");

                    evidence.put(
                            "nearbyDeposit",
                            rent.getNearbyDeposit());

                    evidence.put(
                            "sampleCount",
                            rent.getNearbySampleCount());

                    evidence.put(
                            "marketRatio",
                            rent.getMarketRatio());

                    break;


                case "BUILDING_PURPOSE":

                    item.setMeasuredValue(
                            property.getPurposeNm() == null
                                    ? "미확인"
                                    : property.getPurposeNm());

                    item.setDescription(
                            property.getPurposeMessage());

                    item.setRecommendation(
                            "건축물대장 전유부에서 "
                            + "호실 용도를 확인하세요.");

                    evidence.put(
                            "purposeCd",
                            property.getPurposeCd());

                    evidence.put(
                            "purposeNm",
                            property.getPurposeNm());

                    break;


                case "VIOLATION":

                    item.setMeasuredValue(
                            property.getIsViolation() == null
                                    ? "미확인"
                                    : property.getIsViolation()
                                            ? "위반건축물"
                                            : "위반 없음");

                    item.setDescription(
                            property.getViolationMessage());

                    item.setRecommendation(
                            "최신 건축물대장에서 "
                            + "위반건축물 여부를 확인하세요.");

                    evidence.put(
                            "isViolation",
                            property.getIsViolation());

                    break;


                case "HUG_LIMIT":

                    item.setMeasuredValue(
                            formatPercent(
                                    property.getGuaranteeRatio()));

                    item.setDescription(
                            property.getGuaranteeMessage());

                    item.setRecommendation(
                            "보증기관을 통해 실제 반환보증 "
                            + "가입 가능 여부를 확인하세요.");

                    evidence.put(
                            "officialPrice",
                            property.getOfficialPrice());

                    evidence.put(
                            "guaranteeLimit",
                            property.getGuaranteeLimit());

                    evidence.put(
                            "guaranteeRatio",
                            property.getGuaranteeRatio());

                    break;


                case "NEW_BUILDING":

                    item.setMeasuredValue(
                            property.getIsNewBuilding() == null
                                    ? "미확인"
                                    : property.getIsNewBuilding()
                                            ? "신축"
                                            : "신축 아님");

                    item.setDescription(
                            property.getNewBuildingMessage());

                    item.setRecommendation(
                            "사용승인일과 실제 거래 사례를 "
                            + "확인하세요.");

                    evidence.put(
                            "approvalDate",
                            building.getApprovalDate());

                    evidence.put(
                            "isNewBuilding",
                            property.getIsNewBuilding());

                    evidence.put(
                            "confidence",
                            price.getConfidence());

                    evidence.put(
                            "sampleCount",
                            price.getSampleCount());

                    break;

                default:
                    break;
            }

            item.setEvidence(evidence);
        }
    }


    // =====================================
    // 비율 표시
    // =====================================

    private String formatPercent(BigDecimal value) {

        if (value == null) {
            return "미확인";
        }

        return value.stripTrailingZeros()
                    .toPlainString() + "%";
    }


    // =====================================
    // 요청값 검증
    // =====================================

 // 요청값 검증
    private void validateRequest(
            DiagnosisRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "진단 요청 정보가 없습니다.");
        }

        if (request.getPnu() == null
                || !request.getPnu().matches("\\d{19}")) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바른 PNU가 필요합니다.");
        }

        if (request.getRoadAddr() == null
                || request.getRoadAddr().isBlank()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "도로명주소가 필요합니다.");
        }

        String areaSource = request.getAreaSource();

        if (!"BUILDING_REGISTER".equals(areaSource)
                && !"USER_INPUT".equals(areaSource)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 면적 정보 출처입니다.");
        }

        // 건축물대장 기반 진단
        if ("BUILDING_REGISTER".equals(areaSource)) {

            if (request.getBuildingId() == null
                    || request.getBuildingId() <= 0
                    || request.getUnitId() == null
                    || request.getUnitId() <= 0) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "건물과 호실을 선택해 주세요.");
            }

        } else {

            // 직접 입력 진단
            if (request.getBuildingId() != null
                    || request.getUnitId() != null) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "직접 입력 방식에서는 건물 및 "
                        + "호실 ID를 지정할 수 없습니다.");
            }

            if (request.getBuildingName() == null
                    || request.getBuildingName().isBlank()) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "건물명을 입력해 주세요.");
            }

            Integer buildYear = request.getBuildYear();

            int currentYear =
                    java.time.LocalDate.now(KOREA_ZONE)
                            .getYear();

            if (buildYear != null
                    && (buildYear < 1800
                        || buildYear > currentYear)) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "올바르지 않은 건축년도입니다.");
            }
        }

        if (request.getHoName() == null
                || request.getHoName().isBlank()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "호실 정보가 필요합니다.");
        }

        if (!"APT".equals(request.getHouseType())
                && !"ROW_HOUSE".equals(
                        request.getHouseType())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "지원하지 않는 주택 유형입니다.");
        }

        if (request.getExclusiveArea() == null
                || request.getExclusiveArea().signum() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전용면적은 양수여야 합니다.");
        }

        if (request.getDeposit() == null
                || request.getDeposit() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "보증금은 양수여야 합니다.");
        }

        if (request.getMonthlyRent() == null
                || request.getMonthlyRent() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "월세는 0 이상이어야 합니다.");
        }

        if (request.getMonthlyRent() > 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재는 전세 계약만 지원합니다.");
        }

        if (request.getSeniorClaim() != null
                && request.getSeniorClaim() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선순위채권은 0 이상이어야 합니다.");
        }
    }


    // =====================================
    // 요청 정보와 실제 건축물 정보 비교
    // =====================================

    private void validateBuilding(
            DiagnosisRequestDTO request,
            BuildingPriceEstimateResultDTO building) {

        if (!Objects.equals(
                request.getPnu(),
                building.getPnu())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선택한 건물의 PNU가 일치하지 않습니다.");
        }

        if (!Objects.equals(
                normalizeIdentifier(request.getHoName(), "호"),
                normalizeIdentifier(building.getHoName(), "호"))) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선택한 호실 정보가 일치하지 않습니다.");
        }

        if (!Objects.equals(
                normalizeIdentifier(request.getDongName(), "동"),
                normalizeIdentifier(building.getDongName(), "동"))) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "선택한 동 정보가 일치하지 않습니다.");
        }
    }


    private String normalizeIdentifier(
            String value,
            String suffix) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized =
                value.replaceAll("\\s+", "");

        if (normalized.endsWith(suffix)) {

            normalized = normalized.substring(
                    0,
                    normalized.length() - suffix.length());
        }

        if (normalized.isBlank()) {
            return null;
        }

        if (normalized.matches("\\d+")) {

            normalized = normalized.replaceFirst(
                    "^0+(?!$)", "");
        }

        return normalized;
    }
    
 // 직접 입력 기반 건물 정보 및 매매가격 추정
    private BuildingPriceEstimateResultDTO estimateManualBuilding(
            DiagnosisRequestDTO request) {

        String pnu = request.getPnu();

        String fullCd = pnu.substring(0, 10);

        String landType = pnu.substring(10, 11);

        String jibunMain = pnu.substring(11, 15);

        String jibunSub = pnu.substring(15, 19);

        PriceEstimateRequestDTO priceRequest =
                new PriceEstimateRequestDTO();

        priceRequest.setFullCd(fullCd);

        priceRequest.setHouseType(
                request.getHouseType());

        priceRequest.setLandType(landType);

        priceRequest.setJibunMain(jibunMain);

        priceRequest.setJibunSub(jibunSub);

        priceRequest.setBuildingName(
                request.getBuildingName());

        priceRequest.setAptSeq(null);

        priceRequest.setExclusiveArea(
                request.getExclusiveArea());

        priceRequest.setBuildYear(
                request.getBuildYear());

        // 정확한 호실 매칭이 불가능하므로 미확인
        priceRequest.setOfficialPrice(null);

        PriceEstimateResultDTO price =
                priceEstimateService.estimatePrice(
                        priceRequest);

        BuildingPriceEstimateResultDTO result =
                new BuildingPriceEstimateResultDTO();

        result.setPnu(pnu);

        result.setFullCd(fullCd);

        result.setBuildingId(null);

        result.setUnitId(null);

        result.setBuildingName(
                request.getBuildingName());

        result.setDongName(
                request.getDongName());

        result.setHoName(
                request.getHoName());

        result.setHouseType(
                request.getHouseType());

        result.setHouseSubType(null);

        result.setExclusiveArea(
                request.getExclusiveArea());

        result.setBuildYear(
                request.getBuildYear());

        // 확인되지 않은 건축물대장 정보
        result.setPurposeCd(null);

        result.setPurposeNm(null);

        result.setIsViolation(null);

        result.setApprovalDate(null);

        // 확인되지 않은 공시가격 정보
        result.setOfficialPrice(null);

        result.setOfficialPriceYear(null);

        result.setOfficialPriceMonth(null);

        result.setOfficialPriceStatus(
                "INSUFFICIENT_DATA");

        result.setPriceEstimate(price);

        return result;
    }
}