package org.cloud.jeonse.service;

import java.util.Map;

import org.cloud.jeonse.dto.MemberActivitySummaryDTO;

public interface MemberActivityService {

    // 회원 활동 요약
    MemberActivitySummaryDTO getSummary(
            Long memberId
    );

    // 작성한 게시글 목록
    Map<String, Object> getMyBoards(
            Long memberId,
            int page,
            int size
    );

    // 작성한 댓글 목록
    Map<String, Object> getMyComments(
            Long memberId,
            int page,
            int size
    );

    // 좋아요한 게시글 목록
    Map<String, Object> getMyLikes(
            Long memberId,
            int page,
            int size
    );
}