// =====================================
// 체크리스트 계약 단계
// =====================================

export type ChecklistStage =
  | "BEFORE_CONTRACT"
  | "CONTRACT_DAY"
  | "AFTER_CONTRACT"
  | "MOVE_IN";

// =====================================
// 체크리스트 필수 여부
// =====================================

export type RequirementType = "REQUIRED" | "OPTIONAL" | "CONDITIONAL";

// =====================================
// 체크 상태
// =====================================

export type CheckStatus = "PENDING" | "COMPLETED" | "NOT_APPLICABLE";

// =====================================
// 체크리스트 조회 응답
// =====================================

export interface ChecklistItem {
  itemId: number;
  stage: ChecklistStage;
  title: string;
  description: string | null;
  linkUrl: string | null;
  requirementType: RequirementType;
  sortOrder: number;
  checkStatus: CheckStatus;
  checkedAt: string | null;
}

// =====================================
// 개별 상태 변경 요청
// =====================================

export interface ChecklistUpdateRequest {
  checkStatus: CheckStatus;
}

// =====================================
// 개별 상태 변경 응답
// =====================================

export interface ChecklistUpdateResponse {
  itemId: number;
  checkStatus: CheckStatus;
  checkedAt: string | null;
}

// =====================================
// 일괄 저장 및 병합 항목
// =====================================

export interface ChecklistMergeItem {
  itemId: number;
  checkStatus: CheckStatus;
}

// =====================================
// 일괄 저장 및 병합 요청
// =====================================

export interface ChecklistMergeRequest {
  items: ChecklistMergeItem[];
}

// =====================================
// 체크리스트 진행률
// =====================================

export interface ChecklistProgress {
  total: number;
  completed: number;
  pending: number;
  notApplicable: number;
  progress: number;
}

// =====================================
// 비회원 체크 상태 저장 구조
// =====================================

export type GuestChecklist = Record<number, CheckStatus>;
