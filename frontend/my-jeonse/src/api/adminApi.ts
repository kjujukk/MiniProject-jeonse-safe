import axiosInstance from "./axiosInstance";

import type { ApiResponse, PageResponse } from "../types/api";

import type {
  AdminDashboard,
  AdminMember,
  AdminMemberSearch,
  AdminBoard,
  AdminBoardSearch,
  AdminComment,
  AdminCommentSearch,
  AdminChecklistItem,
  AdminChecklistRequest,
  AdminChecklistStatusRequest,
  AdminDataStatus,
  AdminBatchJob,
  AdminBatchSearch,
} from "../types/admin";

// =====================================
// 관리자 대시보드 조회
// =====================================

export async function getAdminDashboard(): Promise<AdminDashboard> {
  const response =
    await axiosInstance.get<ApiResponse<AdminDashboard>>("/admin/dashboard");

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "관리자 대시보드를 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 회원 목록 조회
// =====================================

export async function getAdminMembers(
  search: AdminMemberSearch = {},
): Promise<PageResponse<AdminMember>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<AdminMember>>
  >("/admin/members", {
    params: {
      keyword: search.keyword?.trim() || undefined,

      role: search.role === "ALL" ? undefined : search.role,

      status: search.status ?? "ALL",

      page: search.page ?? 0,

      size: search.size ?? 10,
    },
  });

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "회원 목록을 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 게시글 목록 조회
// =====================================

export async function getAdminBoards(
  search: AdminBoardSearch = {},
): Promise<PageResponse<AdminBoard>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<AdminBoard>>
  >("/admin/boards", {
    params: {
      keyword: search.keyword?.trim() || undefined,

      searchType: search.searchType ?? "all",

      category: search.category === "ALL" ? undefined : search.category,

      status: search.status ?? "ALL",

      page: search.page ?? 0,

      size: search.size ?? 10,
    },
  });

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "게시글 목록을 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 게시글 삭제
// =====================================

export async function deleteAdminBoard(boardId: number): Promise<void> {
  const response = await axiosInstance.delete<ApiResponse<null>>(
    `/admin/boards/${boardId}`,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "게시글을 삭제하지 못했습니다.");
  }
}

// =====================================
// 관리자 댓글 목록 조회
// =====================================

export async function getAdminComments(
  search: AdminCommentSearch = {},
): Promise<PageResponse<AdminComment>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<AdminComment>>
  >("/admin/comments", {
    params: {
      keyword: search.keyword?.trim() || undefined,

      searchType: search.searchType ?? "all",

      status: search.status ?? "ALL",

      commentType: search.commentType ?? "ALL",

      boardId: search.boardId,

      page: search.page ?? 0,

      size: search.size ?? 10,
    },
  });

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "댓글 목록을 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 댓글 삭제
// =====================================

export async function deleteAdminComment(commentId: number): Promise<void> {
  const response = await axiosInstance.delete<ApiResponse<null>>(
    `/admin/comments/${commentId}`,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "댓글을 삭제하지 못했습니다.");
  }
}

// =====================================
// 관리자 체크리스트 전체 조회
// =====================================

export async function getAdminChecklists(): Promise<AdminChecklistItem[]> {
  const response =
    await axiosInstance.get<ApiResponse<AdminChecklistItem[]>>(
      "/admin/checklists",
    );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "체크리스트 목록을 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 체크리스트 등록
// =====================================

export async function createAdminChecklist(
  request: AdminChecklistRequest,
): Promise<AdminChecklistItem> {
  const response = await axiosInstance.post<ApiResponse<AdminChecklistItem>>(
    "/admin/checklists",
    request,
  );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "체크리스트를 등록하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 체크리스트 수정
// =====================================

export async function updateAdminChecklist(
  itemId: number,
  request: AdminChecklistRequest,
): Promise<AdminChecklistItem> {
  const response = await axiosInstance.put<ApiResponse<AdminChecklistItem>>(
    `/admin/checklists/${itemId}`,
    request,
  );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "체크리스트를 수정하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 관리자 체크리스트 활성 상태 변경
// =====================================

export async function updateAdminChecklistStatus(
  itemId: number,
  request: AdminChecklistStatusRequest,
): Promise<AdminChecklistItem> {
  const response = await axiosInstance.patch<ApiResponse<AdminChecklistItem>>(
    `/admin/checklists/${itemId}/status`,
    request,
  );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "체크리스트 상태를 변경하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 외부 데이터 현황
// =====================================

export async function getAdminDataStatus(): Promise<AdminDataStatus[]> {
  const response =
    await axiosInstance.get<ApiResponse<AdminDataStatus[]>>(
      "/admin/data-status",
    );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(
      result.message || "외부 데이터 현황을 조회하지 못했습니다.",
    );
  }

  return result.data;
}

// =====================================
// 배치 실행 목록
// =====================================

export async function getAdminBatchJobs(
  search: AdminBatchSearch = {},
): Promise<PageResponse<AdminBatchJob>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<AdminBatchJob>>
  >("/admin/batch-jobs", {
    params: search,
  });

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(result.message || "배치 작업 목록을 조회하지 못했습니다.");
  }

  return result.data;
}

// =====================================
// 배치 실행 상세
// =====================================

export async function getAdminBatchJobDetail(
  jobId: number,
): Promise<AdminBatchJob> {
  const response = await axiosInstance.get<ApiResponse<AdminBatchJob>>(
    `/admin/batch-jobs/${jobId}`,
  );

  const result = response.data;

  if (!result.success || result.data == null) {
    throw new Error(
      result.message || "배치 작업 상세 정보를 조회하지 못했습니다.",
    );
  }

  return result.data;
}

// =====================================
// 실패 배치 재실행
// =====================================

export async function retryAdminBatchJob(jobId: number): Promise<void> {
  const response = await axiosInstance.post<ApiResponse<null>>(
    `/admin/batch-jobs/${jobId}/retry`,
    null,
    {
      timeout: 0,
    },
  );

  if (!response.data.success) {
    throw new Error(
      response.data.message || "배치 작업을 재실행하지 못했습니다.",
    );
  }
}
