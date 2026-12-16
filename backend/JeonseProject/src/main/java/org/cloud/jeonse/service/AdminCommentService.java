package org.cloud.jeonse.service;

import java.util.Map;

import org.cloud.jeonse.dto.AdminCommentSearchDTO;

public interface AdminCommentService {

    // 관리자 댓글 목록 조회
    Map<String, Object> getComments(
            AdminCommentSearchDTO search
    );

    // 관리자 댓글 삭제
    void deleteComment(
            Long commentId
    );
}