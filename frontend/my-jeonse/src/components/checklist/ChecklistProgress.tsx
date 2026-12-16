import type { ChecklistItem } from "../../types/checklist";

import { calculateChecklistProgress } from "../../utils/checklistUtil";

interface Props {
  items: ChecklistItem[];
}

function ChecklistProgress({ items }: Props) {
  const progress = calculateChecklistProgress(items);

  return (
    <section className="p-6 bg-white border rounded-xl">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-bold">전체 진행률</h2>

        <span className="text-3xl font-bold text-primary">
          {progress.progress}%
        </span>
      </div>

      {/* 진행률 표시 */}

      <progress
        className="w-full h-3 progress progress-primary"
        value={progress.progress}
        max={100}
      />

      {/* 상태별 항목 개수 */}

      <div className="grid grid-cols-2 gap-3 mt-6 sm:grid-cols-4">
        <div className="p-4 text-center rounded-lg bg-gray-50">
          <p className="text-sm text-gray-500">전체 항목</p>

          <p className="mt-1 text-2xl font-bold">{progress.total}</p>
        </div>

        <div className="p-4 text-center rounded-lg bg-blue-50">
          <p className="text-sm text-gray-500">확인 완료</p>

          <p className="mt-1 text-2xl font-bold text-primary">
            {progress.completed}
          </p>
        </div>

        <div className="p-4 text-center rounded-lg bg-orange-50">
          <p className="text-sm text-gray-500">미확인</p>

          <p className="mt-1 text-2xl font-bold text-orange-600">
            {progress.pending}
          </p>
        </div>

        <div className="p-4 text-center bg-gray-100 rounded-lg">
          <p className="text-sm text-gray-500">해당 없음</p>

          <p className="mt-1 text-2xl font-bold text-gray-600">
            {progress.notApplicable}
          </p>
        </div>
      </div>

      <p className="mt-4 text-xs text-gray-500">
        해당 없음 항목은 진행률 계산에서 제외됩니다. 진행률은 계약의 안전도를
        의미하지 않습니다.
      </p>
    </section>
  );
}

export default ChecklistProgress;
