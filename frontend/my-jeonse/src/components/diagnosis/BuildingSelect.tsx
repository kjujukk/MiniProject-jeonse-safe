import { useEffect, useState } from "react";

import { getBuildings } from "../../api/buildingApi";

import type { Building } from "../../types/building";

interface Props {
  pnu: string;
  selectedBuilding: Building | null;
  onSelect: (building: Building) => void;
}

function BuildingSelect({ pnu, selectedBuilding, onSelect }: Props) {
  const [buildings, setBuildings] = useState<Building[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // 건물 목록 조회
  useEffect(() => {
    let active = true;

    const loadBuildings = async () => {
      setLoading(true);
      setError("");
      setBuildings([]);

      try {
        const result = await getBuildings(pnu);

        if (active) {
          setBuildings(result);
        }
      } catch (err) {
        console.error(err);

        if (active) {
          setError("건물 정보를 조회하지 못했습니다.");
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    loadBuildings();

    return () => {
      active = false;
    };
  }, [pnu]);

  return (
    <section className="p-6 mt-6 bg-white border rounded-xl">
      <h2 className="mb-2 text-xl font-bold">2. 건물 선택</h2>

      <p className="mb-5 text-sm text-gray-500">진단할 건물을 선택해 주세요.</p>

      {/* 조회 중 */}
      {loading && (
        <div className="flex items-center gap-3 py-4">
          <span className="loading loading-spinner"></span>
          <span>건축물대장 조회 중...</span>
        </div>
      )}

      {/* 조회 오류 */}
      {error && (
        <div className="alert alert-error">
          <span>{error}</span>
        </div>
      )}

      {/* 조회 결과 없음 */}
      {!loading && !error && buildings.length === 0 && (
        <div className="alert alert-warning">
          <span>조회된 건물 정보가 없습니다.</span>
        </div>
      )}

      {/* 건물 목록 */}
      <div className="space-y-3">
        {buildings.map((building) => (
          <button
            key={building.buildingId}
            type="button"
            onClick={() => onSelect(building)}
            className={`w-full p-4 text-left border rounded-lg
              hover:border-primary transition-colors
              ${
                selectedBuilding?.buildingId === building.buildingId
                  ? "border-primary bg-blue-50"
                  : "border-gray-200"
              }`}
          >
            <div className="flex items-center justify-between">
              <h3 className="font-bold">
                {building.buildingName || "건물명 미등록"}
              </h3>

              {selectedBuilding?.buildingId === building.buildingId && (
                <span className="badge badge-primary">선택됨</span>
              )}
            </div>

            <dl className="mt-3 space-y-1 text-sm text-gray-600">
              <div>주용도: {building.mainPurpose ?? "미확인"}</div>

              <div>사용승인일: {building.useApprovalDate ?? "미확인"}</div>

              <div>세대수: {building.householdCount ?? "미확인"}</div>
            </dl>
          </button>
        ))}
      </div>
    </section>
  );
}

export default BuildingSelect;
