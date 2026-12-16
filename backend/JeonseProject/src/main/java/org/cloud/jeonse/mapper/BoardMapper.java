package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BoardDTO;
import org.cloud.jeonse.dto.BoardSearchDTO;
import org.cloud.jeonse.dto.BoardListResponseDTO;
import org.cloud.jeonse.dto.BoardDetailResponseDTO;

@Mapper
public interface BoardMapper {

    // 게시글 목록 조회
    List<BoardListResponseDTO> findBoards(
            BoardSearchDTO search);

    // 검색 조건에 해당하는 전체 게시글 수
    long countBoards(
            BoardSearchDTO search);

    // 게시글 기본 정보 조회
    BoardDTO findById(
            @Param("boardId") Long boardId);

    // 게시글 상세 조회
    BoardDetailResponseDTO findBoardDetail(
            @Param("boardId") Long boardId,
            @Param("memberId") Long memberId);

    // 게시글 등록
    int insertBoard(
            BoardDTO board);

    // 게시글 수정
    int updateBoard(
            BoardDTO board);

    // 게시글 소프트 삭제
    int deleteBoard(
            @Param("boardId") Long boardId,
            @Param("memberId") Long memberId);

    // 조회수 증가
    int increaseViewCount(
            @Param("boardId") Long boardId);
}