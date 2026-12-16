package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.DiagnosisSaveResultDTO;
import org.cloud.jeonse.dto.DiagnosisHistoryPageDTO;
import org.cloud.jeonse.dto.DiagnosisHistoryDetailDTO;

public interface DiagnosisHistoryService {

    // 진단 결과 저장
    DiagnosisSaveResultDTO saveDiagnosis(
            Long memberId,
            String ownerKey,
            String analysisToken
    );

    // 회원별 진단 이력 목록 조회
    DiagnosisHistoryPageDTO getDiagnosisHistory(
            Long memberId,
            int page,
            int size
    );

    // 회원별 진단 이력 상세 조회
    DiagnosisHistoryDetailDTO getDiagnosisDetail(
            Long memberId,
            Long diagnosisId
    );
}