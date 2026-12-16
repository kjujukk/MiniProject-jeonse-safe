import type { BoardComment } from "../../types/comment";

import CommentItem from "./CommentItem";

// =====================================
// Props
// =====================================

interface Props {
  comments: BoardComment[];

  isAuthenticated: boolean;

  onReply: (parentId: number, content: string) => Promise<void>;

  onUpdate: (commentId: number, content: string) => Promise<void>;

  onDelete: (commentId: number) => Promise<void>;
}

// =====================================
// 댓글 목록
// =====================================

function CommentList({
  comments,
  isAuthenticated,
  onReply,
  onUpdate,
  onDelete,
}: Props) {
  // 댓글이 없는 경우
  if (comments.length === 0) {
    return (
      <div className="py-12 text-center">
        <p className="text-sm text-gray-500">아직 등록된 댓글이 없습니다.</p>

        <p className="mt-2 text-xs text-gray-400">
          첫 번째 댓글을 작성해 보세요.
        </p>
      </div>
    );
  }

  return (
    <div className="divide-y divide-gray-200">
      {comments.map((comment) => (
        <CommentItem
          key={comment.commentId}
          comment={comment}
          isAuthenticated={isAuthenticated}
          onReply={onReply}
          onUpdate={onUpdate}
          onDelete={onDelete}
        />
      ))}
    </div>
  );
}

export default CommentList;
