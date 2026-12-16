package org.cloud.jeonse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BoardCommentCreateResponseDTO {

    private Long commentId;

    private Long boardId;

    private Long parentId;
}