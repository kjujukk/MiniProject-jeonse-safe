import { useEffect, useMemo, useRef, useState } from "react";

import {
  getAdminChecklists,
  createAdminChecklist,
  updateAdminChecklist,
  updateAdminChecklistStatus,
} from "../../api/adminApi";

import type {
  AdminChecklistItem,
  AdminChecklistRequest,
  AdminChecklistStageFilter,
  AdminChecklistRequirementFilter,
  AdminChecklistStatusFilter,
} from "../../types/admin";

import {
  CHECKLIST_STAGES,
  STAGE_LABELS,
  REQUIREMENT_LABELS,
} from "../../utils/checklistUtil";

import { getApiErrorMessage } from "../../utils/apiError";

import { formatAdminNumber } from "../../utils/adminUtil";

import AdminChecklistTable from "../../components/admin/AdminChecklistTable";

import AdminChecklistFormModal from "../../components/admin/AdminChecklistFormModal";

// =====================================
// 계약 단계별 정렬 순서
// =====================================

const STAGE_ORDER = {
  BEFORE_CONTRACT: 1,

  CONTRACT_DAY: 2,

  MOVE_IN: 3,

  AFTER_CONTRACT: 4,
};

function AdminChecklistsPage() {
  // =====================================
  // 목록 상태
  // =====================================

  const [items, setItems] = useState<AdminChecklistItem[]>([]);

  const [isLoading, setIsLoading] = useState(true);

  const [hasLoaded, setHasLoaded] = useState(false);

  const [error, setError] = useState("");

  const [message, setMessage] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 검색 및 필터 상태
  // =====================================

  const [keyword, setKeyword] = useState("");

  const [stage, setStage] = useState<AdminChecklistStageFilter>("ALL");

  const [requirement, setRequirement] =
    useState<AdminChecklistRequirementFilter>("ALL");

  const [status, setStatus] = useState<AdminChecklistStatusFilter>("ALL");

  // =====================================
  // 등록 및 수정 모달 상태
  // =====================================

  const [isFormOpen, setIsFormOpen] = useState(false);

  const [editingItem, setEditingItem] = useState<AdminChecklistItem | null>(
    null,
  );

  const [isSaving, setIsSaving] = useState(false);

  const [busyItemId, setBusyItemId] = useState<number | null>(null);

  const mutationRef = useRef(false);

  const mountedRef = useRef(false);

  const isBusy = isLoading || isSaving || busyItemId !== null;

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
  // 전체 체크리스트 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadItems = async () => {
      setIsLoading(true);

      setError("");

      try {
        const result = await getAdminChecklists();

        if (!active) return;

        setItems(result);

        setHasLoaded(true);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "체크리스트 목록을 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadItems();

    return () => {
      active = false;
    };
  }, [refreshKey]);

  // =====================================
  // 체크리스트 통계
  // =====================================

  const activeCount = items.filter((item) => item.isActive).length;

  const inactiveCount = items.length - activeCount;

  // =====================================
  // 검색 및 필터링
  // =====================================

  const filteredItems = useMemo(() => {
    const normalizedKeyword = keyword.trim().toLowerCase();

    return items
      .filter((item) => {
        if (stage !== "ALL" && item.stage !== stage) {
          return false;
        }

        if (requirement !== "ALL" && item.requirementType !== requirement) {
          return false;
        }

        if (status === "ACTIVE" && !item.isActive) {
          return false;
        }

        if (status === "INACTIVE" && item.isActive) {
          return false;
        }

        if (normalizedKeyword) {
          const searchableText =
            `${item.title} ${item.description ?? ""}`.toLowerCase();

          if (!searchableText.includes(normalizedKeyword)) {
            return false;
          }
        }

        return true;
      })
      .sort((a, b) => {
        const stageDiff = STAGE_ORDER[a.stage] - STAGE_ORDER[b.stage];

        if (stageDiff !== 0) {
          return stageDiff;
        }

        return a.sortOrder - b.sortOrder || a.itemId - b.itemId;
      });
  }, [items, keyword, stage, requirement, status]);

  // =====================================
  // 필터 초기화
  // =====================================

  const handleReset = () => {
    setKeyword("");

    setStage("ALL");

    setRequirement("ALL");

    setStatus("ALL");
  };

  // =====================================
  // 새로고침
  // =====================================

  const handleRefresh = () => {
    if (isBusy || isFormOpen) return;

    setMessage("");

    setRefreshKey((prev) => prev + 1);
  };

  // =====================================
  // 신규 등록 모달
  // =====================================

  const handleCreate = () => {
    if (isBusy || !hasLoaded || mutationRef.current) {
      return;
    }

    setEditingItem(null);

    setIsFormOpen(true);
  };

  // =====================================
  // 수정 모달
  // =====================================

  const handleEdit = (item: AdminChecklistItem) => {
    if (isBusy || mutationRef.current) {
      return;
    }

    setEditingItem(item);

    setIsFormOpen(true);
  };

  const handleCloseForm = () => {
    if (mutationRef.current) return;

    setIsFormOpen(false);

    setEditingItem(null);
  };

  // =====================================
  // 체크리스트 등록 및 수정
  // =====================================

  const handleSave = async (request: AdminChecklistRequest): Promise<void> => {
    if (mutationRef.current) {
      throw new Error("다른 저장 작업이 진행 중입니다.");
    }

    mutationRef.current = true;

    setIsSaving(true);

    setError("");

    setMessage("");

    const targetItem = editingItem;

    try {
      const result = targetItem
        ? await updateAdminChecklist(targetItem.itemId, request)
        : await createAdminChecklist(request);

      if (!mountedRef.current) return;

      // 수정 또는 신규 항목 반영

      setItems((prev) => {
        const exists = prev.some((item) => item.itemId === result.itemId);

        if (exists) {
          return prev.map((item) =>
            item.itemId === result.itemId ? result : item,
          );
        }

        return [...prev, result];
      });

      // 등록 및 수정 결과가 보이도록 필터 변경

      setStage(result.stage);

      setKeyword("");

      setRequirement("ALL");

      setStatus("ALL");

      setIsFormOpen(false);

      setEditingItem(null);

      setMessage(
        targetItem
          ? "체크리스트가 수정되었습니다."
          : "체크리스트가 등록되었습니다.",
      );
    } finally {
      mutationRef.current = false;

      if (mountedRef.current) {
        setIsSaving(false);
      }
    }
  };

  // =====================================
  // 활성화 및 비활성화
  // =====================================

  const handleToggleStatus = async (item: AdminChecklistItem) => {
    if (isBusy || isFormOpen || mutationRef.current) {
      return;
    }

    const nextStatus = !item.isActive;

    const confirmed = window.confirm(
      nextStatus
        ? `"${item.title}" 항목을 활성화하시겠습니까?\n\n` +
            "사용자 체크리스트에 다시 표시됩니다."
        : `"${item.title}" 항목을 비활성화하시겠습니까?\n\n` +
            "사용자 체크리스트에서 숨겨지며 기존 체크 기록은 유지됩니다.",
    );

    if (!confirmed) return;

    mutationRef.current = true;

    setBusyItemId(item.itemId);

    setError("");

    setMessage("");

    try {
      const result = await updateAdminChecklistStatus(item.itemId, {
        isActive: nextStatus,
      });

      if (!mountedRef.current) return;

      setItems((prev) =>
        prev.map((target) =>
          target.itemId === result.itemId ? result : target,
        ),
      );

      setMessage(
        result.isActive
          ? "체크리스트가 활성화되었습니다."
          : "체크리스트가 비활성화되었습니다.",
      );
    } catch (error) {
      if (!mountedRef.current) return;

      setError(
        getApiErrorMessage(error, "체크리스트 상태를 변경하지 못했습니다."),
      );
    } finally {
      mutationRef.current = false;

      if (mountedRef.current) {
        setBusyItemId(null);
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
          <h1 className="text-3xl font-bold">체크리스트 관리</h1>

          <p className="mt-3 text-sm text-gray-500">
            전세 계약 단계별 체크리스트 항목을 등록하고 관리합니다.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={isBusy || isFormOpen}
            onClick={handleRefresh}
          >
            {isLoading && (
              <span className="loading loading-spinner loading-xs" />
            )}
            새로고침
          </button>

          <button
            type="button"
            className="btn btn-primary btn-sm"
            disabled={isBusy || !hasLoaded || isFormOpen}
            onClick={handleCreate}
          >
            + 항목 등록
          </button>
        </div>
      </div>

      {/* =====================================
          체크리스트 통계
          ===================================== */}

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <article className="p-6 bg-white border rounded-xl">
          <p className="text-sm text-gray-500">전체 항목</p>

          <p className="mt-3 text-3xl font-bold text-gray-800">
            {hasLoaded ? formatAdminNumber(items.length) : "-"}

            <span className="ml-1 text-sm font-normal text-gray-500">개</span>
          </p>
        </article>

        <article className="p-6 bg-white border rounded-xl">
          <p className="text-sm text-gray-500">활성 항목</p>

          <p className="mt-3 text-3xl font-bold text-primary">
            {hasLoaded ? formatAdminNumber(activeCount) : "-"}

            <span className="ml-1 text-sm font-normal text-gray-500">개</span>
          </p>
        </article>

        <article className="p-6 bg-white border rounded-xl">
          <p className="text-sm text-gray-500">비활성 항목</p>

          <p className="mt-3 text-3xl font-bold text-gray-500">
            {hasLoaded ? formatAdminNumber(inactiveCount) : "-"}

            <span className="ml-1 text-sm font-normal">개</span>
          </p>
        </article>
      </div>

      {/* =====================================
          검색 및 필터 영역
          ===================================== */}

      <div className="p-6 bg-white border rounded-xl">
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          {/* 계약 단계 */}

          <div>
            <label
              htmlFor="adminChecklistStage"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              계약 단계
            </label>

            <select
              id="adminChecklistStage"
              value={stage}
              disabled={isBusy}
              onChange={(event) =>
                setStage(event.target.value as AdminChecklistStageFilter)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 계약 단계</option>

              {CHECKLIST_STAGES.map((value) => (
                <option key={value} value={value}>
                  {STAGE_LABELS[value]}
                </option>
              ))}
            </select>
          </div>

          {/* 필수 여부 */}

          <div>
            <label
              htmlFor="adminChecklistRequirement"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              필수 여부
            </label>

            <select
              id="adminChecklistRequirement"
              value={requirement}
              disabled={isBusy}
              onChange={(event) =>
                setRequirement(
                  event.target.value as AdminChecklistRequirementFilter,
                )
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 필수 여부</option>

              <option value="REQUIRED">{REQUIREMENT_LABELS.REQUIRED}</option>

              <option value="OPTIONAL">{REQUIREMENT_LABELS.OPTIONAL}</option>

              <option value="CONDITIONAL">
                {REQUIREMENT_LABELS.CONDITIONAL}
              </option>
            </select>
          </div>

          {/* 활성 상태 */}

          <div>
            <label
              htmlFor="adminChecklistStatus"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              활성 상태
            </label>

            <select
              id="adminChecklistStatus"
              value={status}
              disabled={isBusy}
              onChange={(event) =>
                setStatus(event.target.value as AdminChecklistStatusFilter)
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 상태</option>

              <option value="ACTIVE">활성</option>

              <option value="INACTIVE">비활성</option>
            </select>
          </div>

          {/* 검색어 */}

          <div>
            <label
              htmlFor="adminChecklistKeyword"
              className="block mb-2 text-sm font-medium text-gray-600"
            >
              검색어
            </label>

            <input
              id="adminChecklistKeyword"
              type="text"
              value={keyword}
              maxLength={100}
              disabled={isBusy}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="항목명 또는 설명 검색"
              className="w-full input input-bordered"
            />
          </div>
        </div>

        <div className="flex justify-end mt-5">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={isBusy}
            onClick={handleReset}
          >
            초기화
          </button>
        </div>
      </div>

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
            disabled={isBusy}
            onClick={handleRefresh}
          >
            다시 조회
          </button>
        </div>
      )}

      {/* =====================================
          체크리스트 목록
          ===================================== */}

      <article className="w-full max-w-full min-w-0 overflow-hidden bg-white border rounded-xl">
        <div className="flex flex-wrap items-center justify-between gap-4 p-6 border-b">
          <div>
            <h2 className="text-lg font-bold">체크리스트 목록</h2>

            <p className="mt-2 text-sm text-gray-500">
              검색 결과{" "}
              <strong className="text-primary">
                {hasLoaded ? formatAdminNumber(filteredItems.length) : "-"}
              </strong>
              개
            </p>
          </div>

          <span className="text-xs text-gray-400">
            계약 단계 및 정렬 순서 기준
          </span>
        </div>

        {/* 로딩 */}

        {isLoading && (
          <div className="flex flex-col items-center justify-center gap-4 py-24">
            <span className="loading loading-spinner loading-lg text-primary" />

            <p className="text-sm text-gray-500">
              체크리스트를 불러오는 중입니다.
            </p>
          </div>
        )}

        {/* 목록 */}

        {!isLoading && hasLoaded && (
          <AdminChecklistTable
            items={filteredItems}
            busyItemId={busyItemId}
            disabled={isBusy || isFormOpen}
            onEdit={handleEdit}
            onToggleStatus={handleToggleStatus}
          />
        )}
      </article>

      {/* =====================================
          등록 및 수정 모달
          ===================================== */}

      {isFormOpen && (
        <AdminChecklistFormModal
          key={editingItem?.itemId ?? "new"}
          item={editingItem}
          items={items}
          onClose={handleCloseForm}
          onSave={handleSave}
        />
      )}

      {/* 안내 문구 */}

      <p className="text-xs leading-6 text-gray-400">
        체크리스트 항목은 물리적으로 삭제하지 않습니다. 비활성화된 항목은 사용자
        화면에 표시되지 않으며 기존 회원의 체크 기록은 유지됩니다.
      </p>
    </section>
  );
}

export default AdminChecklistsPage;
