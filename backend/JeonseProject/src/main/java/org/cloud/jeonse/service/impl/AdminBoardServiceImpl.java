package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminBoardResponseDTO;
import org.cloud.jeonse.dto.AdminBoardSearchDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.AdminBoardMapper;

import org.cloud.jeonse.service.AdminBoardService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminBoardServiceImpl
        implements AdminBoardService {

    private final AdminBoardMapper adminBoardMapper;


    // 허용 카테고리

    private static final Set<String> VALID_CATEGORIES =
            Set.of(
                    "FREE",
                    "QNA",
                    "REVIEW",
                    "WARNING"
            );


    // 허용 검색 유형

    private static final Set<String> VALID_SEARCH_TYPES =
            Set.of(
                    "all",
                    "title",
                    "content",
                    "author"
            );


    // 허용 게시글 상태

    private static final Set<String> VALID_STATUSES =
            Set.of(
                    "ALL",
                    "ACTIVE",
                    "DELETED"
            );


    private static final int MAX_PAGE_SIZE = 100;

    private static final int MAX_KEYWORD_LENGTH = 100;


    // =====================================
    // 관리자 게시글 목록 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBoards(
            AdminBoardSearchDTO search) {

        if (search == null) {

            search = new AdminBoardSearchDTO();
        }

        // 검색 조건 검증

        validateSearch(search);

        // OFFSET 계산

        long offset =
                (long) search.getPage()
                * search.getSize();

        search.setOffset(offset);

        // 전체 게시글 수

        long totalElements =
                adminBoardMapper.countBoards(search);

        // 게시글 목록 조회

        List<AdminBoardResponseDTO> content =
                adminBoardMapper.findBoards(search);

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
    // 관리자 게시글 삭제
    // =====================================

    @Override
    @Transactional
    public void deleteBoard(Long boardId) {

        // 게시글 ID 검증

        if (boardId == null || boardId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 게시글 ID입니다."
            );
        }

        // 게시글 삭제

        int updatedCount =
                adminBoardMapper.deleteBoard(boardId);

        // 정상적으로 삭제된 경우

        if (updatedCount > 0) {

            return;
        }

        // 존재하지 않는 게시글 확인

        if (!adminBoardMapper.existsBoard(boardId)) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "존재하지 않는 게시글입니다."
            );
        }

        // 이미 삭제된 게시글은 성공 처리
    }


    // =====================================
    // 검색 조건 검증
    // =====================================

    private void validateSearch(
            AdminBoardSearchDTO search) {

        // 페이지 기본값

        if (search.getPage() == null) {

            search.setPage(0);
        }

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

        // 검색 유형 검증

        String searchType = search.getSearchType();

        if (searchType == null
                || searchType.isBlank()) {

            searchType = "all";

        } else {

            searchType = searchType.trim()
                    .toLowerCase(Locale.ROOT);
        }

        if (!VALID_SEARCH_TYPES.contains(searchType)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 검색 유형입니다."
            );
        }

        search.setSearchType(searchType);

        // 카테고리 검증

        String category = search.getCategory();

        if (category != null) {

            category = category.trim()
                    .toUpperCase(Locale.ROOT);

            if (category.isEmpty()
                    || "ALL".equals(category)) {

                category = null;

            } else if (
                    !VALID_CATEGORIES.contains(category)
            ) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "올바르지 않은 게시글 카테고리입니다."
                );
            }
        }

        search.setCategory(category);

        // 게시글 상태 검증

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
                    "올바르지 않은 게시글 상태입니다."
            );
        }

        search.setStatus(status);
    }
}