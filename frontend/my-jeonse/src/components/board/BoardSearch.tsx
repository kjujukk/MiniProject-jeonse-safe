import { useState } from "react";

import type { FormEvent } from "react";

import type { BoardSearchType } from "../../types/board";

import { SEARCH_TYPE_LABELS, MAX_KEYWORD_LENGTH } from "../../utils/boardUtil";

interface Props {
  onSearch: (searchType: BoardSearchType, keyword: string) => void;

  onReset: () => void;
}

function BoardSearch({ onSearch, onReset }: Props) {
  const [searchType, setSearchType] = useState<BoardSearchType>("title");

  const [keyword, setKeyword] = useState("");

  // =====================================
  // 검색 실행
  // =====================================

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    onSearch(searchType, keyword.trim());
  };

  // =====================================
  // 검색 초기화
  // =====================================

  const handleReset = () => {
    setSearchType("title");

    setKeyword("");

    onReset();
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="flex flex-col items-stretch gap-2 sm:flex-row sm:justify-center"
    >
      {/* 검색 조건 */}
      <select
        className="select select-bordered select-sm"
        value={searchType}
        aria-label="검색 조건"
        onChange={(e) => setSearchType(e.target.value as BoardSearchType)}
      >
        {Object.entries(SEARCH_TYPE_LABELS).map(([value, label]) => (
          <option key={value} value={value}>
            {label}
          </option>
        ))}
      </select>

      {/* 검색어 */}
      <input
        type="text"
        className="w-full input input-bordered input-sm sm:max-w-xs"
        placeholder="검색어를 입력하세요."
        aria-label="검색어"
        value={keyword}
        maxLength={MAX_KEYWORD_LENGTH}
        onChange={(e) => setKeyword(e.target.value)}
      />

      {/* 검색 버튼 */}
      <button type="submit" className="btn btn-primary btn-sm">
        검색
      </button>

      {/* 초기화 버튼 */}
      <button
        type="button"
        className="btn btn-outline btn-sm"
        onClick={handleReset}
      >
        초기화
      </button>
    </form>
  );
}

export default BoardSearch;
