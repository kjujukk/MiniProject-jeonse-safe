package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class MemberCommentResponseDTO {

    private Long commentId;

    private Long boardId;

    private String boardTitle;

    private String category;

    private Long parentId;

    private String content;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}