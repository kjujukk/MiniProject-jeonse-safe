package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ChecklistResponseDTO {

    private Long itemId;

    private String stage;

    private String title;

    private String description;

    private String linkUrl;

    private String requirementType;

    private Integer sortOrder;

    private String checkStatus;

    private LocalDateTime checkedAt;
}