import { useEffect, useRef } from "react";

import type { AdminBoard } from "../../types/admin";

import { CATEGORY_LABELS, CATEGORY_STYLES } from "../../utils/boardUtil";

import { formatAdminDateTime, formatAdminNumber } from "../../utils/adminUtil";

interface Props {
  board: AdminBoard;

  isDeleting: boolean;

  onClose: () => void;

  onDelete: (board: AdminBoard) => void;
}

function AdminBoardDetailModal({
  board,
  isDeleting,
  onClose,
  onDelete,
}: Props) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  // 모달 열기 및 닫기

  useEffect(() => {
    const dialog = dialogRef.current;

    if (!dialog) return;

    if (!dialog.open) {
      dialog.showModal();
    }

    return () => {
      if (dialog.open) {
        dialog.close();
      }
    };
  }, []);

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="adminBoardDetailTitle"
      onCancel={(event) => {
        event.preventDefault();

        if (!isDeleting) {
          onClose();
        }
      }}
    >
      <div className="w-11/12 max-w-3xl modal-box">
        {/* 모달 제목 */}

        <div className="flex items-center justify-between gap-4">
          <h2 id="adminBoardDetailTitle" className="text-xl font-bold">
            게시글 상세 정보
          </h2>

          <button
            type="button"
            className="btn btn-ghost btn-sm btn-circle"
            disabled={isDeleting}
            onClick={onClose}
            aria-label="닫기"
          >
            ✕
          </button>
        </div>

        <div className="divider" />

        {/* 게시글 카테고리 및 상태 */}

        <div className="flex flex-wrap items-center gap-2">
          <span
            className={`px-3 py-1 text-xs font-medium rounded-full ${
              CATEGORY_STYLES[board.category] ?? "bg-gray-100 text-gray-600"
            }`}
          >
            {CATEGORY_LABELS[board.category] ?? board.category}
          </span>

          <span
            className={`px-3 py-1 text-xs font-medium rounded-full ${
              board.isDeleted
                ? "bg-gray-100 text-gray-500"
                : "bg-green-50 text-green-700"
            }`}
          >
            {board.isDeleted ? "삭제된 게시글" : "게시 중"}
          </span>
        </div>

        {/* 게시글 제목 */}

        <h3 className="mt-4 text-2xl font-bold break-words">{board.title}</h3>

        {/* 작성자 및 작성 정보 */}

        <div className="mt-4 space-y-2 text-sm text-gray-500">
          <p>게시글 ID: {board.boardId}</p>

          <p>
            작성자: {board.authorName} (회원 ID: {board.memberId})
            {board.authorDeleted && (
              <span className="ml-2 text-red-500">탈퇴 회원</span>
            )}
          </p>

          <p>작성 일시: {formatAdminDateTime(board.createdAt)}</p>

          <p>수정 일시: {formatAdminDateTime(board.updatedAt)}</p>
        </div>

        {/* 게시글 통계 */}

        <div className="flex flex-wrap gap-5 mt-4 text-sm text-gray-500">
          <span>조회 {formatAdminNumber(board.viewCount)}</span>

          <span>댓글 {formatAdminNumber(board.commentCount)}</span>

          <span>좋아요 {formatAdminNumber(board.likeCount)}</span>
        </div>

        <div className="divider" />

        {/* 게시글 내용 */}

        <div className="overflow-y-auto text-sm leading-7 text-gray-700 break-words whitespace-pre-wrap min-h-40 max-h-96">
          {board.content}
        </div>

        {/* 삭제 게시글 안내 */}

        {board.isDeleted && (
          <div className="p-4 mt-6 text-sm text-gray-500 bg-gray-100 rounded-lg">
            삭제된 게시글입니다. 일반 회원에게는 표시되지 않습니다.
          </div>
        )}

        {/* 하단 버튼 */}

        <div className="modal-action">
          {!board.isDeleted && (
            <button
              type="button"
              className="btn btn-outline btn-error"
              disabled={isDeleting}
              onClick={() => onDelete(board)}
            >
              {isDeleting && (
                <span className="loading loading-spinner loading-xs" />
              )}
              게시글 삭제
            </button>
          )}

          <button
            type="button"
            className="btn btn-outline"
            disabled={isDeleting}
            onClick={onClose}
          >
            닫기
          </button>
        </div>
      </div>

      {/* 모달 외부 클릭 시 닫기 */}

      <form
        method="dialog"
        className="modal-backdrop"
        onSubmit={(event) => {
          event.preventDefault();

          if (!isDeleting) {
            onClose();
          }
        }}
      >
        <button type="submit" disabled={isDeleting} aria-label="상세 정보 닫기">
          닫기
        </button>
      </form>
    </dialog>
  );
}

export default AdminBoardDetailModal;
