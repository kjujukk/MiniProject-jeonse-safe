import type { BoardListItem } from "./board";

// =====================================
// 회원 활동 요약
// =====================================

export interface MemberActivitySummary {
  diagnosisCount: number;
  boardCount: number;
  commentCount: number;
  likeCount: number;
}

// =====================================
// 작성한 댓글
// =====================================

export interface MemberComment {
  commentId: number;
  boardId: number;
  boardTitle: string;
  category: BoardListItem["category"];
  parentId: number | null;
  content: string;
  createdAt: string;
  updatedAt: string;
}

// =====================================
// 좋아요한 게시글
// =====================================

export interface MemberLikedBoard extends BoardListItem {
  likedAt: string;
}

// =====================================
// 커뮤니티 활동 구분
// =====================================

export type CommunityActivityTab = "boards" | "comments" | "likes";
