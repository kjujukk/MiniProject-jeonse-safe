package org.cloud.jeonse.dto;

import lombok.Data;
import lombok.ToString;

@Data
public class LoginResponseDTO {

    private Long memberId;

    private String email;

    private String nickname;

    private String role;

    @ToString.Exclude
    private String accessToken;

    private String tokenType;

    private Long expiresIn;
}