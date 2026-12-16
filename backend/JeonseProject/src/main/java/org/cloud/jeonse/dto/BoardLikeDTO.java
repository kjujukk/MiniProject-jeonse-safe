package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BoardLikeDTO {

    private Long boardLikeId;

    private Long boardId;

    private Long memberId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}