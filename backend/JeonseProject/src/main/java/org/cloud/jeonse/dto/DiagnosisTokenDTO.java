package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DiagnosisTokenDTO {

    private String analysisToken;

    private String ownerKey;

    // 토큰 소유 회원 ID (비회원은 null)
    private Long memberId;

    private LocalDateTime createdAt;

    private LocalDateTime expiresAt;

    private DiagnosisResultDTO result;
}