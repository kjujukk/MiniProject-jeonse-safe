package org.cloud.jeonse.dto;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import lombok.Data;

@Data
public class BoardListResponseDTO {

    private Long boardId;

    private String category;

    private String title;

    private String authorName;

    private Integer viewCount;

    private Long commentCount;

    private Long likeCount;

    private LocalDateTime createdAt;

    public OffsetDateTime getCreatedAt() {

        if (createdAt == null) {

            return null;
        }

        return createdAt
                .atZone(ZoneId.of("Asia/Seoul"))
                .toOffsetDateTime();
    }

    public void setCreatedAt(
            LocalDateTime createdAt) {

        this.createdAt = createdAt;
    }
}