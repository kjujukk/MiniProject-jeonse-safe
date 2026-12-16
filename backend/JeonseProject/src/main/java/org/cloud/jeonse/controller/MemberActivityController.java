package org.cloud.jeonse.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.MemberActivitySummaryDTO;

import org.cloud.jeonse.service.MemberActivityService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/members/me")
@RequiredArgsConstructor
public class MemberActivityController {

    private final MemberActivityService memberActivityService;

    // =====================================
    // 회원 활동 요약
    // MY-API-01
    // =====================================

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<MemberActivitySummaryDTO>>
            getSummary(
                    @AuthenticationPrincipal Jwt jwt
            ) {

        Long memberId = getMemberId(jwt);

        MemberActivitySummaryDTO result =
                memberActivityService.getSummary(memberId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "회원 활동 요약 조회에 성공했습니다.",
                        result
                )
        );
    }

    // =====================================
    // 작성한 게시글 목록
    // MY-API-02
    // =====================================

    @GetMapping("/boards")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getMyBoards(

                    @AuthenticationPrincipal Jwt jwt,

                    @RequestParam(
                            name = "page",
                            defaultValue = "0"
                    ) int page,

                    @RequestParam(
                            name = "size",
                            defaultValue = "10"
                    ) int size
            ) {

        Long memberId = getMemberId(jwt);

        Map<String, Object> result =
                memberActivityService.getMyBoards(
                        memberId,
                        page,
                        size
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "작성한 게시글 조회에 성공했습니다.",
                        result
                )
        );
    }

    // =====================================
    // 작성한 댓글 목록
    // MY-API-03
    // =====================================

    @GetMapping("/comments")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getMyComments(

                    @AuthenticationPrincipal Jwt jwt,

                    @RequestParam(
                            name = "page",
                            defaultValue = "0"
                    ) int page,

                    @RequestParam(
                            name = "size",
                            defaultValue = "10"
                    ) int size
            ) {

        Long memberId = getMemberId(jwt);

        Map<String, Object> result =
                memberActivityService.getMyComments(
                        memberId,
                        page,
                        size
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "작성한 댓글 조회에 성공했습니다.",
                        result
                )
        );
    }

    // =====================================
    // 좋아요한 게시글 목록
    // MY-API-04
    // =====================================

    @GetMapping("/likes")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getMyLikes(

                    @AuthenticationPrincipal Jwt jwt,

                    @RequestParam(
                            name = "page",
                            defaultValue = "0"
                    ) int page,

                    @RequestParam(
                            name = "size",
                            defaultValue = "10"
                    ) int size
            ) {

        Long memberId = getMemberId(jwt);

        Map<String, Object> result =
                memberActivityService.getMyLikes(
                        memberId,
                        page,
                        size
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "좋아요한 게시글 조회에 성공했습니다.",
                        result
                )
        );
    }

    // =====================================
    // 로그인 회원 ID 추출
    // =====================================

    private Long getMemberId(Jwt jwt) {

        if (jwt == null) {
            return null;
        }

        return Long.valueOf(jwt.getSubject());
    }
}