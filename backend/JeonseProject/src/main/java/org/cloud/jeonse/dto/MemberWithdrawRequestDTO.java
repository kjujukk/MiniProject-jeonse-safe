package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.ToString;

@Data
@ToString(exclude = "password")
public class MemberWithdrawRequestDTO {

    @NotBlank(message = "비밀번호를 입력해주세요.")
    @Size(max = 72)
    private String password;
}