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
import org.cloud.jeonse.dto.AdminBoardSearchDTO;

import org.cloud.jeonse.service.AdminBoardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/boards")
@RequiredArgsConstructor
public class AdminBoardController {

    private final AdminBoardService adminBoardService;


    // =====================================
    // 관리자 게시글 목록 조회
    // ADMIN-API-04
    // =====================================

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getBoards(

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
                    name = "category",
                    required = false
            )
            String category,

            @RequestParam(
                    name = "status",
                    defaultValue = "ALL"
            )
            String status,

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

        // 검색 조건 구성

        AdminBoardSearchDTO search =
                new AdminBoardSearchDTO();

        search.setKeyword(keyword);

        search.setSearchType(searchType);

        search.setCategory(category);

        search.setStatus(status);

        search.setPage(page);

        search.setSize(size);

        // 게시글 목록 조회

        Map<String, Object> result =
                adminBoardService.getBoards(search);

        return ResponseEntity.ok(

                ApiResponse.success(
                        "관리자 게시글 목록 조회에 성공했습니다.",
                        result
                )
        );
    }


    // =====================================
    // 관리자 게시글 삭제
    // ADMIN-API-05
    // =====================================

    @DeleteMapping("/{boardId}")
    public ResponseEntity<ApiResponse<Void>>
            deleteBoard(

            @PathVariable("boardId")
            Long boardId
    ) {

        adminBoardService.deleteBoard(boardId);

        return ResponseEntity.ok(

                ApiResponse.<Void>success(
                        "게시글이 삭제되었습니다.",
                        null
                )
        );
    }
}