package org.cloud.jeonse.controller;

import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;

import org.cloud.jeonse.dto.BoardSearchDTO;
import org.cloud.jeonse.dto.BoardRequestDTO;
import org.cloud.jeonse.dto.BoardDetailResponseDTO;
import org.cloud.jeonse.dto.BoardCreateResponseDTO;

import org.cloud.jeonse.service.BoardService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;


    // =====================================
    // 게시글 목록 조회
    // GET /api/boards
    // =====================================

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getBoards(

            @RequestParam(
                name = "category",
                required = false
            )
            String category,

            @RequestParam(
                name = "searchType",
                defaultValue = "title"
            )
            String searchType,

            @RequestParam(
                name = "keyword",
                required = false
            )
            String keyword,

            @RequestParam(
                name = "page",
                defaultValue = "0"
            )
            Integer page,

            @RequestParam(
                name = "size",
                defaultValue = "10"
            )
            Integer size,

            @RequestParam(
                name = "sort",
                defaultValue = "latest"
            )
            String sort) {

        BoardSearchDTO search =
                new BoardSearchDTO();

        search.setCategory(category);

        search.setSearchType(searchType);

        search.setKeyword(keyword);

        search.setPage(page);

        search.setSize(size);

        search.setSort(sort);

        Map<String, Object> result =
                boardService.getBoards(search);

        return ResponseEntity.ok(
                ApiResponse.success(
                    "게시글 목록 조회가 완료되었습니다.",
                    result
                )
        );
    }


    // =====================================
    // 게시글 상세 조회
    // GET /api/boards/{boardId}
    // =====================================

    @GetMapping("/{boardId}")
    public ResponseEntity<ApiResponse<BoardDetailResponseDTO>>
            getBoardDetail(

            @PathVariable("boardId")
            Long boardId,

            @AuthenticationPrincipal
            Jwt jwt) {

        Long memberId = getMemberId(jwt);

        BoardDetailResponseDTO result =
                boardService.getBoardDetail(
                        boardId,
                        memberId);

        return ResponseEntity.ok(
                ApiResponse.success(
                    "게시글 조회가 완료되었습니다.",
                    result
                )
        );
    }


    // =====================================
    // 게시글 작성
    // POST /api/boards
    // =====================================

    @PostMapping
    public ResponseEntity<ApiResponse<BoardCreateResponseDTO>>
            createBoard(

            @AuthenticationPrincipal
            Jwt jwt,

            @Valid
            @RequestBody
            BoardRequestDTO request) {

        Long memberId = getMemberId(jwt);

        BoardCreateResponseDTO result =
                boardService.createBoard(
                        memberId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                    ApiResponse.success(
                        "게시글이 등록되었습니다.",
                        result
                    )
                );
    }


    // =====================================
    // 게시글 수정
    // PUT /api/boards/{boardId}
    // =====================================

    @PutMapping("/{boardId}")
    public ResponseEntity<ApiResponse<Void>>
            updateBoard(

            @PathVariable("boardId")
            Long boardId,

            @AuthenticationPrincipal
            Jwt jwt,

            @Valid
            @RequestBody
            BoardRequestDTO request) {

        Long memberId = getMemberId(jwt);

        boardService.updateBoard(
                boardId,
                memberId,
                request);

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                    "게시글이 수정되었습니다.",
                    null
                )
        );
    }


    // =====================================
    // 게시글 삭제
    // DELETE /api/boards/{boardId}
    // =====================================

    @DeleteMapping("/{boardId}")
    public ResponseEntity<ApiResponse<Void>>
            deleteBoard(

            @PathVariable("boardId")
            Long boardId,

            @AuthenticationPrincipal
            Jwt jwt) {

        Long memberId = getMemberId(jwt);

        boardService.deleteBoard(
                boardId,
                memberId);

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                    "게시글이 삭제되었습니다.",
                    null
                )
        );
    }


    // =====================================
    // JWT 회원 ID 추출
    // =====================================

    private Long getMemberId(Jwt jwt) {

        if (jwt == null) {

            return null;
        }

        return Long.valueOf(jwt.getSubject());
    }
}