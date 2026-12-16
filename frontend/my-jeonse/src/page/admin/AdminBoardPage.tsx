import { useEffect, useRef, useState } from "react";

import type { FormEvent } from "react";

import { getAdminBoards, deleteAdminBoard } from "../../api/adminApi";

import type {
  AdminBoard,
  AdminBoardSearch,
  AdminBoardSearchType,
  AdminBoardCategoryFilter,
  AdminBoardStatus,
} from "../../types/admin";

import type { PageResponse } from "../../types/api";

import AdminBoardTable from "../../components/admin/AdminBoardTable";

import AdminBoardDetailModal from "../../components/admin/AdminBoardDetailModal";

import AdminPagination from "../../components/admin/AdminPagination";

import { getApiErrorMessage } from "../../utils/apiError";

import { formatAdminNumber } from "../../utils/adminUtil";

// =====================================
// 기본 검색 조건
// =====================================

const DEFAULT_SEARCH: AdminBoardSearch = {
  keyword: "",
  searchType: "all",
  category: "ALL",
  status: "ALL",
  page: 0,
  size: 10,
};

function AdminBoardsPage() {
  // =====================================
  // 검색 입력 상태
  // =====================================

  const [keyword, setKeyword] = useState("");

  const [searchType, setSearchType] = useState<AdminBoardSearchType>("all");

  const [category, setCategory] = useState<AdminBoardCategoryFilter>("ALL");

  const [status, setStatus] = useState<AdminBoardStatus>("ALL");

  // 실제 API 검색 조건

  const [search, setSearch] = useState<AdminBoardSearch>({
    ...DEFAULT_SEARCH,
  });

  // =====================================
  // 게시글 목록 상태
  // =====================================

  const [result, setResult] = useState<PageResponse<AdminBoard> | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [message, setMessage] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 상세보기 및 삭제 상태
  // =====================================

  const [selectedBoard, setSelectedBoard] = useState<AdminBoard | null>(null);

  const [deletingId, setDeletingId] = useState<number | null>(null);

  // 삭제 중복 요청 방지

  const deletingRef = useRef(false);

  // 컴포넌트 마운트 상태

  const mountedRef = useRef(false);

  const isBusy = isLoading || deletingId !== null;

  // =====================================
  // 마운트 상태 관리
  // =====================================

  useEffect(() => {
    mountedRef.current = true;

    return () => {
      mountedRef.current = false;
    };
  }, []);

  // =====================================
  // 게시글 목록 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadBoards = async () => {
      setIsLoading(true);

      setError("");

      setResult(null);

      try {
        const response = await getAdminBoards(search);

        if (!active) return;

        // 페이지 범위를 벗어난 경우
        // 마지막 유효 페이지로 이동

        if (response.content.length === 0 && response.page > 0) {
          setSearch((prev) => ({
            ...prev,
            page: Math.max(0, response.totalPages - 1),
          }));

          return;
        }

        setResult(response);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "게시글 목록을 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadBoards();

    return () => {
      active = false;
    };
  }, [search, refreshKey]);

  // =====================================
  // 게시글 검색
  // =====================================

  const handleSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (isBusy) return;

    setMessage("");

    setSearch((prev) => ({
      ...prev,
      keyword: keyword.trim(),
      searchType,
      category,
      status,
      page: 0,
    }));
  };

  // =====================================
  // 검색 조건 초기화
  // =====================================

  const handleReset = () => {
    if (isBusy) return;

    setKeyword("");

    setSearchType("all");

    setCategory("ALL");

    setStatus("ALL");

    setMessage("");

    setSearch({
      ...DEFAULT_SEARCH,
    });
  };

  // =====================================
  // 페이지 변경
  // =====================================

  const handlePageChange = (nextPage: number) => {
    if (isBusy || nextPage < 0 || nextPage === search.page) {
      return;
    }

    setMessage("");

    setSearch((prev) => ({
      ...prev,
      page: nextPage,
    }));
  };

  // =====================================
  // 페이지 크기 변경
  // =====================================

  const handleSizeChange = (nextSize: number) => {
    if (isBusy) return;

    setMessage("");

    setSearch((prev) => ({
      ...prev,
      size: nextSize,
      page: 0,
    }));
  };

  // =====================================
  // 새로고침
  // =====================================

  const handleRefresh = () => {
    if (isBusy) return;

    setMessage("");

    setRefreshKey((prev) => prev + 1);
  };

  // =====================================
  // 게시글 상세보기
  // =====================================

  const handleDetail = (board: AdminBoard) => {
    if (deletingRef.current) return;

    setSelectedBoard(board);
  };

  // =====================================
  // 관리자 게시글 삭제
  // =====================================

  const handleDelete = async (board: AdminBoard) => {
    if (board.isDeleted || deletingRef.current || isLoading) {
      return;
    }

    const confirmed = window.confirm(
      `"${board.title}" 게시글을 삭제하시겠습니까?\n\n` +
        "삭제된 게시글은 일반 회원에게 표시되지 않습니다.",
    );

    if (!confirmed) return;

    deletingRef.current = true;

    setDeletingId(board.boardId);

    setError("");

    setMessage("");

    try {
      await deleteAdminBoard(board.boardId);

      if (!mountedRef.current) return;

      // 상세 모달 닫기

      setSelectedBoard(null);

      // 삭제 성공 메시지

      setMessage("게시글이 정상적으로 삭제되었습니다.");

      // 현재 검색 조건 유지 후 목록 갱신

      setRefreshKey((prev) => prev + 1);
    } catch (error) {
      if (!mountedRef.current) return;

      // 모달을 닫고 오류 메시지 표시

      setSelectedBoard(null);

      setError(getApiErrorMessage(error, "게시글을 삭제하지 못했습니다."));
    } finally {
      deletingRef.current = false;

      if (mountedRef.current) {
        setDeletingId(null);
      }
    }
  };

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="w-full max-w-full min-w-0 space-y-8">
      {/* =====================================
          페이지 제목
          ===================================== */}

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">게시글 관리</h1>

          <p className="mt-3 text-sm text-gray-500">
            커뮤니티 게시글을 조회하고 부적절한 게시글을 관리합니다.
          </p>
        </div>

        <button
          type="button"
          className="btn btn-outline btn-sm"
          onClick={handleRefresh}
          disabled={isBusy}
        >
          {isLoading && <span className="loading loading-spinner loading-xs" />}
          새로고침
        </button>
      </div>

      {/* =====================================
          검색 영역
          ===================================== */}

      <form onSubmit={handleSearch} className="p-6 bg-white border rounded-xl">
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          {/* 검색 유형 */}

          <div>
            <label
              htmlFor="boardSearchType"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              검색 유형
            </label>

            <select
              id="boardSearchType"
              value={searchType}
              disabled={isBusy}
              onChange={(event) =>
                setSearchType(event.target.value as AdminBoardSearchType)
              }
              className="w-full select select-bordered"
            >
              <option value="all">전체 검색</option>

              <option value="title">제목</option>

              <option value="content">내용</option>

              <option value="author">작성자</option>
            </select>
          </div>

          {/* 검색어 */}

          <div>
            <label
              htmlFor="boardKeyword"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              검색어
            </label>

            <input
              id="boardKeyword"
              type="text"
              value={keyword}
              maxLength={100}
              disabled={isBusy}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="검색어를 입력하세요."
              className="w-full input input-bordered"
            />
          </div>

          {/* 카테고리 */}

          <div>
            <label
              htmlFor="boardCategory"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              카테고리
            </label>

            <select
              id="boardCategory"
              value={category}
              disabled={isBusy}
              onChange={(event) =>
                setCategory(event.target.value as AdminBoardCategoryFilter)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 카테고리</option>

              <option value="FREE">자유게시판</option>

              <option value="QNA">질문 게시판</option>

              <option value="REVIEW">이용 후기</option>

              <option value="WARNING">주의사항</option>
            </select>
          </div>

          {/* 게시글 상태 */}

          <div>
            <label
              htmlFor="boardStatus"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              게시글 상태
            </label>

            <select
              id="boardStatus"
              value={status}
              disabled={isBusy}
              onChange={(event) =>
                setStatus(event.target.value as AdminBoardStatus)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 상태</option>

              <option value="ACTIVE">게시 중</option>

              <option value="DELETED">삭제된 게시글</option>
            </select>
          </div>
        </div>

        {/* 검색 및 초기화 버튼 */}

        <div className="flex justify-end gap-2 mt-5">
          <button
            type="button"
            className="btn btn-outline"
            disabled={isBusy}
            onClick={handleReset}
          >
            초기화
          </button>

          <button type="submit" className="btn btn-primary" disabled={isBusy}>
            검색
          </button>
        </div>
      </form>

      {/* =====================================
          성공 메시지
          ===================================== */}

      {message && (
        <div
          role="status"
          className="flex items-center justify-between gap-4 p-4 text-sm text-green-700 border border-green-200 rounded-xl bg-green-50"
        >
          <p>{message}</p>

          <button
            type="button"
            className="btn btn-ghost btn-xs"
            onClick={() => setMessage("")}
            aria-label="알림 닫기"
          >
            ✕
          </button>
        </div>
      )}

      {/* =====================================
          오류 메시지
          ===================================== */}

      {error && (
        <div
          role="alert"
          className="p-5 text-sm text-red-700 border border-red-200 rounded-xl bg-red-50"
        >
          <p>{error}</p>

          <button
            type="button"
            className="mt-3 btn btn-outline btn-sm"
            onClick={handleRefresh}
            disabled={isBusy}
          >
            다시 조회
          </button>
        </div>
      )}

      {/* =====================================
          게시글 목록
          ===================================== */}

      <article className="w-full max-w-full min-w-0 overflow-hidden bg-white border rounded-xl">
        {/* 목록 상단 */}

        <div className="flex flex-wrap items-center justify-between gap-4 p-6 border-b">
          <div>
            <h2 className="text-lg font-bold">게시글 목록</h2>

            <p className="mt-2 text-sm text-gray-500">
              검색 결과{" "}
              <strong className="text-primary">
                {result ? formatAdminNumber(result.totalElements) : "-"}
              </strong>
              건
            </p>
          </div>

          {/* 페이지 크기 */}

          <select
            aria-label="페이지당 게시글 수"
            value={search.size ?? 10}
            disabled={isBusy}
            onChange={(event) => handleSizeChange(Number(event.target.value))}
            className="select select-bordered select-sm"
          >
            <option value={10}>10개씩 보기</option>

            <option value={20}>20개씩 보기</option>

            <option value={50}>50개씩 보기</option>

            <option value={100}>100개씩 보기</option>
          </select>
        </div>

        {/* 로딩 상태 */}

        {isLoading && (
          <div className="flex flex-col items-center justify-center gap-4 py-24">
            <span className="loading loading-spinner loading-lg text-primary" />

            <p className="text-sm text-gray-500">
              게시글 목록을 불러오는 중입니다.
            </p>
          </div>
        )}

        {/* 게시글 목록 */}

        {!isLoading && result && (
          <>
            <AdminBoardTable
              boards={result.content}
              deletingId={deletingId}
              onDetail={handleDetail}
              onDelete={handleDelete}
            />

            {/* 페이지네이션 */}

            {result.totalPages > 1 && (
              <div className="p-6 border-t">
                <AdminPagination
                  page={result.page}
                  totalPages={result.totalPages}
                  onPageChange={handlePageChange}
                  disabled={isBusy}
                />

                <p className="mt-4 text-xs text-center text-gray-400">
                  {result.page + 1} / {result.totalPages} 페이지
                </p>
              </div>
            )}
          </>
        )}
      </article>

      {/* =====================================
          게시글 상세 모달
          ===================================== */}

      {selectedBoard && (
        <AdminBoardDetailModal
          key={selectedBoard.boardId}
          board={selectedBoard}
          isDeleting={deletingId === selectedBoard.boardId}
          onClose={() => {
            if (!deletingRef.current) {
              setSelectedBoard(null);
            }
          }}
          onDelete={handleDelete}
        />
      )}

      {/* 안내 문구 */}

      <p className="text-xs text-gray-400">
        삭제된 게시글은 일반 회원에게 표시되지 않으며, 관리자 페이지에서 관리
        목적으로 확인할 수 있습니다.
      </p>
    </section>
  );
}

export default AdminBoardsPage;
