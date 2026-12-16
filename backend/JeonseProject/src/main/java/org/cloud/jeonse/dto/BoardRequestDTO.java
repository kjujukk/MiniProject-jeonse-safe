package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class BoardRequestDTO {

    @NotBlank(message = "카테고리를 선택해 주세요.")
    @Pattern(
        regexp = "FREE|QNA|REVIEW|WARNING",
        message = "올바르지 않은 카테고리입니다."
    )
    private String category;

    @NotBlank(message = "제목을 입력해 주세요.")
    @Size(
        max = 200,
        message = "제목은 200자 이하로 입력해 주세요."
    )
    private String title;

    @NotBlank(message = "본문을 입력해 주세요.")
    @Size(
        max = 10000,
        message = "본문은 10,000자 이하로 입력해 주세요."
    )
    private String content;
}