// =====================================
// 댓글 및 대댓글 응답
// =====================================

export interface BoardComment {
  commentId: number;

  boardId: number;

  parentId: number | null;

  authorName: string | null;

  content: string;

  isDeleted: boolean;

  isOwner: boolean;

  createdAt: string;

  updatedAt: string;

  replies: BoardComment[];
}

// =====================================
// 댓글 및 대댓글 등록 요청
// =====================================

export interface CommentCreateRequest {
  parentId: number | null;

  content: string;
}

// =====================================
// 댓글 등록 응답
// =====================================

export interface CommentCreateResponse {
  commentId: number;

  boardId: number;

  parentId: number | null;
}

// =====================================
// 댓글 수정 요청
// =====================================

export interface CommentUpdateRequest {
  content: string;
}
