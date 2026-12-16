import type { AdminChecklistItem } from "../../types/admin";

import { STAGE_LABELS, REQUIREMENT_LABELS } from "../../utils/checklistUtil";

import { formatAdminDateTime } from "../../utils/adminUtil";

interface Props {
  items: AdminChecklistItem[];
  busyItemId: number | null;
  disabled: boolean;
  onEdit: (item: AdminChecklistItem) => void;
  onToggleStatus: (item: AdminChecklistItem) => void;
}

const REQUIREMENT_STYLES = {
  REQUIRED: "bg-red-50 text-red-700",
  OPTIONAL: "bg-gray-100 text-gray-600",
  CONDITIONAL: "bg-amber-50 text-amber-700",
};

function AdminChecklistTable({
  items,
  busyItemId,
  disabled,
  onEdit,
  onToggleStatus,
}: Props) {
  if (items.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="font-medium text-gray-600">
          조회된 체크리스트 항목이 없습니다.
        </p>

        <p className="mt-2 text-sm text-gray-400">검색 조건을 변경해 주세요.</p>
      </div>
    );
  }

  return (
    <div className="admin-table-wrapper">
      <table className="table admin-table">
        <thead>
          <tr className="text-gray-500 bg-gray-50">
            <th>ID</th>
            <th>계약 단계</th>
            <th>순서</th>
            <th>항목명 및 설명</th>
            <th>필수 여부</th>
            <th>상태</th>
            <th>수정 일시</th>
            <th className="admin-action-cell">관리</th>
          </tr>
        </thead>

        <tbody>
          {items.map((item) => (
            <tr
              key={item.itemId}
              className={`hover:bg-gray-50 ${
                !item.isActive ? "bg-gray-50" : ""
              }`}
            >
              <td className="text-gray-500">{item.itemId}</td>

              <td className="whitespace-nowrap">
                <span className="text-sm font-medium">
                  {STAGE_LABELS[item.stage]}
                </span>
              </td>

              <td>{item.sortOrder}</td>

              <td className="min-w-64 max-w-96">
                <button
                  type="button"
                  disabled={disabled}
                  onClick={() => onEdit(item)}
                  className={`block w-full text-left font-medium hover:underline ${
                    item.isActive ? "text-gray-800" : "text-gray-400"
                  }`}
                >
                  {item.title}
                </button>

                {item.description && (
                  <p
                    className="mt-2 text-xs text-gray-500 line-clamp-2"
                    title={item.description}
                  >
                    {item.description}
                  </p>
                )}

                {item.linkUrl && /^https?:\/\//i.test(item.linkUrl) && (
                  <a
                    href={item.linkUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-block mt-2 text-xs text-blue-600 hover:underline"
                  >
                    참고 사이트
                  </a>
                )}
              </td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    REQUIREMENT_STYLES[item.requirementType]
                  }`}
                >
                  {REQUIREMENT_LABELS[item.requirementType]}
                </span>
              </td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    item.isActive
                      ? "bg-green-50 text-green-700"
                      : "bg-gray-100 text-gray-500"
                  }`}
                >
                  {item.isActive ? "활성" : "비활성"}
                </span>
              </td>

              <td className="text-xs text-gray-500 whitespace-nowrap">
                {formatAdminDateTime(item.updatedAt)}
              </td>

              <td className="admin-action-cell">
                <div className="admin-table-actions">
                  <button
                    type="button"
                    className="btn btn-outline btn-xs"
                    disabled={disabled}
                    onClick={() => onEdit(item)}
                  >
                    수정
                  </button>

                  <button
                    type="button"
                    className={`btn btn-outline btn-xs ${
                      item.isActive ? "btn-error" : "btn-primary"
                    }`}
                    disabled={disabled}
                    onClick={() => onToggleStatus(item)}
                  >
                    {busyItemId === item.itemId
                      ? "처리 중"
                      : item.isActive
                        ? "비활성화"
                        : "활성화"}
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default AdminChecklistTable;
