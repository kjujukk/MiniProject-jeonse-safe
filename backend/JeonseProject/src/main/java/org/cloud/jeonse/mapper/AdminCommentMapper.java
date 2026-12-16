package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.AdminCommentResponseDTO;
import org.cloud.jeonse.dto.AdminCommentSearchDTO;

@Mapper
public interface AdminCommentMapper {

    // 관리자 댓글 목록 조회
    List<AdminCommentResponseDTO> findComments(
            AdminCommentSearchDTO search
    );

    // 전체 댓글 수 조회
    long countComments(
            AdminCommentSearchDTO search
    );

    // 댓글 존재 여부 확인
    boolean existsComment(
            @Param("commentId") Long commentId
    );

    // 관리자 댓글 삭제
    int deleteComment(
            @Param("commentId") Long commentId
    );
}