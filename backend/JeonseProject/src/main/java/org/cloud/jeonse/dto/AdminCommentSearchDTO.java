package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminCommentSearchDTO {

    private String keyword;

    private String searchType = "all";

    private String status = "ALL";

    private String commentType = "ALL";

    private Long boardId;

    private Integer page = 0;

    private Integer size = 10;

    private Long offset = 0L;
}