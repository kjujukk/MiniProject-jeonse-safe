import { useState, useEffect, useCallback, useRef } from "react";

import { Link, useLocation, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { getBoards } from "../../api/boardApi";

import { getApiErrorMessage } from "../../utils/apiError";

import { DEFAULT_PAGE_SIZE, SORT_TYPE_LABELS } from "../../utils/boardUtil";

import type { PageResponse } from "../../types/api";

import type {
  BoardCategory,
  BoardListItem,
  BoardSearchType,
  BoardSortType,
} from "../../types/board";

import BoardCategoryTabs from "../../components/board/BoardCategoryTabs";

import BoardSearch from "../../components/board/BoardSearch";

import BoardList from "../../components/board/BoardList";

import BoardPagination from "../../components/board/BoardPagination";

// =====================================
// 커뮤니티 게시판
// =====================================

function BoardPage() {
  const { isAuthenticated } = useAuth();

  const location = useLocation();

  const navigate = useNavigate();

  const [message, setMessage] = useState("");

  // =====================================
  // 게시글 목록 상태
  // =====================================

  const [result, setResult] = useState<PageResponse<BoardListItem> | null>(
    null,
  );

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  // =====================================
  // 검색 및 페이징 상태
  // =====================================

  const [category, setCategory] = useState<BoardCategory | "ALL">("ALL");

  const [searchType, setSearchType] = useState<BoardSearchType>("title");

  const [keyword, setKeyword] = useState("");

  const [sort, setSort] = useState<BoardSortType>("latest");

  const [page, setPage] = useState(0);

  const size = DEFAULT_PAGE_SIZE;

  // 동일 조건으로 검색할 때도 재조회
  const [refreshKey, setRefreshKey] = useState(0);

  // 이전 API 응답 반영 방지
  const requestVersion = useRef(0);

  // =====================================
  // 게시글 목록 조회
  // =====================================

  const loadBoards = useCallback(async () => {
    const version = ++requestVersion.current;

    setLoading(true);

    setError("");

    try {
      const response = await getBoards({
        category,
        searchType,
        keyword,
        page,
        size,
        sort,
      });

      // 이전 요청의 응답이면 무시
      if (version !== requestVersion.current) {
        return;
      }

      // 게시글 삭제 등으로 페이지 범위를 벗어난 경우
      if (response.totalPages > 0 && page >= response.totalPages) {
        setPage(response.totalPages - 1);

        return;
      }

      // 검색 결과가 없으면 첫 페이지로 이동
      if (response.totalPages === 0 && page !== 0) {
        setPage(0);

        return;
      }

      setResult(response);
    } catch (error) {
      if (version !== requestVersion.current) {
        return;
      }

      setResult(null);

      setError(getApiErrorMessage(error, "게시글 목록을 불러오지 못했습니다."));
    } finally {
      if (version === requestVersion.current) {
        setLoading(false);
      }
    }
  }, [category, searchType, keyword, page, size, sort]);

  // =====================================
  // 최초 조회 및 검색 조건 변경
  // =====================================

  useEffect(() => {
    void loadBoards();

    return () => {
      requestVersion.current += 1;
    };
  }, [loadBoards, refreshKey]);

  // =====================================
  // 게시글 작성·수정·삭제 성공 메시지
  // =====================================

  useEffect(() => {
    const nextMessage = location.state?.message;

    if (typeof nextMessage === "string" && nextMessage) {
      setMessage(nextMessage);

      navigate(location.pathname + location.search, {
        replace: true,
        state: null,
      });
    }
  }, [location.state, location.pathname, location.search, navigate]);

  // =====================================
  // 성공 메시지 자동 제거
  // =====================================

  useEffect(() => {
    if (!message) {
      return;
    }

    const timer = window.setTimeout(() => {
      setMessage("");
    }, 4000);

    return () => {
      window.clearTimeout(timer);
    };
  }, [message]);

  // =====================================
  // 카테고리 변경
  // =====================================

  const handleCategoryChange = (nextCategory: BoardCategory | "ALL") => {
    setCategory(nextCategory);

    setPage(0);
  };

  // =====================================
  // 검색 실행
  // =====================================

  const handleSearch = (
    nextSearchType: BoardSearchType,
    nextKeyword: string,
  ) => {
    setSearchType(nextSearchType);

    setKeyword(nextKeyword);

    setPage(0);

    setRefreshKey((prev) => prev + 1);
  };

  // =====================================
  // 검색 초기화
  // =====================================

  const handleReset = () => {
    setCategory("ALL");

    setSearchType("title");

    setKeyword("");

    setSort("latest");

    setPage(0);

    setRefreshKey((prev) => prev + 1);
  };

  // =====================================
  // 정렬 변경
  // =====================================

  const handleSortChange = (nextSort: BoardSortType) => {
    setSort(nextSort);

    setPage(0);
  };

  // =====================================
  // 페이지 변경
  // =====================================

  const handlePageChange = (nextPage: number) => {
    if (nextPage < 0 || nextPage >= (result?.totalPages ?? 0)) {
      return;
    }

    setPage(nextPage);
  };

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="px-6 py-12 mx-auto max-w-7xl sm:px-10 lg:px-16">
      {/* 페이지 제목 */}
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">커뮤니티</h1>

        <p className="leading-relaxed text-gray-500">
          전세 계약에 관한 정보를 공유하고 궁금한 사항을 질문해 보세요.
        </p>
      </header>

      {/* 작업 성공 메시지 */}
      {message && (
        <div className="mb-6 alert alert-success" role="status">
          <span>{message}</span>

          <button
            type="button"
            className="btn btn-ghost btn-xs"
            onClick={() => setMessage("")}
            aria-label="메시지 닫기"
          >
            ✕
          </button>
        </div>
      )}

      {/* 게시판 영역 */}
      <section className="p-5 bg-white border rounded-xl sm:p-8">
        {/* 카테고리 */}
        <BoardCategoryTabs
          selectedCategory={category}
          onCategoryChange={handleCategoryChange}
        />

        {/* 게시글 개수 및 정렬 */}
        <div className="flex flex-wrap items-center justify-between gap-3 my-5">
          <p className="text-sm text-gray-500">
            {loading || error ? (
              "게시글 목록"
            ) : (
              <>
                전체{" "}
                <span className="font-bold text-primary">
                  {(result?.totalElements ?? 0).toLocaleString("ko-KR")}
                </span>
                개 게시글
              </>
            )}
          </p>

          <div className="flex items-center gap-2">
            {/* 정렬 조건 */}
            <select
              className="select select-bordered select-sm"
              value={sort}
              aria-label="게시글 정렬"
              onChange={(e) =>
                handleSortChange(e.target.value as BoardSortType)
              }
            >
              {Object.entries(SORT_TYPE_LABELS).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>

            {/* 글쓰기 버튼 */}
            <Link
              to={isAuthenticated ? "/board/write" : "/login"}
              state={isAuthenticated ? undefined : { from: "/board/write" }}
              className="btn btn-primary btn-sm"
            >
              글쓰기
            </Link>
          </div>
        </div>

        {/* 검색 조건 안내 */}
        {keyword && (
          <div className="px-4 py-3 mb-4 text-sm text-gray-600 break-all rounded-lg bg-blue-50">
            검색어: <span className="font-medium text-primary">{keyword}</span>
          </div>
        )}

        {/* 로딩 */}
        {loading && (
          <div className="flex flex-col items-center gap-3 py-24">
            <span className="loading loading-spinner loading-lg text-primary" />

            <p className="text-sm text-gray-500">
              게시글 목록을 불러오는 중입니다.
            </p>
          </div>
        )}

        {/* 조회 오류 */}
        {!loading && error && (
          <div className="py-10 space-y-4">
            <div className="alert alert-error" role="alert">
              <span>{error}</span>
            </div>

            <div className="text-center">
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => setRefreshKey((prev) => prev + 1)}
              >
                다시 조회하기
              </button>
            </div>
          </div>
        )}

        {/* 게시글 목록 */}
        {!loading && !error && result && (
          <>
            <BoardList
              items={result.content}
              page={result.page}
              size={result.size}
              totalElements={result.totalElements}
            />

            {/* 페이징 */}
            <div className="mt-8">
              <BoardPagination
                page={result.page}
                totalPages={result.totalPages}
                onPageChange={handlePageChange}
              />
            </div>
          </>
        )}

        {/* 검색 영역 */}
        <div className="pt-6 mt-6 border-t">
          <BoardSearch onSearch={handleSearch} onReset={handleReset} />
        </div>
      </section>

      {/* 커뮤니티 이용 안내 */}
      <section className="p-5 mt-6 text-sm text-gray-500 rounded-xl bg-gray-50">
        <h2 className="mb-2 font-bold text-gray-700">커뮤니티 이용 안내</h2>

        <p className="leading-relaxed">
          개인정보 및 계약서의 민감한 정보가 노출되지 않도록 주의해 주세요.
          커뮤니티에 작성된 내용은 개인의 경험과 의견이며, 계약의 안전성을
          보장하지 않습니다.
        </p>
      </section>
    </section>
  );
}

export default BoardPage;
