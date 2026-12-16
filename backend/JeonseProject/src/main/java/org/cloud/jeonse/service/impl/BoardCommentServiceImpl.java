package org.cloud.jeonse.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.BoardCommentDTO;
import org.cloud.jeonse.dto.BoardCommentResponseDTO;
import org.cloud.jeonse.dto.BoardCommentRequestDTO;
import org.cloud.jeonse.dto.BoardCommentUpdateRequestDTO;
import org.cloud.jeonse.dto.BoardCommentCreateResponseDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BoardCommentMapper;
import org.cloud.jeonse.service.BoardCommentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardCommentServiceImpl
        implements BoardCommentService {

    private final BoardCommentMapper boardCommentMapper;

    private static final int MAX_CONTENT_LENGTH = 1000;


    // =====================================
    // 댓글 및 대댓글 목록 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<BoardCommentResponseDTO> getComments(
            Long boardId,
            Long memberId
    ) {

        validateBoardId(boardId);

        // 게시글 존재 여부 확인
        if (boardCommentMapper.existsActiveBoard(boardId) == 0) {
            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다."
            );
        }

        // 평면 댓글 목록 조회
        List<BoardCommentResponseDTO> comments =
                boardCommentMapper.findCommentsByBoardId(
                        boardId,
                        memberId
                );

        // 부모 댓글 저장
        Map<Long, BoardCommentResponseDTO> parentMap =
                new LinkedHashMap<>();

        List<BoardCommentResponseDTO> result =
                new ArrayList<>();

        // 1. 일반 댓글 분리
        for (BoardCommentResponseDTO comment : comments) {

            comment.setReplies(new ArrayList<>());

            if (comment.getParentId() == null) {

                parentMap.put(
                        comment.getCommentId(),
                        comment
                );

                result.add(comment);
            }
        }

        // 2. 대댓글 연결
        for (BoardCommentResponseDTO comment : comments) {

            if (comment.getParentId() != null) {

                BoardCommentResponseDTO parent =
                        parentMap.get(comment.getParentId());

                if (parent != null) {
                    parent.getReplies().add(comment);
                }
            }
        }

        return result;
    }


    // =====================================
    // 댓글 및 대댓글 등록
    // =====================================

    @Override
    @Transactional
    public BoardCommentCreateResponseDTO createComment(
            Long boardId,
            Long memberId,
            BoardCommentRequestDTO request
    ) {

        validateBoardId(boardId);
        validateMemberId(memberId);

        if (request == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "댓글 등록 정보가 없습니다."
            );
        }

        String content =
                validateContent(request.getContent());

        // 게시글 잠금 및 존재 여부 확인
        lockBoard(boardId);

        Long parentId = request.getParentId();

        // 대댓글인 경우 부모 댓글 검증
        if (parentId != null) {

            validateCommentId(parentId);

            BoardCommentDTO parent =
                    boardCommentMapper.findByIdForUpdate(
                            parentId
                    );

            // 부모 댓글 존재 여부
            if (parent == null ||
                    Boolean.TRUE.equals(parent.getIsDeleted())) {

                throw new BusinessException(
                        ErrorCode.COMMENT_NOT_FOUND,
                        "부모 댓글을 찾을 수 없습니다."
                );
            }

            // 동일 게시글의 댓글인지 확인
            if (!boardId.equals(parent.getBoardId())) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "다른 게시글의 댓글에는 답글을 작성할 수 없습니다."
                );
            }

            // 최대 댓글 깊이 제한
            if (parent.getParentId() != null) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "대댓글에는 추가 답글을 작성할 수 없습니다."
                );
            }
        }

        // 댓글 등록 DTO 생성
        BoardCommentDTO comment = new BoardCommentDTO();

        comment.setBoardId(boardId);
        comment.setMemberId(memberId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setIsDeleted(false);

        boardCommentMapper.insertComment(comment);

        // 생성된 댓글 ID 반환
        return new BoardCommentCreateResponseDTO(
                comment.getBoardCommentId(),
                boardId,
                parentId
        );
    }


    // =====================================
    // 댓글 수정
    // =====================================

    @Override
    @Transactional
    public void updateComment(
            Long commentId,
            Long memberId,
            BoardCommentUpdateRequestDTO request
    ) {

        validateCommentId(commentId);
        validateMemberId(memberId);

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "댓글 수정 정보가 없습니다."
            );
        }

        String content =
                validateContent(request.getContent());

        // 댓글 존재 및 작성자 권한 검증
        BoardCommentDTO comment =
                lockOwnedComment(commentId, memberId);

        // 내용이 동일하면 수정하지 않음
        if (content.equals(comment.getContent())) {
            return;
        }

        comment.setContent(content);

        int updated =
                boardCommentMapper.updateComment(comment);

        if (updated == 0) {

            throw new BusinessException(
                    ErrorCode.COMMENT_NOT_FOUND,
                    "수정할 댓글을 찾을 수 없습니다."
            );
        }
    }


    // =====================================
    // 댓글 삭제
    // =====================================

    @Override
    @Transactional
    public void deleteComment(
            Long commentId,
            Long memberId
    ) {

        validateCommentId(commentId);
        validateMemberId(memberId);

        // 댓글 존재 및 작성자 권한 검증
        lockOwnedComment(commentId, memberId);

        // 소프트 삭제
        int deleted =
                boardCommentMapper.deleteComment(
                        commentId,
                        memberId
                );

        if (deleted == 0) {

            throw new BusinessException(
                    ErrorCode.COMMENT_NOT_FOUND,
                    "삭제할 댓글을 찾을 수 없습니다."
            );
        }
    }


    // =====================================
    // 게시글 잠금
    // =====================================

    private void lockBoard(Long boardId) {

        Long lockedBoardId =
                boardCommentMapper.lockActiveBoard(boardId);

        if (lockedBoardId == null) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다."
            );
        }
    }


    // =====================================
    // 댓글 잠금 및 작성자 검증
    // =====================================

    private BoardCommentDTO lockOwnedComment(
            Long commentId,
            Long memberId
    ) {

        // 게시글 ID 확인
        BoardCommentDTO existing =
                boardCommentMapper.findById(commentId);

        if (existing == null ||
                Boolean.TRUE.equals(existing.getIsDeleted())) {

            throw new BusinessException(
                    ErrorCode.COMMENT_NOT_FOUND,
                    "댓글을 찾을 수 없습니다."
            );
        }

        // 게시글을 먼저 잠금
        lockBoard(existing.getBoardId());

        // 댓글 잠금 후 최신 상태 확인
        BoardCommentDTO comment =
                boardCommentMapper.findByIdForUpdate(
                        commentId
                );

        if (comment == null ||
                Boolean.TRUE.equals(comment.getIsDeleted())) {

            throw new BusinessException(
                    ErrorCode.COMMENT_NOT_FOUND,
                    "댓글을 찾을 수 없습니다."
            );
        }

        // 작성자 본인 여부 확인
        if (!memberId.equals(comment.getMemberId())) {

            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "본인이 작성한 댓글만 수정하거나 삭제할 수 있습니다."
            );
        }

        return comment;
    }


    // =====================================
    // 게시글 ID 검증
    // =====================================

    private void validateBoardId(Long boardId) {

        if (boardId == null || boardId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "게시글 번호가 올바르지 않습니다."
            );
        }
    }


    // =====================================
    // 댓글 ID 검증
    // =====================================

    private void validateCommentId(Long commentId) {

        if (commentId == null || commentId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "댓글 번호가 올바르지 않습니다."
            );
        }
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
    // 댓글 내용 검증
    // =====================================

    private String validateContent(String content) {

        if (content == null || content.isBlank()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "댓글 내용을 입력해 주세요."
            );
        }

        if (content.length() > MAX_CONTENT_LENGTH) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "댓글은 1,000자 이하로 입력해 주세요."
            );
        }

        return content.strip();
    }
}