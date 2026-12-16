package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import lombok.ToString;

@Data
public class MemberDTO {

    private Long memberId;

    private String email;

    @JsonIgnore
    @ToString.Exclude
    private String passwordHash;

    private String nickname;

    private String role;

    private String provider;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}