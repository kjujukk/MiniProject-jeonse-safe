package org.cloud.jeonse.dto;

import java.util.List;

import lombok.Data;

@Data
public class DiagnosisHistoryPageDTO {

    private List<DiagnosisHistoryListDTO> content;

    private int page;

    private int size;

    private long totalElements;

    private long totalPages;
}