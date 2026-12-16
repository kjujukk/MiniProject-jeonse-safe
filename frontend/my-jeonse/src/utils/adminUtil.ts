// =====================================
// 배치 작업명
// =====================================

export const BATCH_JOB_LABELS: Record<string, string> = {
  APT_SALE: "아파트 매매",
  APT_RENT: "아파트 전월세",

  RH_SALE: "연립·다세대 매매",
  RH_RENT: "연립·다세대 전월세",

  ROW_SALE: "연립·다세대 매매",
  ROW_RENT: "연립·다세대 전월세",

  REGION_STATS: "지역 통계 집계",
};

// =====================================
// 배치 실행 상태
// =====================================

export const BATCH_STATUS_LABELS: Record<string, string> = {
  SUCCESS: "성공",
  FAILED: "실패",
  RUNNING: "실행 중",
};

export const BATCH_STATUS_STYLES: Record<string, string> = {
  SUCCESS: "bg-green-50 text-green-700",
  FAILED: "bg-red-50 text-red-700",
  RUNNING: "bg-blue-50 text-blue-700",
};

// =====================================
// 숫자 포맷
// =====================================

export function formatAdminNumber(value: number | null | undefined): string {
  if (value == null || !Number.isFinite(value)) {
    return "-";
  }

  return value.toLocaleString("ko-KR");
}

// =====================================
// 날짜 및 시간 포맷
// =====================================

export function formatAdminDateTime(value: string | null | undefined): string {
  if (!value) {
    return "-";
  }

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "-";
  }

  return date.toLocaleString("ko-KR", {
    timeZone: "Asia/Seoul",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    hour12: false,
  });
}

// =====================================
// 대상 년월 포맷
// =====================================

export function formatTargetYm(value: string): string {
  if (!value || !/^\d{6}$/.test(value)) {
    return value || "-";
  }

  return `${value.slice(0, 4)}.${value.slice(4, 6)}`;
}

// =====================================
// 백분율 계산
// =====================================

export function calculatePercentage(value: number, total: number): number {
  if (total <= 0) {
    return 0;
  }

  return Math.min(100, Math.max(0, (value / total) * 100));
}

// =====================================
// 회원 권한 표시
// =====================================

export const MEMBER_ROLE_LABELS: Record<string, string> = {
  USER: "일반 회원",
  ADMIN: "관리자",
};

export const MEMBER_ROLE_STYLES: Record<string, string> = {
  USER: "bg-gray-100 text-gray-700",
  ADMIN: "bg-blue-50 text-blue-700",
};

// =====================================
// 회원 가입 방식
// =====================================

export const MEMBER_PROVIDER_LABELS: Record<string, string> = {
  LOCAL: "일반 가입",
  KAKAO: "카카오",
};

// =====================================
// 회원 상태
// =====================================

export const MEMBER_STATUS_LABELS: Record<string, string> = {
  ALL: "전체 상태",
  ACTIVE: "활성",
  DELETED: "탈퇴",
};

export const MEMBER_STATUS_STYLES: Record<string, string> = {
  ACTIVE: "bg-green-50 text-green-700",
  DELETED: "bg-gray-100 text-gray-500",
};

// =====================================
// 배치 작업 유형
// =====================================

export const ADMIN_BATCH_JOB_LABELS = {
  APT_SALE: "아파트 매매",

  APT_RENT: "아파트 전월세",

  RH_SALE: "연립·다세대 매매",

  RH_RENT: "연립·다세대 전월세",

  REGION_STATS: "지역별 시세 통계",
};

// =====================================
// 배치 실행 상태
// =====================================

export const ADMIN_BATCH_STATUS_LABELS = {
  RUNNING: "실행 중",

  SUCCESS: "성공",

  FAILED: "실패",
};

export const ADMIN_BATCH_STATUS_STYLES = {
  RUNNING: "bg-blue-50 text-blue-700",

  SUCCESS: "bg-green-50 text-green-700",

  FAILED: "bg-red-50 text-red-700",
};

// =====================================
// 연월 출력
// =====================================

export function formatAdminYearMonth(value: string | null | undefined): string {
  if (!value) return "-";

  if (!/^\d{6}$/.test(value)) {
    return value;
  }

  return `${value.slice(0, 4)}.${value.slice(4, 6)}`;
}

// =====================================
// 배치 소요 시간
// =====================================

export function formatBatchDuration(
  startedAt: string | null,
  finishedAt: string | null,
): string {
  if (!startedAt || !finishedAt) {
    return "-";
  }

  const start = new Date(startedAt.replace(" ", "T")).getTime();

  const end = new Date(finishedAt.replace(" ", "T")).getTime();

  if (!Number.isFinite(start) || !Number.isFinite(end) || end < start) {
    return "-";
  }

  const seconds = Math.floor((end - start) / 1000);

  if (seconds < 60) {
    return `${seconds}초`;
  }

  const minutes = Math.floor(seconds / 60);

  if (minutes < 60) {
    return `${minutes}분 ${seconds % 60}초`;
  }

  return `${Math.floor(minutes / 60)}시간 ${minutes % 60}분`;
}
