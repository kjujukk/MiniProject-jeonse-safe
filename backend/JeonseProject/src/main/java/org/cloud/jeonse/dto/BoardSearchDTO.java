package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class BoardSearchDTO {

    private String category;

    private String searchType = "title";

    private String keyword;

    private Integer page = 0;

    private Integer size = 10;

    private String sort = "latest";

    // SQL 조회 시작 위치
    private Long offset = 0L;
}