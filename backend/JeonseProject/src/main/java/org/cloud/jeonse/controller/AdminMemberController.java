package org.cloud.jeonse.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.AdminMemberSearchDTO;

import org.cloud.jeonse.service.AdminMemberService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private final AdminMemberService adminMemberService;


    // =====================================
    // 관리자 회원 목록 조회
    // ADMIN-API-02
    // =====================================

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>>
            getMembers(

            @RequestParam(
                    name = "keyword",
                    required = false
            )
            String keyword,

            @RequestParam(
                    name = "role",
                    required = false
            )
            String role,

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

        // 검색 DTO 구성

        AdminMemberSearchDTO search =
                new AdminMemberSearchDTO();

        search.setKeyword(keyword);

        search.setRole(role);

        search.setStatus(status);

        search.setPage(page);

        search.setSize(size);

        // 회원 목록 조회

        Map<String, Object> result =
                adminMemberService.getMembers(search);

        return ResponseEntity.ok(

                ApiResponse.success(
                        "회원 목록 조회에 성공했습니다.",
                        result
                )
        );
    }
}