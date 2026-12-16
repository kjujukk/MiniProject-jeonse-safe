import { useState, useEffect, useRef, useCallback } from "react";

import { Link } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import type { BoardComment } from "../../types/comment";

import {
  getComments,
  createComment,
  updateComment,
  deleteComment,
} from "../../api/commentApi";

import { getApiErrorMessage } from "../../utils/apiError";

import CommentForm from "./CommentForm";

import CommentList from "./CommentList";

// =====================================
// Props
// =====================================

interface Props {
  boardId: number;

  onCommentCountChange?: (count: number) => void;
}

// =====================================
// 활성 댓글 개수 계산
// =====================================

function countActiveComments(comments: BoardComment[]): number {
  return comments.reduce((total, comment) => {
    const currentCount = comment.isDeleted ? 0 : 1;

    const replyCount = countActiveComments(comment.replies);

    return total + currentCount + replyCount;
  }, 0);
}

// =====================================
// 댓글 통합 영역
// =====================================

function CommentSection({ boardId, onCommentCountChange }: Props) {
  const { member, isAuthenticated, isLoading: authLoading } = useAuth();

  const [comments, setComments] = useState<BoardComment[]>([]);

  const [loading, setLoading] = useState(true);

  const [refreshing, setRefreshing] = useState(false);

  const [mutating, setMutating] = useState(false);

  const [error, setError] = useState("");

  const requestVersion = useRef(0);

  const mutationRef = useRef(false);

  const mountedRef = useRef(false);

  const countCallbackRef = useRef(onCommentCountChange);

  // 최신 콜백 유지
  useEffect(() => {
    countCallbackRef.current = onCommentCountChange;
  }, [onCommentCountChange]);

  // =====================================
  // 댓글 목록 조회
  // =====================================

  const loadComments = useCallback(
    async (initialLoad = false): Promise<void> => {
      const version = ++requestVersion.current;

      setError("");

      if (initialLoad) {
        setLoading(true);
      } else {
        setRefreshing(true);
      }

      try {
        const result = await getComments(boardId);

        // 이전 요청 응답 무시
        if (!mountedRef.current || version !== requestVersion.current) {
          return;
        }

        setComments(result);

        countCallbackRef.current?.(countActiveComments(result));
      } catch (error) {
        if (mountedRef.current && version === requestVersion.current) {
          setError(
            getApiErrorMessage(error, "댓글 목록을 불러오지 못했습니다."),
          );
        }
      } finally {
        if (mountedRef.current && version === requestVersion.current) {
          setLoading(false);

          setRefreshing(false);
        }
      }
    },
    [boardId],
  );

  // =====================================
  // 초기 조회 및 로그인 상태 변경
  // =====================================

  useEffect(() => {
    mountedRef.current = true;

    if (!authLoading) {
      setComments([]);

      void loadComments(true);
    }

    return () => {
      mountedRef.current = false;

      requestVersion.current++;
    };
  }, [boardId, member, isAuthenticated, authLoading, loadComments]);

  // =====================================
  // 댓글 변경 공통 처리
  // =====================================

  const executeMutation = async (action: () => Promise<unknown>) => {
    if (!isAuthenticated) {
      throw new Error("로그인이 필요한 서비스입니다.");
    }

    if (mutationRef.current) {
      throw new Error("다른 댓글 요청을 처리 중입니다.");
    }

    mutationRef.current = true;

    setMutating(true);

    try {
      // 등록, 수정 또는 삭제
      await action();

      // 게시글 상세 API가 아닌
      // 댓글 목록 API만 다시 호출
      if (mountedRef.current) {
        await loadComments();
      }
    } finally {
      mutationRef.current = false;

      if (mountedRef.current) {
        setMutating(false);
      }
    }
  };

  // =====================================
  // 일반 댓글 등록
  // =====================================

  const handleCreateComment = async (content: string) => {
    await executeMutation(() =>
      createComment(boardId, {
        parentId: null,
        content,
      }),
    );
  };

  // =====================================
  // 대댓글 등록
  // =====================================

  const handleCreateReply = async (parentId: number, content: string) => {
    await executeMutation(() =>
      createComment(boardId, {
        parentId,
        content,
      }),
    );
  };

  // =====================================
  // 댓글 수정
  // =====================================

  const handleUpdateComment = async (commentId: number, content: string) => {
    await executeMutation(() =>
      updateComment(commentId, {
        content,
      }),
    );
  };

  // =====================================
  // 댓글 삭제
  // =====================================

  const handleDeleteComment = async (commentId: number) => {
    await executeMutation(() => deleteComment(commentId));
  };

  const commentCount = countActiveComments(comments);

  return (
    <section className="p-6 mt-8 bg-white border rounded-xl sm:p-8">
      {/* 댓글 제목 */}
      <div className="flex flex-wrap items-center justify-between gap-3 pb-4 border-b">
        <h2 className="text-xl font-bold">
          댓글 <span className="text-primary">{commentCount}</span>개
        </h2>

        <div className="flex items-center gap-3">
          <span className="text-xs text-gray-400">등록순</span>

          <button
            type="button"
            className="btn btn-ghost btn-xs"
            disabled={loading || refreshing || mutating || authLoading}
            onClick={() => void loadComments()}
          >
            {refreshing && (
              <span className="loading loading-spinner loading-xs" />
            )}
            새로고침
          </button>
        </div>
      </div>

      {/* 오류 메시지 */}
      {error && (
        <div className="mt-4 alert alert-error" role="alert">
          <div>
            <p>{error}</p>

            <p className="mt-1 text-xs">
              새로고침 버튼을 눌러 다시 조회해 주세요.
            </p>
          </div>
        </div>
      )}

      {/* 댓글 목록 */}
      {loading || authLoading ? (
        <div className="flex flex-col items-center gap-3 py-12">
          <span className="loading loading-spinner loading-md text-primary" />

          <p className="text-sm text-gray-500">댓글을 불러오는 중입니다.</p>
        </div>
      ) : (
        (!error || comments.length > 0) && (
          <CommentList
            comments={comments}
            isAuthenticated={isAuthenticated}
            onReply={handleCreateReply}
            onUpdate={handleUpdateComment}
            onDelete={handleDeleteComment}
          />
        )
      )}

      {/* 댓글 작성 영역 */}
      <div className="pt-6 mt-4 border-t">
        {authLoading ? (
          <p className="text-sm text-gray-400">
            로그인 상태를 확인하는 중입니다.
          </p>
        ) : isAuthenticated ? (
          <>
            <h3 className="mb-3 font-semibold">댓글 작성</h3>

            <CommentForm
              placeholder="댓글을 입력해 주세요."
              submitLabel="댓글 등록"
              onSubmit={handleCreateComment}
            />
          </>
        ) : (
          <div className="p-6 text-center rounded-lg bg-gray-50">
            <p className="mb-3 text-sm text-gray-500">
              댓글을 작성하려면 로그인이 필요합니다.
            </p>

            <Link
              to="/login"
              state={{
                from: `/board/${boardId}`,
              }}
              className="btn btn-primary btn-sm"
            >
              로그인
            </Link>
          </div>
        )}
      </div>
    </section>
  );
}

export default CommentSection;
