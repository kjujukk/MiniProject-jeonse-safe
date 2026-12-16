import { useState, useRef, useEffect } from "react";

import { useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { addLike, removeLike } from "../../api/likeApi";

import type { BoardLikeResponse } from "../../types/like";

import { getApiErrorMessage } from "../../utils/apiError";

// =====================================
// Props
// =====================================

interface Props {
  boardId: number;

  likedByMe: boolean;

  likeCount: number;

  onLikeChange: (result: BoardLikeResponse) => void;
}

// =====================================
// 좋아요 버튼
// =====================================

function BoardLikeButton({
  boardId,
  likedByMe,
  likeCount,
  onLikeChange,
}: Props) {
  const navigate = useNavigate();

  const { member, isAuthenticated, isLoading: authLoading } = useAuth();

  const [submitting, setSubmitting] = useState(false);

  const [error, setError] = useState("");

  const submittingRef = useRef(false);

  const requestVersion = useRef(0);

  const isLiked = isAuthenticated && likedByMe;

  // =====================================
  // 회원 또는 게시글 변경 시
  // 이전 요청 무효화
  // =====================================

  useEffect(() => {
    requestVersion.current++;

    submittingRef.current = false;

    setSubmitting(false);

    setError("");

    return () => {
      requestVersion.current++;
    };
  }, [boardId, member, isAuthenticated]);

  // =====================================
  // 좋아요 등록 및 취소
  // =====================================

  const handleLike = async () => {
    if (submittingRef.current || authLoading) {
      return;
    }

    // 비회원 로그인 안내
    if (!isAuthenticated) {
      const confirmed = window.confirm(
        "로그인이 필요한 서비스입니다.\n로그인하시겠습니까?",
      );

      if (confirmed) {
        navigate("/login", {
          state: {
            from: `/board/${boardId}`,
          },
        });
      }

      return;
    }

    const version = ++requestVersion.current;

    submittingRef.current = true;

    setSubmitting(true);

    setError("");

    try {
      // 좋아요 상태에 따라 API 호출
      const result = isLiked
        ? await removeLike(boardId)
        : await addLike(boardId);

      // 이전 회원 또는 게시글의 응답 무시
      if (version !== requestVersion.current) {
        return;
      }

      // 부모 컴포넌트의 좋아요 정보 갱신
      onLikeChange(result);
    } catch (error) {
      if (version === requestVersion.current) {
        setError(getApiErrorMessage(error, "좋아요 처리에 실패했습니다."));
      }
    } finally {
      if (version === requestVersion.current) {
        submittingRef.current = false;

        setSubmitting(false);
      }
    }
  };

  return (
    <div className="flex flex-col items-center gap-3">
      {/* 좋아요 버튼 */}
      <button
        type="button"
        aria-pressed={isLiked}
        aria-label={isLiked ? "좋아요 취소" : "좋아요 등록"}
        disabled={submitting || authLoading}
        onClick={handleLike}
        className={`
          flex items-center justify-center
          gap-2 px-6 py-3
          min-w-[140px]
          border rounded-xl
          font-medium
          transition-colors duration-200
          disabled:opacity-60
          disabled:cursor-not-allowed
          ${
            isLiked
              ? "text-red-500 bg-red-50 border-red-400 hover:bg-red-100"
              : "text-gray-500 bg-white border-gray-300 hover:text-red-500 hover:border-red-300 hover:bg-red-50"
          }
        `}
      >
        {/* 요청 처리 중 */}
        {submitting ? (
          <span className="loading loading-spinner loading-sm" />
        ) : (
          <svg
            xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 24 24"
            fill={isLiked ? "currentColor" : "none"}
            stroke="currentColor"
            strokeWidth={1.8}
            strokeLinecap="round"
            strokeLinejoin="round"
            className="w-6 h-6"
            aria-hidden="true"
          >
            <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
          </svg>
        )}

        <span>좋아요</span>

        <span className="font-semibold" aria-live="polite">
          {likeCount.toLocaleString("ko-KR")}
        </span>
      </button>

      {/* 안내 문구 */}
      <p className="text-xs text-gray-400">
        {isLiked
          ? "이 게시글에 좋아요를 눌렀습니다."
          : "이 게시글이 도움이 되셨나요?"}
      </p>

      {/* 오류 메시지 */}
      {error && (
        <p className="text-sm text-center text-red-600" role="alert">
          {error}
        </p>
      )}
    </div>
  );
}

export default BoardLikeButton;
