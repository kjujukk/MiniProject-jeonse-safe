import { useState, useEffect, useCallback, useRef } from "react";

import { Link } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { getMemberChecklists } from "../../api/checklistApi";

import {
  CHECKLIST_STAGES,
  STAGE_LABELS,
  getItemsByStage,
  calculateChecklistProgress,
} from "../../utils/checklistUtil";

import { getApiErrorMessage } from "../../utils/apiError";

import type { ChecklistItem } from "../../types/checklist";

// =====================================
// 마이페이지 체크리스트 요약
// =====================================

function MyChecklistSummary() {
  const { member, isLoading, isChecklistMerging } = useAuth();

  // =====================================
  // 상태 관리
  // =====================================

  const [items, setItems] = useState<ChecklistItem[]>([]);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  // 이전 요청의 응답 반영 방지
  const requestVersion = useRef(0);

  // =====================================
  // 회원 체크리스트 조회
  // =====================================

  const loadChecklists = useCallback(async () => {
    if (!member || isLoading || isChecklistMerging) {
      return;
    }

    const version = ++requestVersion.current;

    setLoading(true);
    setError("");
    setItems([]);

    try {
      const result = await getMemberChecklists();

      if (version !== requestVersion.current) {
        return;
      }

      setItems(result);
    } catch (error) {
      if (version !== requestVersion.current) {
        return;
      }

      setError(
        getApiErrorMessage(
          error,
          "체크리스트 진행 현황을 불러오지 못했습니다.",
        ),
      );
    } finally {
      if (version === requestVersion.current) {
        setLoading(false);
      }
    }
  }, [member, isLoading, isChecklistMerging]);

  // =====================================
  // 최초 조회 및 인증 상태 변경
  // =====================================

  useEffect(() => {
    void loadChecklists();

    return () => {
      requestVersion.current += 1;
    };
  }, [loadChecklists]);

  // =====================================
  // 전체 진행률 계산
  // =====================================

  const totalProgress = calculateChecklistProgress(items);

  // =====================================
  // 계약 단계별 진행률 계산
  // =====================================

  const stageProgressList = CHECKLIST_STAGES.map((stage) => {
    const stageItems = getItemsByStage(items, stage);

    return {
      stage,
      label: STAGE_LABELS[stage],
      ...calculateChecklistProgress(stageItems),
    };
  });

  if (!member) {
    return null;
  }

  const busy = loading || isLoading || isChecklistMerging;

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="p-6 bg-white border rounded-xl">
      {/* 제목 */}
      <header className="mb-6">
        <h2 className="mb-2 text-xl font-bold">나의 체크리스트</h2>

        <p className="text-sm text-gray-500">
          전세 계약 단계별 확인 사항과 진행 현황을 확인하세요.
        </p>
      </header>

      {/* 로딩 */}
      {busy && (
        <div className="flex flex-col items-center gap-3 py-12">
          <span className="loading loading-spinner loading-md text-primary" />

          <p className="text-sm text-gray-500">
            체크리스트 진행 현황을 불러오는 중입니다.
          </p>
        </div>
      )}

      {/* 조회 오류 */}
      {!busy && error && (
        <div className="space-y-3">
          <div className="alert alert-error" role="alert">
            <span className="text-sm">{error}</span>
          </div>

          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => void loadChecklists()}
          >
            다시 조회하기
          </button>
        </div>
      )}

      {/* 등록된 항목 없음 */}
      {!busy && !error && items.length === 0 && (
        <div className="p-6 text-sm text-center text-gray-500 rounded-lg bg-gray-50">
          등록된 체크리스트 항목이 없습니다.
        </div>
      )}

      {/* 정상 조회 */}
      {!busy && !error && items.length > 0 && (
        <div className="space-y-6">
          {/* 전체 진행률 */}
          <div>
            <div className="flex items-center justify-between mb-3">
              <h3 className="font-bold">전체 진행률</h3>

              <span className="text-3xl font-bold text-primary">
                {totalProgress.progress}%
              </span>
            </div>

            <progress
              className="w-full h-3 progress progress-primary"
              value={totalProgress.progress}
              max={100}
              aria-label="전체 체크리스트 진행률"
            />

            <p className="mt-2 text-sm text-gray-500">
              확인 대상 {totalProgress.total - totalProgress.notApplicable}개 중{" "}
              {totalProgress.completed}개 완료
            </p>
          </div>

          {/* 상태별 항목 개수 */}
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            <div className="p-4 text-center rounded-lg bg-gray-50">
              <p className="text-sm text-gray-500">전체 항목</p>

              <p className="mt-2 text-2xl font-bold">
                {totalProgress.total}
                <span className="ml-1 text-sm font-normal">개</span>
              </p>
            </div>

            <div className="p-4 text-center rounded-lg bg-blue-50">
              <p className="text-sm text-primary">확인 완료</p>

              <p className="mt-2 text-2xl font-bold text-primary">
                {totalProgress.completed}
                <span className="ml-1 text-sm font-normal">개</span>
              </p>
            </div>

            <div className="p-4 text-center rounded-lg bg-orange-50">
              <p className="text-sm text-orange-600">미확인</p>

              <p className="mt-2 text-2xl font-bold text-orange-600">
                {totalProgress.pending}
                <span className="ml-1 text-sm font-normal">개</span>
              </p>
            </div>

            <div className="p-4 text-center bg-gray-100 rounded-lg">
              <p className="text-sm text-gray-500">해당 없음</p>

              <p className="mt-2 text-2xl font-bold text-gray-600">
                {totalProgress.notApplicable}
                <span className="ml-1 text-sm font-normal">개</span>
              </p>
            </div>
          </div>

          {/* 계약 단계별 진행 현황 */}
          <div className="pt-5 border-t">
            <h3 className="mb-5 font-bold">계약 단계별 진행 현황</h3>

            <div className="space-y-5">
              {stageProgressList.map((stage) => (
                <div key={stage.stage}>
                  <div className="flex items-center justify-between gap-3 mb-2">
                    <span className="text-sm font-medium">{stage.label}</span>

                    <div className="flex items-center gap-3">
                      <span className="text-xs text-gray-500">
                        {stage.completed}/{stage.total - stage.notApplicable}개
                      </span>

                      <span className="w-12 text-sm font-bold text-right text-primary">
                        {stage.progress}%
                      </span>
                    </div>
                  </div>

                  <progress
                    className="w-full h-2 progress progress-primary"
                    value={stage.progress}
                    max={100}
                    aria-label={`${stage.label} 체크리스트 진행률`}
                  />
                </div>
              ))}
            </div>
          </div>

          {/* 진행률 안내 */}
          <p className="text-xs leading-relaxed text-gray-500">
            진행률은 해당 없음으로 표시한 항목을 제외하고 계산됩니다. 모든
            항목을 확인하더라도 계약의 안전성을 보장하지는 않습니다.
          </p>
        </div>
      )}

      {/* 체크리스트 이동 */}
      <div className="pt-5 mt-6 border-t">
        <Link to="/checklist" className="w-full btn btn-primary">
          체크리스트 이어서 작성하기
        </Link>
      </div>
    </section>
  );
}

export default MyChecklistSummary;
