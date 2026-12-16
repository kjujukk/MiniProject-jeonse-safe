package org.cloud.jeonse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BoardLikeResponseDTO {

    private Long boardId;

    private Boolean likedByMe;

    private Long likeCount;
}