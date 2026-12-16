package org.cloud.jeonse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class BoardCommentRequestDTO {

    @Positive(message = "부모 댓글 번호가 올바르지 않습니다.")
    private Long parentId;

    @NotBlank(message = "댓글 내용을 입력해 주세요.")
    @Size(
        max = 1000,
        message = "댓글은 1,000자 이하로 입력해 주세요."
    )
    private String content;
}