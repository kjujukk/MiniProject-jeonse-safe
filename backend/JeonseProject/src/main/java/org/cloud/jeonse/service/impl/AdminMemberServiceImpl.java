package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminMemberResponseDTO;
import org.cloud.jeonse.dto.AdminMemberSearchDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.AdminMemberMapper;

import org.cloud.jeonse.service.AdminMemberService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminMemberServiceImpl
        implements AdminMemberService {

    private final AdminMemberMapper adminMemberMapper;

    // 허용 회원 권한
    private static final Set<String> VALID_ROLES =
            Set.of("USER", "ADMIN");

    // 허용 회원 상태
    private static final Set<String> VALID_STATUSES =
            Set.of("ALL", "ACTIVE", "DELETED");

    // 최대 페이지 크기
    private static final int MAX_PAGE_SIZE = 100;

    // 최대 검색어 길이
    private static final int MAX_KEYWORD_LENGTH = 100;


    // =====================================
    // 관리자 회원 목록 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getMembers(
            AdminMemberSearchDTO search) {

        if (search == null) {

            search = new AdminMemberSearchDTO();
        }

        // 검색 조건 검증
        validateSearch(search);

        // OFFSET 계산
        long offset =
                (long) search.getPage()
                * search.getSize();

        search.setOffset(offset);

        // 전체 회원 수 조회
        long totalElements =
                adminMemberMapper.countMembers(search);

        // 회원 목록 조회
        List<AdminMemberResponseDTO> content =
                adminMemberMapper.findMembers(search);

        // 전체 페이지 수 계산
        long totalPages =
                totalElements / search.getSize();

        if (totalElements % search.getSize() != 0) {

            totalPages++;
        }

        // 응답 구성
        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("content", content);

        result.put("page", search.getPage());

        result.put("size", search.getSize());

        result.put("totalElements", totalElements);

        result.put("totalPages", totalPages);

        return result;
    }


    // =====================================
    // 검색 조건 검증
    // =====================================

    private void validateSearch(
            AdminMemberSearchDTO search) {

        // 기본 페이지 번호

        if (search.getPage() == null) {

            search.setPage(0);
        }

        // 기본 페이지 크기

        if (search.getSize() == null) {

            search.setSize(10);
        }

        // 페이지 번호 검증

        if (search.getPage() < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "페이지 번호는 0 이상이어야 합니다."
            );
        }

        // 페이지 크기 검증

        if (search.getSize() < 1
                || search.getSize() > MAX_PAGE_SIZE) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "페이지 크기는 1~100 사이여야 합니다."
            );
        }

        // 검색어 검증

        String keyword = search.getKeyword();

        if (keyword != null) {

            keyword = keyword.trim();

            if (keyword.length() > MAX_KEYWORD_LENGTH) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "검색어는 100자 이하여야 합니다."
                );
            }

            search.setKeyword(
                    keyword.isEmpty() ? null : keyword
            );
        }

        // 회원 권한 검증

        String role = search.getRole();

        if (role != null) {

            role = role.trim()
                    .toUpperCase(Locale.ROOT);

            if (role.isEmpty()
                    || "ALL".equals(role)) {

                role = null;

            } else if (!VALID_ROLES.contains(role)) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "올바르지 않은 회원 권한입니다."
                );
            }
        }

        search.setRole(role);

        // 회원 상태 검증

        String status = search.getStatus();

        if (status == null || status.isBlank()) {

            status = "ALL";

        } else {

            status = status.trim()
                    .toUpperCase(Locale.ROOT);
        }

        if (!VALID_STATUSES.contains(status)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 회원 상태입니다."
            );
        }

        search.setStatus(status);
    }
}