import { useState, useEffect, useCallback, useRef } from "react";

import { Link } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import ChecklistProgress from "../../components/checklist/ChecklistProgress";

import ChecklistStageTabs from "../../components/checklist/ChecklistStageTabs";

import ChecklistItemCard from "../../components/checklist/ChecklistItemCard";

import {
  getChecklists,
  getMemberChecklists,
  updateChecklist,
  resetChecklists,
} from "../../api/checklistApi";

import {
  getGuestChecklist,
  updateGuestChecklist,
  clearGuestChecklist,
} from "../../utils/checklistStorage";

import {
  STAGE_LABELS,
  getItemsByStage,
  calculateChecklistProgress,
  canSelectNotApplicable,
} from "../../utils/checklistUtil";

import { getApiErrorMessage } from "../../utils/apiError";

import type {
  ChecklistItem,
  ChecklistStage,
  CheckStatus,
} from "../../types/checklist";

function ChecklistPage() {
  // =====================================
  // 인증 정보
  // =====================================

  const {
    member,
    isAuthenticated,
    isLoading: authLoading,

    checklistMergeMessage,
    checklistMergeError,
    isChecklistMerging,
    retryChecklistMerge,
    clearChecklistMergeNotice,
  } = useAuth();

  // =====================================
  // 상태 관리
  // =====================================

  const [items, setItems] = useState<ChecklistItem[]>([]);

  const [selectedStage, setSelectedStage] =
    useState<ChecklistStage>("BEFORE_CONTRACT");

  const [loading, setLoading] = useState(true);

  const [saving, setSaving] = useState(false);

  const [loadError, setLoadError] = useState("");

  const [actionError, setActionError] = useState("");

  const [message, setMessage] = useState("");

  // 이전 요청의 응답 반영 방지

  const requestVersion = useRef(0);

  // 중복 저장 요청 방지

  const savingRef = useRef(false);

  // =====================================
  // 체크리스트 조회
  // =====================================

  const loadChecklists = useCallback(async () => {
    const version = ++requestVersion.current;

    setLoading(true);

    setLoadError("");
    setActionError("");
    setMessage("");

    setItems([]);

    try {
      let result: ChecklistItem[];

      if (isAuthenticated) {
        // 회원: DB 저장 상태 조회

        result = await getMemberChecklists();
      } else {
        // 비회원: 기본 항목 조회

        const publicItems = await getChecklists();

        // 브라우저에 저장된 체크 상태 조회

        const guestChecklist = getGuestChecklist();

        result = publicItems.map((item) => {
          let checkStatus: CheckStatus =
            guestChecklist[item.itemId] ?? "PENDING";

          // 필수 항목의 잘못된 해당 없음 상태 방지

          if (
            checkStatus === "NOT_APPLICABLE" &&
            !canSelectNotApplicable(item.requirementType)
          ) {
            checkStatus = "PENDING";
          }

          return {
            ...item,
            checkStatus,
            checkedAt: null,
          };
        });
      }

      if (version !== requestVersion.current) {
        return;
      }

      setItems(result);
    } catch (error) {
      if (version !== requestVersion.current) {
        return;
      }

      setLoadError(
        getApiErrorMessage(error, "체크리스트를 불러오지 못했습니다."),
      );
    } finally {
      if (version === requestVersion.current) {
        setLoading(false);
      }
    }
  }, [isAuthenticated, member]);

  // =====================================
  // 최초 조회 및 인증 상태 변경
  // =====================================

  useEffect(() => {
    if (authLoading) {
      return;
    }

    void loadChecklists();

    return () => {
      requestVersion.current += 1;
    };
  }, [authLoading, loadChecklists]);

  // =====================================
  // 개별 체크 상태 변경
  // =====================================

  const handleStatusChange = async (
    itemId: number,
    checkStatus: CheckStatus,
  ) => {
    if (savingRef.current || loading || authLoading || isChecklistMerging) {
      return;
    }
    const targetItem = items.find((item) => item.itemId === itemId);

    if (!targetItem) {
      return;
    }

    // 필수 항목은 해당 없음 선택 불가

    if (
      checkStatus === "NOT_APPLICABLE" &&
      !canSelectNotApplicable(targetItem.requirementType)
    ) {
      setActionError("필수 항목은 해당 없음으로 변경할 수 없습니다.");

      return;
    }

    if (targetItem.checkStatus === checkStatus) {
      return;
    }

    const version = requestVersion.current;

    savingRef.current = true;

    setSaving(true);
    setActionError("");
    setMessage("");

    try {
      if (isAuthenticated) {
        // 회원: 백엔드 API 호출

        const result = await updateChecklist(itemId, {
          checkStatus,
        });

        if (version !== requestVersion.current) {
          return;
        }

        setItems((previous) =>
          previous.map((item) =>
            item.itemId === result.itemId
              ? {
                  ...item,
                  checkStatus: result.checkStatus,
                  checkedAt: result.checkedAt,
                }
              : item,
          ),
        );
      } else {
        // 비회원: localStorage 저장

        updateGuestChecklist(itemId, checkStatus);

        setItems((previous) =>
          previous.map((item) =>
            item.itemId === itemId
              ? {
                  ...item,
                  checkStatus,
                  checkedAt: null,
                }
              : item,
          ),
        );
      }
    } catch (error) {
      if (version !== requestVersion.current) {
        return;
      }

      setActionError(
        getApiErrorMessage(error, "체크 상태 변경에 실패했습니다."),
      );
    } finally {
      savingRef.current = false;

      setSaving(false);
    }
  };

  // =====================================
  // 전체 체크 상태 초기화
  // =====================================

  const handleReset = async () => {
    if (savingRef.current || loading || authLoading || isChecklistMerging) {
      return;
    }

    const confirmed = window.confirm(
      "모든 체크리스트 확인 상태를 초기화하시겠습니까?",
    );

    if (!confirmed) {
      return;
    }

    const version = requestVersion.current;

    savingRef.current = true;

    setSaving(true);
    setActionError("");
    setMessage("");

    try {
      if (isAuthenticated) {
        // 회원: DB 데이터 초기화

        await resetChecklists();
      } else {
        // 비회원: localStorage 초기화

        clearGuestChecklist();
      }

      if (version !== requestVersion.current) {
        return;
      }

      setItems((previous) =>
        previous.map((item) => ({
          ...item,
          checkStatus: "PENDING",
          checkedAt: null,
        })),
      );

      setMessage("체크리스트가 초기화되었습니다.");
    } catch (error) {
      if (version !== requestVersion.current) {
        return;
      }

      setActionError(
        getApiErrorMessage(error, "체크리스트 초기화에 실패했습니다."),
      );
    } finally {
      savingRef.current = false;

      setSaving(false);
    }
  };

  // =====================================
  // 비회원 체크리스트 병합 재시도
  // =====================================

  const handleRetryMerge = async () => {
    if (
      savingRef.current ||
      loading ||
      authLoading ||
      isChecklistMerging ||
      !isAuthenticated
    ) {
      return;
    }

    savingRef.current = true;

    setSaving(true);

    try {
      await retryChecklistMerge();

      // 병합 이후 최신 회원 체크리스트 조회
      await loadChecklists();
    } finally {
      savingRef.current = false;

      setSaving(false);
    }
  };

  // =====================================
  // 선택된 계약 단계 데이터
  // =====================================

  const stageItems = getItemsByStage(items, selectedStage);

  const stageProgress = calculateChecklistProgress(stageItems);

  const totalProgress = calculateChecklistProgress(items);

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="max-w-5xl px-6 py-12 mx-auto">
      {/* 페이지 제목 */}

      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">전세 계약 체크리스트</h1>

        <p className="text-gray-500">
          전세 계약 단계별 필수 확인 사항을 점검하고 안전한 계약을 준비하세요.
        </p>
      </header>

      {/* 로딩 */}

      {(loading || authLoading) && (
        <div className="flex flex-col items-center gap-4 py-20">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">
            체크리스트를 불러오는 중입니다.
          </p>
        </div>
      )}

      {/* 조회 오류 */}

      {!loading && !authLoading && loadError && (
        <div className="space-y-4">
          <div className="alert alert-error">{loadError}</div>

          <button
            type="button"
            className="btn btn-outline"
            onClick={() => void loadChecklists()}
          >
            다시 조회하기
          </button>
        </div>
      )}

      {/* 정상 조회 */}

      {!loading && !authLoading && !loadError && (
        <div className="space-y-6">
          {/* 회원 / 비회원 안내 */}

          {isAuthenticated ? (
            <div className="p-4 border border-green-200 rounded-xl bg-green-50">
              <p className="text-sm text-green-800">
                {member?.nickname}님의 체크리스트입니다. 변경 사항은 계정에 자동
                저장됩니다.
              </p>
            </div>
          ) : (
            <div className="flex flex-wrap items-center justify-between gap-4 p-4 border border-blue-200 rounded-xl bg-blue-50">
              <div>
                <p className="font-medium text-blue-900">
                  비회원 체크리스트 이용 중
                </p>

                <p className="mt-1 text-sm leading-relaxed text-blue-700">
                  체크 상태는 현재 브라우저에 저장됩니다. 로그인하면 작성한
                  체크리스트를 회원 계정에서 이어서 이용할 수 있습니다.
                </p>
              </div>

              <Link
                to="/login"
                state={{ from: "/checklist" }}
                className="btn btn-primary btn-sm"
              >
                로그인
              </Link>
            </div>
          )}

          {/* 체크리스트 병합 성공 안내 */}
          {isAuthenticated && checklistMergeMessage && (
            <div
              role="status"
              className="flex items-start justify-between gap-4 p-4 border border-blue-200 rounded-xl bg-blue-50"
            >
              <div>
                <p className="font-bold text-blue-900">체크리스트 연동 완료</p>

                <p className="mt-1 text-sm leading-relaxed text-blue-700">
                  {checklistMergeMessage}
                </p>
              </div>

              <button
                type="button"
                className="text-blue-700 btn btn-ghost btn-xs"
                onClick={clearChecklistMergeNotice}
                aria-label="병합 안내 닫기"
              >
                ✕
              </button>
            </div>
          )}

          {/* 체크리스트 병합 실패 안내 */}
          {isAuthenticated && checklistMergeError && (
            <div
              role="alert"
              className="p-4 border border-orange-200 rounded-xl bg-orange-50"
            >
              <p className="font-bold text-orange-900">체크리스트 연동 실패</p>

              <p className="mt-1 text-sm text-orange-800">
                {checklistMergeError}
              </p>

              <p className="mt-2 text-sm text-orange-700">
                비회원 체크리스트는 현재 브라우저에 유지되어 있습니다. 다시
                연동할 수 있습니다.
              </p>

              <button
                type="button"
                className="mt-3 btn btn-outline btn-primary btn-sm"
                disabled={saving || isChecklistMerging}
                onClick={() => void handleRetryMerge()}
              >
                {isChecklistMerging ? (
                  <>
                    <span className="loading loading-spinner loading-xs" />
                    연동 중
                  </>
                ) : (
                  "다시 연동하기"
                )}
              </button>
            </div>
          )}

          {/* 상태 변경 오류 */}

          {actionError && (
            <div role="alert" className="alert alert-error">
              {actionError}
            </div>
          )}

          {/* 성공 메시지 */}

          {message && (
            <div role="status" className="alert alert-success">
              {message}
            </div>
          )}

          {/* 전체 진행률 */}

          <ChecklistProgress items={items} />

          {/* 계약 단계 선택 */}

          <ChecklistStageTabs
            items={items}
            selectedStage={selectedStage}
            onStageChange={setSelectedStage}
          />

          {/* 선택된 단계 */}

          <section>
            <header className="flex flex-wrap items-center justify-between gap-3 mb-4">
              <div>
                <h2 className="text-xl font-bold">
                  {STAGE_LABELS[selectedStage]}
                </h2>

                <p className="mt-1 text-sm text-gray-500">
                  전체 {stageProgress.total}개 · 확인 완료{" "}
                  {stageProgress.completed}개 · 해당 없음{" "}
                  {stageProgress.notApplicable}개
                </p>
              </div>

              {saving && (
                <div className="flex items-center gap-2 text-sm text-gray-500">
                  <span className="loading loading-spinner loading-sm" />
                  저장 중
                </div>
              )}
            </header>

            {/* 개별 체크리스트 */}

            {stageItems.length > 0 ? (
              <div className="space-y-3">
                {stageItems.map((item) => (
                  <ChecklistItemCard
                    key={item.itemId}
                    item={item}
                    disabled={saving || isChecklistMerging}
                    onStatusChange={handleStatusChange}
                  />
                ))}
              </div>
            ) : (
              <div className="p-10 text-center text-gray-500 border rounded-xl">
                등록된 체크리스트 항목이 없습니다.
              </div>
            )}
          </section>

          {/* 전체 초기화 */}
          <div className="flex flex-wrap items-center justify-between gap-4 pt-6 border-t">
            <p className="text-sm text-gray-500">
              체크리스트 상태는 언제든지 변경할 수 있습니다.
            </p>

            <button
              type="button"
              className="btn btn-outline btn-error btn-sm"
              disabled={
                saving ||
                isChecklistMerging ||
                totalProgress.completed + totalProgress.notApplicable === 0
              }
              onClick={handleReset}
            >
              전체 체크 상태 초기화
            </button>
          </div>

          {/* 안내 문구 */}

          <aside className="p-4 text-sm leading-relaxed text-gray-500 rounded-lg bg-gray-50">
            본 체크리스트는 전세 계약 시 확인해야 할 사항을 안내하기 위한 참고
            자료입니다. 모든 항목을 확인하더라도 계약의 안전성이나 보증금 반환을
            보장하지 않습니다.
          </aside>
        </div>
      )}
    </section>
  );
}

export default ChecklistPage;
