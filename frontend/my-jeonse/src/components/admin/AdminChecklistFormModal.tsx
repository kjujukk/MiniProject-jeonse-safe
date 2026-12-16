import { useEffect, useRef, useState } from "react";

import type { FormEvent } from "react";

import type {
  AdminChecklistItem,
  AdminChecklistRequest,
  AdminChecklistStage,
  AdminChecklistRequirement,
} from "../../types/admin";

import {
  CHECKLIST_STAGES,
  STAGE_LABELS,
  REQUIREMENT_LABELS,
} from "../../utils/checklistUtil";

import { getApiErrorMessage } from "../../utils/apiError";

interface Props {
  item: AdminChecklistItem | null;

  items: AdminChecklistItem[];

  onClose: () => void;

  onSave: (request: AdminChecklistRequest) => Promise<void>;
}

const REQUIREMENT_TYPES: AdminChecklistRequirement[] = [
  "REQUIRED",
  "OPTIONAL",
  "CONDITIONAL",
];

// =====================================
// 다음 정렬 순서 계산
// =====================================

function getNextSortOrder(
  items: AdminChecklistItem[],
  stage: AdminChecklistStage,
): number {
  const stageItems = items.filter((item) => item.stage === stage);

  const maxOrder = Math.max(0, ...stageItems.map((item) => item.sortOrder));

  return Math.min(maxOrder + 1, 32767);
}

function AdminChecklistFormModal({ item, items, onClose, onSave }: Props) {
  const isEdit = item !== null;

  const dialogRef = useRef<HTMLDialogElement>(null);

  const savingRef = useRef(false);

  const mountedRef = useRef(false);

  const [stage, setStage] = useState<AdminChecklistStage>(
    item?.stage ?? "BEFORE_CONTRACT",
  );

  const [title, setTitle] = useState(item?.title ?? "");

  const [description, setDescription] = useState(item?.description ?? "");

  const [linkUrl, setLinkUrl] = useState(item?.linkUrl ?? "");

  const [requirementType, setRequirementType] =
    useState<AdminChecklistRequirement>(item?.requirementType ?? "OPTIONAL");

  const [sortOrder, setSortOrder] = useState(
    String(item?.sortOrder ?? getNextSortOrder(items, "BEFORE_CONTRACT")),
  );

  const [isSaving, setIsSaving] = useState(false);

  const [error, setError] = useState("");

  // =====================================
  // 모달 열기
  // =====================================

  useEffect(() => {
    mountedRef.current = true;

    const dialog = dialogRef.current;

    if (dialog && !dialog.open) {
      dialog.showModal();
    }

    return () => {
      mountedRef.current = false;

      if (dialog?.open) {
        dialog.close();
      }
    };
  }, []);

  // =====================================
  // 계약 단계 변경
  // =====================================

  const handleStageChange = (nextStage: AdminChecklistStage) => {
    setStage(nextStage);

    if (item && item.stage === nextStage) {
      setSortOrder(String(item.sortOrder));
    } else {
      setSortOrder(String(getNextSortOrder(items, nextStage)));
    }

    setError("");
  };

  // =====================================
  // 모달 닫기
  // =====================================

  const handleClose = () => {
    if (savingRef.current) return;

    onClose();
  };

  // =====================================
  // 입력값 검증
  // =====================================

  const validateForm = (): string => {
    if (!title.trim()) {
      return "항목명을 입력해 주세요.";
    }

    if (title.trim().length > 100) {
      return "항목명은 100자 이하여야 합니다.";
    }

    if (description.trim().length > 500) {
      return "설명은 500자 이하여야 합니다.";
    }

    if (linkUrl.trim().length > 500) {
      return "참고 링크는 500자 이하여야 합니다.";
    }

    if (linkUrl.trim()) {
      try {
        const url = new URL(linkUrl.trim());

        if (
          !["http:", "https:"].includes(url.protocol) ||
          !url.hostname ||
          url.username ||
          url.password
        ) {
          return "올바른 HTTP 또는 HTTPS 주소를 입력해 주세요.";
        }
      } catch {
        return "올바른 참고 사이트 주소를 입력해 주세요.";
      }
    }

    const order = Number(sortOrder);

    if (
      !/^\d+$/.test(sortOrder.trim()) ||
      !Number.isInteger(order) ||
      order < 1 ||
      order > 32767
    ) {
      return "정렬 순서는 1~32767 사이의 정수여야 합니다.";
    }

    const duplicate = items.some(
      (target) =>
        target.itemId !== item?.itemId &&
        target.stage === stage &&
        target.sortOrder === order,
    );

    if (duplicate) {
      return "같은 계약 단계에 이미 사용 중인 정렬 순서입니다.";
    }

    return "";
  };

  // =====================================
  // 등록 및 수정
  // =====================================

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (savingRef.current) return;

    setError("");

    const validationError = validateForm();

    if (validationError) {
      setError(validationError);

      return;
    }

    savingRef.current = true;

    setIsSaving(true);

    try {
      await onSave({
        stage,

        title: title.trim(),

        description: description.trim() || null,

        linkUrl: linkUrl.trim() || null,

        requirementType,

        sortOrder: Number(sortOrder),
      });
    } catch (error) {
      if (!mountedRef.current) return;

      setError(getApiErrorMessage(error, "체크리스트를 저장하지 못했습니다."));
    } finally {
      savingRef.current = false;

      if (mountedRef.current) {
        setIsSaving(false);
      }
    }
  };

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="adminChecklistFormTitle"
      onCancel={(event) => {
        event.preventDefault();

        handleClose();
      }}
    >
      <div className="w-11/12 max-w-2xl modal-box">
        {/* 모달 제목 */}

        <div className="flex items-center justify-between gap-4">
          <h2 id="adminChecklistFormTitle" className="text-xl font-bold">
            {isEdit ? "체크리스트 항목 수정" : "체크리스트 항목 등록"}
          </h2>

          <button
            type="button"
            className="btn btn-ghost btn-sm btn-circle"
            disabled={isSaving}
            onClick={handleClose}
            aria-label="닫기"
          >
            ✕
          </button>
        </div>

        <div className="divider" />

        {/* 입력 폼 */}

        <form onSubmit={handleSubmit} className="space-y-5">
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {/* 계약 단계 */}

            <div>
              <label
                htmlFor="checklistFormStage"
                className="block mb-2 text-sm font-medium"
              >
                계약 단계 *
              </label>

              <select
                id="checklistFormStage"
                value={stage}
                disabled={isSaving}
                onChange={(event) =>
                  handleStageChange(event.target.value as AdminChecklistStage)
                }
                className="w-full select select-bordered"
              >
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
                htmlFor="checklistFormRequirement"
                className="block mb-2 text-sm font-medium"
              >
                필수 여부 *
              </label>

              <select
                id="checklistFormRequirement"
                value={requirementType}
                disabled={isSaving}
                onChange={(event) =>
                  setRequirementType(
                    event.target.value as AdminChecklistRequirement,
                  )
                }
                className="w-full select select-bordered"
              >
                {REQUIREMENT_TYPES.map((value) => (
                  <option key={value} value={value}>
                    {REQUIREMENT_LABELS[value]}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* 항목명 */}

          <div>
            <label
              htmlFor="checklistFormTitle"
              className="block mb-2 text-sm font-medium"
            >
              항목명 *
            </label>

            <input
              id="checklistFormTitle"
              type="text"
              value={title}
              maxLength={100}
              required
              disabled={isSaving}
              onChange={(event) => setTitle(event.target.value)}
              placeholder="체크리스트 항목명을 입력하세요."
              className="w-full input input-bordered"
            />

            <p className="mt-1 text-xs text-right text-gray-400">
              {title.length} / 100
            </p>
          </div>

          {/* 설명 */}

          <div>
            <label
              htmlFor="checklistFormDescription"
              className="block mb-2 text-sm font-medium"
            >
              확인 방법 및 설명
            </label>

            <textarea
              id="checklistFormDescription"
              value={description}
              maxLength={500}
              disabled={isSaving}
              onChange={(event) => setDescription(event.target.value)}
              rows={5}
              placeholder="항목의 확인 방법과 주의사항을 입력하세요."
              className="w-full textarea textarea-bordered"
            />

            <p className="mt-1 text-xs text-right text-gray-400">
              {description.length} / 500
            </p>
          </div>

          {/* 참고 사이트 */}

          <div>
            <label
              htmlFor="checklistFormLink"
              className="block mb-2 text-sm font-medium"
            >
              참고 사이트 URL
            </label>

            <input
              id="checklistFormLink"
              type="url"
              value={linkUrl}
              maxLength={500}
              disabled={isSaving}
              onChange={(event) => setLinkUrl(event.target.value)}
              placeholder="https://"
              className="w-full input input-bordered"
            />

            <p className="mt-2 text-xs text-gray-400">
              관련 기관이나 공식 참고 사이트 주소를 입력합니다.
            </p>
          </div>

          {/* 정렬 순서 */}

          <div>
            <label
              htmlFor="checklistFormSortOrder"
              className="block mb-2 text-sm font-medium"
            >
              정렬 순서 *
            </label>

            <input
              id="checklistFormSortOrder"
              type="number"
              min={1}
              max={32767}
              step={1}
              required
              value={sortOrder}
              disabled={isSaving}
              onChange={(event) => setSortOrder(event.target.value)}
              className="w-full input input-bordered"
            />

            <p className="mt-2 text-xs text-gray-400">
              같은 계약 단계에서 정렬 순서는 중복될 수 없습니다.
            </p>
          </div>

          {/* 안내 문구 */}

          {isEdit ? (
            <div className="p-4 text-xs leading-6 text-gray-600 rounded-lg bg-gray-50">
              기존 회원의 체크 기록은 유지됩니다. 항목의 의미가 완전히 달라지는
              경우에는 기존 항목을 비활성화하고 신규 등록하는 것을 권장합니다.
            </div>
          ) : (
            <div className="p-4 text-xs text-gray-600 rounded-lg bg-gray-50">
              신규 등록된 항목은 기본적으로 활성화되며 회원 및 비회원
              체크리스트에 표시됩니다.
            </div>
          )}

          {/* 오류 메시지 */}

          {error && (
            <div
              role="alert"
              className="p-4 text-sm text-red-700 border border-red-200 rounded-lg bg-red-50"
            >
              {error}
            </div>
          )}

          {/* 하단 버튼 */}

          <div className="modal-action">
            <button
              type="button"
              className="btn btn-outline"
              disabled={isSaving}
              onClick={handleClose}
            >
              취소
            </button>

            <button
              type="submit"
              className="btn btn-primary"
              disabled={isSaving}
            >
              {isSaving && (
                <span className="loading loading-spinner loading-xs" />
              )}

              {isSaving ? "저장 중" : isEdit ? "수정" : "등록"}
            </button>
          </div>
        </form>
      </div>

      {/* 모달 외부 클릭 */}

      <form
        method="dialog"
        className="modal-backdrop"
        onSubmit={(event) => {
          event.preventDefault();

          handleClose();
        }}
      >
        <button type="submit" disabled={isSaving} aria-label="모달 닫기">
          닫기
        </button>
      </form>
    </dialog>
  );
}

export default AdminChecklistFormModal;
