import axiosInstance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type {
  BoardComment,
  CommentCreateRequest,
  CommentCreateResponse,
  CommentUpdateRequest,
} from "../types/comment";

// =====================================
// 댓글 및 대댓글 목록 조회
// =====================================

export async function getComments(boardId: number): Promise<BoardComment[]> {
  const response = await axiosInstance.get<ApiResponse<BoardComment[]>>(
    `/boards/${boardId}/comments`,
  );

  const result = response.data;

  if (!result.success || result.data === null) {
    throw new Error(result.message || "댓글 목록을 불러오지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 댓글 및 대댓글 등록
// =====================================

export async function createComment(
  boardId: number,
  request: CommentCreateRequest,
): Promise<CommentCreateResponse> {
  const response = await axiosInstance.post<ApiResponse<CommentCreateResponse>>(
    `/boards/${boardId}/comments`,
    request,
  );

  const result = response.data;

  if (!result.success || result.data === null) {
    throw new Error(result.message || "댓글 등록에 실패했습니다.");
  }

  return result.data;
}

// =====================================
// 댓글 수정
// =====================================

export async function updateComment(
  commentId: number,
  request: CommentUpdateRequest,
): Promise<void> {
  const response = await axiosInstance.patch<ApiResponse<null>>(
    `/comments/${commentId}`,
    request,
  );

  const result = response.data;

  if (!result.success) {
    throw new Error(result.message || "댓글 수정에 실패했습니다.");
  }
}

// =====================================
// 댓글 삭제
// =====================================

export async function deleteComment(commentId: number): Promise<void> {
  const response = await axiosInstance.delete<ApiResponse<null>>(
    `/comments/${commentId}`,
  );

  const result = response.data;

  if (!result.success) {
    throw new Error(result.message || "댓글 삭제에 실패했습니다.");
  }
}
