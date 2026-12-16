import axiosInstance from "./axiosInstance";

import type { ApiResponse, PageResponse } from "../types/api";

import type { BoardListItem } from "../types/board";

import type {
  MemberActivitySummary,
  MemberComment,
  MemberLikedBoard,
} from "../types/memberActivity";

// =====================================
// 공통 응답 처리
// =====================================

function unwrapResponse<T>(response: ApiResponse<T>): T {
  if (!response.success || response.data === null) {
    throw new Error(response.message || "활동 조회에 실패했습니다.");
  }

  return response.data;
}

// =====================================
// 회원 활동 요약
// =====================================

export async function getMemberActivitySummary(): Promise<MemberActivitySummary> {
  const response = await axiosInstance.get<ApiResponse<MemberActivitySummary>>(
    "/members/me/summary",
  );

  return unwrapResponse(response.data);
}

// =====================================
// 작성한 게시글
// =====================================

export async function getMyBoards(
  page = 0,
  size = 10,
): Promise<PageResponse<BoardListItem>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<BoardListItem>>
  >("/members/me/boards", {
    params: { page, size },
  });

  return unwrapResponse(response.data);
}

// =====================================
// 작성한 댓글
// =====================================

export async function getMyComments(
  page = 0,
  size = 10,
): Promise<PageResponse<MemberComment>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<MemberComment>>
  >("/members/me/comments", {
    params: { page, size },
  });

  return unwrapResponse(response.data);
}

// =====================================
// 좋아요한 게시글
// =====================================

export async function getMyLikes(
  page = 0,
  size = 10,
): Promise<PageResponse<MemberLikedBoard>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<MemberLikedBoard>>
  >("/members/me/likes", {
    params: { page, size },
  });

  return unwrapResponse(response.data);
}
