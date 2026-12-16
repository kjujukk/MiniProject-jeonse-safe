import { useEffect, useState } from "react";

import { Link, useSearchParams } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import {
  getMyBoards,
  getMyComments,
  getMyLikes,
} from "../../api/memberActivityApi";

import type { BoardListItem } from "../../types/board";

import type { PageResponse } from "../../types/api";

import type {
  CommunityActivityTab,
  MemberComment,
  MemberLikedBoard,
} from "../../types/memberActivity";

import {
  CATEGORY_LABELS,
  CATEGORY_STYLES,
  formatBoardDateTime,
} from "../../utils/boardUtil";

import { getApiErrorMessage } from "../../utils/apiError";

// =====================================
// 활동 목록 타입
// =====================================

type ActivityItem = BoardListItem | MemberComment | MemberLikedBoard;

const PAGE_SIZE = 10;

const TABS: {
  value: CommunityActivityTab;
  label: string;
}[] = [
  {
    value: "boards",
    label: "작성한 게시글",
  },
  {
    value: "comments",
    label: "작성한 댓글",
  },
  {
    value: "likes",
    label: "좋아요한 게시글",
  },
];

const EMPTY_MESSAGES: Record<CommunityActivityTab, string> = {
  boards: "작성한 게시글이 없습니다.",
  comments: "작성한 댓글이 없습니다.",
  likes: "좋아요한 게시글이 없습니다.",
};

// =====================================
// 커뮤니티 활동 페이지
// =====================================

function MyCommunityPage() {
  const [searchParams, setSearchParams] = useSearchParams();

  const { member, isAuthenticated } = useAuth();

  const rawTab = searchParams.get("tab");

  const tab: CommunityActivityTab =
    rawTab === "comments" || rawTab === "likes" ? rawTab : "boards";

  const rawPage = Number(searchParams.get("page") ?? "0");

  const page = Number.isSafeInteger(rawPage) && rawPage >= 0 ? rawPage : 0;

  const [result, setResult] = useState<PageResponse<ActivityItem> | null>(null);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 활동 목록 조회
  // =====================================

  useEffect(() => {
    if (!isAuthenticated) {
      setResult(null);
      setLoading(false);
      return;
    }

    let active = true;

    setResult(null);
    setLoading(true);
    setError("");

    const loadActivities = async () => {
      try {
        let response: PageResponse<ActivityItem>;

        switch (tab) {
          case "comments":
            response = await getMyComments(page, PAGE_SIZE);
            break;

          case "likes":
            response = await getMyLikes(page, PAGE_SIZE);
            break;

          default:
            response = await getMyBoards(page, PAGE_SIZE);
            break;
        }

        if (active) {
          setResult(response);
        }
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "활동 목록을 불러오지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadActivities();

    return () => {
      active = false;
    };
  }, [tab, page, member?.memberId, isAuthenticated, refreshKey]);

  // =====================================
  // 탭 변경
  // =====================================

  const handleTabChange = (nextTab: CommunityActivityTab) => {
    setSearchParams({
      tab: nextTab,
      page: "0",
    });
  };

  // =====================================
  // 페이지 변경
  // =====================================

  const handlePageChange = (nextPage: number) => {
    if (nextPage < 0 || !result || nextPage >= result.totalPages) {
      return;
    }

    setSearchParams({
      tab,
      page: String(nextPage),
    });
  };

  // =====================================
  // 댓글 출력
  // =====================================

  const renderComment = (comment: MemberComment) => (
    <li key={comment.commentId}>
      <Link
        to={`/board/${comment.boardId}`}
        className="block p-5 transition-colors hover:bg-gray-50"
      >
        <div className="flex flex-wrap items-center gap-2 mb-3">
          <span
            className={`
              px-2 py-1 text-xs rounded-md
              ${CATEGORY_STYLES[comment.category]}
            `}
          >
            {CATEGORY_LABELS[comment.category]}
          </span>

          <span className="text-xs text-gray-500">
            {comment.parentId === null ? "댓글" : "대댓글"}
          </span>
        </div>

        <p className="mb-3 font-medium text-gray-800 break-words whitespace-pre-wrap line-clamp-3">
          {comment.content}
        </p>

        <p className="mb-2 text-sm text-gray-500 break-words">
          게시글: {comment.boardTitle}
        </p>

        <p className="text-xs text-gray-400">
          {formatBoardDateTime(comment.createdAt)}
        </p>
      </Link>
    </li>
  );

  // =====================================
  // 게시글 및 좋아요 출력
  // =====================================

  const renderBoard = (board: BoardListItem | MemberLikedBoard) => (
    <li key={board.boardId}>
      <Link
        to={`/board/${board.boardId}`}
        className="block p-5 transition-colors hover:bg-gray-50"
      >
        <div className="flex items-center gap-3 mb-3">
          <span
            className={`
              shrink-0 px-2 py-1 text-xs rounded-md
              ${CATEGORY_STYLES[board.category]}
            `}
          >
            {CATEGORY_LABELS[board.category]}
          </span>

          <h3 className="flex-1 min-w-0 font-semibold truncate">
            {board.title}
          </h3>
        </div>

        <div className="flex flex-wrap items-center justify-between gap-3 text-xs text-gray-500">
          <div className="flex flex-wrap items-center gap-2">
            <span>{board.authorName || "탈퇴 회원"}</span>

            <span>·</span>

            <span>{formatBoardDateTime(board.createdAt)}</span>
          </div>

          <div className="flex items-center gap-3">
            <span>조회 {board.viewCount}</span>

            <span>댓글 {board.commentCount}</span>

            <span>좋아요 {board.likeCount}</span>
          </div>
        </div>

        {"likedAt" in board && (
          <p className="mt-3 text-xs text-primary">
            좋아요 등록일: {formatBoardDateTime(board.likedAt)}
          </p>
        )}
      </Link>
    </li>
  );

  // =====================================
  // 화면 출력
  // =====================================

  if (!isAuthenticated) {
    return null;
  }

  return (
    <section className="max-w-5xl px-6 py-12 mx-auto sm:px-10">
      {/* 마이페이지 이동 */}
      <Link to="/mypage" className="mb-6 btn btn-outline btn-sm">
        ← 마이페이지
      </Link>

      {/* 제목 */}
      <div className="mb-8">
        <h1 className="text-3xl font-bold">나의 커뮤니티 활동</h1>

        <p className="mt-3 text-sm text-gray-500">
          내가 작성하거나 관심을 표시한 게시글을 확인할 수 있습니다.
        </p>
      </div>

      {/* 탭 메뉴 */}
      <div
        role="group"
        aria-label="커뮤니티 활동 종류"
        className="grid grid-cols-3 gap-2 p-2 mb-6 bg-gray-100 rounded-xl"
      >
        {TABS.map((item) => (
          <button
            key={item.value}
            type="button"
            aria-pressed={tab === item.value}
            onClick={() => handleTabChange(item.value)}
            className={`
              px-2 py-3 text-xs font-medium
              rounded-lg transition-colors
              sm:text-sm
              ${
                tab === item.value
                  ? "bg-white text-primary shadow-sm"
                  : "text-gray-500 hover:text-primary"
              }
            `}
          >
            {item.label}
          </button>
        ))}
      </div>

      {/* 로딩 */}
      {loading && (
        <div className="flex flex-col items-center gap-4 py-20">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">
            활동 목록을 불러오는 중입니다.
          </p>
        </div>
      )}

      {/* 오류 */}
      {!loading && error && (
        <div className="p-8 text-center bg-white border rounded-xl">
          <p className="mb-5 text-sm text-red-500">{error}</p>

          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => setRefreshKey((previous) => previous + 1)}
          >
            다시 불러오기
          </button>
        </div>
      )}

      {/* 활동 목록 */}
      {!loading && !error && result && (
        <>
          {/* 전체 개수 */}
          <p className="mb-4 text-sm text-gray-500">
            전체{" "}
            <span className="font-semibold text-primary">
              {result.totalElements.toLocaleString("ko-KR")}
            </span>
            개
          </p>

          <div className="overflow-hidden bg-white border rounded-xl">
            {/* 데이터 없음 */}
            {result.content.length === 0 && (
              <div className="flex flex-col items-center gap-4 px-4 py-20">
                <p className="text-sm text-gray-500">
                  {result.totalElements === 0
                    ? EMPTY_MESSAGES[tab]
                    : "해당 페이지에 데이터가 없습니다."}
                </p>

                {result.totalElements === 0 ? (
                  <Link to="/board" className="btn btn-primary btn-sm">
                    커뮤니티 바로가기
                  </Link>
                ) : (
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => handlePageChange(0)}
                  >
                    첫 페이지로 이동
                  </button>
                )}
              </div>
            )}

            {/* 목록 출력 */}
            {result.content.length > 0 && (
              <ul className="divide-y divide-gray-100">
                {result.content.map((item) =>
                  "commentId" in item ? renderComment(item) : renderBoard(item),
                )}
              </ul>
            )}
          </div>

          {/* 페이징 */}
          {result.totalPages > 1 && (
            <div className="flex items-center justify-center gap-4 mt-8">
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={page <= 0}
                onClick={() => handlePageChange(page - 1)}
              >
                이전
              </button>

              <span className="text-sm text-gray-600">
                {page + 1} / {result.totalPages}
              </span>

              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={page >= result.totalPages - 1}
                onClick={() => handlePageChange(page + 1)}
              >
                다음
              </button>
            </div>
          )}
        </>
      )}
    </section>
  );
}

export default MyCommunityPage;
