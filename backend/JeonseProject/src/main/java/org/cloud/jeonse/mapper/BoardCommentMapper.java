package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BoardCommentDTO;
import org.cloud.jeonse.dto.BoardCommentResponseDTO;

@Mapper
public interface BoardCommentMapper {

    // 게시글 존재 여부 확인
    int existsActiveBoard(
        @Param("boardId") Long boardId
    );

    // 게시글 잠금 및 존재 여부 확인
    Long lockActiveBoard(
        @Param("boardId") Long boardId
    );

    // 댓글 및 대댓글 목록 조회
    List<BoardCommentResponseDTO> findCommentsByBoardId(
        @Param("boardId") Long boardId,
        @Param("memberId") Long memberId
    );

    // 댓글 단건 조회
    BoardCommentDTO findById(
        @Param("commentId") Long commentId
    );

    // 댓글 단건 잠금 조회
    BoardCommentDTO findByIdForUpdate(
        @Param("commentId") Long commentId
    );

    // 댓글 및 대댓글 등록
    int insertComment(BoardCommentDTO comment);

    // 댓글 수정
    int updateComment(BoardCommentDTO comment);

    // 댓글 소프트 삭제
    int deleteComment(
        @Param("commentId") Long commentId,
        @Param("memberId") Long memberId
    );

    // 게시글의 활성 댓글 개수 조회
    long countCommentsByBoardId(
        @Param("boardId") Long boardId
    );
}