package org.cloud.jeonse.service;

import java.util.Map;

import org.cloud.jeonse.dto.BoardSearchDTO;
import org.cloud.jeonse.dto.BoardRequestDTO;
import org.cloud.jeonse.dto.BoardDetailResponseDTO;
import org.cloud.jeonse.dto.BoardCreateResponseDTO;

public interface BoardService {

    // 게시글 목록 조회
    Map<String, Object> getBoards(
            BoardSearchDTO search);

    // 게시글 상세 조회
    BoardDetailResponseDTO getBoardDetail(
            Long boardId,
            Long memberId);

    // 게시글 작성
    BoardCreateResponseDTO createBoard(
            Long memberId,
            BoardRequestDTO request);

    // 게시글 수정
    void updateBoard(
            Long boardId,
            Long memberId,
            BoardRequestDTO request);

    // 게시글 삭제
    void deleteBoard(
            Long boardId,
            Long memberId);
}