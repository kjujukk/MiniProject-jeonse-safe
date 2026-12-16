import { useEffect, useState } from "react";

import { getBuildingUnits } from "../../api/buildingApi";

import type { BuildingUnit } from "../../types/building";

interface Props {
  buildingId: number;
  selectedUnit: BuildingUnit | null;
  onSelect: (unit: BuildingUnit) => void;
}

function UnitSelect({ buildingId, selectedUnit, onSelect }: Props) {
  const [units, setUnits] = useState<BuildingUnit[]>([]);
  const [selectedDong, setSelectedDong] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // 호실 목록 조회
  useEffect(() => {
    let active = true;

    const loadUnits = async () => {
      setLoading(true);
      setError("");
      setUnits([]);
      setSelectedDong("");

      try {
        const result = await getBuildingUnits(buildingId);

        if (active) {
          setUnits(result);
        }
      } catch (err) {
        console.error(err);

        if (active) {
          setError("호실 정보를 조회하지 못했습니다.");
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    loadUnits();

    return () => {
      active = false;
    };
  }, [buildingId]);

  // 동 이름 목록 추출
  const dongNames = Array.from(
    new Set(
      units
        .map((unit) => unit.dongName)
        .filter((dong): dong is string => dong !== null && dong.trim() !== ""),
    ),
  ).sort((a, b) => a.localeCompare(b, "ko", { numeric: true }));

  // 선택한 동의 호실만 출력
  const filteredUnits = units
    .filter((unit) => selectedDong === "" || unit.dongName === selectedDong)
    .sort((a, b) =>
      (a.hoName ?? "").localeCompare(b.hoName ?? "", "ko", { numeric: true }),
    );

  // 주택 유형 표시
  const getHouseTypeName = (unit: BuildingUnit) => {
    if (unit.houseType === "APT") {
      return "아파트";
    }

    if (unit.houseType === "ROW_HOUSE") {
      if (unit.houseSubType === "ROW") {
        return "연립주택";
      }

      if (unit.houseSubType === "MULTI") {
        return "다세대주택";
      }

      return "연립·다세대";
    }

    return "미확인 또는 지원하지 않는 유형";
  };

  // 진단 가능한 호실인지 확인
  const isSupportedUnit = (unit: BuildingUnit) => {
    return (
      (unit.houseType === "APT" || unit.houseType === "ROW_HOUSE") &&
      unit.exclusiveArea !== null &&
      unit.exclusiveArea > 0 &&
      !!unit.hoName?.trim()
    );
  };

  return (
    <section className="p-6 mt-6 bg-white border rounded-xl">
      <h2 className="mb-2 text-xl font-bold">3. 호실 선택</h2>

      <p className="mb-5 text-sm text-gray-500">
        계약하려는 주택의 동과 호실을 선택해 주세요.
      </p>

      {loading && (
        <div className="flex items-center gap-3 py-4">
          <span className="loading loading-spinner"></span>
          <span>호실 정보 조회 중...</span>
        </div>
      )}

      {error && (
        <div className="alert alert-error">
          <span>{error}</span>
        </div>
      )}

      {!loading && !error && units.length === 0 && (
        <div className="alert alert-warning">
          <span>조회된 호실 정보가 없습니다.</span>
        </div>
      )}

      {/* 동 선택 */}
      {dongNames.length > 0 && (
        <div className="mb-5">
          <label htmlFor="buildingDong" className="block mb-2 font-medium">
            동 선택
          </label>

          <select
            id="buildingDong"
            className="w-full select select-bordered"
            value={selectedDong}
            onChange={(e) => setSelectedDong(e.target.value)}
          >
            <option value="">전체 동</option>

            {dongNames.map((dong) => (
              <option key={dong} value={dong}>
                {dong}
              </option>
            ))}
          </select>
        </div>
      )}

      {/* 호실 목록 */}
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
        {filteredUnits.map((unit) => (
          <button
            key={unit.unitId}
            type="button"
            disabled={!isSupportedUnit(unit)}
            onClick={() => onSelect(unit)}
            className={`p-4 text-left border rounded-lg
              transition-colors
              disabled:opacity-50
              disabled:cursor-not-allowed
              ${
                selectedUnit?.unitId === unit.unitId
                  ? "border-primary bg-blue-50"
                  : "border-gray-200 hover:border-primary"
              }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="font-bold">
                {unit.dongName && `${unit.dongName} `}
                {unit.hoName
                  ? unit.hoName.endsWith("호")
                    ? unit.hoName
                    : `${unit.hoName}호`
                  : "호실명 미확인"}
              </h3>

              {selectedUnit?.unitId === unit.unitId && (
                <span className="badge badge-primary">선택됨</span>
              )}
            </div>

            <div className="mt-3 space-y-1 text-sm text-gray-600">
              <p>층: {unit.floor ?? "미확인"}</p>

              <p>
                전용면적:{" "}
                {unit.exclusiveArea !== null
                  ? `${unit.exclusiveArea.toFixed(2)}㎡`
                  : "미확인"}
              </p>

              <p>주택 유형: {getHouseTypeName(unit)}</p>

              <p>용도: {unit.mainPurpose ?? "미확인"}</p>
            </div>

            {!isSupportedUnit(unit) && (
              <p className="mt-2 text-xs text-red-500">
                진단에 필요한 정보가 부족하거나 지원하지 않는 주택입니다.
              </p>
            )}
          </button>
        ))}
      </div>
    </section>
  );
}

export default UnitSelect;
