package org.cloud.jeonse.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class BoardCommentResponseDTO {

    private Long commentId;

    private Long boardId;

    private Long parentId;

    private String authorName;

    private String content;

    private Boolean isDeleted;

    private Boolean isOwner;

    @JsonFormat(
        pattern = "yyyy-MM-dd'T'HH:mm:ss'+09:00'"
    )
    private LocalDateTime createdAt;

    @JsonFormat(
        pattern = "yyyy-MM-dd'T'HH:mm:ss'+09:00'"
    )
    private LocalDateTime updatedAt;

    private List<BoardCommentResponseDTO> replies =
            new ArrayList<>();
}