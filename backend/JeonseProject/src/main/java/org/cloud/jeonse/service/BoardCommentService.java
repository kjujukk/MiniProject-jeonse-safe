package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.BoardCommentResponseDTO;
import org.cloud.jeonse.dto.BoardCommentRequestDTO;
import org.cloud.jeonse.dto.BoardCommentUpdateRequestDTO;
import org.cloud.jeonse.dto.BoardCommentCreateResponseDTO;

public interface BoardCommentService {

    // 댓글 및 대댓글 목록 조회
    List<BoardCommentResponseDTO> getComments(
            Long boardId,
            Long memberId
    );

    // 댓글 및 대댓글 등록
    BoardCommentCreateResponseDTO createComment(
            Long boardId,
            Long memberId,
            BoardCommentRequestDTO request
    );

    // 댓글 수정
    void updateComment(
            Long commentId,
            Long memberId,
            BoardCommentUpdateRequestDTO request
    );

    // 댓글 삭제
    void deleteComment(
            Long commentId,
            Long memberId
    );
}