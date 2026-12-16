package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class BoardCommentUpdateRequestDTO {

    @NotBlank(message = "댓글 내용을 입력해 주세요.")
    @Size(
        max = 1000,
        message = "댓글은 1,000자 이하로 입력해 주세요."
    )
    private String content;
}
