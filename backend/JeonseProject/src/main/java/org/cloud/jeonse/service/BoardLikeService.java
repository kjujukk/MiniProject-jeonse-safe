package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.BoardLikeResponseDTO;

public interface BoardLikeService {

    // 좋아요 등록
    BoardLikeResponseDTO addLike(
        Long boardId,
        Long memberId
    );

    // 좋아요 취소
    BoardLikeResponseDTO removeLike(
        Long boardId,
        Long memberId
    );
}