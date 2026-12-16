package org.cloud.jeonse.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.cloud.jeonse.dto.DiagnosisDTO;
import org.cloud.jeonse.dto.DiagnosisItemDTO;
import org.cloud.jeonse.dto.DiagnosisResultDTO;
import org.cloud.jeonse.dto.DiagnosisSaveResultDTO;
import org.cloud.jeonse.dto.DiagnosisScoreItemDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.DiagnosisMapper;
import org.cloud.jeonse.mapper.LegalDongMapper;

import org.cloud.jeonse.service.DiagnosisHistoryService;
import org.cloud.jeonse.service.DiagnosisTokenService;

import org.cloud.jeonse.util.AddressUtil;
import org.cloud.jeonse.util.AnalysisTokenUtil;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.cloud.jeonse.dto.DiagnosisHistoryListDTO;
import org.cloud.jeonse.dto.DiagnosisHistoryPageDTO;
import org.cloud.jeonse.dto.DiagnosisHistoryDetailDTO;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosisHistoryServiceImpl
        implements DiagnosisHistoryService {

    private final DiagnosisMapper diagnosisMapper;

    private final LegalDongMapper legalDongMapper;

    private final DiagnosisTokenService diagnosisTokenService;

    private final ObjectMapper objectMapper;
    
 // =====================================
 // 진단 DB DTO → 목록 응답 DTO 변환
 // =====================================

 private DiagnosisHistoryListDTO convertHistoryList(
         DiagnosisDTO source) {

     DiagnosisHistoryListDTO result =
             new DiagnosisHistoryListDTO();

     result.setDiagnosisId(
             source.getDiagnosisId());

     result.setAddress(
             source.getAddressRoad());

     result.setBuildingName(
             source.getBuildingNm());

     result.setDongName(
             source.getBuildingDong());

     result.setHoName(
             source.getUnitHo());

     result.setHouseType(
             source.getHouseType());

     result.setHouseSubType(
             source.getHouseSubType());

     result.setExclusiveArea(
             source.getExcluUseAr());

     result.setDeposit(
             source.getDeposit());

     result.setEstimatedPrice(
             source.getEstimatedSalePrice());

     result.setTotalScore(
             source.getTotalScore());

     result.setMaxScore(
             source.getMaxScore());

     result.setRiskLevel(
             source.getRiskGrade());

     result.setDataCoverage(
             source.getDataCoverage());

     result.setAnalyzedAt(
             source.getAnalyzedAt());

     result.setCreatedAt(
             source.getCreatedAt());

     return result;
 }

//=====================================
//회원별 진단 이력 상세 조회
//=====================================

@Override
@Transactional(readOnly = true)
public DiagnosisHistoryDetailDTO getDiagnosisDetail(
      Long memberId,
      Long diagnosisId) {

  // 회원 정보 검증
  if (memberId == null || memberId <= 0) {

      throw new BusinessException(
              ErrorCode.INVALID_INPUT,
              "올바르지 않은 회원 정보입니다.");
  }

  // 진단 ID 검증
  if (diagnosisId == null || diagnosisId <= 0) {

      throw new BusinessException(
              ErrorCode.INVALID_INPUT,
              "올바르지 않은 진단 ID입니다.");
  }

  // 본인의 진단 이력만 조회
  DiagnosisDTO diagnosis =
          diagnosisMapper.findByIdAndMemberId(
                  diagnosisId,
                  memberId
          );

  if (diagnosis == null) {

      throw new BusinessException(
              ErrorCode.INVALID_INPUT,
              "조회할 수 없는 진단 결과입니다.");
  }

  // 진단 당시 상세 데이터 확인
  String evidenceJson =
          diagnosis.getEvidenceJson();

  if (evidenceJson == null
          || evidenceJson.isBlank()) {

      throw new IllegalStateException(
              "저장된 진단 상세 정보가 없습니다.");
  }

  DiagnosisResultDTO result;

  try {

      // JSON → 기존 진단 결과 DTO 복원
      result = objectMapper.readValue(
              evidenceJson,
              DiagnosisResultDTO.class
      );

  } catch (Exception e) {

      throw new IllegalStateException(
              "진단 상세 정보 복원에 실패했습니다.", e);
  }

  // 임시 진단 토큰은 반환하지 않음
  result.setAnalysisToken(null);

  DiagnosisHistoryDetailDTO response =
          new DiagnosisHistoryDetailDTO();

  response.setDiagnosisId(
          diagnosis.getDiagnosisId());

  response.setCreatedAt(
          diagnosis.getCreatedAt());

  response.setResult(result);

  return response;
}

    // =====================================
    // 진단 결과 저장
    // =====================================

    @Override
    @Transactional
    public DiagnosisSaveResultDTO saveDiagnosis(
            Long memberId,
            String ownerKey,
            String analysisToken) {

        // 1. 회원 정보 검증
        if (memberId == null || memberId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 회원 정보입니다.");
        }

     // 2. 토큰 및 소유자 검증
        DiagnosisResultDTO result =
                diagnosisTokenService.getResult(
                        analysisToken,
                        ownerKey,
                        memberId
                );

        // 3. 토큰 해싱
        String tokenHash =
                AnalysisTokenUtil.hash(analysisToken);

        // 4. 중복 저장 확인
        DiagnosisDTO existing =
                diagnosisMapper.findByTokenHash(tokenHash);

        if (existing != null) {

            // 다른 회원의 저장 이력 접근 방지
            if (!memberId.equals(existing.getMemberId())) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "저장할 수 없는 진단 결과입니다.");
            }

            // 이미 저장된 결과라면 기존 ID 반환
            return new DiagnosisSaveResultDTO(
                    existing.getDiagnosisId());
        }

        // 5. 항목별 진단 결과 검증
        List<DiagnosisScoreItemDTO> items =
                result.getItems();

        if (items == null || items.isEmpty()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "저장할 진단 항목이 없습니다.");
        }

        // 6. DB 저장용 DTO 변환
        DiagnosisDTO diagnosis =
                convertDiagnosis(
                        memberId, tokenHash, result);

        // 7. 종합 진단 결과 저장
        try {

            int inserted =
                    diagnosisMapper.insertDiagnosis(diagnosis);

            if (inserted != 1
                    || diagnosis.getDiagnosisId() == null) {

                throw new IllegalStateException(
                        "진단 결과 저장에 실패했습니다.");
            }

        } catch (DuplicateKeyException e) {

            // 동시 저장 요청으로 인한 중복 방지
            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "이미 저장되었거나 저장 중인 진단 결과입니다.");
        }

        Long diagnosisId =
                diagnosis.getDiagnosisId();

        // 8. 항목별 진단 결과 저장
        for (DiagnosisScoreItemDTO source : items) {

            DiagnosisItemDTO item =
                    convertItem(diagnosisId, source);

            int inserted =
                    diagnosisMapper.insertDiagnosisItem(item);

            if (inserted != 1) {

                throw new IllegalStateException(
                        "진단 항목 저장에 실패했습니다.");
            }
        }

        log.info(
                "진단 결과 저장 완료: diagnosisId={}, 항목={}건",
                diagnosisId,
                items.size()
        );

        // 9. 생성된 진단 ID 반환
        return new DiagnosisSaveResultDTO(diagnosisId);
    }


    // =====================================
    // 종합 진단 결과 → DB 저장 DTO 변환
    // =====================================

    private DiagnosisDTO convertDiagnosis(
            Long memberId,
            String tokenHash,
            DiagnosisResultDTO result) {

        DiagnosisDTO diagnosis = new DiagnosisDTO();

        String pnu = result.getPnu();

        AddressUtil.validatePnu(pnu);

        String fullCd =
                AddressUtil.getFullCdFromPnu(pnu);

        // 기본 식별 정보
        diagnosis.setMemberId(memberId);

        diagnosis.setAnalysisTokenHash(tokenHash);

        diagnosis.setBuildingId(
                result.getBuildingId());

        diagnosis.setBuildingUnitId(
                result.getUnitId());

        // 주소 정보
        diagnosis.setAddressRoad(
                result.getAddress());

        diagnosis.setAddressJibun(
                result.getAddressJibun());

        diagnosis.setBdMgtSn(
                result.getBdMgtSn());

        diagnosis.setPnu(pnu);

        diagnosis.setFullCd(fullCd);

        diagnosis.setSggCd(
                AddressUtil.getSggCd(fullCd));

        diagnosis.setUmdNm(
                legalDongMapper.findUmdNmByFullCd(fullCd));

        // PNU 토지구분: 일반 1, 산 2
        diagnosis.setLandType(
                pnu.substring(10, 11));

        diagnosis.setJibunMain(
                AddressUtil.getBunFromPnu(pnu));

        diagnosis.setJibunSub(
                AddressUtil.getJiFromPnu(pnu));

        // 주택 정보
        diagnosis.setBuildingNm(
                result.getBuildingName());

        diagnosis.setBuildingDong(
                result.getDongName());

        diagnosis.setUnitHo(
                result.getHoName());

        diagnosis.setHouseType(
                result.getHouseType());

        diagnosis.setHouseSubType(
                result.getHouseSubType());

        diagnosis.setExcluUseAr(
                result.getExclusiveArea());

        diagnosis.setAreaSource(
                result.getAreaSource());

        // 계약 정보
        diagnosis.setDeposit(
                result.getDeposit());

        diagnosis.setMonthlyRent(
                result.getMonthlyRent() == null
                        ? 0L : result.getMonthlyRent());

        diagnosis.setSeniorClaim(
                result.getSeniorClaim());

        // 추정 매매가격
        diagnosis.setEstimatedSalePrice(
                result.getEstimatedPrice());

        diagnosis.setEstimationMethod(
                defaultString(
                        result.getEstimationMethod(),
                        "NONE"));

        diagnosis.setEstimationSampleCount(
                defaultCount(
                        result.getEstimationSampleCount()));

        diagnosis.setEstimationConfidence(
                defaultString(
                        result.getEstimationConfidence(),
                        "UNKNOWN"));

        // 전세가율 및 채권비율
        diagnosis.setJeonseRatio(
                result.getJeonseRatio());

        diagnosis.setDebtRatio(
                result.getDebtRatio());

        // 주변 전세 시세
        diagnosis.setNearbyDeposit(
                result.getNearbyDeposit());

        diagnosis.setNearbySampleCount(
                defaultCount(
                        result.getNearbySampleCount()));

        diagnosis.setNearbyRatio(
                result.getNearbyRatio());

        // 공시가격 및 반환보증
        diagnosis.setOfficialPriceWon(
                result.getOfficialPrice());

        diagnosis.setOfficialBaseYear(
                result.getOfficialBaseYear());

        diagnosis.setOfficialBaseMonth(
                result.getOfficialBaseMonth());

        diagnosis.setGuaranteeLimit(
                result.getGuaranteeLimit());

        // 건축물대장 정보
        diagnosis.setPurposeNm(
                result.getPurposeNm());

        diagnosis.setApprovalDate(
                result.getApprovalDate());

        diagnosis.setIsViolation(
                result.getIsViolation());

        // 종합 진단 점수
        diagnosis.setTotalScore(
                result.getTotalScore());

        diagnosis.setMaxScore(
                result.getMaxScore() == null
                        ? null
                        : BigDecimal.valueOf(
                                result.getMaxScore()));

        diagnosis.setRiskGrade(
                defaultString(
                        result.getRiskLevel(),
                        "UNKNOWN"));

        diagnosis.setDataCoverage(
                result.getDataCoverage());

        diagnosis.setRuleVersion(
                defaultString(
                        result.getRuleVersion(),
                        "1.0"));

        // 진단 당시 상세 데이터
        diagnosis.setEvidenceJson(
                createEvidenceJson(result));

        diagnosis.setAnalyzedAt(
                result.getAnalyzedAt());

        return diagnosis;
    }


    // =====================================
    // 항목별 진단 결과 → DB 저장 DTO 변환
    // =====================================

    private DiagnosisItemDTO convertItem(
            Long diagnosisId,
            DiagnosisScoreItemDTO source) {

        DiagnosisItemDTO item =
                new DiagnosisItemDTO();

        item.setDiagnosisId(diagnosisId);

        item.setItemCode(
                source.getItemCode());

        item.setItemName(
                source.getItemName());

        item.setMeasuredValue(
                source.getMeasuredValue());

        item.setRiskLevel(
                defaultString(
                        source.getRiskLevel(),
                        "UNKNOWN"));

        item.setScore(
                source.getScore());

        item.setMaxScore(
                source.getMaxScore());

        item.setDescription(
                source.getDescription());

        item.setRecommendation(
                source.getRecommendation());

        item.setSortOrder(
                defaultCount(source.getSortOrder()));

        return item;
    }


    // =====================================
    // 진단 결과 JSON 생성
    // =====================================

    private String createEvidenceJson(
            DiagnosisResultDTO result) {

        try {

            ObjectNode json =
                    objectMapper.valueToTree(result);

            // 토큰 원문은 DB에 저장하지 않음
            json.remove("analysisToken");

            return objectMapper.writeValueAsString(json);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "진단 상세 정보 변환에 실패했습니다.", e);
        }
    }


    // =====================================
    // 기본값 처리
    // =====================================

    private int defaultCount(Integer value) {

        return value == null ? 0 : value;
    }

    private String defaultString(
            String value,
            String defaultValue) {

        return value == null || value.isBlank()
                ? defaultValue
                : value;
    }
    
 // =====================================
 // 회원별 진단 이력 목록 조회
 // =====================================

 @Override
 @Transactional(readOnly = true)
 public DiagnosisHistoryPageDTO getDiagnosisHistory(
         Long memberId,
         int page,
         int size) {

     // 회원 정보 검증
     if (memberId == null || memberId <= 0) {

         throw new BusinessException(
                 ErrorCode.INVALID_INPUT,
                 "올바르지 않은 회원 정보입니다.");
     }

     // 페이지 정보 검증
     if (page < 0 || size < 1 || size > 100
             || (long) page * size > Integer.MAX_VALUE) {

         throw new BusinessException(
                 ErrorCode.INVALID_INPUT,
                 "올바르지 않은 페이지 정보입니다.");
     }

     int offset = page * size;

     // 회원별 진단 이력 조회
     List<DiagnosisDTO> diagnoses =
             diagnosisMapper.findByMemberId(
                     memberId,
                     offset,
                     size
             );

     // 전체 진단 이력 개수
     long totalElements =
             diagnosisMapper.countByMemberId(memberId);

     // 목록 응답 DTO 변환
     List<DiagnosisHistoryListDTO> content =
             diagnoses.stream()
                     .map(this::convertHistoryList)
                     .toList();

     // 전체 페이지 개수
     long totalPages =
             totalElements / size
             + (totalElements % size == 0 ? 0 : 1);

     DiagnosisHistoryPageDTO response =
             new DiagnosisHistoryPageDTO();

     response.setContent(content);

     response.setPage(page);

     response.setSize(size);

     response.setTotalElements(totalElements);

     response.setTotalPages(totalPages);

     return response;
 }
}