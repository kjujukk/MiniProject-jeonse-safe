package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminCommentResponseDTO;
import org.cloud.jeonse.dto.AdminCommentSearchDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.AdminCommentMapper;

import org.cloud.jeonse.service.AdminCommentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminCommentServiceImpl
        implements AdminCommentService {

    private final AdminCommentMapper adminCommentMapper;


    private static final Set<String> VALID_SEARCH_TYPES =
            Set.of(
                    "all",
                    "content",
                    "author",
                    "boardTitle"
            );

    private static final Set<String> VALID_STATUSES =
            Set.of(
                    "ALL",
                    "ACTIVE",
                    "DELETED"
            );

    private static final Set<String> VALID_COMMENT_TYPES =
            Set.of(
                    "ALL",
                    "COMMENT",
                    "REPLY"
            );

    private static final int MAX_PAGE_SIZE = 100;

    private static final int MAX_KEYWORD_LENGTH = 100;


    // =====================================
    // 관리자 댓글 목록 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getComments(
            AdminCommentSearchDTO search) {

        if (search == null) {

            search = new AdminCommentSearchDTO();
        }

        validateSearch(search);

        long offset =
                (long) search.getPage()
                * search.getSize();

        search.setOffset(offset);

        long totalElements =
                adminCommentMapper.countComments(search);

        List<AdminCommentResponseDTO> content =
                adminCommentMapper.findComments(search);

        long totalPages =
                totalElements / search.getSize();

        if (totalElements % search.getSize() != 0) {

            totalPages++;
        }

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
    // 관리자 댓글 삭제
    // =====================================

    @Override
    @Transactional
    public void deleteComment(Long commentId) {

        if (commentId == null || commentId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 댓글 ID입니다."
            );
        }

        int updatedCount =
                adminCommentMapper.deleteComment(commentId);

        if (updatedCount > 0) {

            return;
        }

        if (!adminCommentMapper.existsComment(commentId)) {

            throw new BusinessException(
                    ErrorCode.COMMENT_NOT_FOUND,
                    "존재하지 않는 댓글입니다."
            );
        }

        // 이미 삭제된 댓글은 성공 처리
    }


    // =====================================
    // 검색 조건 검증
    // =====================================

    private void validateSearch(
            AdminCommentSearchDTO search) {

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

        // 게시글 ID 검증

        if (search.getBoardId() != null
                && search.getBoardId() <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 게시글 ID입니다."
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

            if ("boardtitle".equals(searchType)) {

                searchType = "boardTitle";
            }
        }

        if (!VALID_SEARCH_TYPES.contains(searchType)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 검색 유형입니다."
            );
        }

        search.setSearchType(searchType);

        // 댓글 상태 검증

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
                    "올바르지 않은 댓글 상태입니다."
            );
        }

        search.setStatus(status);

        // 댓글 유형 검증

        String commentType = search.getCommentType();

        if (commentType == null
                || commentType.isBlank()) {

            commentType = "ALL";

        } else {

            commentType = commentType.trim()
                    .toUpperCase(Locale.ROOT);
        }

        if (!VALID_COMMENT_TYPES.contains(commentType)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 댓글 유형입니다."
            );
        }

        search.setCommentType(commentType);
    }
}