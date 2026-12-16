import instance from "./axiosInstance";

import type { ApiResponse, PageResponse } from "../types/api";

import type {
  BoardListItem,
  BoardDetail,
  BoardSearchParams,
  BoardRequest,
  BoardCreateResponse,
} from "../types/board";

// =====================================
// 게시글 목록 조회
// =====================================

export async function getBoards(
  params: BoardSearchParams = {},
): Promise<PageResponse<BoardListItem>> {
  const response = await instance.get<ApiResponse<PageResponse<BoardListItem>>>(
    "/boards",
    {
      params: {
        category: params.category === "ALL" ? undefined : params.category,

        searchType: params.searchType ?? "title",

        keyword: params.keyword?.trim() || undefined,

        page: params.page ?? 0,

        size: params.size ?? 10,

        sort: params.sort ?? "latest",
      },
    },
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(
      response.data.message || "게시글 목록 조회에 실패했습니다.",
    );
  }

  return response.data.data;
}

// =====================================
// 게시글 상세 조회
// =====================================

export async function getBoardDetail(boardId: number): Promise<BoardDetail> {
  const response = await instance.get<ApiResponse<BoardDetail>>(
    `/boards/${boardId}`,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "게시글 조회에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 게시글 작성
// =====================================

export async function createBoard(
  request: BoardRequest,
): Promise<BoardCreateResponse> {
  const response = await instance.post<ApiResponse<BoardCreateResponse>>(
    "/boards",
    request,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "게시글 작성에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 게시글 수정
// =====================================

export async function updateBoard(
  boardId: number,
  request: BoardRequest,
): Promise<void> {
  const response = await instance.put<ApiResponse<null>>(
    `/boards/${boardId}`,
    request,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "게시글 수정에 실패했습니다.");
  }
}

// =====================================
// 게시글 삭제
// =====================================

export async function deleteBoard(boardId: number): Promise<void> {
  const response = await instance.delete<ApiResponse<null>>(
    `/boards/${boardId}`,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "게시글 삭제에 실패했습니다.");
  }
}
