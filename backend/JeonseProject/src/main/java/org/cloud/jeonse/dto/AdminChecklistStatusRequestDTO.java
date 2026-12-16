package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class AdminChecklistStatusRequestDTO {

    @NotNull(message = "활성화 여부를 입력해 주세요.")
    private Boolean isActive;
}