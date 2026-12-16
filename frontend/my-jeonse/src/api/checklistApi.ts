import instance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type {
  ChecklistItem,
  ChecklistUpdateRequest,
  ChecklistUpdateResponse,
  ChecklistMergeRequest,
} from "../types/checklist";

// =====================================
// 전체 체크리스트 조회
// =====================================

export async function getChecklists(): Promise<ChecklistItem[]> {
  const response =
    await instance.get<ApiResponse<ChecklistItem[]>>("/checklists");

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "체크리스트 조회에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 회원별 체크리스트 조회
// =====================================

export async function getMemberChecklists(): Promise<ChecklistItem[]> {
  const response = await instance.get<ApiResponse<ChecklistItem[]>>(
    "/members/me/checklists",
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(
      response.data.message || "회원 체크리스트 조회에 실패했습니다.",
    );
  }

  return response.data.data;
}

// =====================================
// 개별 체크 상태 변경
// =====================================

export async function updateChecklist(
  itemId: number,
  request: ChecklistUpdateRequest,
): Promise<ChecklistUpdateResponse> {
  const response = await instance.put<ApiResponse<ChecklistUpdateResponse>>(
    `/members/me/checklists/${itemId}`,
    request,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "체크 상태 변경에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 체크리스트 일괄 저장 및 병합
// =====================================

export async function mergeChecklists(
  request: ChecklistMergeRequest,
): Promise<ChecklistItem[]> {
  const response = await instance.put<ApiResponse<ChecklistItem[]>>(
    "/members/me/checklists",
    request,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "체크리스트 병합에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 회원 체크리스트 전체 초기화
// =====================================

export async function resetChecklists(): Promise<void> {
  const response = await instance.delete<ApiResponse<null>>(
    "/members/me/checklists",
  );

  if (!response.data.success) {
    throw new Error(
      response.data.message || "체크리스트 초기화에 실패했습니다.",
    );
  }
}
