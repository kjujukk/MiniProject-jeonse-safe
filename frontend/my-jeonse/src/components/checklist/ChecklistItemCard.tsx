import { Link } from "react-router-dom";

import TermTooltip from "../common/TermTooltip";
import TermDetail from "../common/TermDetail";

import { findRealEstateTerm } from "../../data/realEstateTerms";

import type {
  ChecklistItem,
  CheckStatus,
  RequirementType,
} from "../../types/checklist";

import {
  REQUIREMENT_LABELS,
  STATUS_LABELS,
  canSelectNotApplicable,
} from "../../utils/checklistUtil";

interface Props {
  item: ChecklistItem;
  disabled?: boolean;

  onStatusChange: (itemId: number, checkStatus: CheckStatus) => void;
}

// =====================================
// 필수 여부 스타일
// =====================================

const requirementStyles: Record<RequirementType, string> = {
  REQUIRED: "badge-error",
  OPTIONAL: "badge-ghost",
  CONDITIONAL: "badge-warning",
};

// =====================================
// 체크 상태 스타일
// =====================================

const statusStyles: Record<CheckStatus, string> = {
  PENDING: "badge-ghost",
  COMPLETED: "badge-primary",
  NOT_APPLICABLE: "badge-neutral",
};

// =====================================
// 외부 사이트 주소 검증
// =====================================

function isSafeExternalUrl(url: string): boolean {
  try {
    const parsed = new URL(url);

    return parsed.protocol === "https:" || parsed.protocol === "http:";
  } catch {
    return false;
  }
}

// =====================================
// 체크리스트 항목
// =====================================

function ChecklistItemCard({ item, disabled = false, onStatusChange }: Props) {
  const isCompleted = item.checkStatus === "COMPLETED";

  const isNotApplicable = item.checkStatus === "NOT_APPLICABLE";

  const allowNotApplicable = canSelectNotApplicable(item.requirementType);

  // 관련 부동산 용어 검색

  const term = findRealEstateTerm(item.title);

  // 확인 완료 / 미확인 변경

  const handleCheck = () => {
    onStatusChange(item.itemId, isCompleted ? "PENDING" : "COMPLETED");
  };

  // 해당 없음 변경

  const handleNotApplicable = () => {
    onStatusChange(item.itemId, isNotApplicable ? "PENDING" : "NOT_APPLICABLE");
  };

  return (
    <article
      className={`p-5 border rounded-xl transition-colors ${
        isCompleted
          ? "border-blue-200 bg-blue-50/40"
          : isNotApplicable
            ? "bg-gray-50"
            : "bg-white"
      }`}
    >
      <div className="flex items-start gap-3">
        {/* 체크박스 */}

        <input
          type="checkbox"
          className="mt-1 checkbox checkbox-primary border-primary"
          checked={isCompleted}
          disabled={disabled}
          onChange={handleCheck}
          aria-label={`${item.title} 확인 완료`}
        />

        <div className="flex-1 min-w-0">
          {/* 항목 제목 */}

          <div className="flex flex-wrap items-center gap-2">
            <h3
              className={`font-bold ${
                isNotApplicable ? "text-gray-500" : "text-gray-800"
              }`}
            >
              {item.title}
            </h3>

            {/* 물음표 아이콘 */}

            {term && <TermTooltip term={term} />}

            {/* 필수 여부 */}

            <span
              className={`badge badge-sm ${
                requirementStyles[item.requirementType]
              }`}
            >
              {REQUIREMENT_LABELS[item.requirementType]}
            </span>
          </div>

          {/* 기본 항목 설명 */}

          {item.description && (
            <p className="mt-3 text-sm leading-relaxed text-gray-600 whitespace-pre-line">
              {item.description}
            </p>
          )}

          {/* 상세 용어 설명 */}

          {term && <TermDetail term={term} />}

          {/* 관련 외부 사이트 */}

          {item.linkUrl && isSafeExternalUrl(item.linkUrl) && (
            <a
              href={item.linkUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-block mt-3 text-sm link link-primary"
            >
              관련 사이트 바로가기 ↗
            </a>
          )}

          {/* 내부 진단 페이지 연결 */}

          {item.linkUrl === "/diagnosis" && (
            <Link
              to="/diagnosis"
              className="inline-block mt-3 text-sm link link-primary"
            >
              전세 안전 진단하기 →
            </Link>
          )}

          {/* 상태 및 변경 버튼 */}

          <div className="flex flex-wrap items-center justify-between gap-3 pt-4 mt-4 border-t">
            <span className={`badge ${statusStyles[item.checkStatus]}`}>
              {STATUS_LABELS[item.checkStatus]}
            </span>

            {allowNotApplicable && (
              <button
                type="button"
                disabled={disabled}
                onClick={handleNotApplicable}
                className="btn btn-outline btn-xs"
              >
                {isNotApplicable ? "해당 없음 취소" : "해당 없음"}
              </button>
            )}
          </div>
        </div>
      </div>
    </article>
  );
}

export default ChecklistItemCard;
