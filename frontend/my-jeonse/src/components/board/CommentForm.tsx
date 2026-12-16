import { useState, useRef } from "react";

import type { FormEvent } from "react";

import { getApiErrorMessage } from "../../utils/apiError";

// =====================================
// Props
// =====================================

interface Props {
  initialContent?: string;

  placeholder?: string;

  submitLabel?: string;

  onSubmit: (content: string) => Promise<void>;

  onCancel?: () => void;
}

const MAX_COMMENT_LENGTH = 1000;

// =====================================
// 댓글 공통 입력 폼
// =====================================

function CommentForm({
  initialContent = "",
  placeholder = "댓글을 입력해 주세요.",
  submitLabel = "댓글 등록",
  onSubmit,
  onCancel,
}: Props) {
  const [content, setContent] = useState(initialContent);

  const [error, setError] = useState("");

  const [submitting, setSubmitting] = useState(false);

  const submittingRef = useRef(false);

  // =====================================
  // 댓글 등록 및 수정
  // =====================================

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (submittingRef.current) {
      return;
    }

    setError("");

    const trimmedContent = content.trim();

    // 공백 검증
    if (!trimmedContent) {
      setError("댓글 내용을 입력해 주세요.");

      return;
    }

    // 최대 길이 검증
    if (content.length > MAX_COMMENT_LENGTH) {
      setError("댓글은 1,000자 이하로 입력해 주세요.");

      return;
    }

    submittingRef.current = true;

    setSubmitting(true);

    try {
      await onSubmit(trimmedContent);

      setContent("");
    } catch (error) {
      setError(getApiErrorMessage(error, "댓글 저장에 실패했습니다."));
    } finally {
      submittingRef.current = false;

      setSubmitting(false);
    }
  };

  // =====================================
  // 작성 및 수정 취소
  // =====================================

  const handleCancel = () => {
    if (submittingRef.current) {
      return;
    }

    if (content !== initialContent) {
      const confirmed = window.confirm(
        "작성 중인 내용이 저장되지 않습니다.\n취소하시겠습니까?",
      );

      if (!confirmed) {
        return;
      }
    }

    onCancel?.();
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-3" noValidate>
      {/* 댓글 입력 */}
      <textarea
        aria-label={placeholder}
        className="w-full leading-relaxed textarea textarea-bordered min-h-[100px] resize-y"
        placeholder={placeholder}
        value={content}
        maxLength={MAX_COMMENT_LENGTH}
        disabled={submitting}
        onChange={(e) => {
          setContent(e.target.value);

          if (error) {
            setError("");
          }
        }}
      />

      {/* 오류 메시지 */}
      {error && (
        <div className="text-sm text-red-600" role="alert">
          {error}
        </div>
      )}

      {/* 글자 수 및 버튼 */}
      <div className="flex items-center justify-between gap-3">
        <span className="text-xs text-gray-400">
          {content.length.toLocaleString("ko-KR")}/
          {MAX_COMMENT_LENGTH.toLocaleString("ko-KR")}
        </span>

        <div className="flex gap-2">
          {/* 취소 버튼 */}
          {onCancel && (
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={submitting}
              onClick={handleCancel}
            >
              취소
            </button>
          )}

          {/* 등록 및 수정 버튼 */}
          <button
            type="submit"
            className="btn btn-primary btn-sm"
            disabled={submitting || !content.trim()}
          >
            {submitting && (
              <span className="loading loading-spinner loading-xs" />
            )}

            {submitting ? "저장 중..." : submitLabel}
          </button>
        </div>
      </div>
    </form>
  );
}

export default CommentForm;
