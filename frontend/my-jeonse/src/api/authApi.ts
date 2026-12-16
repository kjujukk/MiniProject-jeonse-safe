import instance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type {
  SignupRequest,
  LoginRequest,
  LoginResponse,
  Member,
} from "../types/auth";

// =====================================
// 회원가입
// =====================================

export const signup = async (request: SignupRequest): Promise<Member> => {
  const response = await instance.post<ApiResponse<Member>>(
    "/auth/signup",
    request,
  );

  if (!response.data.success || response.data.data === null) {
    throw new Error(response.data.message);
  }

  return response.data.data;
};

// =====================================
// 로그인
// =====================================

export const login = async (request: LoginRequest): Promise<LoginResponse> => {
  const response = await instance.post<ApiResponse<LoginResponse>>(
    "/auth/login",
    request,
  );

  if (!response.data.success || response.data.data === null) {
    throw new Error(response.data.message);
  }

  return response.data.data;
};

// =====================================
// 로그인 회원 정보 조회
// =====================================

export const getMyInfo = async (): Promise<Member> => {
  const response = await instance.get<ApiResponse<Member>>("/auth/me");

  if (!response.data.success || response.data.data === null) {
    throw new Error(response.data.message);
  }

  return response.data.data;
};

// =====================================
// 로그아웃
// =====================================

export const logout = async (): Promise<void> => {
  const response = await instance.post<ApiResponse<null>>("/auth/logout");

  if (!response.data.success) {
    throw new Error(response.data.message);
  }
};
