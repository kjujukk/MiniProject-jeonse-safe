import { useEffect, useState } from "react";

import { Link } from "react-router-dom";

import { getBoards } from "../../api/boardApi";

import type { BoardListItem } from "../../types/board";

import {
  CATEGORY_LABELS,
  CATEGORY_STYLES,
  formatBoardDateTime,
} from "../../utils/boardUtil";

import { getApiErrorMessage } from "../../utils/apiError";

// =====================================
// 홈 화면 최근 게시글
// =====================================

function RecentBoardList() {
  const [boards, setBoards] = useState<BoardListItem[]>([]);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 최근 게시글 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadRecentBoards = async () => {
      setLoading(true);

      setError("");

      try {
        const response = await getBoards({
          page: 0,
          size: 5,
          sort: "latest",
        });

        if (active) {
          setBoards(response.content);
        }
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "최근 게시글을 불러오지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadRecentBoards();

    return () => {
      active = false;
    };
  }, [refreshKey]);

  return (
    <section className="px-6 py-12 mx-auto max-w-7xl sm:px-10 lg:px-16">
      {/* 상단 제목 */}
      <div className="flex items-center justify-between gap-4 mb-6">
        <div>
          <h2 className="text-2xl font-bold">커뮤니티</h2>

          <p className="mt-2 text-sm text-gray-500">
            전세 계약과 관련된 정보와 경험을 공유해 보세요.
          </p>
        </div>

        <Link
          to="/board"
          className="btn btn-outline btn-primary btn-sm shrink-0"
        >
          더보기 →
        </Link>
      </div>

      {/* 게시글 영역 */}
      <div className="overflow-hidden bg-white border border-gray-200 rounded-xl">
        {/* 로딩 */}
        {loading && (
          <div className="flex flex-col items-center gap-3 py-16">
            <span className="loading loading-spinner loading-md text-primary" />

            <p className="text-sm text-gray-500">게시글을 불러오는 중입니다.</p>
          </div>
        )}

        {/* 오류 */}
        {!loading && error && (
          <div className="flex flex-col items-center gap-4 px-4 py-12">
            <p className="text-sm text-center text-red-500">{error}</p>

            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setRefreshKey((previous) => previous + 1)}
            >
              다시 불러오기
            </button>
          </div>
        )}

        {/* 게시글 없음 */}
        {!loading && !error && boards.length === 0 && (
          <div className="flex flex-col items-center gap-4 py-16">
            <p className="text-sm text-gray-500">
              아직 등록된 게시글이 없습니다.
            </p>

            <Link to="/board" className="btn btn-primary btn-sm">
              커뮤니티 바로가기
            </Link>
          </div>
        )}

        {/* 최근 게시글 목록 */}
        {!loading && !error && boards.length > 0 && (
          <ul className="divide-y divide-gray-100">
            {boards.map((board) => (
              <li key={board.boardId}>
                <Link
                  to={`/board/${board.boardId}`}
                  className="block px-5 py-5 transition-colors hover:bg-gray-50 sm:px-6"
                >
                  {/* 카테고리 및 제목 */}
                  <div className="flex items-center gap-3">
                    <span
                      className={`
                        shrink-0 px-2 py-1
                        text-xs font-medium rounded-md
                        ${CATEGORY_STYLES[board.category]}
                      `}
                    >
                      {CATEGORY_LABELS[board.category]}
                    </span>

                    <h3 className="flex-1 min-w-0 font-medium truncate">
                      {board.title}
                    </h3>

                    <span className="text-gray-400 shrink-0">›</span>
                  </div>

                  {/* 작성자 및 게시글 정보 */}
                  <div className="flex flex-wrap items-center justify-between mt-3 text-xs text-gray-500 gap-x-4 gap-y-2">
                    <div className="flex flex-wrap items-center gap-2">
                      <span>{board.authorName || "탈퇴 회원"}</span>

                      <span>·</span>

                      <span>{formatBoardDateTime(board.createdAt)}</span>
                    </div>

                    <div className="flex items-center gap-3">
                      <span>
                        조회 {board.viewCount.toLocaleString("ko-KR")}
                      </span>

                      <span>
                        댓글 {board.commentCount.toLocaleString("ko-KR")}
                      </span>

                      <span>
                        좋아요 {board.likeCount.toLocaleString("ko-KR")}
                      </span>
                    </div>
                  </div>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}

export default RecentBoardList;
