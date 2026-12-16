package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.DiagnosisResultDTO;

public interface DiagnosisTokenService {

    // 임시 진단 결과 저장 및 토큰 발급
    String createToken(
            String ownerKey,
            Long memberId,
            DiagnosisResultDTO result
    );

    // 토큰 기반 진단 결과 조회
    DiagnosisResultDTO getResult(
            String analysisToken,
            String ownerKey,
            Long memberId
    );

    // 만료된 토큰 정리
    void cleanupExpiredTokens();
}