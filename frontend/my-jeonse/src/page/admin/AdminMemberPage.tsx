import { useEffect, useState } from "react";

import type { FormEvent } from "react";

import { getAdminMembers } from "../../api/adminApi";

import type {
  AdminMember,
  AdminMemberSearch,
  AdminMemberRoleFilter,
  AdminMemberStatus,
} from "../../types/admin";

import type { PageResponse } from "../../types/api";

import AdminMemberTable from "../../components/admin/AdminMemberTable";

import AdminPagination from "../../components/admin/AdminPagination";

import { getApiErrorMessage } from "../../utils/apiError";

import { formatAdminNumber } from "../../utils/adminUtil";

// =====================================
// 기본 검색 조건
// =====================================

const DEFAULT_SEARCH: AdminMemberSearch = {
  keyword: "",
  role: "ALL",
  status: "ALL",
  page: 0,
  size: 10,
};

function AdminMembersPage() {
  // =====================================
  // 검색 입력 상태
  // =====================================

  const [keyword, setKeyword] = useState("");

  const [role, setRole] = useState<AdminMemberRoleFilter>("ALL");

  const [status, setStatus] = useState<AdminMemberStatus>("ALL");

  // 실제 API에 전달할 검색 조건

  const [search, setSearch] = useState<AdminMemberSearch>({
    ...DEFAULT_SEARCH,
  });

  // =====================================
  // 회원 목록 상태
  // =====================================

  const [result, setResult] = useState<PageResponse<AdminMember> | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 회원 목록 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadMembers = async () => {
      setIsLoading(true);

      setError("");

      setResult(null);

      try {
        const response = await getAdminMembers(search);

        if (!active) return;

        setResult(response);
      } catch (error) {
        if (!active) return;

        setError(getApiErrorMessage(error, "회원 목록을 조회하지 못했습니다."));
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadMembers();

    return () => {
      active = false;
    };
  }, [search, refreshKey]);

  // =====================================
  // 회원 검색
  // =====================================

  const handleSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (isLoading) return;

    setSearch((prev) => ({
      ...prev,
      keyword: keyword.trim(),
      role,
      status,
      page: 0,
    }));
  };

  // =====================================
  // 검색 조건 초기화
  // =====================================

  const handleReset = () => {
    if (isLoading) return;

    setKeyword("");

    setRole("ALL");

    setStatus("ALL");

    setSearch({
      ...DEFAULT_SEARCH,
    });
  };

  // =====================================
  // 페이지 변경
  // =====================================

  const handlePageChange = (nextPage: number) => {
    if (isLoading || nextPage < 0 || nextPage === search.page) {
      return;
    }

    setSearch((prev) => ({
      ...prev,
      page: nextPage,
    }));
  };

  // =====================================
  // 페이지 크기 변경
  // =====================================

  const handleSizeChange = (nextSize: number) => {
    if (isLoading) return;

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
    if (isLoading) return;

    setRefreshKey((prev) => prev + 1);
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
          <h1 className="text-3xl font-bold">회원 관리</h1>

          <p className="mt-3 text-sm text-gray-500">
            서비스에 가입한 회원 정보 및 가입 상태를 확인합니다.
          </p>
        </div>

        <button
          type="button"
          className="btn btn-outline btn-sm"
          onClick={handleRefresh}
          disabled={isLoading}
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
          {/* 검색어 */}

          <div>
            <label
              htmlFor="memberKeyword"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              회원 검색
            </label>

            <input
              id="memberKeyword"
              type="text"
              value={keyword}
              maxLength={100}
              disabled={isLoading}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="이메일 또는 닉네임"
              className="w-full input input-bordered"
            />
          </div>

          {/* 회원 권한 */}

          <div>
            <label
              htmlFor="memberRole"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              회원 권한
            </label>

            <select
              id="memberRole"
              value={role}
              disabled={isLoading}
              onChange={(event) =>
                setRole(event.target.value as AdminMemberRoleFilter)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 권한</option>

              <option value="USER">일반 회원</option>

              <option value="ADMIN">관리자</option>
            </select>
          </div>

          {/* 회원 상태 */}

          <div>
            <label
              htmlFor="memberStatus"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              회원 상태
            </label>

            <select
              id="memberStatus"
              value={status}
              disabled={isLoading}
              onChange={(event) =>
                setStatus(event.target.value as AdminMemberStatus)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 상태</option>

              <option value="ACTIVE">활성 회원</option>

              <option value="DELETED">탈퇴 회원</option>
            </select>
          </div>

          {/* 검색 및 초기화 버튼 */}

          <div className="flex items-end gap-2">
            <button
              type="button"
              onClick={handleReset}
              disabled={isLoading}
              className="flex-1 btn btn-outline"
            >
              초기화
            </button>

            <button
              type="submit"
              disabled={isLoading}
              className="flex-1 btn btn-primary"
            >
              검색
            </button>
          </div>
        </div>
      </form>

      {/* =====================================
          조회 오류
          ===================================== */}

      {error && (
        <div
          role="alert"
          className="p-6 border border-red-200 rounded-xl bg-red-50"
        >
          <p className="text-sm font-medium text-red-700">{error}</p>

          <button
            type="button"
            onClick={handleRefresh}
            className="mt-4 btn btn-outline btn-sm"
          >
            다시 시도
          </button>
        </div>
      )}

      {/* =====================================
          회원 목록
          ===================================== */}

      <article className="w-full max-w-full min-w-0 overflow-hidden bg-white border rounded-xl">
        {/* 목록 상단 */}

        <div className="flex flex-wrap items-center justify-between gap-4 p-6 border-b">
          <div>
            <h2 className="text-lg font-bold">회원 목록</h2>

            <p className="mt-2 text-sm text-gray-500">
              검색 결과{" "}
              <strong className="text-primary">
                {result ? formatAdminNumber(result.totalElements) : "-"}
              </strong>
              명
            </p>
          </div>

          {/* 페이지 크기 */}

          <select
            aria-label="페이지당 회원 수"
            value={search.size ?? 10}
            disabled={isLoading}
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
              회원 목록을 불러오는 중입니다.
            </p>
          </div>
        )}

        {/* 회원 목록 출력 */}

        {!isLoading && !error && result && (
          <>
            <AdminMemberTable members={result.content} />

            {/* 페이지 범위 초과 처리 */}

            {result.content.length === 0 && result.page > 0 && (
              <div className="pb-6 text-center">
                <button
                  type="button"
                  className="btn btn-outline btn-sm"
                  onClick={() => handlePageChange(0)}
                >
                  첫 페이지로 이동
                </button>
              </div>
            )}

            {/* 페이지네이션 */}

            {result.totalPages > 1 && (
              <div className="p-6 border-t">
                <AdminPagination
                  page={result.page}
                  totalPages={result.totalPages}
                  onPageChange={handlePageChange}
                  disabled={isLoading}
                />

                <p className="mt-4 text-xs text-center text-gray-400">
                  {result.page + 1} / {result.totalPages} 페이지
                </p>
              </div>
            )}
          </>
        )}
      </article>

      {/* 안내 문구 */}

      <p className="text-xs text-gray-400">
        회원 정보는 서비스 운영 목적으로만 조회할 수 있으며, 비밀번호 등 인증
        정보는 제공하지 않습니다.
      </p>
    </section>
  );
}

export default AdminMembersPage;
