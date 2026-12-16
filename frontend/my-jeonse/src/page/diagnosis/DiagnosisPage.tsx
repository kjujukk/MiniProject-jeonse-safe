import { useState } from "react";
import axios from "axios";

import AddressSearch from "../../components/diagnosis/AddressSearch";
import BuildingSelect from "../../components/diagnosis/BuildingSelect";
import UnitSelect from "../../components/diagnosis/UnitSelect";
import ManualUnitInput from "../../components/diagnosis/ManualUnitInput";
import ContractInput from "../../components/diagnosis/ContractInput";
import DiagnosisResult from "../../components/diagnosis/DiagnosisResult";

import DiagnosisSaveButton from "../../components/diagnosis/DiagnosisSaveButton";

import {
  getDiagnosisDraft,
  clearDiagnosisDraft,
} from "../../utils/diagnosisDraft";

import { analyzeDiagnosis } from "../../api/diagnosisApi";

import type { Address } from "../../types/address";

import type { Building, BuildingUnit } from "../../types/building";

import type {
  ManualUnit,
  ContractInfo,
  DiagnosisRequest,
  DiagnosisResult as DiagnosisResultType,
} from "../../types/diagnosis";

function DiagnosisPage() {
  // =====================================
  // 상태 관리
  // =====================================

  // 주소 정보
  const [selectedAddress, setSelectedAddress] = useState<Address | null>(null);

  // 건물 정보
  const [selectedBuilding, setSelectedBuilding] = useState<Building | null>(
    null,
  );

  // 호실 정보
  const [selectedUnit, setSelectedUnit] = useState<BuildingUnit | null>(null);

  // 직접 입력 여부
  const [manualMode, setManualMode] = useState(false);

  // 직접 입력 주택 정보
  const [manualUnit, setManualUnit] = useState<ManualUnit | null>(null);

  // 종합 진단 결과
  const [diagnosisResult, setDiagnosisResult] =
    useState<DiagnosisResultType | null>(() => getDiagnosisDraft());

  // 진단 진행 여부
  const [loading, setLoading] = useState(false);

  // 진단 오류
  const [diagnosisError, setDiagnosisError] = useState("");

  // =====================================
  // 주택 정보 확인
  // =====================================

  // 주택 선택 완료 여부
  const isPropertySelected = manualMode
    ? manualUnit !== null
    : selectedBuilding !== null && selectedUnit !== null;

  // 건물명
  const propertyName = manualMode
    ? manualUnit?.buildingName
    : selectedBuilding?.buildingName;

  // 동
  const propertyDong = manualMode
    ? manualUnit?.dongName
    : selectedUnit?.dongName;

  // 호실
  const propertyHo = manualMode ? manualUnit?.hoName : selectedUnit?.hoName;

  // 전용면적
  const propertyArea = manualMode
    ? manualUnit?.exclusiveArea
    : selectedUnit?.exclusiveArea;

  // 주택 유형
  const propertyType = manualMode
    ? manualUnit?.houseType
    : selectedUnit?.houseType;

  // 건축연도
  const defaultBuildYear = selectedBuilding?.useApprovalDate
    ? Number(selectedBuilding.useApprovalDate.substring(0, 4))
    : null;

  // 주택 유형 표시
  const getHouseTypeLabel = (houseType: string | null | undefined) => {
    switch (houseType) {
      case "APT":
        return "아파트";

      case "ROW_HOUSE":
        return "연립·다세대주택";

      default:
        return "미확인";
    }
  };

  // =====================================
  // 진단 결과 초기화
  // =====================================

  const resetDiagnosis = () => {
    clearDiagnosisDraft();

    setDiagnosisResult(null);
    setDiagnosisError("");
  };

  // =====================================
  // 주소 선택
  // =====================================

  const handleAddressSelect = (address: Address) => {
    if (loading) return;

    setSelectedAddress(address);
    setSelectedBuilding(null);
    setSelectedUnit(null);

    setManualMode(false);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 전체 초기화
  // =====================================

  const handleReset = () => {
    if (loading) return;

    setSelectedAddress(null);
    setSelectedBuilding(null);
    setSelectedUnit(null);

    setManualMode(false);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 건물 선택
  // =====================================

  const handleBuildingSelect = (building: Building) => {
    if (loading) return;

    if (selectedBuilding?.buildingId === building.buildingId) {
      return;
    }

    setSelectedBuilding(building);
    setSelectedUnit(null);

    setManualMode(false);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 호실 선택
  // =====================================

  const handleUnitSelect = (unit: BuildingUnit) => {
    if (loading) return;

    if (selectedUnit?.unitId === unit.unitId) {
      return;
    }

    setSelectedUnit(unit);

    setManualMode(false);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 직접 입력 시작
  // =====================================

  const handleManualMode = () => {
    if (loading) return;

    setManualMode(true);
    setSelectedUnit(null);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 직접 입력 취소
  // =====================================

  const handleManualCancel = () => {
    if (loading) return;

    setManualMode(false);
    setManualUnit(null);

    resetDiagnosis();
  };

  // =====================================
  // 직접 입력 완료
  // =====================================

  const handleManualConfirm = (unit: ManualUnit) => {
    if (loading) return;

    setManualUnit(unit);

    resetDiagnosis();
  };

  // =====================================
  // 계약정보 입력 및 종합 진단 실행
  // =====================================

  const handleContractSubmit = async (contract: ContractInfo) => {
    if (loading) {
      return;
    }

    // 주소 확인
    if (!selectedAddress) {
      setDiagnosisError("주소를 선택해 주세요.");
      return;
    }

    // 직접 입력 정보 확인
    if (manualMode && !manualUnit) {
      setDiagnosisError("직접 입력한 주택 정보를 확인해 주세요.");
      return;
    }

    // 건물 및 호실 확인
    if (!manualMode && (!selectedBuilding || !selectedUnit)) {
      setDiagnosisError("건물과 호실을 선택해 주세요.");
      return;
    }

    // =====================================
    // 진단 API 요청 데이터 생성
    // =====================================

    const request: DiagnosisRequest = {
      // 주소 정보
      pnu: selectedAddress.pnu,
      roadAddr: selectedAddress.roadAddr,
      jibunAddr: selectedAddress.jibunAddr,
      bdMgtSn: selectedAddress.bdMgtSn,

      // 건물 ID
      buildingId: manualMode ? null : (selectedBuilding?.buildingId ?? null),

      // 호실 ID
      unitId: manualMode ? null : (selectedUnit?.unitId ?? null),

      // 동
      dongName: manualMode
        ? manualUnit?.dongName || null
        : (selectedUnit?.dongName ?? null),

      // 호실
      hoName: manualMode
        ? (manualUnit?.hoName ?? null)
        : (selectedUnit?.hoName ?? null),

      // 주택 유형
      houseType: manualMode
        ? (manualUnit?.houseType ?? null)
        : (selectedUnit?.houseType ?? null),

      // 세부 주택 유형
      houseSubType: manualMode ? null : (selectedUnit?.houseSubType ?? null),

      // 전용면적
      exclusiveArea: manualMode
        ? (manualUnit?.exclusiveArea ?? null)
        : (selectedUnit?.exclusiveArea ?? null),

      // 면적 정보 출처
      areaSource: manualMode ? "USER_INPUT" : "BUILDING_REGISTER",

      // 계약정보 (원 단위)
      deposit: contract.deposit,
      monthlyRent: 0,
      seniorClaim: contract.seniorClaims,

      // 건물명
      buildingName: manualMode
        ? (manualUnit?.buildingName ?? null)
        : (selectedBuilding?.buildingName ?? null),

      // 건축연도
      buildYear: manualMode
        ? (manualUnit?.buildYear ?? null)
        : defaultBuildYear,
    };

    // =====================================
    // 요청 데이터 검증
    // =====================================

    // 전용면적 검증
    if (
      request.exclusiveArea == null ||
      !Number.isFinite(request.exclusiveArea) ||
      request.exclusiveArea <= 0
    ) {
      setDiagnosisError(
        "전용면적을 확인할 수 없습니다. 주택 정보를 직접 입력해 주세요.",
      );

      return;
    }

    // 주택 유형 검증
    if (request.houseType !== "APT" && request.houseType !== "ROW_HOUSE") {
      setDiagnosisError("아파트 및 연립·다세대주택만 진단할 수 있습니다.");

      return;
    }

    // 전세보증금 검증
    if (!Number.isSafeInteger(request.deposit) || request.deposit <= 0) {
      setDiagnosisError("올바른 전세보증금을 입력해 주세요.");

      return;
    }

    // 선순위채권 검증
    if (
      request.seniorClaim !== null &&
      (!Number.isSafeInteger(request.seniorClaim) || request.seniorClaim < 0)
    ) {
      setDiagnosisError("올바른 선순위채권 금액을 입력해 주세요.");

      return;
    }

    // =====================================
    // 종합 진단 API 호출
    // =====================================

    clearDiagnosisDraft();

    setLoading(true);
    setDiagnosisError("");
    setDiagnosisResult(null);

    try {
      const result = await analyzeDiagnosis(request);

      setDiagnosisResult(result);
    } catch (error) {
      if (axios.isAxiosError(error)) {
        setDiagnosisError(
          error.response?.data?.message ?? "진단 요청 중 오류가 발생했습니다.",
        );
      } else if (error instanceof Error) {
        setDiagnosisError(error.message);
      } else {
        setDiagnosisError("진단 요청 중 오류가 발생했습니다.");
      }
    } finally {
      setLoading(false);
    }
  };

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="max-w-4xl px-6 py-12 mx-auto">
      {/* 페이지 제목 */}
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">전세 안전 진단</h1>

        <p className="text-gray-600">
          진단할 주택의 주소와 계약정보를 입력해 주세요.
        </p>
      </header>

      {/* 진단 진행 단계 */}
      <ol className="w-full mb-10 steps">
        <li className="step step-primary">주소 선택</li>

        <li className={`step ${selectedAddress ? "step-primary" : ""}`}>
          건물·호실 선택
        </li>

        <li className={`step ${isPropertySelected ? "step-primary" : ""}`}>
          계약정보 입력
        </li>

        <li className={`step ${diagnosisResult ? "step-primary" : ""}`}>
          진단 결과
        </li>
      </ol>

      {/* 진단 결과가 없는 경우 입력 화면 표시 */}
      {!diagnosisResult && (
        <fieldset disabled={loading} className="min-w-0">
          {/* 주소 검색 */}
          {!selectedAddress && <AddressSearch onSelect={handleAddressSelect} />}

          {selectedAddress && (
            <>
              {/* 선택한 주소 */}
              <section className="p-6 bg-white border rounded-xl">
                <div className="flex items-center justify-between mb-5">
                  <h2 className="text-xl font-bold">선택한 주소</h2>

                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={handleReset}
                  >
                    주소 변경
                  </button>
                </div>

                <dl className="space-y-4">
                  <div>
                    <dt className="text-sm text-gray-500">도로명주소</dt>

                    <dd className="mt-1 font-medium">
                      {selectedAddress.roadAddr}
                    </dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">지번주소</dt>

                    <dd className="mt-1">{selectedAddress.jibunAddr}</dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">법정동코드</dt>

                    <dd className="mt-1">{selectedAddress.fullCd}</dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">PNU</dt>

                    <dd className="mt-1 break-all">{selectedAddress.pnu}</dd>
                  </div>
                </dl>
              </section>

              {/* 건물 및 호실 목록 조회 */}
              {!manualMode && (
                <>
                  <BuildingSelect
                    key={selectedAddress.pnu}
                    pnu={selectedAddress.pnu}
                    selectedBuilding={selectedBuilding}
                    onSelect={handleBuildingSelect}
                  />

                  {selectedBuilding && (
                    <UnitSelect
                      key={selectedBuilding.buildingId}
                      buildingId={selectedBuilding.buildingId}
                      selectedUnit={selectedUnit}
                      onSelect={handleUnitSelect}
                    />
                  )}

                  {/* 직접 입력 전환 */}
                  <section className="p-5 mt-6 border rounded-xl bg-gray-50">
                    <h3 className="mb-2 font-bold">
                      원하는 건물이나 호실이 없나요?
                    </h3>

                    <p className="mb-4 text-sm text-gray-500">
                      건축물대장에서 정보를 확인할 수 없는 경우 주택 정보를 직접
                      입력할 수 있습니다.
                    </p>

                    <button
                      type="button"
                      className="btn btn-outline"
                      onClick={handleManualMode}
                    >
                      주택 정보 직접 입력
                    </button>
                  </section>
                </>
              )}

              {/* 직접 입력 방식 */}
              {manualMode && !manualUnit && (
                <ManualUnitInput
                  defaultBuildingName={selectedBuilding?.buildingName ?? ""}
                  defaultBuildYear={defaultBuildYear}
                  onConfirm={handleManualConfirm}
                  onCancel={handleManualCancel}
                />
              )}

              {/* 선택된 주택 정보 */}
              {isPropertySelected && (
                <section className="p-6 mt-6 border border-blue-200 rounded-xl bg-blue-50">
                  <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold">선택한 주택 정보</h2>

                    {manualMode && (
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={handleManualCancel}
                      >
                        목록 선택으로 변경
                      </button>
                    )}
                  </div>

                  <dl className="grid grid-cols-2 gap-4">
                    {/* 건물명 */}
                    <div>
                      <dt className="text-sm text-gray-500">건물명</dt>

                      <dd className="mt-1 font-medium">
                        {propertyName ?? "미확인"}
                      </dd>
                    </div>

                    {/* 동 및 호실 */}
                    <div>
                      <dt className="text-sm text-gray-500">동·호실</dt>

                      <dd className="mt-1 font-medium">
                        {propertyDong ?? ""} {propertyHo ?? "미확인"}
                      </dd>
                    </div>

                    {/* 전용면적 */}
                    <div>
                      <dt className="text-sm text-gray-500">전용면적</dt>

                      <dd className="mt-1 font-medium">
                        {propertyArea == null ? "미확인" : `${propertyArea}㎡`}
                      </dd>
                    </div>

                    {/* 주택 유형 */}
                    <div>
                      <dt className="text-sm text-gray-500">주택 유형</dt>

                      <dd className="mt-1 font-medium">
                        {getHouseTypeLabel(propertyType)}
                      </dd>
                    </div>

                    {/* 건축연도 */}
                    <div>
                      <dt className="text-sm text-gray-500">건축연도</dt>

                      <dd className="mt-1 font-medium">
                        {manualMode
                          ? (manualUnit?.buildYear ?? "미확인")
                          : (defaultBuildYear ?? "미확인")}
                      </dd>
                    </div>

                    {/* 정보 출처 */}
                    <div>
                      <dt className="text-sm text-gray-500">정보 출처</dt>

                      <dd className="mt-1 font-medium">
                        {manualMode ? "사용자 직접 입력" : "건축물대장"}
                      </dd>
                    </div>
                  </dl>

                  {manualMode && (
                    <p className="mt-4 text-sm text-orange-600">
                      직접 입력한 정보는 별도의 확인이 필요합니다.
                    </p>
                  )}
                </section>
              )}

              {/* 계약정보 입력 */}
              {isPropertySelected && (
                <ContractInput
                  key={
                    manualMode
                      ? `manual-${manualUnit?.hoName}`
                      : `registry-${selectedUnit?.unitId}`
                  }
                  onSubmit={handleContractSubmit}
                />
              )}
            </>
          )}
        </fieldset>
      )}

      {/* 진단 진행 중 */}
      {loading && (
        <section
          className="p-8 mt-6 text-center bg-white border rounded-xl"
          role="status"
        >
          <span className="loading loading-spinner loading-lg text-primary" />

          <h2 className="mt-4 text-lg font-bold">전세 안전 진단 중입니다.</h2>

          <p className="mt-2 text-sm text-gray-500">
            실거래가, 건축물대장, 공시가격 등을 분석하고 있습니다.
          </p>

          <p className="mt-1 text-sm text-gray-500">잠시만 기다려 주세요.</p>
        </section>
      )}

      {/* 진단 오류 */}
      {diagnosisError && (
        <div className="mt-6 alert alert-error" role="alert">
          <span>{diagnosisError}</span>
        </div>
      )}

      {/* 종합 진단 결과 */}
      {diagnosisResult && (
        <>
          <DiagnosisResult
            result={diagnosisResult}
            onReset={handleReset}
            showResetButton={false}
          />

          <div className="mt-6 space-y-4">
            <DiagnosisSaveButton
              key={diagnosisResult.analysisToken}
              result={diagnosisResult}
            />

            <button
              type="button"
              className="w-full btn btn-outline"
              onClick={handleReset}
            >
              새로운 주택 진단하기
            </button>
          </div>
        </>
      )}
    </section>
  );
}

export default DiagnosisPage;
