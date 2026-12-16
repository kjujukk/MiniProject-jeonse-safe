package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class MemberActivitySummaryDTO {

    // 진단 이력 개수
    private Long diagnosisCount;

    // 작성한 게시글 개수
    private Long boardCount;

    // 작성한 댓글 및 대댓글 개수
    private Long commentCount;

    // 좋아요한 게시글 개수
    private Long likeCount;
}