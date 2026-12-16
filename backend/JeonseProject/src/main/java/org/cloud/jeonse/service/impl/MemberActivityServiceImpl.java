package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.BoardListResponseDTO;
import org.cloud.jeonse.dto.MemberActivitySummaryDTO;
import org.cloud.jeonse.dto.MemberCommentResponseDTO;
import org.cloud.jeonse.dto.MemberLikedBoardResponseDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.MemberActivityMapper;
import org.cloud.jeonse.service.MemberActivityService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberActivityServiceImpl
        implements MemberActivityService {

    private final MemberActivityMapper memberActivityMapper;

    private static final int MAX_PAGE_SIZE = 100;

    // =====================================
    // 회원 활동 요약
    // =====================================

    @Override
    public MemberActivitySummaryDTO getSummary(
            Long memberId
    ) {

        validateMemberId(memberId);

        return memberActivityMapper.findSummary(memberId);
    }

    // =====================================
    // 작성한 게시글 목록
    // =====================================

    @Override
    public Map<String, Object> getMyBoards(
            Long memberId,
            int page,
            int size
    ) {

        validateMemberId(memberId);

        validatePagination(page, size);

        long offset = (long) page * size;

        long totalElements =
                memberActivityMapper.countMyBoards(memberId);

        List<BoardListResponseDTO> content =
                memberActivityMapper.findMyBoards(
                        memberId,
                        size,
                        offset
                );

        return createPageResponse(
                content,
                page,
                size,
                totalElements
        );
    }

    // =====================================
    // 작성한 댓글 목록
    // =====================================

    @Override
    public Map<String, Object> getMyComments(
            Long memberId,
            int page,
            int size
    ) {

        validateMemberId(memberId);

        validatePagination(page, size);

        long offset = (long) page * size;

        long totalElements =
                memberActivityMapper.countMyComments(memberId);

        List<MemberCommentResponseDTO> content =
                memberActivityMapper.findMyComments(
                        memberId,
                        size,
                        offset
                );

        return createPageResponse(
                content,
                page,
                size,
                totalElements
        );
    }

    // =====================================
    // 좋아요한 게시글 목록
    // =====================================

    @Override
    public Map<String, Object> getMyLikes(
            Long memberId,
            int page,
            int size
    ) {

        validateMemberId(memberId);

        validatePagination(page, size);

        long offset = (long) page * size;

        long totalElements =
                memberActivityMapper.countMyLikes(memberId);

        List<MemberLikedBoardResponseDTO> content =
                memberActivityMapper.findMyLikes(
                        memberId,
                        size,
                        offset
                );

        return createPageResponse(
                content,
                page,
                size,
                totalElements
        );
    }

    // =====================================
    // 회원 ID 검증
    // =====================================

    private void validateMemberId(Long memberId) {

        if (memberId == null || memberId <= 0) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "로그인이 필요한 서비스입니다."
            );
        }
    }

    // =====================================
    // 페이징 검증
    // =====================================

    private void validatePagination(
            int page,
            int size
    ) {

        if (page < 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "페이지 번호는 0 이상이어야 합니다."
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "페이지 크기는 1~100 사이여야 합니다."
            );
        }
    }

    // =====================================
    // 공통 페이징 응답 생성
    // =====================================

    private Map<String, Object> createPageResponse(
            List<?> content,
            int page,
            int size,
            long totalElements
    ) {

        long totalPages =
                totalElements / size
                + (totalElements % size == 0 ? 0 : 1);

        Map<String, Object> result =
                new LinkedHashMap<>();

        result.put("content", content);

        result.put("page", page);

        result.put("size", size);

        result.put("totalElements", totalElements);

        result.put("totalPages", totalPages);

        return result;
    }
}