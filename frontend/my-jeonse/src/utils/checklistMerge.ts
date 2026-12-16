import { getMemberChecklists, mergeChecklists } from "../api/checklistApi";

import {
  getGuestMergeItems,
  getGuestChecklist,
  saveGuestChecklist,
  clearGuestChecklist,
} from "./checklistStorage";

import type { ChecklistMergeItem } from "../types/checklist";

// =====================================
// 병합 결과 타입
// =====================================

export interface ChecklistMergeResult {
  mergedCount: number;
  preservedCount: number;
  skippedCount: number;
}

// =====================================
// 비회원 체크리스트 회원 계정 병합
// =====================================

export async function mergeGuestChecklist(
  isCurrentAuth: () => boolean,
): Promise<ChecklistMergeResult> {
  const guestItems = getGuestMergeItems();

  const result: ChecklistMergeResult = {
    mergedCount: 0,
    preservedCount: 0,
    skippedCount: 0,
  };

  // 비회원 저장 데이터 없음
  if (guestItems.length === 0) {
    return result;
  }

  // 기존 회원 체크리스트 조회
  const memberItems = await getMemberChecklists();

  if (!isCurrentAuth()) {
    throw new Error("인증 상태가 변경되었습니다.");
  }

  const memberItemMap = new Map(memberItems.map((item) => [item.itemId, item]));

  const mergeItems: ChecklistMergeItem[] = [];

  // =====================================
  // 병합 대상 필터링
  // =====================================

  for (const guestItem of guestItems) {
    const memberItem = memberItemMap.get(guestItem.itemId);

    // 삭제 또는 비활성화된 항목
    if (!memberItem) {
      result.skippedCount++;
      continue;
    }

    // 필수 항목의 해당 없음 상태 방지
    if (
      memberItem.requirementType === "REQUIRED" &&
      guestItem.checkStatus === "NOT_APPLICABLE"
    ) {
      result.skippedCount++;
      continue;
    }

    // 기존 회원 상태 우선
    if (memberItem.checkStatus !== "PENDING") {
      result.preservedCount++;
      continue;
    }

    // 회원의 미확인 항목만 병합
    mergeItems.push({
      itemId: guestItem.itemId,
      checkStatus: guestItem.checkStatus,
    });
  }

  // =====================================
  // 서버 병합 요청
  // =====================================

  if (mergeItems.length > 0) {
    if (!isCurrentAuth()) {
      throw new Error("인증 상태가 변경되었습니다.");
    }

    await mergeChecklists({
      items: mergeItems,
    });

    result.mergedCount = mergeItems.length;
  }

  if (!isCurrentAuth()) {
    throw new Error("인증 상태가 변경되었습니다.");
  }

  // =====================================
  // 처리된 비회원 데이터 정리
  // =====================================

  const currentGuestChecklist = getGuestChecklist();

  for (const guestItem of guestItems) {
    // 병합 도중 다른 탭에서 변경한 데이터는 유지
    if (currentGuestChecklist[guestItem.itemId] === guestItem.checkStatus) {
      delete currentGuestChecklist[guestItem.itemId];
    }
  }

  if (Object.keys(currentGuestChecklist).length === 0) {
    clearGuestChecklist();
  } else {
    saveGuestChecklist(currentGuestChecklist);
  }

  return result;
}
