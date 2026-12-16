package org.cloud.jeonse.dto;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import lombok.Data;

@Data
public class BoardDetailResponseDTO {

    private Long boardId;

    private String category;

    private String title;

    private String content;

    private String authorName;

    private Integer viewCount;

    private Long commentCount;

    private Long likeCount;

    private Boolean likedByMe;

    private Boolean isOwner;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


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


    public OffsetDateTime getUpdatedAt() {

        if (updatedAt == null) {

            return null;
        }

        return updatedAt
                .atZone(ZoneId.of("Asia/Seoul"))
                .toOffsetDateTime();
    }

    public void setUpdatedAt(
            LocalDateTime updatedAt) {

        this.updatedAt = updatedAt;
    }
}