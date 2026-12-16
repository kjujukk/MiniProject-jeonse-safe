package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.AdminBoardResponseDTO;
import org.cloud.jeonse.dto.AdminBoardSearchDTO;

@Mapper
public interface AdminBoardMapper {

    // 관리자 게시글 목록 조회
    List<AdminBoardResponseDTO> findBoards(
            AdminBoardSearchDTO search
    );

    // 검색 조건에 해당하는 게시글 수
    long countBoards(
            AdminBoardSearchDTO search
    );

    // 게시글 존재 여부 확인
    boolean existsBoard(
            @Param("boardId") Long boardId
    );

    // 관리자 게시글 삭제
    int deleteBoard(
            @Param("boardId") Long boardId
    );
}