import { useEffect, useRef, useState } from "react";

import type { FormEvent } from "react";

import { getAdminComments, deleteAdminComment } from "../../api/adminApi";

import type {
  AdminComment,
  AdminCommentSearch,
  AdminCommentSearchType,
  AdminCommentStatus,
  AdminCommentType,
} from "../../types/admin";

import type { PageResponse } from "../../types/api";

import AdminCommentTable from "../../components/admin/AdminCommentTable";

import AdminPagination from "../../components/admin/AdminPagination";

import { getApiErrorMessage } from "../../utils/apiError";

import { formatAdminDateTime, formatAdminNumber } from "../../utils/adminUtil";

// =====================================
// 기본 검색 조건
// =====================================

const DEFAULT_SEARCH: AdminCommentSearch = {
  keyword: "",
  searchType: "all",
  status: "ALL",
  commentType: "ALL",
  page: 0,
  size: 10,
};

function AdminCommentsPage() {
  // =====================================
  // 검색 입력 상태
  // =====================================

  const [keyword, setKeyword] = useState("");

  const [searchType, setSearchType] = useState<AdminCommentSearchType>("all");

  const [status, setStatus] = useState<AdminCommentStatus>("ALL");

  const [commentType, setCommentType] = useState<AdminCommentType>("ALL");

  const [boardId, setBoardId] = useState("");

  const [search, setSearch] = useState<AdminCommentSearch>({
    ...DEFAULT_SEARCH,
  });

  // =====================================
  // 목록 조회 상태
  // =====================================

  const [result, setResult] = useState<PageResponse<AdminComment> | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [message, setMessage] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 상세보기 및 삭제 상태
  // =====================================

  const [selectedComment, setSelectedComment] = useState<AdminComment | null>(
    null,
  );

  const [deletingId, setDeletingId] = useState<number | null>(null);

  const deletingRef = useRef(false);

  const mountedRef = useRef(false);

  const dialogRef = useRef<HTMLDialogElement>(null);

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
  // 상세 모달 관리
  // =====================================

  useEffect(() => {
    const dialog = dialogRef.current;

    if (!dialog) return;

    if (selectedComment && !dialog.open) {
      dialog.showModal();
    } else if (!selectedComment && dialog.open) {
      dialog.close();
    }
  }, [selectedComment]);

  // =====================================
  // 댓글 목록 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadComments = async () => {
      setIsLoading(true);

      setError("");

      setResult(null);

      try {
        const response = await getAdminComments(search);

        if (!active) return;

        // 삭제 등으로 페이지 범위를 벗어난 경우

        const lastPage = Math.max(0, response.totalPages - 1);

        if (response.page > lastPage) {
          setSearch((prev) => ({
            ...prev,
            page: lastPage,
          }));

          return;
        }

        setResult(response);
      } catch (error) {
        if (!active) return;

        setError(getApiErrorMessage(error, "댓글 목록을 조회하지 못했습니다."));
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadComments();

    return () => {
      active = false;
    };
  }, [search, refreshKey]);

  // =====================================
  // 댓글 검색
  // =====================================

  const handleSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (isBusy) return;

    const parsedBoardId = boardId.trim() === "" ? undefined : Number(boardId);

    if (
      parsedBoardId !== undefined &&
      (!/^\d+$/.test(boardId.trim()) ||
        !Number.isSafeInteger(parsedBoardId) ||
        parsedBoardId <= 0)
    ) {
      setError("올바른 게시글 ID를 입력해 주세요.");

      return;
    }

    setMessage("");

    setError("");

    setSearch((prev) => ({
      ...prev,
      keyword: keyword.trim(),
      searchType,
      status,
      commentType,
      boardId: parsedBoardId,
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

    setStatus("ALL");

    setCommentType("ALL");

    setBoardId("");

    setMessage("");

    setError("");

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
  // 상세보기
  // =====================================

  const handleDetail = (comment: AdminComment) => {
    if (deletingRef.current) return;

    setSelectedComment(comment);
  };

  const handleCloseDetail = () => {
    if (deletingRef.current) return;

    setSelectedComment(null);
  };

  // =====================================
  // 관리자 댓글 삭제
  // =====================================

  const handleDelete = async (comment: AdminComment) => {
    if (comment.isDeleted || deletingRef.current || isLoading) {
      return;
    }

    const targetName = comment.parentId === null ? "댓글" : "대댓글";

    const confirmed = window.confirm(
      `해당 ${targetName}을 삭제하시겠습니까?\n\n` +
        "삭제된 댓글의 기존 대댓글은 유지됩니다.",
    );

    if (!confirmed) return;

    deletingRef.current = true;

    setDeletingId(comment.commentId);

    setError("");

    setMessage("");

    try {
      await deleteAdminComment(comment.commentId);

      if (!mountedRef.current) return;

      setSelectedComment(null);

      setMessage(`${targetName}이 정상적으로 삭제되었습니다.`);

      setRefreshKey((prev) => prev + 1);
    } catch (error) {
      if (!mountedRef.current) return;

      setSelectedComment(null);

      setError(getApiErrorMessage(error, "댓글을 삭제하지 못했습니다."));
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
      {/* 페이지 제목 */}

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">댓글 관리</h1>

          <p className="mt-3 text-sm text-gray-500">
            커뮤니티 댓글 및 대댓글을 조회하고 부적절한 댓글을 관리합니다.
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
              htmlFor="commentSearchType"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              검색 유형
            </label>

            <select
              id="commentSearchType"
              value={searchType}
              disabled={isBusy}
              onChange={(event) =>
                setSearchType(event.target.value as AdminCommentSearchType)
              }
              className="w-full select select-bordered"
            >
              <option value="all">전체 검색</option>

              <option value="content">댓글 내용</option>

              <option value="author">작성자</option>

              <option value="boardTitle">게시글 제목</option>
            </select>
          </div>

          {/* 검색어 */}

          <div>
            <label
              htmlFor="commentKeyword"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              검색어
            </label>

            <input
              id="commentKeyword"
              type="text"
              value={keyword}
              maxLength={100}
              disabled={isBusy}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="검색어를 입력하세요."
              className="w-full input input-bordered"
            />
          </div>

          {/* 댓글 유형 */}

          <div>
            <label
              htmlFor="commentType"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              댓글 유형
            </label>

            <select
              id="commentType"
              value={commentType}
              disabled={isBusy}
              onChange={(event) =>
                setCommentType(event.target.value as AdminCommentType)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 유형</option>

              <option value="COMMENT">댓글</option>

              <option value="REPLY">대댓글</option>
            </select>
          </div>

          {/* 댓글 상태 */}

          <div>
            <label
              htmlFor="commentStatus"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              댓글 상태
            </label>

            <select
              id="commentStatus"
              value={status}
              disabled={isBusy}
              onChange={(event) =>
                setStatus(event.target.value as AdminCommentStatus)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 상태</option>

              <option value="ACTIVE">게시 중</option>

              <option value="DELETED">삭제된 댓글</option>
            </select>
          </div>

          {/* 게시글 ID */}

          <div>
            <label
              htmlFor="commentBoardId"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              게시글 ID
            </label>

            <input
              id="commentBoardId"
              type="text"
              inputMode="numeric"
              value={boardId}
              maxLength={16}
              disabled={isBusy}
              onChange={(event) => setBoardId(event.target.value)}
              placeholder="선택 입력"
              className="w-full input input-bordered"
            />
          </div>
        </div>

        {/* 검색 버튼 */}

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
          댓글 목록
          ===================================== */}

      <article className="w-full max-w-full min-w-0 overflow-hidden bg-white border rounded-xl">
        {/* 목록 상단 */}

        <div className="flex flex-wrap items-center justify-between gap-4 p-6 border-b">
          <div>
            <h2 className="text-lg font-bold">댓글 목록</h2>

            <p className="mt-2 text-sm text-gray-500">
              검색 결과{" "}
              <strong className="text-primary">
                {result ? formatAdminNumber(result.totalElements) : "-"}
              </strong>
              건
            </p>
          </div>

          <select
            aria-label="페이지당 댓글 수"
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
              댓글 목록을 불러오는 중입니다.
            </p>
          </div>
        )}

        {/* 댓글 목록 출력 */}

        {!isLoading && result && (
          <>
            <AdminCommentTable
              comments={result.content}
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
          댓글 상세 모달
          ===================================== */}

      <dialog
        ref={dialogRef}
        className="modal"
        aria-labelledby="adminCommentDetailTitle"
        onCancel={(event) => {
          event.preventDefault();

          handleCloseDetail();
        }}
      >
        {selectedComment && (
          <>
            <div className="w-11/12 max-w-2xl modal-box">
              <div className="flex items-center justify-between gap-4">
                <h2 id="adminCommentDetailTitle" className="text-xl font-bold">
                  댓글 상세 정보
                </h2>

                <button
                  type="button"
                  className="btn btn-ghost btn-sm btn-circle"
                  disabled={deletingId !== null}
                  onClick={handleCloseDetail}
                  aria-label="닫기"
                >
                  ✕
                </button>
              </div>

              <div className="divider" />

              {/* 댓글 유형 및 상태 */}

              <div className="flex flex-wrap gap-2">
                <span className="px-3 py-1 text-xs font-medium text-blue-700 rounded-full bg-blue-50">
                  {selectedComment.parentId === null ? "댓글" : "대댓글"}
                </span>

                <span
                  className={`px-3 py-1 text-xs font-medium rounded-full ${
                    selectedComment.isDeleted
                      ? "bg-gray-100 text-gray-500"
                      : "bg-green-50 text-green-700"
                  }`}
                >
                  {selectedComment.isDeleted ? "삭제된 댓글" : "게시 중"}
                </span>
              </div>

              {/* 원본 게시글 */}

              <div className="p-4 mt-5 rounded-lg bg-gray-50">
                <p className="text-xs text-gray-500">원본 게시글</p>

                <p className="mt-2 font-medium break-words">
                  {selectedComment.boardTitle}
                </p>

                <p className="mt-2 text-xs text-gray-500">
                  게시글 ID: {selectedComment.boardId}
                </p>

                {selectedComment.boardDeleted && (
                  <p className="mt-2 text-xs text-red-500">
                    삭제된 게시글입니다.
                  </p>
                )}
              </div>

              {/* 댓글 정보 */}

              <div className="mt-5 space-y-2 text-sm text-gray-500">
                <p>댓글 ID: {selectedComment.commentId}</p>

                <p>
                  작성자: {selectedComment.authorName} (회원 ID:{" "}
                  {selectedComment.memberId})
                  {selectedComment.authorDeleted && (
                    <span className="ml-2 text-red-500">탈퇴 회원</span>
                  )}
                </p>

                {selectedComment.parentId !== null && (
                  <p>부모 댓글 ID: {selectedComment.parentId}</p>
                )}

                <p>
                  작성 일시: {formatAdminDateTime(selectedComment.createdAt)}
                </p>

                <p>
                  수정 일시: {formatAdminDateTime(selectedComment.updatedAt)}
                </p>

                <p>
                  대댓글 수: {formatAdminNumber(selectedComment.replyCount)}
                </p>
              </div>

              <div className="divider" />

              {/* 댓글 본문 */}

              <div className="overflow-y-auto text-sm leading-7 text-gray-700 break-words whitespace-pre-wrap min-h-24 max-h-80">
                {selectedComment.content}
              </div>

              {/* 삭제 안내 */}

              {selectedComment.isDeleted && (
                <div className="p-4 mt-5 text-sm text-gray-500 bg-gray-100 rounded-lg">
                  삭제된 댓글입니다. 일반 회원에게 댓글 원문은 표시되지
                  않습니다.
                </div>
              )}

              {/* 모달 하단 */}

              <div className="modal-action">
                {!selectedComment.isDeleted && (
                  <button
                    type="button"
                    className="btn btn-outline btn-error"
                    disabled={deletingId !== null}
                    onClick={() => handleDelete(selectedComment)}
                  >
                    {deletingId !== null && (
                      <span className="loading loading-spinner loading-xs" />
                    )}
                    댓글 삭제
                  </button>
                )}

                <button
                  type="button"
                  className="btn btn-outline"
                  disabled={deletingId !== null}
                  onClick={handleCloseDetail}
                >
                  닫기
                </button>
              </div>
            </div>

            {/* 모달 외부 클릭 */}

            <form
              method="dialog"
              className="modal-backdrop"
              onSubmit={(event) => {
                event.preventDefault();

                handleCloseDetail();
              }}
            >
              <button
                type="submit"
                disabled={deletingId !== null}
                aria-label="상세 정보 닫기"
              >
                닫기
              </button>
            </form>
          </>
        )}
      </dialog>

      {/* 안내 문구 */}

      <p className="text-xs text-gray-400">
        댓글 삭제 시 기존 대댓글은 유지되며, 삭제된 댓글의 원문은 관리자만 관리
        목적으로 확인할 수 있습니다.
      </p>
    </section>
  );
}

export default AdminCommentsPage;
