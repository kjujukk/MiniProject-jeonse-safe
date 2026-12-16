package org.cloud.jeonse.dto;

import java.util.List;

import lombok.Data;

@Data
public class ChecklistMergeRequestDTO {

    private List<ChecklistMergeItemDTO> items;
}