import type {
  ChecklistItem,
  ChecklistStage,
  RequirementType,
  CheckStatus,
  ChecklistProgress,
} from "../types/checklist";

// =====================================
// 계약 단계 순서
// =====================================

export const CHECKLIST_STAGES: ChecklistStage[] = [
  "BEFORE_CONTRACT",
  "CONTRACT_DAY",
  "MOVE_IN",
  "AFTER_CONTRACT",
];

// =====================================
// 계약 단계 한글명
// =====================================

export const STAGE_LABELS: Record<ChecklistStage, string> = {
  BEFORE_CONTRACT: "계약 전",
  CONTRACT_DAY: "계약 당일",
  AFTER_CONTRACT: "계약 후",
  MOVE_IN: "입주 시",
};

// =====================================
// 필수 여부 한글명
// =====================================

export const REQUIREMENT_LABELS: Record<RequirementType, string> = {
  REQUIRED: "필수",
  OPTIONAL: "선택",
  CONDITIONAL: "조건부 필수",
};

// =====================================
// 체크 상태 한글명
// =====================================

export const STATUS_LABELS: Record<CheckStatus, string> = {
  PENDING: "미확인",
  COMPLETED: "확인 완료",
  NOT_APPLICABLE: "해당 없음",
};

// =====================================
// 계약 단계별 항목 조회
// =====================================

export function getItemsByStage(
  items: ChecklistItem[],
  stage: ChecklistStage,
): ChecklistItem[] {
  return items
    .filter((item) => item.stage === stage)
    .sort((a, b) => a.sortOrder - b.sortOrder || a.itemId - b.itemId);
}

// =====================================
// 체크리스트 진행률 계산
// =====================================

export function calculateChecklistProgress(
  items: ChecklistItem[],
): ChecklistProgress {
  const total = items.length;

  const completed = items.filter(
    (item) => item.checkStatus === "COMPLETED",
  ).length;

  const notApplicable = items.filter(
    (item) => item.checkStatus === "NOT_APPLICABLE",
  ).length;

  const pending = items.filter((item) => item.checkStatus === "PENDING").length;

  const applicableTotal = total - notApplicable;

  const progress =
    applicableTotal > 0 ? Math.round((completed / applicableTotal) * 100) : 0;

  return {
    total,
    completed,
    pending,
    notApplicable,
    progress,
  };
}

// =====================================
// 해당 없음 선택 가능 여부
// =====================================

export function canSelectNotApplicable(
  requirementType: RequirementType,
): boolean {
  return requirementType === "OPTIONAL" || requirementType === "CONDITIONAL";
}
