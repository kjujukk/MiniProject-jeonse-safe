interface Props {
  page: number;

  totalPages: number;

  onPageChange: (page: number) => void;

  disabled?: boolean;
}

function AdminPagination({
  page,
  totalPages,
  onPageChange,
  disabled = false,
}: Props) {
  if (totalPages <= 1) {
    return null;
  }

  // 한 번에 최대 5개 페이지 표시
  const maxVisiblePages = 5;

  const startPage = Math.max(
    0,
    Math.min(page - 2, totalPages - maxVisiblePages),
  );

  const endPage = Math.min(totalPages, startPage + maxVisiblePages);

  const pages = Array.from(
    { length: endPage - startPage },
    (_, index) => startPage + index,
  );

  return (
    <nav
      aria-label="페이지 이동"
      className="flex flex-wrap items-center justify-center gap-2"
    >
      {/* 첫 페이지 */}

      <button
        type="button"
        className="btn btn-sm btn-outline"
        disabled={disabled || page === 0}
        onClick={() => onPageChange(0)}
        aria-label="첫 페이지"
      >
        «
      </button>

      {/* 이전 페이지 */}

      <button
        type="button"
        className="btn btn-sm btn-outline"
        disabled={disabled || page === 0}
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
          disabled={disabled}
          aria-current={page === pageNumber ? "page" : undefined}
          onClick={() => onPageChange(pageNumber)}
          className={`btn btn-sm ${
            page === pageNumber ? "btn-primary" : "btn-outline"
          }`}
        >
          {pageNumber + 1}
        </button>
      ))}

      {/* 다음 페이지 */}

      <button
        type="button"
        className="btn btn-sm btn-outline"
        disabled={disabled || page >= totalPages - 1}
        onClick={() => onPageChange(page + 1)}
        aria-label="다음 페이지"
      >
        ›
      </button>

      {/* 마지막 페이지 */}

      <button
        type="button"
        className="btn btn-sm btn-outline"
        disabled={disabled || page >= totalPages - 1}
        onClick={() => onPageChange(totalPages - 1)}
        aria-label="마지막 페이지"
      >
        »
      </button>
    </nav>
  );
}

export default AdminPagination;
