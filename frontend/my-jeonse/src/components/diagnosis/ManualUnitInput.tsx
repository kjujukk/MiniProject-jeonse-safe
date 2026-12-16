import { useState } from "react";
import type { FormEvent } from "react";

import type { ManualUnit, HouseType } from "../../types/diagnosis";

interface Props {
  defaultBuildingName?: string;
  defaultBuildYear?: number | null;
  onConfirm: (unit: ManualUnit) => void;
  onCancel: () => void;
}

function ManualUnitInput({
  defaultBuildingName = "",
  defaultBuildYear = null,
  onConfirm,
  onCancel,
}: Props) {
  const [buildingName, setBuildingName] = useState(defaultBuildingName);

  const [dongName, setDongName] = useState("");
  const [hoName, setHoName] = useState("");

  const [houseType, setHouseType] = useState<HouseType>("APT");

  const [exclusiveArea, setExclusiveArea] = useState("");

  const [buildYear, setBuildYear] = useState(
    defaultBuildYear?.toString() ?? "",
  );

  const [error, setError] = useState("");

  // 직접 입력 정보 확인
  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError("");

    const area = Number(exclusiveArea);

    const year = buildYear.trim() ? Number(buildYear) : null;

    const currentYear = new Date().getFullYear();

    if (!buildingName.trim()) {
      setError("건물명을 입력해 주세요.");
      return;
    }

    if (!hoName.trim()) {
      setError("호실을 입력해 주세요.");
      return;
    }

    if (!Number.isFinite(area) || area <= 0) {
      setError("올바른 전용면적을 입력해 주세요.");
      return;
    }

    if (
      year !== null &&
      (!Number.isInteger(year) || year < 1900 || year > currentYear)
    ) {
      setError("올바른 건축연도를 입력해 주세요.");
      return;
    }

    onConfirm({
      buildingName: buildingName.trim(),
      dongName: dongName.trim(),
      hoName: hoName.trim(),
      houseType,
      exclusiveArea: area,
      buildYear: year,
    });
  };

  return (
    <section className="p-6 mt-6 bg-white border rounded-xl">
      <h2 className="mb-4 text-xl font-bold">주택 정보 직접 입력</h2>

      <div className="mb-5 alert alert-warning">
        <span className="text-sm">
          직접 입력한 정보는 건축물대장 정보와 다를 수 있습니다. 계약서 및
          건축물대장을 확인한 후 정확하게 입력해 주세요.
        </span>
      </div>

      <form onSubmit={handleSubmit} className="space-y-5">
        {/* 건물명 */}
        <div>
          <label className="block mb-2 font-medium">건물명 *</label>

          <input
            type="text"
            className="w-full input input-bordered"
            value={buildingName}
            onChange={(e) => setBuildingName(e.target.value)}
            placeholder="예: 콜트 힐 빌라"
            required
          />
        </div>

        {/* 동 및 호실 */}
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block mb-2 font-medium">동</label>

            <input
              type="text"
              className="w-full input input-bordered"
              value={dongName}
              onChange={(e) => setDongName(e.target.value)}
              placeholder="예: 101동"
            />
          </div>

          <div>
            <label className="block mb-2 font-medium">호실 *</label>

            <input
              type="text"
              className="w-full input input-bordered"
              value={hoName}
              onChange={(e) => setHoName(e.target.value)}
              placeholder="예: 402"
              required
            />
          </div>
        </div>

        {/* 주택 유형 */}
        <div>
          <label className="block mb-2 font-medium">주택 유형 *</label>

          <select
            className="w-full select select-bordered"
            value={houseType}
            onChange={(e) => setHouseType(e.target.value as HouseType)}
          >
            <option value="APT">아파트</option>

            <option value="ROW_HOUSE">연립·다세대주택</option>
          </select>
        </div>

        {/* 전용면적 */}
        <div>
          <label className="block mb-2 font-medium">전용면적(㎡) *</label>

          <input
            type="number"
            min="0.0001"
            step="0.0001"
            className="w-full input input-bordered"
            value={exclusiveArea}
            onChange={(e) => setExclusiveArea(e.target.value)}
            placeholder="예: 83.03"
            required
          />

          <p className="mt-2 text-xs text-gray-500">
            공급면적이 아닌 전용면적을 입력해 주세요.
          </p>
        </div>

        {/* 건축연도 */}
        <div>
          <label className="block mb-2 font-medium">건축연도</label>

          <input
            type="number"
            min="1900"
            max={new Date().getFullYear()}
            className="w-full input input-bordered"
            value={buildYear}
            onChange={(e) => setBuildYear(e.target.value)}
            placeholder="예: 2001"
          />

          <p className="mt-2 text-xs text-gray-500">
            건축연도를 모르는 경우 비워 두세요. 매매가격 추정에 제한이 있을 수
            있습니다.
          </p>
        </div>

        {error && (
          <div className="alert alert-error">
            <span>{error}</span>
          </div>
        )}

        <div className="flex justify-end gap-3">
          <button type="button" className="btn btn-outline" onClick={onCancel}>
            취소
          </button>

          <button type="submit" className="btn btn-primary">
            주택 정보 확인
          </button>
        </div>
      </form>
    </section>
  );
}

export default ManualUnitInput;
