package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ChecklistItemDTO {

    private Long checklistItemId;

    private String stage;

    private String title;

    private String description;

    private String linkUrl;

    private String requirementType;

    private Boolean isActive;

    private Integer sortOrder;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}