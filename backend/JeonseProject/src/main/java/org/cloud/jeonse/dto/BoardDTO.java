package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BoardDTO {

    private Long boardId;

    private Long memberId;

    private String category;

    private String title;

    private String content;

    private Integer viewCount;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}