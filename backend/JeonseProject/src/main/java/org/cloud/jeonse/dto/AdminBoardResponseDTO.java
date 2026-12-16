package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AdminBoardResponseDTO {

    private Long boardId;

    private Long memberId;

    private String category;

    private String title;

    private String content;

    private String authorName;

    private Boolean authorDeleted;

    private Integer viewCount;

    private Long commentCount;

    private Long likeCount;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}