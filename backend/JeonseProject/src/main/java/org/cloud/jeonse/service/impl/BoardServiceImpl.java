package org.cloud.jeonse.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.cloud.jeonse.dto.BoardDTO;
import org.cloud.jeonse.dto.BoardSearchDTO;
import org.cloud.jeonse.dto.BoardRequestDTO;
import org.cloud.jeonse.dto.BoardListResponseDTO;
import org.cloud.jeonse.dto.BoardDetailResponseDTO;
import org.cloud.jeonse.dto.BoardCreateResponseDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BoardMapper;
import org.cloud.jeonse.service.BoardService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardServiceImpl implements BoardService {

    private final BoardMapper boardMapper;

    // =====================================
    // 게시판 설정
    // =====================================

    private static final Set<String> CATEGORIES =
            Set.of(
                "FREE",
                "QNA",
                "REVIEW",
                "WARNING"
            );

    private static final Set<String> SEARCH_TYPES =
            Set.of(
                "title",
                "content",
                "author",
                "all"
            );

    private static final Set<String> SORT_TYPES =
            Set.of(
                "latest",
                "views",
                "likes"
            );

    private static final int MAX_PAGE_SIZE = 100;

    private static final int MAX_KEYWORD_LENGTH = 100;

    private static final int MAX_TITLE_LENGTH = 200;

    private static final int MAX_CONTENT_LENGTH = 10000;


    // =====================================
    // 게시글 목록 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBoards(
            BoardSearchDTO search) {

        validateSearch(search);

        // 전체 게시글 개수
        long totalElements =
                boardMapper.countBoards(search);

        // 게시글 목록
        List<BoardListResponseDTO> content =
                boardMapper.findBoards(search);

        // 전체 페이지 수
        long totalPages =
                (totalElements + search.getSize() - 1)
                / search.getSize();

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
    // 게시글 상세 조회
    // =====================================

    @Override
    @Transactional
    public BoardDetailResponseDTO getBoardDetail(
            Long boardId,
            Long memberId) {

        validateBoardId(boardId);

        // 조회수 증가
        int updated =
                boardMapper.increaseViewCount(boardId);

        if (updated == 0) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다.");
        }

        // 조회수가 반영된 상세 정보 조회
        BoardDetailResponseDTO result =
                boardMapper.findBoardDetail(
                        boardId,
                        memberId);

        if (result == null) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다.");
        }

        return result;
    }


    // =====================================
    // 게시글 작성
    // =====================================

    @Override
    @Transactional
    public BoardCreateResponseDTO createBoard(
            Long memberId,
            BoardRequestDTO request) {

        validateMemberId(memberId);

        validateRequest(request);

        BoardDTO board = new BoardDTO();

        board.setMemberId(memberId);

        board.setCategory(request.getCategory());

        board.setTitle(request.getTitle().trim());

        board.setContent(request.getContent().trim());

        board.setViewCount(0);

        board.setIsDeleted(false);

        boardMapper.insertBoard(board);

        return new BoardCreateResponseDTO(
                board.getBoardId());
    }


    // =====================================
    // 게시글 수정
    // =====================================

    @Override
    @Transactional
    public void updateBoard(
            Long boardId,
            Long memberId,
            BoardRequestDTO request) {

        validateBoardId(boardId);

        validateMemberId(memberId);

        validateRequest(request);

        // 게시글 존재 여부 및 작성자 확인
        BoardDTO board =
                validateOwner(boardId, memberId);

        board.setCategory(request.getCategory());

        board.setTitle(request.getTitle().trim());

        board.setContent(request.getContent().trim());

        int updated =
                boardMapper.updateBoard(board);

        if (updated == 0) {

            // 동시에 삭제되었는지 다시 확인
            validateOwner(boardId, memberId);
        }
    }


    // =====================================
    // 게시글 삭제
    // =====================================

    @Override
    @Transactional
    public void deleteBoard(
            Long boardId,
            Long memberId) {

        validateBoardId(boardId);

        validateMemberId(memberId);

        validateOwner(boardId, memberId);

        int deleted =
                boardMapper.deleteBoard(
                        boardId,
                        memberId);

        if (deleted == 0) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다.");
        }
    }


    // =====================================
    // 작성자 권한 확인
    // =====================================

    private BoardDTO validateOwner(
            Long boardId,
            Long memberId) {

        BoardDTO board =
                boardMapper.findById(boardId);

        if (board == null) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다.");
        }

        if (!memberId.equals(board.getMemberId())) {

            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "게시글 작성자만 수정하거나 삭제할 수 있습니다.");
        }

        return board;
    }


    // =====================================
    // 게시글 ID 검증
    // =====================================

    private void validateBoardId(Long boardId) {

        if (boardId == null || boardId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 게시글 ID입니다.");
        }
    }


    // =====================================
    // 회원 ID 검증
    // =====================================

    private void validateMemberId(Long memberId) {

        if (memberId == null || memberId <= 0) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "로그인이 필요합니다.");
        }
    }


    // =====================================
    // 게시글 작성 및 수정 요청 검증
    // =====================================

    private void validateRequest(
            BoardRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "게시글 정보를 입력해 주세요.");
        }

        // 카테고리 검증
        if (request.getCategory() == null
                || !CATEGORIES.contains(
                        request.getCategory())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 카테고리입니다.");
        }

        // 제목 검증
        if (request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getTitle().length()
                    > MAX_TITLE_LENGTH) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "제목은 1자 이상 200자 이하로 입력해 주세요.");
        }

        // 본문 검증
        if (request.getContent() == null
                || request.getContent().isBlank()
                || request.getContent().length()
                    > MAX_CONTENT_LENGTH) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "본문은 1자 이상 10,000자 이하로 입력해 주세요.");
        }
    }


    // =====================================
    // 게시글 검색 조건 검증
    // =====================================

    private void validateSearch(
            BoardSearchDTO search) {

        if (search == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "검색 조건이 올바르지 않습니다.");
        }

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
                    "페이지 번호는 0 이상이어야 합니다.");
        }

        // 페이지 크기 검증
        if (search.getSize() < 1
                || search.getSize() > MAX_PAGE_SIZE) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "페이지 크기는 1 이상 100 이하여야 합니다.");
        }

        // 카테고리 정리
        String category = search.getCategory();

        if (category != null) {

            category = category.trim()
                    .toUpperCase(Locale.ROOT);

            if (category.isEmpty()
                    || "ALL".equals(category)) {

                category = null;

            } else if (!CATEGORIES.contains(category)) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "올바르지 않은 카테고리입니다.");
            }
        }

        search.setCategory(category);

        // 검색 조건 정리
        String searchType = search.getSearchType();

        if (searchType == null
                || searchType.isBlank()) {

            searchType = "title";

        } else {

            searchType = searchType.trim()
                    .toLowerCase(Locale.ROOT);
        }

        if (!SEARCH_TYPES.contains(searchType)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 검색 조건입니다.");
        }

        search.setSearchType(searchType);

        // 검색어 정리
        String keyword = search.getKeyword();

        if (keyword != null) {

            keyword = keyword.trim();

            if (keyword.isEmpty()) {

                keyword = null;

            } else if (
                    keyword.length() > MAX_KEYWORD_LENGTH) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "검색어는 100자 이하로 입력해 주세요.");
            }
        }

        search.setKeyword(keyword);

        // 정렬 조건 정리
        String sort = search.getSort();

        if (sort == null || sort.isBlank()) {

            sort = "latest";

        } else {

            sort = sort.trim()
                    .toLowerCase(Locale.ROOT);
        }

        if (!SORT_TYPES.contains(sort)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 정렬 조건입니다.");
        }

        search.setSort(sort);

        // SQL OFFSET 계산
        long offset =
                (long) search.getPage()
                * search.getSize();

        search.setOffset(offset);
    }
}