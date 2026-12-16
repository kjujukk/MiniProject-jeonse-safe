package org.cloud.jeonse.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class AdminChecklistRequestDTO {

    @NotBlank(message = "계약 단계를 선택해 주세요.")
    @Pattern(
        regexp = "BEFORE_CONTRACT|CONTRACT_DAY|AFTER_CONTRACT|MOVE_IN",
        message = "올바르지 않은 계약 단계입니다."
    )
    private String stage;


    @NotBlank(message = "항목명을 입력해 주세요.")
    @Size(
        max = 100,
        message = "항목명은 100자 이하여야 합니다."
    )
    private String title;


    @Size(
        max = 500,
        message = "설명은 500자 이하여야 합니다."
    )
    private String description;


    @Size(
        max = 500,
        message = "참고 링크는 500자 이하여야 합니다."
    )
    private String linkUrl;


    @NotBlank(message = "필수 여부를 선택해 주세요.")
    @Pattern(
        regexp = "REQUIRED|OPTIONAL|CONDITIONAL",
        message = "올바르지 않은 필수 여부입니다."
    )
    private String requirementType;


    @NotNull(message = "정렬 순서를 입력해 주세요.")
    @Min(
        value = 1,
        message = "정렬 순서는 1 이상이어야 합니다."
    )
    @Max(
        value = 32767,
        message = "정렬 순서는 32767 이하여야 합니다."
    )
    private Integer sortOrder;
}