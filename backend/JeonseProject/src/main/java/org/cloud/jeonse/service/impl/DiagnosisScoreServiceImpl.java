package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.cloud.jeonse.dto.DiagnosisScoreItemDTO;
import org.cloud.jeonse.dto.DiagnosisScoreRequestDTO;
import org.cloud.jeonse.dto.DiagnosisScoreResultDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.DiagnosisScoreService;

import org.springframework.stereotype.Service;

@Service
public class DiagnosisScoreServiceImpl
        implements DiagnosisScoreService {

    private static final int MAX_SCORE = 100;

    private static final int MIN_COVERAGE = 70;

    private static final Set<String> VALID_LEVELS =
            Set.of(
                    "SAFE",
                    "CAUTION",
                    "DANGER",
                    "UNKNOWN"
            );


    // =====================================
    // 종합 진단 점수 계산
    // =====================================

    @Override
    public DiagnosisScoreResultDTO calculate(
            DiagnosisScoreRequestDTO request) {

        validateRequest(request);

        DiagnosisScoreResultDTO result =
                new DiagnosisScoreResultDTO();

        List<DiagnosisScoreItemDTO> items =
                createItems(request);

        int evaluatedScore = 0;
        int totalDeduction = 0;

        int evaluatedItemCount = 0;
        int unknownItemCount = 0;


        // 1. 확인 배점 및 감점 합산
        for (DiagnosisScoreItemDTO item : items) {

            if ("UNKNOWN".equals(item.getRiskLevel())) {

                unknownItemCount++;

                continue;
            }

            evaluatedScore += item.getMaxScore();

            totalDeduction += item.getScore();

            evaluatedItemCount++;
        }


        // 2. 기본 결과 저장
        result.setMaxScore(MAX_SCORE);

        result.setEvaluatedScore(evaluatedScore);

        result.setUnknownScore(
                MAX_SCORE - evaluatedScore);

        result.setTotalDeduction(totalDeduction);

        result.setTotalItemCount(items.size());

        result.setEvaluatedItemCount(
                evaluatedItemCount);

        result.setUnknownItemCount(
                unknownItemCount);

        result.setItems(items);


        // 3. 데이터 확인율 계산
        BigDecimal dataCoverage =
                BigDecimal.valueOf(evaluatedScore)
                          .multiply(
                                  BigDecimal.valueOf(100))
                          .divide(
                                  BigDecimal.valueOf(MAX_SCORE),
                                  2,
                                  RoundingMode.HALF_UP
                          );

        result.setDataCoverage(dataCoverage);


        // 4. 종합 점수 및 기본 등급 계산
        String baseRiskLevel;

        if (evaluatedScore == 0) {

            result.setTotalScore(null);

            baseRiskLevel = "UNKNOWN";

        } else {

            int earnedScore =
                    evaluatedScore - totalDeduction;

            BigDecimal totalScore =
                    BigDecimal.valueOf(earnedScore)
                              .multiply(
                                      BigDecimal.valueOf(100))
                              .divide(
                                      BigDecimal.valueOf(
                                              evaluatedScore),
                                      2,
                                      RoundingMode.HALF_UP
                              );

            result.setTotalScore(totalScore);

            // 반올림 전 비율을 기준으로 등급 판정
            baseRiskLevel = calculateBaseRiskLevel(
                    earnedScore,
                    evaluatedScore
            );
        }

        result.setBaseRiskLevel(baseRiskLevel);


        // 5. 주요 경고 생성
        List<String> warnings =
                createWarnings(request, dataCoverage);

        result.setWarnings(warnings);


        // 6. 최종 위험등급 보정
        List<String> adjustmentReasons =
                new ArrayList<>();

        String finalRiskLevel =
                adjustRiskLevel(
                        request,
                        baseRiskLevel,
                        dataCoverage,
                        adjustmentReasons
                );

        result.setRiskLevel(finalRiskLevel);

        result.setRiskAdjusted(
                !baseRiskLevel.equals(finalRiskLevel));

        result.setAdjustmentReasons(
                adjustmentReasons);


        return result;
    }


    // =====================================
    // 7개 진단 항목 생성
    // =====================================

    private List<DiagnosisScoreItemDTO> createItems(
            DiagnosisScoreRequestDTO request) {

        List<DiagnosisScoreItemDTO> items =
                new ArrayList<>();


        // 1. 전세가율 (20점)
        items.add(createItem(
                "JEONSE_RATIO",
                "전세가율",
                request.getJeonseRiskLevel(),
                20,
                10,
                20,
                1
        ));


        // 2. 선순위채권 포함 위험 (25점)
        items.add(createItem(
                "DEBT_RATIO",
                "선순위채권 포함 위험",
                request.getDebtRiskLevel(),
                25,
                10,
                25,
                2
        ));


        // 3. 주변 전세 시세 비교 (15점)
        items.add(createItem(
                "MARKET_COMPARE",
                "주변 전세 시세 비교",
                request.getMarketRiskLevel(),
                15,
                7,
                15,
                3
        ));


        // 4. 호실 주거용 여부 (10점)
        items.add(createItem(
                "BUILDING_PURPOSE",
                "호실 주거용 여부",
                request.getPurposeRiskLevel(),
                10,
                null,
                10,
                4
        ));


        // 5. 위반건축물 여부 (10점)
        items.add(createItem(
                "VIOLATION",
                "위반건축물 여부",
                request.getViolationRiskLevel(),
                10,
                null,
                10,
                5
        ));


        // 6. 반환보증 참고 기준 (15점)
        items.add(createItem(
                "HUG_LIMIT",
                "반환보증 참고 기준",
                request.getGuaranteeRiskLevel(),
                15,
                7,
                15,
                6
        ));


        // 7. 신축 건물 시세 불확실성 (5점)
        items.add(createItem(
                "NEW_BUILDING",
                "신축 건물 시세 불확실성",
                request.getNewBuildingRiskLevel(),
                5,
                5,
                null,
                7
        ));

        return items;
    }


    // =====================================
    // 개별 항목 감점 계산
    // =====================================

    private DiagnosisScoreItemDTO createItem(
            String itemCode,
            String itemName,
            String riskLevel,
            int maxScore,
            Integer cautionDeduction,
            Integer dangerDeduction,
            int sortOrder) {

        DiagnosisScoreItemDTO item =
                new DiagnosisScoreItemDTO();

        item.setItemCode(itemCode);
        item.setItemName(itemName);
        item.setRiskLevel(riskLevel);
        item.setMaxScore(maxScore);
        item.setSortOrder(sortOrder);

        Integer deduction;

        switch (riskLevel) {

            case "SAFE":
                deduction = 0;
                break;

            case "CAUTION":

                if (cautionDeduction == null) {

                    throw new BusinessException(
                            ErrorCode.INVALID_INPUT,
                            itemName
                            + " 항목은 CAUTION을 "
                            + "지원하지 않습니다."
                    );
                }

                deduction = cautionDeduction;
                break;

            case "DANGER":

                if (dangerDeduction == null) {

                    throw new BusinessException(
                            ErrorCode.INVALID_INPUT,
                            itemName
                            + " 항목은 DANGER를 "
                            + "지원하지 않습니다."
                    );
                }

                deduction = dangerDeduction;
                break;

            case "UNKNOWN":
                deduction = null;
                break;

            default:

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "지원하지 않는 위험등급입니다."
                );
        }

        item.setScore(deduction);

        return item;
    }


    // =====================================
    // 점수 기준 위험등급 계산
    // =====================================

    private String calculateBaseRiskLevel(
            int earnedScore,
            int evaluatedScore) {

        // 반올림 오차 방지를 위한 정수 비교
        int scaledScore = earnedScore * 100;

        if (scaledScore >= evaluatedScore * 80) {

            return "SAFE";
        }

        if (scaledScore >= evaluatedScore * 60) {

            return "CAUTION";
        }

        return "DANGER";
    }


    // =====================================
    // 최종 위험등급 보정
    // =====================================

    private String adjustRiskLevel(
            DiagnosisScoreRequestDTO request,
            String baseRiskLevel,
            BigDecimal dataCoverage,
            List<String> reasons) {


        // ---------------------------------
        // 우선순위 1: 중대한 위험 요소
        // ---------------------------------

        if ("DANGER".equals(
                request.getDebtRiskLevel())) {

            reasons.add(
                    "채권비율이 80%를 초과합니다.");
        }

        if ("DANGER".equals(
                request.getPurposeRiskLevel())) {

            reasons.add(
                    "비주거용 호실로 확인되었습니다.");
        }

        if ("DANGER".equals(
                request.getViolationRiskLevel())) {

            reasons.add(
                    "위반건축물로 확인되었습니다.");
        }

        if (!reasons.isEmpty()) {

            return "DANGER";
        }


        // ---------------------------------
        // 우선순위 2: 핵심 정보 부족
        // ---------------------------------

        if ("UNKNOWN".equals(
                request.getJeonseRiskLevel())) {

            reasons.add(
                    "추정 매매가격을 확인할 수 없습니다.");
        }

        if ("UNKNOWN".equals(
                request.getDebtRiskLevel())) {

            reasons.add(
                    "추정 매매가격 또는 선순위채권 "
                    + "정보가 부족합니다.");
        }

        if (dataCoverage.compareTo(
                BigDecimal.valueOf(MIN_COVERAGE)) < 0) {

            reasons.add(
                    "데이터 확인율이 70% 미만입니다.");
        }

        if (!reasons.isEmpty()) {

            return "UNKNOWN";
        }


        // ---------------------------------
        // 우선순위 3: 최소 CAUTION
        // ---------------------------------

        if ("UNKNOWN".equals(
                request.getPurposeRiskLevel())) {

            reasons.add(
                    "호실의 주거용 여부를 "
                    + "확인하지 못했습니다.");
        }

        if ("UNKNOWN".equals(
                request.getViolationRiskLevel())) {

            reasons.add(
                    "위반건축물 여부를 "
                    + "확인하지 못했습니다.");
        }

        if ("DANGER".equals(
                request.getJeonseRiskLevel())) {

            reasons.add(
                    "전세가율이 80%를 초과합니다.");
        }

        if ("DANGER".equals(
                request.getGuaranteeRiskLevel())) {

            reasons.add(
                    "보증금이 반환보증 참고한도를 "
                    + "초과합니다.");
        }

        if (!reasons.isEmpty()
                && "SAFE".equals(baseRiskLevel)) {

            return "CAUTION";
        }


        // ---------------------------------
        // 우선순위 4: 기본 점수 등급 유지
        // ---------------------------------

        return baseRiskLevel;
    }


    // =====================================
    // 주요 경고 생성
    // =====================================

    private List<String> createWarnings(
            DiagnosisScoreRequestDTO request,
            BigDecimal dataCoverage) {

        List<String> warnings =
                new ArrayList<>();

        if ("DANGER".equals(
                request.getJeonseRiskLevel())) {

            warnings.add(
                    "전세가율이 높아 보증금 회수에 "
                    + "위험이 발생할 수 있습니다."
            );
        }

        if ("DANGER".equals(
                request.getDebtRiskLevel())) {

            warnings.add(
                    "선순위채권과 보증금의 합계가 "
                    + "추정 매매가격 대비 높습니다."
            );
        }

        if ("DANGER".equals(
                request.getMarketRiskLevel())) {

            warnings.add(
                    "주변 유사 주택 대비 "
                    + "전세보증금이 높습니다."
            );
        }

        if ("DANGER".equals(
                request.getPurposeRiskLevel())) {

            warnings.add(
                    "건축물대장상 비주거용 호실입니다."
            );

        } else if ("UNKNOWN".equals(
                request.getPurposeRiskLevel())) {

            warnings.add(
                    "건축물대장 전유부의 "
                    + "호실 용도를 확인해 주세요."
            );
        }

        if ("DANGER".equals(
                request.getViolationRiskLevel())) {

            warnings.add(
                    "위반건축물로 확인되었습니다."
            );

        } else if ("UNKNOWN".equals(
                request.getViolationRiskLevel())) {

            warnings.add(
                    "위반건축물 여부를 "
                    + "직접 확인해야 합니다."
            );
        }

        if ("DANGER".equals(
                request.getGuaranteeRiskLevel())) {

            warnings.add(
                    "반환보증 참고한도를 초과합니다. "
                    + "실제 가입 조건을 확인해 주세요."
            );
        }

        if ("CAUTION".equals(
                request.getNewBuildingRiskLevel())) {

            warnings.add(
                    "신축 건물의 시세 추정에 "
                    + "불확실성이 존재합니다."
            );
        }

        if ("UNKNOWN".equals(
                request.getDebtRiskLevel())) {

            warnings.add(
                    "등기부등본 및 선순위채권 "
                    + "정보를 확인해 주세요."
            );
        }

        if (dataCoverage.compareTo(
                BigDecimal.valueOf(MIN_COVERAGE)) < 0) {

            warnings.add(
                    "확인된 데이터가 부족하여 "
                    + "진단 결과에 한계가 있습니다."
            );
        }

        return warnings;
    }


    // =====================================
    // 입력값 검증
    // =====================================

    private void validateRequest(
            DiagnosisScoreRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "진단 요청 정보가 없습니다."
            );
        }

        validateRiskLevel(
                request.getJeonseRiskLevel(),
                "전세가율");

        validateRiskLevel(
                request.getDebtRiskLevel(),
                "선순위채권 포함 위험");

        validateRiskLevel(
                request.getMarketRiskLevel(),
                "주변 전세 시세 비교");

        validateRiskLevel(
                request.getPurposeRiskLevel(),
                "호실 주거용 여부");

        validateRiskLevel(
                request.getViolationRiskLevel(),
                "위반건축물 여부");

        validateRiskLevel(
                request.getGuaranteeRiskLevel(),
                "반환보증 참고 기준");

        validateRiskLevel(
                request.getNewBuildingRiskLevel(),
                "신축 건물 시세 불확실성");
    }


    private void validateRiskLevel(
            String riskLevel,
            String itemName) {

        if (riskLevel == null
                || !VALID_LEVELS.contains(riskLevel)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    itemName
                    + " 항목의 위험등급이 "
                    + "올바르지 않습니다."
            );
        }
    }
}