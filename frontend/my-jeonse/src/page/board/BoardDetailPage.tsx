import { useState, useEffect, useRef } from "react";

import { Link, useParams, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { getBoardDetail, deleteBoard } from "../../api/boardApi";

import { getApiErrorMessage } from "../../utils/apiError";

import {
  CATEGORY_LABELS,
  CATEGORY_STYLES,
  formatBoardDateTime,
} from "../../utils/boardUtil";

import type { BoardDetail } from "../../types/board";

import CommentSection from "../../components/board/CommentSection";

import BoardLikeButton from "../../components/board/BoardLikeButton";

import type { BoardLikeResponse } from "../../types/like";

// =====================================
// 게시글 상세 페이지
// =====================================

function BoardDetailPage() {
  const { boardId } = useParams<{
    boardId: string;
  }>();

  const navigate = useNavigate();

  const { member, isAuthenticated, isLoading: authLoading } = useAuth();

  const id = Number(boardId);

  // =====================================
  // 상태 관리
  // =====================================

  const [board, setBoard] = useState<BoardDetail | null>(null);

  // =====================================
  // 댓글 개수 갱신
  // =====================================

  const handleCommentCountChange = (count: number) => {
    setBoard((previous) =>
      previous
        ? {
            ...previous,
            commentCount: count,
          }
        : previous,
    );
  };

  // =====================================
  // 좋아요 상태 및 개수 갱신
  // =====================================

  const handleLikeChange = (result: BoardLikeResponse) => {
    setBoard((previous) => {
      if (!previous || previous.boardId !== result.boardId) {
        return previous;
      }

      return {
        ...previous,
        likedByMe: result.likedByMe,
        likeCount: result.likeCount,
      };
    });
  };

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [deleteError, setDeleteError] = useState("");

  const [deleting, setDeleting] = useState(false);

  const [refreshKey, setRefreshKey] = useState(0);

  const deletingRef = useRef(false);

  // 중복 상세 조회 요청 방지
  const boardRequestRef = useRef<{
    key: string;
    promise: Promise<BoardDetail>;
  } | null>(null);

  // =====================================
  // 게시글 상세 조회
  // =====================================

  useEffect(() => {
    if (authLoading) {
      return;
    }

    let active = true;

    setBoard(null);
    setError("");
    setDeleteError("");
    setLoading(true);

    // 게시글 ID 검증
    if (!Number.isSafeInteger(id) || id <= 0) {
      setError("올바르지 않은 게시글 번호입니다.");
      setLoading(false);
      return;
    }

    // 게시글, 회원, 재조회 여부를 기준으로 요청 구분
    const requestKey = `${id}:${member?.memberId ?? "guest"}:${refreshKey}`;

    const loadBoard = async () => {
      try {
        // 동일한 요청이 진행 중이면 기존 요청 재사용
        if (boardRequestRef.current?.key !== requestKey) {
          const promise = getBoardDetail(id);

          boardRequestRef.current = {
            key: requestKey,
            promise,
          };
        }

        const request = boardRequestRef.current;

        const response = await request.promise;

        if (active) {
          setBoard(response);
        }
      } catch (error) {
        if (active) {
          setError(getApiErrorMessage(error, "게시글을 불러오지 못했습니다."));
        }
      } finally {
        if (active) {
          boardRequestRef.current = null;
          setLoading(false);
        }
      }
    };

    void loadBoard();

    return () => {
      active = false;
    };
  }, [id, member?.memberId, authLoading, refreshKey]);

  // =====================================
  // 게시글 삭제
  // =====================================

  const handleDelete = async () => {
    if (!board || !isAuthenticated || !board.isOwner || deletingRef.current) {
      return;
    }

    const confirmed = window.confirm(
      "게시글을 삭제하시겠습니까?\n삭제한 게시글은 복구할 수 없습니다.",
    );

    if (!confirmed) {
      return;
    }

    deletingRef.current = true;

    setDeleting(true);

    setDeleteError("");

    try {
      await deleteBoard(board.boardId);

      navigate("/board", {
        replace: true,
        state: {
          message: "게시글이 삭제되었습니다.",
        },
      });
    } catch (error) {
      setDeleteError(getApiErrorMessage(error, "게시글 삭제에 실패했습니다."));
    } finally {
      deletingRef.current = false;

      setDeleting(false);
    }
  };

  // =====================================
  // 작성자 권한 확인
  // =====================================

  const canManage = isAuthenticated && !authLoading && board?.isOwner === true;

  // =====================================
  // 로딩 화면
  // =====================================

  if (loading || authLoading) {
    return (
      <section className="max-w-5xl px-6 py-12 mx-auto">
        <div className="flex flex-col items-center gap-4 py-24">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">게시글을 불러오는 중입니다.</p>
        </div>
      </section>
    );
  }

  // =====================================
  // 조회 오류 화면
  // =====================================

  if (error || !board) {
    return (
      <section className="max-w-5xl px-6 py-12 mx-auto">
        <div className="p-8 bg-white border rounded-xl">
          <div className="mb-6 alert alert-error" role="alert">
            <span>{error || "게시글을 찾을 수 없습니다."}</span>
          </div>

          <div className="flex flex-wrap justify-center gap-3">
            <Link to="/board" className="btn btn-outline">
              목록으로
            </Link>

            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setRefreshKey((prev) => prev + 1)}
            >
              다시 조회하기
            </button>
          </div>
        </div>
      </section>
    );
  }

  // =====================================
  // 상세 화면
  // =====================================

  return (
    <section className="max-w-5xl px-6 py-12 mx-auto sm:px-10">
      {/* 목록 이동 */}
      <div className="mb-6">
        <Link to="/board" className="btn btn-outline btn-sm">
          ← 목록으로
        </Link>
      </div>

      {/* 게시글 영역 */}
      <article className="p-6 bg-white border rounded-xl sm:p-8">
        {/* 게시글 상단 */}
        <header className="pb-6 border-b">
          {/* 카테고리 */}
          <span
            className={`inline-block px-3 py-1 mb-4 text-sm font-medium rounded-md ${
              CATEGORY_STYLES[board.category]
            }`}
          >
            {CATEGORY_LABELS[board.category]}
          </span>

          {/* 제목 */}
          <h1 className="mb-6 text-2xl font-bold leading-relaxed break-words sm:text-3xl">
            {board.title}
          </h1>

          {/* 작성자 및 게시글 정보 */}
          <div className="flex flex-wrap items-center justify-between gap-4">
            {/* 작성자 */}
            <div className="flex items-center gap-3">
              <div className="flex items-center justify-center text-lg font-bold rounded-full w-11 h-11 text-primary bg-blue-50">
                {board.authorName?.charAt(0) || "?"}
              </div>

              <div>
                <p className="font-medium break-all">
                  {board.authorName || "탈퇴 회원"}
                </p>

                <p className="mt-1 text-xs text-gray-500">
                  {formatBoardDateTime(board.createdAt)}
                </p>
              </div>
            </div>

            {/* 조회수 및 댓글 수 */}
            <div className="flex flex-wrap items-center gap-4 text-sm text-gray-500">
              <span>조회 {board.viewCount.toLocaleString("ko-KR")}</span>

              <span>댓글 {board.commentCount.toLocaleString("ko-KR")}</span>
            </div>
          </div>

          {/* 수정일 */}
          {board.updatedAt && board.updatedAt !== board.createdAt && (
            <p className="mt-4 text-xs text-gray-400">
              수정일: {formatBoardDateTime(board.updatedAt)}
            </p>
          )}
        </header>

        {/* 게시글 본문 */}
        <div className="min-h-[240px] py-8">
          <p className="leading-loose text-gray-700 break-words whitespace-pre-wrap">
            {board.content}
          </p>
        </div>

        {/* 좋아요 영역 */}
        <div className="flex justify-center py-8">
          <BoardLikeButton
            key={board.boardId}
            boardId={board.boardId}
            likedByMe={board.likedByMe}
            likeCount={board.likeCount}
            onLikeChange={handleLikeChange}
          />
        </div>

        {/* 게시글 관리 영역 */}
        <footer className="pt-5 border-t">
          {/* 삭제 오류 */}
          {deleteError && (
            <div className="mb-4 alert alert-error" role="alert">
              <span>{deleteError}</span>
            </div>
          )}

          <div className="flex flex-wrap items-center justify-between gap-3">
            <Link to="/board" className="btn btn-outline btn-sm">
              목록
            </Link>

            {/* 작성자 본인에게만 표시 */}
            {canManage && (
              <div className="flex gap-2">
                {/* 게시글 수정 */}
                {deleting ? (
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    disabled
                  >
                    수정
                  </button>
                ) : (
                  <Link
                    to={`/board/${board.boardId}/edit`}
                    className="btn btn-outline btn-sm"
                  >
                    수정
                  </Link>
                )}

                <button
                  type="button"
                  className="btn btn-outline btn-error btn-sm"
                  onClick={handleDelete}
                  disabled={deleting}
                >
                  {deleting ? "삭제 중..." : "삭제"}
                </button>
              </div>
            )}
          </div>
        </footer>
      </article>

      {/* 댓글 및 대댓글 영역 */}
      <CommentSection
        key={board.boardId}
        boardId={board.boardId}
        onCommentCountChange={handleCommentCountChange}
      />

      {/* 커뮤니티 안내 */}
      <p className="mt-6 text-xs leading-relaxed text-gray-500">
        커뮤니티에 작성된 내용은 개인의 경험과 의견입니다. 실제 전세 계약 시에는
        관련 서류 및 공식 정보를 반드시 확인해 주세요.
      </p>
    </section>
  );
}

export default BoardDetailPage;
