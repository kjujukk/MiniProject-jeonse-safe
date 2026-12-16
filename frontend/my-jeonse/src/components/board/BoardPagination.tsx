interface Props {
  page: number;

  totalPages: number;

  onPageChange: (page: number) => void;
}

const PAGE_GROUP_SIZE = 5;

function BoardPagination({ page, totalPages, onPageChange }: Props) {
  if (totalPages <= 1) {
    return null;
  }

  // =====================================
  // 페이지 그룹 계산
  // =====================================

  const startPage = Math.floor(page / PAGE_GROUP_SIZE) * PAGE_GROUP_SIZE;

  const endPage = Math.min(startPage + PAGE_GROUP_SIZE, totalPages);

  const pages = Array.from(
    { length: endPage - startPage },
    (_, index) => startPage + index,
  );

  return (
    <nav
      className="flex flex-wrap items-center justify-center gap-1"
      aria-label="게시판 페이지 이동"
    >
      {/* 첫 페이지 */}
      <button
        type="button"
        className="btn btn-outline btn-sm"
        disabled={page === 0}
        onClick={() => onPageChange(0)}
        aria-label="첫 페이지"
      >
        «
      </button>

      {/* 이전 페이지 */}
      <button
        type="button"
        className="btn btn-outline btn-sm"
        disabled={page === 0}
        onClick={() => onPageChange(page - 1)}
        aria-label="이전 페이지"
      >
        ‹
      </button>

      {/* 페이지 번호 */}
      {pages.map((pageNumber) => (
        <button
          key={pageNumber}
          type="button"
          className={`btn btn-sm ${
            page === pageNumber ? "btn-primary" : "btn-ghost"
          }`}
          aria-current={page === pageNumber ? "page" : undefined}
          onClick={() => onPageChange(pageNumber)}
        >
          {pageNumber + 1}
        </button>
      ))}

      {/* 다음 페이지 */}
      <button
        type="button"
        className="btn btn-outline btn-sm"
        disabled={page >= totalPages - 1}
        onClick={() => onPageChange(page + 1)}
        aria-label="다음 페이지"
      >
        ›
      </button>

      {/* 마지막 페이지 */}
      <button
        type="button"
        className="btn btn-outline btn-sm"
        disabled={page >= totalPages - 1}
        onClick={() => onPageChange(totalPages - 1)}
        aria-label="마지막 페이지"
      >
        »
      </button>
    </nav>
  );
}

export default BoardPagination;
