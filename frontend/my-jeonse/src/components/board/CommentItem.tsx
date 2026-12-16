import { useState, useRef } from "react";

import { Link } from "react-router-dom";

import type { BoardComment } from "../../types/comment";

import { getApiErrorMessage } from "../../utils/apiError";

import CommentForm from "./CommentForm";

// =====================================
// Props
// =====================================

interface Props {
  comment: BoardComment;

  isAuthenticated: boolean;

  onReply: (parentId: number, content: string) => Promise<void>;

  onUpdate: (commentId: number, content: string) => Promise<void>;

  onDelete: (commentId: number) => Promise<void>;
}

// =====================================
// 날짜 출력
// =====================================

function formatDate(value: string): string {
  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  return date.toLocaleString("ko-KR", {
    timeZone: "Asia/Seoul",
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });
}

// =====================================
// 개별 댓글
// =====================================

function CommentItem({
  comment,
  isAuthenticated,
  onReply,
  onUpdate,
  onDelete,
}: Props) {
  const [mode, setMode] = useState<"NONE" | "REPLY" | "EDIT">("NONE");

  const [deleting, setDeleting] = useState(false);

  const [error, setError] = useState("");

  const deletingRef = useRef(false);

  const isReply = comment.parentId !== null;

  const isOwner = isAuthenticated && comment.isOwner && !comment.isDeleted;

  const isEdited =
    !comment.isDeleted && comment.createdAt !== comment.updatedAt;

  // =====================================
  // 대댓글 등록
  // =====================================

  const handleReply = async (content: string) => {
    await onReply(comment.commentId, content);

    setMode("NONE");
  };

  // =====================================
  // 댓글 수정
  // =====================================

  const handleUpdate = async (content: string) => {
    await onUpdate(comment.commentId, content);

    setMode("NONE");
  };

  // =====================================
  // 댓글 삭제
  // =====================================

  const handleDelete = async () => {
    if (deletingRef.current || !isOwner) {
      return;
    }

    const confirmed = window.confirm("댓글을 삭제하시겠습니까?");

    if (!confirmed) {
      return;
    }

    deletingRef.current = true;

    setDeleting(true);

    setError("");

    try {
      await onDelete(comment.commentId);
    } catch (error) {
      setError(getApiErrorMessage(error, "댓글 삭제에 실패했습니다."));
    } finally {
      deletingRef.current = false;

      setDeleting(false);
    }
  };

  return (
    <article className={isReply ? "p-4 bg-gray-50 rounded-lg" : "py-5"}>
      {/* 삭제된 댓글 */}
      {comment.isDeleted ? (
        <p className="text-sm italic text-gray-400">삭제된 댓글입니다.</p>
      ) : (
        <>
          {/* 작성자 정보 */}
          <div className="flex flex-wrap items-center gap-2">
            {isReply && <span className="text-gray-400">↳</span>}

            <span className="font-semibold text-gray-800">
              {comment.authorName || "탈퇴회원"}
            </span>

            {isOwner && (
              <span className="badge badge-outline badge-primary badge-sm">
                내 댓글
              </span>
            )}
          </div>

          {/* 작성일 */}
          <div className="mt-1 text-xs text-gray-400">
            {formatDate(comment.createdAt)}

            {isEdited && <span className="ml-2">· 수정됨</span>}
          </div>

          {/* 댓글 수정 폼 */}
          {mode === "EDIT" && isOwner ? (
            <div className="mt-4">
              <CommentForm
                initialContent={comment.content}
                placeholder="댓글 내용을 수정해 주세요."
                submitLabel="수정하기"
                onSubmit={handleUpdate}
                onCancel={() => setMode("NONE")}
              />
            </div>
          ) : (
            <>
              {/* 댓글 본문 */}
              <p className="mt-3 text-sm leading-relaxed text-gray-700 break-words whitespace-pre-wrap">
                {comment.content}
              </p>

              {/* 댓글 관리 버튼 */}
              {mode === "NONE" && (
                <div className="flex flex-wrap items-center gap-4 mt-3 text-xs">
                  {/* 일반 댓글에만 답글 허용 */}
                  {!isReply &&
                    (isAuthenticated ? (
                      <button
                        type="button"
                        className="font-medium text-primary hover:underline"
                        disabled={deleting}
                        onClick={() => setMode("REPLY")}
                      >
                        답글
                      </button>
                    ) : (
                      <Link
                        to="/login"
                        state={{
                          from: `/board/${comment.boardId}`,
                        }}
                        className="font-medium text-primary hover:underline"
                      >
                        답글
                      </Link>
                    ))}

                  {/* 작성자 전용 버튼 */}
                  {isOwner && (
                    <>
                      <button
                        type="button"
                        className="text-gray-500 hover:text-primary"
                        disabled={deleting}
                        onClick={() => setMode("EDIT")}
                      >
                        수정
                      </button>

                      <button
                        type="button"
                        className="text-gray-500 hover:text-red-600"
                        disabled={deleting}
                        onClick={handleDelete}
                      >
                        {deleting ? "삭제 중..." : "삭제"}
                      </button>
                    </>
                  )}
                </div>
              )}
            </>
          )}

          {/* 대댓글 작성 폼 */}
          {mode === "REPLY" && isAuthenticated && !isReply && (
            <div className="p-4 mt-4 border-l-2 rounded-r-lg border-primary bg-gray-50">
              <CommentForm
                placeholder="답글을 입력해 주세요."
                submitLabel="답글 등록"
                onSubmit={handleReply}
                onCancel={() => setMode("NONE")}
              />
            </div>
          )}
        </>
      )}

      {/* 오류 메시지 */}
      {error && (
        <p className="mt-3 text-sm text-red-600" role="alert">
          {error}
        </p>
      )}

      {/* 대댓글 목록 */}
      {!isReply && comment.replies.length > 0 && (
        <div className="pl-4 mt-4 space-y-3 border-l-2 border-gray-200 sm:pl-6">
          {comment.replies.map((reply) => (
            <CommentItem
              key={reply.commentId}
              comment={reply}
              isAuthenticated={isAuthenticated}
              onReply={onReply}
              onUpdate={onUpdate}
              onDelete={onDelete}
            />
          ))}
        </div>
      )}
    </article>
  );
}

export default CommentItem;
