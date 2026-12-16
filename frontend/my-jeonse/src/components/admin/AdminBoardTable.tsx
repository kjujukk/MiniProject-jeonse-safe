import type { AdminBoard } from "../../types/admin";

import { CATEGORY_LABELS, CATEGORY_STYLES } from "../../utils/boardUtil";

import { formatAdminDateTime, formatAdminNumber } from "../../utils/adminUtil";

interface Props {
  boards: AdminBoard[];
  deletingId: number | null;
  onDetail: (board: AdminBoard) => void;
  onDelete: (board: AdminBoard) => void;
}

function AdminBoardTable({ boards, deletingId, onDetail, onDelete }: Props) {
  if (boards.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="font-medium text-gray-600">조회된 게시글이 없습니다.</p>

        <p className="mt-2 text-sm text-gray-400">
          검색 조건을 변경한 후 다시 조회해 주세요.
        </p>
      </div>
    );
  }

  return (
    <div className="admin-table-wrapper">
      <table className="table admin-table">
        <thead>
          <tr className="text-gray-500 bg-gray-50">
            <th>ID</th>
            <th>카테고리</th>
            <th>게시글 제목</th>
            <th>작성자</th>
            <th>조회</th>
            <th>댓글</th>
            <th>좋아요</th>
            <th>상태</th>
            <th>작성 일시</th>
            <th className="admin-action-cell">관리</th>
          </tr>
        </thead>

        <tbody>
          {boards.map((board) => (
            <tr
              key={board.boardId}
              className={`hover:bg-gray-50 ${
                board.isDeleted ? "bg-gray-50" : ""
              }`}
            >
              <td className="text-gray-500">{board.boardId}</td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    CATEGORY_STYLES[board.category] ??
                    "bg-gray-100 text-gray-600"
                  }`}
                >
                  {CATEGORY_LABELS[board.category] ?? board.category}
                </span>
              </td>

              <td className="min-w-48 max-w-72">
                <button
                  type="button"
                  disabled={deletingId !== null}
                  onClick={() => onDetail(board)}
                  className={`block w-full text-left truncate hover:underline ${
                    board.isDeleted
                      ? "text-gray-400"
                      : "font-medium text-gray-800"
                  }`}
                  title={board.title}
                >
                  {board.title}
                </button>
              </td>

              <td className="whitespace-nowrap">
                <p className="text-sm">{board.authorName}</p>

                <p className="mt-1 text-xs text-gray-400">
                  회원 ID: {board.memberId}
                </p>

                {board.authorDeleted && (
                  <p className="mt-1 text-xs text-red-500">탈퇴 회원</p>
                )}
              </td>

              <td>{formatAdminNumber(board.viewCount)}</td>

              <td>{formatAdminNumber(board.commentCount)}</td>

              <td>{formatAdminNumber(board.likeCount)}</td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    board.isDeleted
                      ? "bg-gray-100 text-gray-500"
                      : "bg-green-50 text-green-700"
                  }`}
                >
                  {board.isDeleted ? "삭제" : "게시 중"}
                </span>
              </td>

              <td className="text-xs text-gray-500 whitespace-nowrap">
                {formatAdminDateTime(board.createdAt)}
              </td>

              <td className="admin-action-cell">
                <div className="admin-table-actions">
                  <button
                    type="button"
                    className="btn btn-outline btn-xs"
                    disabled={deletingId !== null}
                    onClick={() => onDetail(board)}
                  >
                    상세보기
                  </button>

                  {!board.isDeleted && (
                    <button
                      type="button"
                      className="btn btn-outline btn-error btn-xs"
                      disabled={deletingId !== null}
                      onClick={() => onDelete(board)}
                    >
                      {deletingId === board.boardId ? "삭제 중" : "삭제"}
                    </button>
                  )}
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default AdminBoardTable;
