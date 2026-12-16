package org.cloud.jeonse.dto;

import java.time.OffsetDateTime;

import lombok.Data;

@Data
public class ChecklistUpdateResponseDTO {

    private Long itemId;

    private String checkStatus;

    private OffsetDateTime checkedAt;
}