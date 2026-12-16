package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

import org.cloud.jeonse.dto.PropertyRiskRequestDTO;
import org.cloud.jeonse.dto.PropertyRiskResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.PropertyRiskService;

import org.springframework.stereotype.Service;

@Service
public class PropertyRiskServiceImpl
        implements PropertyRiskService {

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    private static final BigDecimal GUARANTEE_RATE =
            new BigDecimal("1.26");

    private static final BigDecimal HUNDRED =
            BigDecimal.valueOf(100);

    private static final int MIN_SAMPLE_COUNT = 3;

    // 지원하는 주거용 호실 코드
    private static final Set<String> RESIDENTIAL_CODES =
            Set.of("02001", "02002", "02003");


    // =====================================
    // 전체 건축물 관련 위험도 판정
    // =====================================

    @Override
    public PropertyRiskResultDTO calculate(
            PropertyRiskRequestDTO request) {

        validateRequest(request);

        PropertyRiskResultDTO result =
                new PropertyRiskResultDTO();

        result.setPurposeCd(request.getPurposeCd());
        result.setPurposeNm(request.getPurposeNm());

        result.setIsViolation(request.getIsViolation());

        result.setOfficialPrice(request.getOfficialPrice());


        // 1. 호실 주거용 여부
        calculatePurposeRisk(request, result);

        // 2. 위반건축물 여부
        calculateViolationRisk(request, result);

        // 3. 반환보증 참고 기준
        calculateGuaranteeRisk(request, result);

        // 4. 신축 건물 시세 불확실성
        calculateNewBuildingRisk(request, result);


        return result;
    }


    // =====================================
    // 1. 호실 주거용 여부
    // =====================================

    private void calculatePurposeRisk(
            PropertyRiskRequestDTO request,
            PropertyRiskResultDTO result) {

        String purposeCd = request.getPurposeCd();

        if (purposeCd == null
                || purposeCd.isBlank()) {

            result.setPurposeRiskLevel("UNKNOWN");

            result.setPurposeMessage(
                    "호실의 용도 정보를 확인하지 못했습니다. "
                    + "건축물대장 전유부를 확인해 주세요."
            );

            return;
        }

        purposeCd = purposeCd.trim();

        // 아파트, 연립주택, 다세대주택
        if (RESIDENTIAL_CODES.contains(purposeCd)) {

            result.setPurposeRiskLevel("SAFE");

            result.setPurposeMessage(
                    "건축물대장상 지원 대상 "
                    + "주거용 호실에 해당합니다."
            );

            return;
        }


        // 제1종 및 제2종 근린생활시설
        if (purposeCd.matches("0[34][0-9]{3}")) {

            result.setPurposeRiskLevel("DANGER");

            result.setPurposeMessage(
                    "건축물대장상 근린생활시설에 해당합니다. "
                    + "주거용 계약 가능 여부를 확인해 주세요."
            );

            return;
        }


        // 기타 용도 또는 지원 범위 외 코드
        result.setPurposeRiskLevel("UNKNOWN");

        result.setPurposeMessage(
                "지원 범위 외 용도이거나 "
                + "호실의 주거용 여부를 확인하기 어렵습니다."
        );
    }


    // =====================================
    // 2. 위반건축물 여부
    // =====================================

    private void calculateViolationRisk(
            PropertyRiskRequestDTO request,
            PropertyRiskResultDTO result) {

        Boolean isViolation = request.getIsViolation();

        if (isViolation == null) {

            result.setViolationRiskLevel("UNKNOWN");

            result.setViolationMessage(
                    "외부 API에서 위반건축물 여부를 "
                    + "확인하지 못했습니다. "
                    + "건축물대장을 직접 열람해 주세요."
            );

            return;
        }

        if (isViolation) {

            result.setViolationRiskLevel("DANGER");

            result.setViolationMessage(
                    "위반건축물에 해당합니다. "
                    + "계약 전 위반 내용 및 "
                    + "관련 제한 사항을 확인해 주세요."
            );

            return;
        }

        result.setViolationRiskLevel("SAFE");

        result.setViolationMessage(
                "제공된 정보상 위반건축물에 "
                + "해당하지 않습니다."
        );
    }


    // =====================================
    // 3. 반환보증 참고 기준
    // =====================================

    private void calculateGuaranteeRisk(
            PropertyRiskRequestDTO request,
            PropertyRiskResultDTO result) {

        Long officialPrice = request.getOfficialPrice();

        if (officialPrice == null) {

            result.setGuaranteeRiskLevel("UNKNOWN");

            result.setGuaranteeMessage(
                    "공시가격 정보가 없어 "
                    + "반환보증 참고한도를 계산할 수 없습니다."
            );

            return;
        }

        BigDecimal price =
                BigDecimal.valueOf(officialPrice);

        BigDecimal deposit =
                BigDecimal.valueOf(request.getDeposit());

        BigDecimal guaranteeLimit =
                price.multiply(GUARANTEE_RATE)
                     .setScale(0, RoundingMode.DOWN);

        BigDecimal guaranteeRatio =
                deposit.multiply(HUNDRED)
                       .divide(
                               guaranteeLimit,
                               2,
                               RoundingMode.HALF_UP
                       );

        result.setGuaranteeLimit(guaranteeLimit);
        result.setGuaranteeRatio(guaranteeRatio);

        // 참고한도의 90%
        BigDecimal safeLimit =
                guaranteeLimit.multiply(
                        new BigDecimal("0.90"));

        // 90% 이하
        if (deposit.compareTo(safeLimit) <= 0) {

            result.setGuaranteeRiskLevel("SAFE");

            result.setGuaranteeMessage(
                    "보증금이 반환보증 참고한도의 "
                    + "90% 이하입니다."
            );

        // 90% 초과 ~ 100% 이하
        } else if (deposit.compareTo(guaranteeLimit) <= 0) {

            result.setGuaranteeRiskLevel("CAUTION");

            result.setGuaranteeMessage(
                    "보증금이 반환보증 참고한도에 "
                    + "근접합니다. 실제 가입 조건을 "
                    + "확인해 주세요."
            );

        // 100% 초과
        } else {

            result.setGuaranteeRiskLevel("DANGER");

            result.setGuaranteeMessage(
                    "보증금이 반환보증 참고한도를 "
                    + "초과합니다. 보증기관의 가입 조건을 "
                    + "별도로 확인해 주세요."
            );
        }
    }


    // =====================================
    // 4. 신축 건물 시세 불확실성
    // =====================================

    private void calculateNewBuildingRisk(
            PropertyRiskRequestDTO request,
            PropertyRiskResultDTO result) {

        LocalDate approvalDate =
                request.getApprovalDate();

        if (approvalDate == null) {

            result.setNewBuildingRiskLevel("UNKNOWN");

            result.setNewBuildingMessage(
                    "사용승인일을 확인하지 못해 "
                    + "신축 여부를 판단할 수 없습니다."
            );

            return;
        }

        LocalDate today =
                LocalDate.now(KOREA_ZONE);


        // 사용승인일 기준 2년 미만
        boolean isNewBuilding =
                approvalDate.plusYears(2)
                            .isAfter(today);

        result.setIsNewBuilding(isNewBuilding);


        // 2년 이상 경과
        if (!isNewBuilding) {

            result.setNewBuildingRiskLevel("SAFE");

            result.setNewBuildingMessage(
                    "사용승인일 기준 "
                    + "2년 이상 경과한 건물입니다."
            );

            return;
        }


        // 신축 건물의 시세 표본 확인
        Integer sampleCount =
                request.getEstimationSampleCount();

        String confidence =
                request.getEstimationConfidence();


        if (sampleCount == null
                || confidence == null
                || confidence.isBlank()) {

            result.setNewBuildingRiskLevel("UNKNOWN");

            result.setNewBuildingMessage(
                    "신축 건물의 시세 추정 표본 및 "
                    + "신뢰도를 확인할 수 없습니다."
            );

            return;
        }


        boolean sufficientSamples =
                sampleCount >= MIN_SAMPLE_COUNT;

        boolean sufficientConfidence =
                "HIGH".equals(confidence)
                || "MEDIUM".equals(confidence);


        if (sufficientSamples
                && sufficientConfidence) {

            result.setNewBuildingRiskLevel("SAFE");

            result.setNewBuildingMessage(
                    "신축 건물이지만 시세 추정에 필요한 "
                    + "표본과 신뢰도가 확보되었습니다."
            );

            return;
        }


        result.setNewBuildingRiskLevel("CAUTION");

        result.setNewBuildingMessage(
                "사용승인일 기준 2년 미만이며 "
                + "시세 표본 또는 추정 신뢰도가 부족합니다. "
                + "매매가격 추정의 불확실성에 주의해 주세요."
        );
    }


    // =====================================
    // 입력값 검증
    // =====================================

    private void validateRequest(
            PropertyRiskRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "진단 요청 정보가 없습니다."
            );
        }

        if (request.getDeposit() == null
                || request.getDeposit() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "전세보증금은 0원보다 커야 합니다."
            );
        }

        if (request.getOfficialPrice() != null
                && request.getOfficialPrice() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "공시가격은 0원보다 커야 합니다."
            );
        }

        if (request.getEstimationSampleCount() != null
                && request.getEstimationSampleCount() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "시세 표본 수는 음수일 수 없습니다."
            );
        }

        if (request.getApprovalDate() != null
                && request.getApprovalDate().isAfter(
                        LocalDate.now(KOREA_ZONE))) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "사용승인일은 미래 날짜일 수 없습니다."
            );
        }
    }
}