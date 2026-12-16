package org.cloud.jeonse.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BoardLikeDTO;

@Mapper
public interface BoardLikeMapper {

    // 활성 게시글 잠금 및 존재 여부 확인
    Long lockActiveBoard(
        @Param("boardId") Long boardId
    );

    // 회원의 좋아요 여부 확인
    int existsLike(
        @Param("boardId") Long boardId,
        @Param("memberId") Long memberId
    );

    // 좋아요 등록
    int insertLike(BoardLikeDTO boardLike);

    // 좋아요 취소
    int deleteLike(
        @Param("boardId") Long boardId,
        @Param("memberId") Long memberId
    );

    // 게시글의 전체 좋아요 개수
    long countLikesByBoardId(
        @Param("boardId") Long boardId
    );
}