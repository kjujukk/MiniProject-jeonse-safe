import type { ChecklistItem, ChecklistStage } from "../../types/checklist";

import {
  CHECKLIST_STAGES,
  STAGE_LABELS,
  getItemsByStage,
  calculateChecklistProgress,
} from "../../utils/checklistUtil";

interface Props {
  items: ChecklistItem[];
  selectedStage: ChecklistStage;
  onStageChange: (stage: ChecklistStage) => void;
}

function ChecklistStageTabs({ items, selectedStage, onStageChange }: Props) {
  return (
    <nav
      className="grid grid-cols-2 gap-3 sm:grid-cols-4"
      aria-label="계약 단계 선택"
    >
      {CHECKLIST_STAGES.map((stage) => {
        const stageItems = getItemsByStage(items, stage);

        const progress = calculateChecklistProgress(stageItems);

        const isSelected = selectedStage === stage;

        return (
          <button
            key={stage}
            type="button"
            aria-pressed={isSelected}
            onClick={() => onStageChange(stage)}
            className={`p-4 text-left border rounded-xl transition-colors ${
              isSelected
                ? "border-primary bg-primary/5"
                : "bg-white hover:bg-gray-50"
            }`}
          >
            <div className="flex items-center justify-between mb-3">
              <span
                className={`font-bold ${
                  isSelected ? "text-primary" : "text-gray-700"
                }`}
              >
                {STAGE_LABELS[stage]}
              </span>

              <span className="text-xs text-gray-500">
                {progress.completed}/{progress.total - progress.notApplicable}
              </span>
            </div>

            <progress
              className="w-full h-2 progress progress-primary"
              value={progress.progress}
              max={100}
            />

            <p className="mt-2 text-xs text-gray-500">
              {progress.progress}% 완료
            </p>
          </button>
        );
      })}
    </nav>
  );
}

export default ChecklistStageTabs;
