import { Link } from "react-router-dom";

import type { AdminComment } from "../../types/admin";

import { formatAdminDateTime, formatAdminNumber } from "../../utils/adminUtil";

interface Props {
  comments: AdminComment[];
  deletingId: number | null;
  onDetail: (comment: AdminComment) => void;
  onDelete: (comment: AdminComment) => void;
}

function AdminCommentTable({
  comments,
  deletingId,
  onDetail,
  onDelete,
}: Props) {
  if (comments.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="font-medium text-gray-600">조회된 댓글이 없습니다.</p>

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
            <th>유형</th>
            <th>댓글 내용</th>
            <th>원본 게시글</th>
            <th>작성자</th>
            <th>대댓글</th>
            <th>상태</th>
            <th>작성 일시</th>
            <th className="admin-action-cell">관리</th>
          </tr>
        </thead>

        <tbody>
          {comments.map((comment) => (
            <tr
              key={comment.commentId}
              className={`hover:bg-gray-50 ${
                comment.isDeleted ? "bg-gray-50" : ""
              }`}
            >
              <td className="text-gray-500">{comment.commentId}</td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    comment.parentId !== null
                      ? "bg-blue-50 text-blue-700"
                      : "bg-gray-100 text-gray-700"
                  }`}
                >
                  {comment.parentId !== null ? "대댓글" : "댓글"}
                </span>

                {comment.parentId !== null && (
                  <p className="mt-1 text-xs text-gray-400">
                    부모 ID: {comment.parentId}
                  </p>
                )}
              </td>

              <td className="min-w-48 max-w-72">
                <button
                  type="button"
                  disabled={deletingId !== null}
                  onClick={() => onDetail(comment)}
                  className={`block w-full text-left truncate hover:underline ${
                    comment.isDeleted
                      ? "text-gray-400"
                      : "font-medium text-gray-800"
                  }`}
                  title={comment.content}
                >
                  {comment.content}
                </button>
              </td>

              <td className="min-w-40 max-w-56">
                {comment.boardDeleted ? (
                  <p className="text-sm text-gray-400 truncate">
                    {comment.boardTitle}
                  </p>
                ) : (
                  <Link
                    to={`/board/${comment.boardId}`}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="block text-sm text-blue-600 truncate hover:underline"
                    title={comment.boardTitle}
                  >
                    {comment.boardTitle}
                  </Link>
                )}

                <p className="mt-1 text-xs text-gray-400">
                  게시글 ID: {comment.boardId}
                </p>

                {comment.boardDeleted && (
                  <p className="mt-1 text-xs text-red-500">삭제된 게시글</p>
                )}
              </td>

              <td className="whitespace-nowrap">
                <p className="text-sm">{comment.authorName}</p>

                <p className="mt-1 text-xs text-gray-400">
                  회원 ID: {comment.memberId}
                </p>

                {comment.authorDeleted && (
                  <p className="mt-1 text-xs text-red-500">탈퇴 회원</p>
                )}
              </td>

              <td>{formatAdminNumber(comment.replyCount)}</td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    comment.isDeleted
                      ? "bg-gray-100 text-gray-500"
                      : "bg-green-50 text-green-700"
                  }`}
                >
                  {comment.isDeleted ? "삭제" : "게시 중"}
                </span>
              </td>

              <td className="text-xs text-gray-500 whitespace-nowrap">
                {formatAdminDateTime(comment.createdAt)}
              </td>

              <td className="admin-action-cell">
                <div className="admin-table-actions">
                  <button
                    type="button"
                    className="btn btn-outline btn-xs"
                    disabled={deletingId !== null}
                    onClick={() => onDetail(comment)}
                  >
                    상세보기
                  </button>

                  {!comment.isDeleted && (
                    <button
                      type="button"
                      className="btn btn-outline btn-error btn-xs"
                      disabled={deletingId !== null}
                      onClick={() => onDelete(comment)}
                    >
                      {deletingId === comment.commentId ? "삭제 중" : "삭제"}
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

export default AdminCommentTable;
