package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BoardCommentDTO {

    private Long boardCommentId;

    private Long boardId;

    private Long memberId;

    private Long parentId;

    private String content;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}