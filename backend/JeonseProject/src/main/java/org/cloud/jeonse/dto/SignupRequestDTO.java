package org.cloud.jeonse.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.ToString;

@Data
public class SignupRequestDTO {

    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    @NotBlank
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String password;

    @NotBlank
    @Size(min = 2, max = 20)
    private String nickname;
}