import type { DiagnosisResult as DiagnosisResultType } from "../../types/diagnosis";
import { getRealEstateTerm } from "../../data/realEstateTerms";

import DiagnosisItemList from "./DiagnosisItemList";
import DiagnosisCharts from "./DiagnosisCharts";
import TermTooltip from "../common/TermTooltip";

interface Props {
  result: DiagnosisResultType;
  onReset?: () => void;
  showResetButton?: boolean;
}

// =====================================
// 금액 표시
// =====================================

const formatMoney = (value: number | null | undefined) => {
  if (value == null) {
    return "미확인";
  }

  return value.toLocaleString("ko-KR") + "원";
};

// =====================================
// 위험등급 표시
// =====================================

const getRiskLabel = (riskLevel: string | null) => {
  switch (riskLevel) {
    case "SAFE":
      return "안전";

    case "CAUTION":
      return "주의";

    case "DANGER":
      return "위험";

    case "UNKNOWN":
      return "미확인";

    default:
      return riskLevel ?? "판단 불가";
  }
};

// =====================================
// 위험등급 색상
// =====================================

const getRiskColor = (riskLevel: string | null) => {
  switch (riskLevel) {
    case "SAFE":
      return "text-green-600";

    case "CAUTION":
      return "text-orange-500";

    case "DANGER":
      return "text-red-600";

    default:
      return "text-gray-500";
  }
};

// =====================================
// 추정가격 신뢰도 표시
// =====================================

const getConfidenceLabel = (confidence: string | null) => {
  switch (confidence) {
    case "HIGH":
      return "높음";

    case "MEDIUM":
      return "보통";

    case "LOW":
      return "낮음";

    default:
      return confidence ?? "미확인";
  }
};

// =====================================
// 주택 유형 표시
// =====================================

const getHouseTypeLabel = (houseType: string | null) => {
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
// 용어 설명이 포함된 정보 제목
// =====================================

interface TermLabelProps {
  label: string;
  termId: string;
}

function TermLabel({ label, termId }: TermLabelProps) {
  const term = getRealEstateTerm(termId);

  return (
    <dt className="flex flex-wrap items-center gap-1.5 text-sm text-gray-500">
      <span>{label}</span>

      {term && <TermTooltip term={term} />}
    </dt>
  );
}

// =====================================
// 종합 진단 결과 화면
// =====================================

function DiagnosisResult({ result, onReset, showResetButton = true }: Props) {
  const getItemRisk = (itemCode: string): string | null =>
    result.items?.find((item) => item.itemCode === itemCode)?.riskLevel ?? null;

  return (
    <section className="mt-6 space-y-6">
      {/* 종합 진단 결과 및 주요 위험 지표 */}
      <DiagnosisCharts
        score={result.totalScore}
        riskLevel={result.riskLevel}
        coverageRate={result.dataCoverage}
        jeonseRatio={{
          value: result.jeonseRatio,
          riskLevel: getItemRisk("JEONSE_RATIO"),
        }}
        debtRatio={{
          value: result.debtRatio,
          riskLevel: getItemRisk("DEBT_RATIO"),
        }}
        rentCompareRatio={{
          value: result.nearbyRatio,
          riskLevel: getItemRisk("MARKET_COMPARE"),
        }}
        guaranteeRatio={{
          value: result.guaranteeRatio,
          riskLevel: getItemRisk("HUG_LIMIT"),
        }}
      />

      {/* 진단 대상 주택 */}
      <section className="p-6 bg-white border rounded-xl">
        <h2 className="mb-5 text-xl font-bold">진단 대상 주택</h2>

        <dl className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <dt className="text-sm text-gray-500">주소</dt>

            <dd className="mt-1 font-medium">{result.address}</dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">건물명</dt>

            <dd className="mt-1">{result.buildingName ?? "미확인"}</dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">동·호실</dt>

            <dd className="mt-1">
              {result.dongName ?? ""} {result.hoName ?? "미확인"}
            </dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">전용면적</dt>

            <dd className="mt-1">
              {result.exclusiveArea == null
                ? "미확인"
                : `${result.exclusiveArea}㎡`}
            </dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">주택 유형</dt>

            <dd className="mt-1">{getHouseTypeLabel(result.houseType)}</dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">건축연도</dt>

            <dd className="mt-1">
              {result.buildYear == null ? "미확인" : `${result.buildYear}년`}
            </dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">정보 출처</dt>

            <dd className="mt-1">
              {result.areaSource === "USER_INPUT"
                ? "사용자 직접 입력"
                : result.areaSource === "BUILDING_REGISTER"
                  ? "건축물대장"
                  : "미확인"}
            </dd>
          </div>
        </dl>
      </section>

      {/* 주요 금액 정보 */}
      <section className="p-6 bg-white border rounded-xl">
        <h2 className="mb-5 text-xl font-bold">주요 금액 정보</h2>

        <dl className="grid grid-cols-1 gap-5 sm:grid-cols-2">
          {/* 추정 매매가격 */}
          <div>
            <TermLabel label="추정 매매가격" termId="ESTIMATED_PRICE" />

            <dd className="mt-1 text-xl font-bold">
              {formatMoney(result.estimatedPrice)}
            </dd>
          </div>

          {/* 전세보증금 */}
          <div>
            <dt className="text-sm text-gray-500">전세보증금</dt>

            <dd className="mt-1 text-xl font-bold">
              {formatMoney(result.deposit)}
            </dd>
          </div>

          {/* 선순위채권 */}
          <div>
            <TermLabel label="선순위채권" termId="SENIOR_CLAIM" />

            <dd className="mt-1 font-medium">
              {formatMoney(result.seniorClaim)}
            </dd>
          </div>

          {/* 공시가격 */}
          <div>
            <TermLabel label="공시가격" termId="OFFICIAL_PRICE" />

            <dd className="mt-1 font-medium">
              {formatMoney(result.officialPrice)}

              {result.officialBaseYear != null && (
                <span className="block mt-1 text-xs font-normal text-gray-500">
                  {result.officialBaseYear}년
                  {result.officialBaseMonth != null
                    ? ` ${result.officialBaseMonth}월`
                    : ""}{" "}
                  기준
                </span>
              )}
            </dd>
          </div>

          {/* 주변 전세 시세 */}
          <div>
            <TermLabel label="주변 전세 시세" termId="NEARBY_RENT_RATIO" />

            <dd className="mt-1 font-medium">
              {formatMoney(result.nearbyDeposit)}
            </dd>
          </div>

          {/* 반환보증 참고 기준 */}
          <div>
            <TermLabel label="반환보증 참고 기준" termId="RETURN_GUARANTEE" />

            <dd className="mt-1 font-medium">
              {formatMoney(result.guaranteeLimit)}
            </dd>
          </div>
        </dl>

        {/* 추정 매매가격 상세 정보 */}
        <div className="p-4 mt-5 rounded-lg bg-gray-50">
          <h3 className="mb-3 text-sm font-bold">매매가격 추정 정보</h3>

          <dl className="grid grid-cols-2 gap-3 mb-3">
            <div>
              <dt className="text-xs text-gray-500">추정 신뢰도</dt>

              <dd
                className={`mt-1 font-medium ${
                  result.estimationConfidence === "LOW" ? "text-orange-600" : ""
                }`}
              >
                {getConfidenceLabel(result.estimationConfidence)}
              </dd>
            </div>

            <div>
              <dt className="text-xs text-gray-500">활용 표본 수</dt>

              <dd className="mt-1 font-medium">
                {result.estimationSampleCount == null
                  ? "미확인"
                  : `${result.estimationSampleCount}건`}
              </dd>
            </div>
          </dl>

          {result.estimationMessage && (
            <p className="text-sm leading-relaxed text-gray-600">
              {result.estimationMessage}
            </p>
          )}
        </div>
      </section>

      {/* 항목별 상세 진단 결과 */}
      <DiagnosisItemList items={result.items} />

      {/* 경고 메시지 */}
      {!!result.warnings?.length && (
        <section className="p-6 border border-yellow-200 rounded-xl bg-yellow-50">
          <h2 className="mb-4 text-lg font-bold">주의사항 및 추가 확인 항목</h2>

          <ul className="pl-5 space-y-2 text-sm list-disc">
            {result.warnings.map((warning, index) => (
              <li key={index}>{warning}</li>
            ))}
          </ul>
        </section>
      )}

      {/* 진단 기준 정보 */}
      <section className="p-5 border rounded-xl bg-gray-50">
        <dl className="space-y-2 text-sm text-gray-500">
          <div className="flex justify-between gap-3">
            <dt>진단 기준 버전</dt>

            <dd>{result.ruleVersion ?? "미확인"}</dd>
          </div>

          <div className="flex justify-between gap-3">
            <dt>진단 일시</dt>

            <dd>
              {result.analyzedAt
                ? result.analyzedAt.replace("T", " ").substring(0, 19)
                : "미확인"}
            </dd>
          </div>
        </dl>

        <p className="mt-4 text-xs leading-relaxed text-gray-500">
          본 서비스는 공공데이터 기반의 참고용 위험도 진단 서비스입니다. 실제
          계약의 안전성 및 보증금 반환, 반환보증 가입 가능 여부를 보장하지
          않습니다.
        </p>
      </section>

      {/* 새로운 진단 */}
      {showResetButton && onReset && (
        <button
          type="button"
          className="w-full btn btn-primary"
          onClick={onReset}
        >
          새로운 주택 진단하기
        </button>
      )}
    </section>
  );
}

export default DiagnosisResult;
