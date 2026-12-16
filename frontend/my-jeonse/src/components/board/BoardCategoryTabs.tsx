import type { BoardCategory } from "../../types/board";

import { BOARD_CATEGORIES, CATEGORY_LABELS } from "../../utils/boardUtil";

interface Props {
  selectedCategory: BoardCategory | "ALL";

  onCategoryChange: (category: BoardCategory | "ALL") => void;
}

function BoardCategoryTabs({ selectedCategory, onCategoryChange }: Props) {
  const categories: (BoardCategory | "ALL")[] = ["ALL", ...BOARD_CATEGORIES];

  return (
    <div className="flex flex-wrap gap-2 pb-5 border-b">
      {categories.map((category) => (
        <button
          key={category}
          type="button"
          aria-pressed={selectedCategory === category}
          className={`btn btn-sm ${
            selectedCategory === category
              ? "btn-primary"
              : "btn-ghost text-gray-600"
          }`}
          onClick={() => onCategoryChange(category)}
        >
          {category === "ALL" ? "전체" : CATEGORY_LABELS[category]}
        </button>
      ))}
    </div>
  );
}

export default BoardCategoryTabs;
