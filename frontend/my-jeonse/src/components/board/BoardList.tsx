import { Link } from "react-router-dom";

import type { BoardListItem } from "../../types/board";

import {
  CATEGORY_LABELS,
  CATEGORY_STYLES,
  formatBoardDate,
} from "../../utils/boardUtil";

interface Props {
  items: BoardListItem[];

  page: number;

  size: number;

  totalElements: number;
}

function BoardList({ items, page, size, totalElements }: Props) {
  // =====================================
  // 게시글이 없는 경우
  // =====================================

  if (items.length === 0) {
    return (
      <div className="px-6 py-20 text-center border-y">
        <p className="mb-2 text-lg font-medium text-gray-600">
          등록된 게시글이 없습니다.
        </p>

        <p className="text-sm text-gray-400">
          다른 검색 조건을 선택하거나 새로운 게시글을 작성해 보세요.
        </p>
      </div>
    );
  }

  return (
    <>
      {/* ===================================== */}
      {/* PC 게시글 목록 */}
      {/* ===================================== */}

      <div className="hidden overflow-x-auto md:block">
        <table className="table w-full">
          <thead className="text-gray-600 bg-gray-50">
            <tr>
              <th className="w-16 text-center">번호</th>

              <th className="text-center w-28">분류</th>

              <th>제목</th>

              <th className="text-center w-28">작성자</th>

              <th className="text-center w-28">작성일</th>

              <th className="w-16 text-center">조회</th>

              <th className="w-16 text-center">좋아요</th>
            </tr>
          </thead>

          <tbody>
            {items.map((item, index) => (
              <tr key={item.boardId} className="border-b hover:bg-gray-50">
                {/* 목록 표시 번호 */}
                <td className="text-center text-gray-500">
                  {totalElements - page * size - index}
                </td>

                {/* 카테고리 */}
                <td className="text-center">
                  <span
                    className={`px-2 py-1 text-xs font-medium rounded-md whitespace-nowrap ${
                      CATEGORY_STYLES[item.category]
                    }`}
                  >
                    {CATEGORY_LABELS[item.category]}
                  </span>
                </td>

                {/* 게시글 제목 */}
                <td className="min-w-0">
                  <div className="flex items-center gap-2">
                    <Link
                      to={`/board/${item.boardId}`}
                      className="font-medium break-all hover:text-primary hover:underline"
                    >
                      {item.title}
                    </Link>

                    {item.commentCount > 0 && (
                      <span className="text-xs font-medium text-primary shrink-0">
                        [{item.commentCount}]
                      </span>
                    )}
                  </div>
                </td>

                {/* 작성자 */}
                <td className="text-sm text-center text-gray-600 break-all">
                  {item.authorName}
                </td>

                {/* 작성일 */}
                <td className="text-xs text-center text-gray-500 whitespace-nowrap">
                  {formatBoardDate(item.createdAt)}
                </td>

                {/* 조회수 */}
                <td className="text-sm text-center text-gray-500">
                  {item.viewCount.toLocaleString("ko-KR")}
                </td>

                {/* 좋아요 */}
                <td className="text-sm text-center text-gray-500">
                  {item.likeCount.toLocaleString("ko-KR")}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* ===================================== */}
      {/* 모바일 게시글 목록 */}
      {/* ===================================== */}

      <div className="divide-y border-y md:hidden">
        {items.map((item) => (
          <article key={item.boardId} className="px-2 py-5">
            {/* 카테고리 */}
            <span
              className={`inline-block px-2 py-1 mb-3 text-xs font-medium rounded-md ${
                CATEGORY_STYLES[item.category]
              }`}
            >
              {CATEGORY_LABELS[item.category]}
            </span>

            {/* 제목 */}
            <div className="flex items-start gap-2 mb-3">
              <Link
                to={`/board/${item.boardId}`}
                className="font-medium break-all hover:text-primary"
              >
                {item.title}
              </Link>

              {item.commentCount > 0 && (
                <span className="text-sm text-primary shrink-0">
                  [{item.commentCount}]
                </span>
              )}
            </div>

            {/* 게시글 정보 */}
            <div className="flex flex-wrap items-center text-xs text-gray-500 gap-x-3 gap-y-1">
              <span className="break-all">{item.authorName}</span>

              <span>{formatBoardDate(item.createdAt)}</span>

              <span>조회 {item.viewCount}</span>

              <span>좋아요 {item.likeCount}</span>
            </div>
          </article>
        ))}
      </div>
    </>
  );
}

export default BoardList;
