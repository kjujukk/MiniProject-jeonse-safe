package org.cloud.jeonse.dto;

import lombok.Data;

@Data
public class AdminMemberSearchDTO {

    // 이메일 또는 닉네임 검색
    private String keyword;

    // 회원 권한
    private String role;

    // 회원 상태
    private String status = "ALL";

    // 페이지 번호
    private Integer page = 0;

    // 페이지당 조회 건수
    private Integer size = 10;

    // SQL OFFSET
    private Long offset = 0L;
}