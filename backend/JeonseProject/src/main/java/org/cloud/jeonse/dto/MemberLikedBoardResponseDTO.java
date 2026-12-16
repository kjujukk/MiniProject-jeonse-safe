package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MemberLikedBoardResponseDTO
        extends BoardListResponseDTO {

    private LocalDateTime likedAt;
}