package org.cloud.jeonse.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.cloud.jeonse.dto.DiagnosisResultDTO;
import org.cloud.jeonse.dto.DiagnosisTokenDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.service.DiagnosisTokenService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DiagnosisTokenServiceImpl
        implements DiagnosisTokenService {

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    // 토큰 유효시간
    private static final int TOKEN_EXPIRATION_MINUTES = 30;

    // 최대 임시 저장 개수
    private static final int MAX_TOKEN_COUNT = 1000;

    private final Map<String, DiagnosisTokenDTO> tokenStore =
            new ConcurrentHashMap<>();


    // =====================================
    // 임시 진단 결과 저장
    // =====================================

    @Override
    public synchronized String createToken(
            String ownerKey,
            Long memberId,
            DiagnosisResultDTO result) {

        if (ownerKey == null
                || ownerKey.isBlank()
                || result == null
                || (memberId != null && memberId <= 0)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "임시 저장할 진단 정보가 없습니다.");
        }

        cleanupExpiredTokens();

        if (tokenStore.size() >= MAX_TOKEN_COUNT) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재 진단 요청이 많습니다. "
                    + "잠시 후 다시 시도해 주세요.");
        }

        String token =
                UUID.randomUUID().toString();

        LocalDateTime now =
                LocalDateTime.now(KOREA_ZONE);

        result.setAnalysisToken(token);

        DiagnosisTokenDTO tokenData =
                new DiagnosisTokenDTO();

        tokenData.setAnalysisToken(token);

        tokenData.setOwnerKey(ownerKey);

        // 회원 진단이면 회원 ID 저장
        // 비회원 진단이면 null 저장
        tokenData.setMemberId(memberId);

        tokenData.setCreatedAt(now);

        tokenData.setExpiresAt(
                now.plusMinutes(
                        TOKEN_EXPIRATION_MINUTES));

        tokenData.setResult(result);

        tokenStore.put(token, tokenData);

        log.info(
                "임시 진단 결과 저장 완료. 현재 저장 건수={}",
                tokenStore.size()
        );

        return token;
    }


    // =====================================
    // 임시 진단 결과 조회 및 소유권 검증
    // =====================================

    @Override
    public synchronized DiagnosisResultDTO getResult(
            String analysisToken,
            String ownerKey,
            Long memberId) {

        // 1. 입력값 검증
        if (analysisToken == null
                || analysisToken.isBlank()
                || ownerKey == null
                || ownerKey.isBlank()
                || memberId == null
                || memberId <= 0) {

            throw invalidToken();
        }

        // 2. 토큰 조회
        DiagnosisTokenDTO tokenData =
                tokenStore.get(analysisToken);

        if (tokenData == null) {

            throw invalidToken();
        }

        // 3. 세션 소유권 확인
        if (!ownerKey.equals(
                tokenData.getOwnerKey())) {

            throw invalidToken();
        }

        LocalDateTime now =
                LocalDateTime.now(KOREA_ZONE);

        // 4. 만료 여부 확인
        if (!tokenData.getExpiresAt().isAfter(now)) {

            tokenStore.remove(
                    analysisToken, tokenData);

            throw invalidToken();
        }

        // 5. 회원 소유권 확인
        Long tokenMemberId =
                tokenData.getMemberId();

        if (tokenMemberId == null) {

            // 비회원 진단 결과인 경우
            // 최초 저장 요청 회원에게 귀속
            tokenData.setMemberId(memberId);

        } else if (!tokenMemberId.equals(memberId)) {

            // 다른 회원의 진단 결과 접근 차단
            throw invalidToken();
        }

        // 6. 검증 완료된 진단 결과 반환
        return tokenData.getResult();
    }


    // =====================================
    // 만료된 토큰 자동 삭제
    // =====================================

    @Override
    @Scheduled(fixedDelay = 60000)
    public synchronized void cleanupExpiredTokens() {

        LocalDateTime now =
                LocalDateTime.now(KOREA_ZONE);

        int beforeCount = tokenStore.size();

        tokenStore.entrySet().removeIf(
                entry -> !entry.getValue()
                        .getExpiresAt()
                        .isAfter(now)
        );

        int deletedCount =
                beforeCount - tokenStore.size();

        if (deletedCount > 0) {

            log.info(
                    "만료된 진단 토큰 {}건 삭제",
                    deletedCount
            );
        }
    }


    // =====================================
    // 잘못된 토큰 예외
    // =====================================

    private BusinessException invalidToken() {

        return new BusinessException(
                ErrorCode.INVALID_INPUT,
                "유효하지 않거나 만료된 진단 결과입니다."
        );
    }
}