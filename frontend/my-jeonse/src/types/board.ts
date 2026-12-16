// =====================================
// 게시판 카테고리
// =====================================

export type BoardCategory = "FREE" | "QNA" | "REVIEW" | "WARNING";

// =====================================
// 게시글 검색 조건
// =====================================

export type BoardSearchType = "title" | "content" | "author" | "all";

// =====================================
// 게시글 정렬 조건
// =====================================

export type BoardSortType = "latest" | "views" | "likes";

// =====================================
// 게시글 목록 응답
// =====================================

export interface BoardListItem {
  boardId: number;
  category: BoardCategory;
  title: string;
  authorName: string;
  viewCount: number;
  commentCount: number;
  likeCount: number;
  createdAt: string;
}

// =====================================
// 게시글 상세 응답
// =====================================

export interface BoardDetail {
  boardId: number;
  category: BoardCategory;
  title: string;
  content: string;
  authorName: string;
  viewCount: number;
  commentCount: number;
  likeCount: number;
  likedByMe: boolean;
  isOwner: boolean;
  createdAt: string;
  updatedAt: string;
}

// =====================================
// 게시글 목록 조회 요청
// =====================================

export interface BoardSearchParams {
  category?: BoardCategory | "ALL";
  searchType?: BoardSearchType;
  keyword?: string;
  page?: number;
  size?: number;
  sort?: BoardSortType;
}

// =====================================
// 게시글 작성 및 수정 요청
// =====================================

export interface BoardRequest {
  category: BoardCategory;
  title: string;
  content: string;
}

// =====================================
// 게시글 작성 응답
// =====================================

export interface BoardCreateResponse {
  boardId: number;
}
