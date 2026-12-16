import type {
  CheckStatus,
  GuestChecklist,
  ChecklistMergeItem,
} from "../types/checklist";

const STORAGE_KEY = "jeonse_guest_checklist";

// =====================================
// 체크 상태 유효성 검사
// =====================================

function isValidStatus(value: unknown): value is CheckStatus {
  return (
    value === "PENDING" || value === "COMPLETED" || value === "NOT_APPLICABLE"
  );
}

// =====================================
// 비회원 체크리스트 불러오기
// =====================================

export function getGuestChecklist(): GuestChecklist {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);

    if (!stored) {
      return {};
    }

    const parsed: unknown = JSON.parse(stored);

    if (
      typeof parsed !== "object" ||
      parsed === null ||
      Array.isArray(parsed)
    ) {
      return {};
    }

    const result: GuestChecklist = {};

    for (const [key, value] of Object.entries(parsed)) {
      const itemId = Number(key);

      if (Number.isSafeInteger(itemId) && itemId > 0 && isValidStatus(value)) {
        result[itemId] = value;
      }
    }

    return result;
  } catch {
    return {};
  }
}

// =====================================
// 비회원 체크 상태 전체 저장
// =====================================

export function saveGuestChecklist(checklist: GuestChecklist): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(checklist));
}

// =====================================
// 비회원 개별 체크 상태 변경
// =====================================

export function updateGuestChecklist(
  itemId: number,
  checkStatus: CheckStatus,
): GuestChecklist {
  if (
    !Number.isSafeInteger(itemId) ||
    itemId <= 0 ||
    !isValidStatus(checkStatus)
  ) {
    throw new Error("잘못된 체크리스트 정보입니다.");
  }

  const checklist = getGuestChecklist();

  if (checkStatus === "PENDING") {
    delete checklist[itemId];
  } else {
    checklist[itemId] = checkStatus;
  }

  saveGuestChecklist(checklist);

  return checklist;
}

// =====================================
// 비회원 체크 상태 초기화
// =====================================

export function clearGuestChecklist(): void {
  localStorage.removeItem(STORAGE_KEY);
}

// =====================================
// 회원 병합 요청용 데이터 변환
// =====================================

export function getGuestMergeItems(): ChecklistMergeItem[] {
  const checklist = getGuestChecklist();

  return Object.entries(checklist)
    .filter(([, status]) => status !== "PENDING")
    .map(([itemId, checkStatus]) => ({
      itemId: Number(itemId),
      checkStatus,
    }));
}

// =====================================
// 비회원 저장 데이터 존재 여부
// =====================================

export function hasGuestChecklist(): boolean {
  return getGuestMergeItems().length > 0;
}
