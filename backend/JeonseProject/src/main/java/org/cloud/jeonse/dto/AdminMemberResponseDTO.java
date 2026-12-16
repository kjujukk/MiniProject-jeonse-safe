package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminMemberResponseDTO {

    private Long memberId;

    private String email;

    private String nickname;

    private String role;

    private String provider;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}