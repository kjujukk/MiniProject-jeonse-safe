package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.ToString;

@Data
@ToString(exclude = {
    "currentPassword",
    "newPassword"
})
public class MemberPasswordUpdateRequestDTO {

    @NotBlank(message = "현재 비밀번호를 입력해주세요.")
    @Size(max = 72)
    private String currentPassword;

    @NotBlank(message = "새 비밀번호를 입력해주세요.")
    @Size(
        min = 8,
        max = 72,
        message = "새 비밀번호는 8~72자 사이여야 합니다."
    )
    private String newPassword;
}