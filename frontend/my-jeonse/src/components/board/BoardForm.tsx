import { useState, useRef } from "react";

import type { FormEvent } from "react";

import type { BoardCategory, BoardRequest } from "../../types/board";

import {
  BOARD_CATEGORIES,
  CATEGORY_LABELS,
  MAX_TITLE_LENGTH,
  MAX_CONTENT_LENGTH,
  validateBoardRequest,
} from "../../utils/boardUtil";

import { getApiErrorMessage } from "../../utils/apiError";

interface Props {
  initialValues?: BoardRequest;

  submitLabel: string;

  onSubmit: (request: BoardRequest) => Promise<void>;

  onCancel: () => void;
}

const DEFAULT_VALUES: BoardRequest = {
  category: "FREE",
  title: "",
  content: "",
};

// =====================================
// 게시글 작성·수정 공통 폼
// =====================================

function BoardForm({
  initialValues = DEFAULT_VALUES,
  submitLabel,
  onSubmit,
  onCancel,
}: Props) {
  const [category, setCategory] = useState<BoardCategory>(
    initialValues.category,
  );

  const [title, setTitle] = useState(initialValues.title);

  const [content, setContent] = useState(initialValues.content);

  const [error, setError] = useState("");

  const [submitting, setSubmitting] = useState(false);

  const submittingRef = useRef(false);

  // =====================================
  // 입력값 변경 여부
  // =====================================

  const isDirty =
    category !== initialValues.category ||
    title !== initialValues.title ||
    content !== initialValues.content;

  // =====================================
  // 등록 및 수정 처리
  // =====================================

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (submittingRef.current) {
      return;
    }

    setError("");

    const request: BoardRequest = {
      category,
      title: title.trim(),
      content: content.trim(),
    };

    const validationError = validateBoardRequest(request);

    if (validationError) {
      setError(validationError);

      return;
    }

    submittingRef.current = true;

    setSubmitting(true);

    try {
      await onSubmit(request);
    } catch (error) {
      setError(getApiErrorMessage(error, "게시글 저장에 실패했습니다."));
    } finally {
      submittingRef.current = false;

      setSubmitting(false);
    }
  };

  // =====================================
  // 취소 처리
  // =====================================

  const handleCancel = () => {
    if (submittingRef.current) {
      return;
    }

    if (isDirty) {
      const confirmed = window.confirm(
        "작성 중인 내용이 저장되지 않습니다.\n취소하시겠습니까?",
      );

      if (!confirmed) {
        return;
      }
    }

    onCancel();
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="p-6 space-y-6 bg-white border rounded-xl sm:p-8"
      noValidate
    >
      {/* 카테고리 */}
      <div>
        <label htmlFor="board-category" className="block mb-2 font-medium">
          카테고리 <span className="text-red-500">*</span>
        </label>

        <select
          id="board-category"
          className="w-full select select-bordered sm:max-w-xs"
          value={category}
          disabled={submitting}
          onChange={(e) => setCategory(e.target.value as BoardCategory)}
        >
          {BOARD_CATEGORIES.map((item) => (
            <option key={item} value={item}>
              {CATEGORY_LABELS[item]}
            </option>
          ))}
        </select>
      </div>

      {/* 제목 */}
      <div>
        <div className="flex items-center justify-between mb-2">
          <label htmlFor="board-title" className="font-medium">
            제목 <span className="text-red-500">*</span>
          </label>

          <span className="text-xs text-gray-400">
            {title.length}/{MAX_TITLE_LENGTH}
          </span>
        </div>

        <input
          id="board-title"
          type="text"
          className="w-full input input-bordered"
          placeholder="제목을 입력하세요."
          value={title}
          maxLength={MAX_TITLE_LENGTH}
          disabled={submitting}
          onChange={(e) => setTitle(e.target.value)}
        />
      </div>

      {/* 본문 */}
      <div>
        <div className="flex items-center justify-between mb-2">
          <label htmlFor="board-content" className="font-medium">
            내용 <span className="text-red-500">*</span>
          </label>

          <span className="text-xs text-gray-400">
            {content.length.toLocaleString("ko-KR")}/
            {MAX_CONTENT_LENGTH.toLocaleString("ko-KR")}
          </span>
        </div>

        <textarea
          id="board-content"
          className="w-full leading-relaxed textarea textarea-bordered min-h-[320px] resize-y"
          placeholder="게시글 내용을 입력하세요."
          value={content}
          maxLength={MAX_CONTENT_LENGTH}
          disabled={submitting}
          onChange={(e) => setContent(e.target.value)}
        />
      </div>

      {/* 게시글 작성 안내 */}
      <div className="p-4 text-sm text-gray-500 rounded-lg bg-gray-50">
        <h2 className="mb-2 font-bold text-gray-700">
          게시글 작성 시 유의사항
        </h2>

        <ul className="pl-5 space-y-1 leading-relaxed list-disc">
          <li>개인정보 및 계약서의 민감한 정보를 공개하지 마세요.</li>

          <li>확인되지 않은 사실이나 허위 정보를 작성하지 마세요.</li>

          <li>다른 이용자를 존중하며 게시판을 이용해 주세요.</li>
        </ul>
      </div>

      {/* 오류 메시지 */}
      {error && (
        <div className="alert alert-error" role="alert">
          <span>{error}</span>
        </div>
      )}

      {/* 하단 버튼 */}
      <div className="flex justify-end gap-3 pt-5 border-t">
        <button
          type="button"
          className="btn btn-outline"
          disabled={submitting}
          onClick={handleCancel}
        >
          취소
        </button>

        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting && (
            <span className="loading loading-spinner loading-sm" />
          )}

          {submitting ? "저장 중..." : submitLabel}
        </button>
      </div>
    </form>
  );
}

export default BoardForm;
