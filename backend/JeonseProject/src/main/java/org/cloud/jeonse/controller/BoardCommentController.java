package org.cloud.jeonse.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.BoardCommentResponseDTO;
import org.cloud.jeonse.dto.BoardCommentRequestDTO;
import org.cloud.jeonse.dto.BoardCommentUpdateRequestDTO;
import org.cloud.jeonse.dto.BoardCommentCreateResponseDTO;

import org.cloud.jeonse.service.BoardCommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BoardCommentController {

    private final BoardCommentService boardCommentService;


    // =====================================
    // 댓글 및 대댓글 목록 조회
    // =====================================

    @GetMapping("/boards/{boardId}/comments")
    public ResponseEntity<
            ApiResponse<List<BoardCommentResponseDTO>>
            > getComments(

            @PathVariable("boardId") Long boardId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        Long memberId = getMemberId(jwt);

        List<BoardCommentResponseDTO> result =
                boardCommentService.getComments(
                        boardId,
                        memberId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "댓글 목록 조회가 완료되었습니다.",
                        result
                )
        );
    }


    // =====================================
    // 댓글 및 대댓글 등록
    // =====================================

    @PostMapping("/boards/{boardId}/comments")
    public ResponseEntity<
            ApiResponse<BoardCommentCreateResponseDTO>
            > createComment(

            @PathVariable("boardId") Long boardId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            BoardCommentRequestDTO request
    ) {

        Long memberId = getMemberId(jwt);

        BoardCommentCreateResponseDTO result =
                boardCommentService.createComment(
                        boardId,
                        memberId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.success(
                                "댓글이 등록되었습니다.",
                                result
                        )
                );
    }


    // =====================================
    // 댓글 수정
    // =====================================

    @PatchMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> updateComment(

            @PathVariable("commentId") Long commentId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            BoardCommentUpdateRequestDTO request
    ) {

        Long memberId = getMemberId(jwt);

        boardCommentService.updateComment(
                commentId,
                memberId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "댓글이 수정되었습니다.",
                        null
                )
        );
    }


    // =====================================
    // 댓글 삭제
    // =====================================

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(

            @PathVariable("commentId") Long commentId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        Long memberId = getMemberId(jwt);

        boardCommentService.deleteComment(
                commentId,
                memberId
        );

        return ResponseEntity.ok(
                ApiResponse.<Void>success(
                        "댓글이 삭제되었습니다.",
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