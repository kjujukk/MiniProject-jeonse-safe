package org.cloud.jeonse.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.AdminCommentSearchDTO;

import org.cloud.jeonse.service.AdminCommentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final AdminCommentService adminCommentService;


    // =====================================
    // 관리자 댓글 목록 조회
    // ADMIN-API-06
    // =====================================

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getComments(

            @RequestParam(
                    name = "keyword",
                    required = false
            )
            String keyword,

            @RequestParam(
                    name = "searchType",
                    defaultValue = "all"
            )
            String searchType,

            @RequestParam(
                    name = "status",
                    defaultValue = "ALL"
            )
            String status,

            @RequestParam(
                    name = "commentType",
                    defaultValue = "ALL"
            )
            String commentType,

            @RequestParam(
                    name = "boardId",
                    required = false
            )
            Long boardId,

            @RequestParam(
                    name = "page",
                    defaultValue = "0"
            )
            Integer page,

            @RequestParam(
                    name = "size",
                    defaultValue = "10"
            )
            Integer size
    ) {

        AdminCommentSearchDTO search =
                new AdminCommentSearchDTO();

        search.setKeyword(keyword);

        search.setSearchType(searchType);

        search.setStatus(status);

        search.setCommentType(commentType);

        search.setBoardId(boardId);

        search.setPage(page);

        search.setSize(size);

        Map<String, Object> result =
                adminCommentService.getComments(search);

        return ResponseEntity.ok(

                ApiResponse.success(
                        "관리자 댓글 목록 조회에 성공했습니다.",
                        result
                )
        );
    }


    // =====================================
    // 관리자 댓글 삭제
    // ADMIN-API-07
    // =====================================

    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>>
            deleteComment(

            @PathVariable("commentId")
            Long commentId
    ) {

        adminCommentService.deleteComment(commentId);

        return ResponseEntity.ok(

                ApiResponse.<Void>success(
                        "댓글이 삭제되었습니다.",
                        null
                )
        );
    }
}