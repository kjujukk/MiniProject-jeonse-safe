package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminBoardSearchDTO {

    private String keyword;

    private String searchType = "all";

    private String category;

    private String status = "ALL";

    private Integer page = 0;

    private Integer size = 10;

    private Long offset = 0L;
}