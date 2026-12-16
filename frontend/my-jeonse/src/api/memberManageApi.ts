import axiosInstance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type {
  NicknameUpdateRequest,
  PasswordUpdateRequest,
  MemberWithdrawRequest,
} from "../types/memberManage";

// =====================================
// 닉네임 변경
// =====================================

export async function updateNickname(
  request: NicknameUpdateRequest,
): Promise<void> {
  const response = await axiosInstance.patch<ApiResponse<null>>(
    "/members/me",
    request,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "닉네임 변경에 실패했습니다.");
  }
}

// =====================================
// 비밀번호 변경
// =====================================

export async function updatePassword(
  request: PasswordUpdateRequest,
): Promise<void> {
  const response = await axiosInstance.patch<ApiResponse<null>>(
    "/members/me/password",
    request,
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "비밀번호 변경에 실패했습니다.");
  }
}

// =====================================
// 회원탈퇴
// =====================================

export async function withdrawMember(
  request: MemberWithdrawRequest,
): Promise<void> {
  const response = await axiosInstance.delete<ApiResponse<null>>(
    "/members/me",
    {
      data: request,
    },
  );

  if (!response.data.success) {
    throw new Error(response.data.message || "회원탈퇴에 실패했습니다.");
  }
}
