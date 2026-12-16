import type {
  BoardCategory,
  BoardSearchType,
  BoardSortType,
  BoardRequest,
} from "../types/board";

// =====================================
// 게시판 카테고리 목록
// =====================================

export const BOARD_CATEGORIES: BoardCategory[] = [
  "FREE",
  "QNA",
  "REVIEW",
  "WARNING",
];

// =====================================
// 카테고리 한글명
// =====================================

export const CATEGORY_LABELS: Record<BoardCategory, string> = {
  FREE: "자유게시판",
  QNA: "질문",
  REVIEW: "계약 후기",
  WARNING: "사기 주의",
};

// =====================================
// 카테고리 배지 스타일
// =====================================

export const CATEGORY_STYLES: Record<BoardCategory, string> = {
  FREE: "bg-gray-100 text-gray-700",
  QNA: "bg-blue-100 text-blue-700",
  REVIEW: "bg-green-100 text-green-700",
  WARNING: "bg-red-100 text-red-700",
};

// =====================================
// 검색 조건 한글명
// =====================================

export const SEARCH_TYPE_LABELS: Record<BoardSearchType, string> = {
  title: "제목",
  content: "내용",
  author: "작성자",
  all: "제목 + 내용",
};

// =====================================
// 정렬 조건 한글명
// =====================================

export const SORT_TYPE_LABELS: Record<BoardSortType, string> = {
  latest: "최신순",
  views: "조회수순",
  likes: "좋아요순",
};

// =====================================
// 게시판 입력 제한
// =====================================

export const MAX_TITLE_LENGTH = 200;

export const MAX_CONTENT_LENGTH = 10000;

export const MAX_KEYWORD_LENGTH = 100;

export const DEFAULT_PAGE_SIZE = 10;

// =====================================
// 날짜 변환용 Formatter
// =====================================

const dateFormatter = new Intl.DateTimeFormat("ko-KR", {
  timeZone: "Asia/Seoul",
  year: "numeric",
  month: "2-digit",
  day: "2-digit",
});

const timeFormatter = new Intl.DateTimeFormat("ko-KR", {
  timeZone: "Asia/Seoul",
  hour: "2-digit",
  minute: "2-digit",
  hourCycle: "h23",
});

// =====================================
// 게시글 목록 날짜 표시
// =====================================

export function formatBoardDate(value: string | null | undefined): string {
  if (!value) {
    return "-";
  }

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "-";
  }

  const now = new Date();

  const isToday = dateFormatter.format(date) === dateFormatter.format(now);

  // 오늘 작성한 게시글은 시간 표시
  if (isToday) {
    return timeFormatter.format(date);
  }

  // 이전에 작성한 게시글은 날짜 표시
  return dateFormatter.format(date);
}

// =====================================
// 게시글 상세 날짜 표시
// =====================================

export function formatBoardDateTime(value: string | null | undefined): string {
  if (!value) {
    return "-";
  }

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "-";
  }

  return dateFormatter.format(date) + " " + timeFormatter.format(date);
}

// =====================================
// 게시글 입력값 검증
// =====================================

export function validateBoardRequest(request: BoardRequest): string | null {
  if (!BOARD_CATEGORIES.includes(request.category)) {
    return "카테고리를 선택해 주세요.";
  }

  if (!request.title.trim()) {
    return "제목을 입력해 주세요.";
  }

  if (request.title.length > MAX_TITLE_LENGTH) {
    return "제목은 200자 이하로 입력해 주세요.";
  }

  if (!request.content.trim()) {
    return "본문을 입력해 주세요.";
  }

  if (request.content.length > MAX_CONTENT_LENGTH) {
    return "본문은 10,000자 이하로 입력해 주세요.";
  }

  return null;
}
