package org.cloud.jeonse.service;

import java.util.Map;

import org.cloud.jeonse.dto.AdminBoardSearchDTO;

public interface AdminBoardService {

    // 관리자 게시글 목록 조회
    Map<String, Object> getBoards(
            AdminBoardSearchDTO search
    );

    // 관리자 게시글 삭제
    void deleteBoard(
            Long boardId
    );
}