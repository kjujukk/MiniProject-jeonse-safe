// =====================================
// 좋아요 등록 및 취소 응답
// =====================================

export interface BoardLikeResponse {
  boardId: number;

  likedByMe: boolean;

  likeCount: number;
}
