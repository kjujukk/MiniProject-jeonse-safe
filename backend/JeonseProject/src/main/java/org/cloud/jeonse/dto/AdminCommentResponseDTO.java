package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminCommentResponseDTO {

    private Long commentId;

    private Long boardId;

    private Long memberId;

    private Long parentId;

    private String boardTitle;

    private String category;

    private Boolean boardDeleted;

    private String authorName;

    private Boolean authorDeleted;

    private String content;

    private Boolean isDeleted;

    private Long replyCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}