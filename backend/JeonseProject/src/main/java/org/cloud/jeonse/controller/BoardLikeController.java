package org.cloud.jeonse.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.BoardLikeResponseDTO;

import org.cloud.jeonse.service.BoardLikeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardLikeController {

    private final BoardLikeService boardLikeService;


    // =====================================
    // 좋아요 등록
    // =====================================

    @PutMapping("/{boardId}/likes/me")
    public ResponseEntity<
            ApiResponse<BoardLikeResponseDTO>
            > addLike(

            @PathVariable("boardId") Long boardId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        Long memberId = getMemberId(jwt);

        BoardLikeResponseDTO result =
                boardLikeService.addLike(
                        boardId,
                        memberId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "좋아요가 등록되었습니다.",
                        result
                )
        );
    }


    // =====================================
    // 좋아요 취소
    // =====================================

    @DeleteMapping("/{boardId}/likes/me")
    public ResponseEntity<
            ApiResponse<BoardLikeResponseDTO>
            > removeLike(

            @PathVariable("boardId") Long boardId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        Long memberId = getMemberId(jwt);

        BoardLikeResponseDTO result =
                boardLikeService.removeLike(
                        boardId,
                        memberId
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "좋아요가 취소되었습니다.",
                        result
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