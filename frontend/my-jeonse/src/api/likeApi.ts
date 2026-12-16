import axiosInstance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type { BoardLikeResponse } from "../types/like";

// =====================================
// 좋아요 등록
// =====================================

export async function addLike(boardId: number): Promise<BoardLikeResponse> {
  const response = await axiosInstance.put<ApiResponse<BoardLikeResponse>>(
    `/boards/${boardId}/likes/me`,
  );

  const result = response.data;

  if (!result.success || result.data === null) {
    throw new Error(result.message || "좋아요 등록에 실패했습니다.");
  }

  return result.data;
}

// =====================================
// 좋아요 취소
// =====================================

export async function removeLike(boardId: number): Promise<BoardLikeResponse> {
  const response = await axiosInstance.delete<ApiResponse<BoardLikeResponse>>(
    `/boards/${boardId}/likes/me`,
  );

  const result = response.data;

  if (!result.success || result.data === null) {
    throw new Error(result.message || "좋아요 취소에 실패했습니다.");
  }

  return result.data;
}
