package org.cloud.jeonse.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.BoardLikeDTO;
import org.cloud.jeonse.dto.BoardLikeResponseDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.BoardLikeMapper;
import org.cloud.jeonse.service.BoardLikeService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardLikeServiceImpl
        implements BoardLikeService {

    private final BoardLikeMapper boardLikeMapper;


    // =====================================
    // 좋아요 등록
    // =====================================

    @Override
    @Transactional
    public BoardLikeResponseDTO addLike(
            Long boardId,
            Long memberId
    ) {

        validateBoardId(boardId);
        validateMemberId(memberId);

        // 게시글 잠금 및 존재 여부 확인
        lockBoard(boardId);

        // 기존 좋아요 등록 여부 확인
        int exists = boardLikeMapper.existsLike(
                boardId,
                memberId
        );

        // 등록되지 않은 경우에만 INSERT
        if (exists == 0) {

            BoardLikeDTO boardLike =
                    new BoardLikeDTO();

            boardLike.setBoardId(boardId);
            boardLike.setMemberId(memberId);

            boardLikeMapper.insertLike(boardLike);
        }

        // 전체 좋아요 개수 조회
        long likeCount =
                boardLikeMapper.countLikesByBoardId(
                        boardId
                );

        return new BoardLikeResponseDTO(
                boardId,
                true,
                likeCount
        );
    }


    // =====================================
    // 좋아요 취소
    // =====================================

    @Override
    @Transactional
    public BoardLikeResponseDTO removeLike(
            Long boardId,
            Long memberId
    ) {

        validateBoardId(boardId);
        validateMemberId(memberId);

        // 게시글 잠금 및 존재 여부 확인
        lockBoard(boardId);

        // 본인의 좋아요만 삭제
        boardLikeMapper.deleteLike(
                boardId,
                memberId
        );

        // 전체 좋아요 개수 조회
        long likeCount =
                boardLikeMapper.countLikesByBoardId(
                        boardId
                );

        return new BoardLikeResponseDTO(
                boardId,
                false,
                likeCount
        );
    }


    // =====================================
    // 게시글 잠금
    // =====================================

    private void lockBoard(Long boardId) {

        Long lockedBoardId =
                boardLikeMapper.lockActiveBoard(
                        boardId
                );

        if (lockedBoardId == null) {

            throw new BusinessException(
                    ErrorCode.BOARD_NOT_FOUND,
                    "게시글을 찾을 수 없습니다."
            );
        }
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
}