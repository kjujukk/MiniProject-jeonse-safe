package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BoardListResponseDTO;
import org.cloud.jeonse.dto.MemberActivitySummaryDTO;
import org.cloud.jeonse.dto.MemberCommentResponseDTO;
import org.cloud.jeonse.dto.MemberLikedBoardResponseDTO;

@Mapper
public interface MemberActivityMapper {

    // =====================================
    // 회원 활동 요약
    // =====================================

    MemberActivitySummaryDTO findSummary(
            @Param("memberId") Long memberId
    );

    // =====================================
    // 작성한 게시글
    // =====================================

    List<BoardListResponseDTO> findMyBoards(
            @Param("memberId") Long memberId,
            @Param("size") int size,
            @Param("offset") long offset
    );

    long countMyBoards(
            @Param("memberId") Long memberId
    );

    // =====================================
    // 작성한 댓글
    // =====================================

    List<MemberCommentResponseDTO> findMyComments(
            @Param("memberId") Long memberId,
            @Param("size") int size,
            @Param("offset") long offset
    );

    long countMyComments(
            @Param("memberId") Long memberId
    );

    // =====================================
    // 좋아요한 게시글
    // =====================================

    List<MemberLikedBoardResponseDTO> findMyLikes(
            @Param("memberId") Long memberId,
            @Param("size") int size,
            @Param("offset") long offset
    );

    long countMyLikes(
            @Param("memberId") Long memberId
    );
}