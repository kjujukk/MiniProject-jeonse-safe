package org.cloud.jeonse.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class MemberChecklistDTO {

    private Long memberChecklistId;

    private Long memberId;

    private Long checklistItemId;

    private String checkStatus;

    private LocalDateTime checkedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}