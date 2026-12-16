import axiosInstance from "./axiosInstance";

import type { ApiResponse, PageResponse } from "../types/api";

import type {
  DiagnosisRequest,
  DiagnosisResult,
  DiagnosisSaveRequest,
  DiagnosisSaveResult,
  DiagnosisHistoryItem,
  DiagnosisHistoryDetail,
} from "../types/diagnosis";

// =====================================
// 종합 전세 안전 진단 실행
// =====================================

export async function analyzeDiagnosis(
  request: DiagnosisRequest,
): Promise<DiagnosisResult> {
  const response = await axiosInstance.post<ApiResponse<DiagnosisResult>>(
    "/diagnoses/analyze",
    request,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "진단에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 진단 결과 저장
// =====================================

export async function saveDiagnosis(
  analysisToken: string,
): Promise<DiagnosisSaveResult> {
  const request: DiagnosisSaveRequest = {
    analysisToken,
  };

  const response = await axiosInstance.post<ApiResponse<DiagnosisSaveResult>>(
    "/diagnoses",
    request,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "진단 결과 저장에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 회원별 진단 이력 목록 조회
// =====================================

export async function getDiagnosisHistory(
  page: number = 0,
  size: number = 10,
): Promise<PageResponse<DiagnosisHistoryItem>> {
  const response = await axiosInstance.get<
    ApiResponse<PageResponse<DiagnosisHistoryItem>>
  >("/members/me/diagnoses", {
    params: {
      page,
      size,
    },
  });

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "진단 이력 조회에 실패했습니다.");
  }

  return response.data.data;
}

// =====================================
// 진단 이력 상세 조회
// =====================================

export async function getDiagnosisDetail(
  diagnosisId: number,
): Promise<DiagnosisHistoryDetail> {
  const response = await axiosInstance.get<ApiResponse<DiagnosisHistoryDetail>>(
    `/diagnoses/${diagnosisId}`,
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "진단 상세 조회에 실패했습니다.");
  }

  return response.data.data;
}
