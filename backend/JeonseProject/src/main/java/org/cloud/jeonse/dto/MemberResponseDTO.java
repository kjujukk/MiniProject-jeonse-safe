package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class MemberResponseDTO {

    private Long memberId;

    private String email;

    private String nickname;

    private String role;
}