import type { DiagnosisScoreItem } from "../../types/diagnosis";
import { findDiagnosisTerm } from "../../data/realEstateTerms";

import TermTooltip from "../common/TermTooltip";
import TermDetail from "../common/TermDetail";

interface Props {
  items: DiagnosisScoreItem[] | null;
}

// =====================================
// 위험등급 한글 변환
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
      return riskLevel ?? "미확인";
  }
};

// =====================================
// 위험등급 스타일
// =====================================

const getRiskStyle = (riskLevel: string | null) => {
  switch (riskLevel) {
    case "SAFE":
      return {
        badge: "bg-green-100 text-green-700",
        border: "border-green-200",
        progress: "bg-green-500",
      };

    case "CAUTION":
      return {
        badge: "bg-orange-100 text-orange-700",
        border: "border-orange-200",
        progress: "bg-orange-500",
      };

    case "DANGER":
      return {
        badge: "bg-red-100 text-red-700",
        border: "border-red-200",
        progress: "bg-red-500",
      };

    default:
      return {
        badge: "bg-gray-100 text-gray-600",
        border: "border-gray-200",
        progress: "bg-gray-400",
      };
  }
};

// =====================================
// 점수 비율 계산
// =====================================

const getScorePercent = (score: number | null, maxScore: number | null) => {
  if (score == null || maxScore == null || maxScore <= 0) {
    return 0;
  }

  return Math.min(100, Math.max(0, (score / maxScore) * 100));
};

// =====================================
// 항목별 진단 결과
// =====================================

function DiagnosisItemList({ items }: Props) {
  // 진단 항목이 없는 경우
  if (!items || items.length === 0) {
    return (
      <section className="p-6 bg-white border rounded-xl">
        <h2 className="mb-4 text-xl font-bold">항목별 위험 분석</h2>

        <p className="text-sm text-gray-500">
          확인할 수 있는 진단 항목이 없습니다.
        </p>
      </section>
    );
  }

  // 백엔드 sortOrder 기준 정렬
  const sortedItems = [...items].sort(
    (a, b) =>
      (a.sortOrder ?? Number.MAX_SAFE_INTEGER) -
      (b.sortOrder ?? Number.MAX_SAFE_INTEGER),
  );

  // 위험등급별 항목 개수
  const safeCount = items.filter((item) => item.riskLevel === "SAFE").length;

  const cautionCount = items.filter(
    (item) => item.riskLevel === "CAUTION",
  ).length;

  const dangerCount = items.filter(
    (item) => item.riskLevel === "DANGER",
  ).length;

  const unknownCount = items.length - safeCount - cautionCount - dangerCount;

  return (
    <section className="p-6 bg-white border rounded-xl">
      {/* 제목 */}
      <header className="mb-6">
        <h2 className="mb-2 text-xl font-bold">항목별 위험 분석</h2>

        <p className="text-sm text-gray-500">
          각 진단 항목의 측정 결과와 판단 근거를 확인할 수 있습니다.
        </p>
      </header>

      {/* 위험등급별 요약 */}
      <div className="grid grid-cols-2 gap-3 mb-6 sm:grid-cols-4">
        <div className="p-4 text-center rounded-lg bg-green-50">
          <p className="text-sm text-green-700">안전</p>

          <p className="mt-1 text-2xl font-bold text-green-700">{safeCount}</p>
        </div>

        <div className="p-4 text-center rounded-lg bg-orange-50">
          <p className="text-sm text-orange-700">주의</p>

          <p className="mt-1 text-2xl font-bold text-orange-700">
            {cautionCount}
          </p>
        </div>

        <div className="p-4 text-center rounded-lg bg-red-50">
          <p className="text-sm text-red-700">위험</p>

          <p className="mt-1 text-2xl font-bold text-red-700">{dangerCount}</p>
        </div>

        <div className="p-4 text-center bg-gray-100 rounded-lg">
          <p className="text-sm text-gray-600">기타·미확인</p>

          <p className="mt-1 text-2xl font-bold text-gray-600">
            {unknownCount}
          </p>
        </div>
      </div>

      {/* 항목별 상세 결과 */}
      <div className="space-y-4">
        {sortedItems.map((item, index) => {
          const style = getRiskStyle(item.riskLevel);

          const term = findDiagnosisTerm(item.itemCode, item.itemName);

          const scorePercent = getScorePercent(item.score, item.maxScore);

          const hasScore =
            item.score != null && item.maxScore != null && item.maxScore > 0;

          return (
            <article
              key={`${item.itemCode}-${index}`}
              className={`p-5 border rounded-xl ${style.border}`}
            >
              {/* 항목명 및 위험등급 */}
              <div className="flex items-start justify-between gap-3 mb-4">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="text-lg font-bold">
                    {index + 1}. {item.itemName}
                  </h3>

                  {term && <TermTooltip term={term} />}
                </div>

                <span
                  className={`px-3 py-1 text-sm font-medium rounded-full whitespace-nowrap ${style.badge}`}
                >
                  {getRiskLabel(item.riskLevel)}
                </span>
              </div>

              {/* 측정 결과 */}
              <div className="mb-4">
                <p className="mb-1 text-sm text-gray-500">측정 결과</p>

                <p className="text-2xl font-bold break-words">
                  {item.measuredValue || "미확인"}
                </p>
              </div>

              {/* 항목별 점수 */}
              <div className="mb-4">
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm text-gray-500">위험 감점</span>

                  <span className="font-medium">
                    {hasScore
                      ? `${item.score} / ${item.maxScore}점`
                      : "평가 제외"}
                  </span>
                </div>

                {hasScore ? (
                  <div
                    className="w-full h-2 overflow-hidden bg-gray-200 rounded-full"
                    role="progressbar"
                    aria-label={`${item.itemName} 위험 감점 비율`}
                    aria-valuemin={0}
                    aria-valuemax={100}
                    aria-valuenow={scorePercent}
                  >
                    <div
                      className={`h-full rounded-full ${style.progress}`}
                      style={{
                        width: `${scorePercent}%`,
                      }}
                    />
                  </div>
                ) : (
                  <p className="text-xs text-gray-500">
                    평가에 필요한 정보를 확인하지 못했거나 점수가 부여되지 않은
                    항목입니다.
                  </p>
                )}
              </div>

              {/* 판단 근거 */}
              {item.description && (
                <div className="mb-4">
                  <h4 className="mb-1 text-sm font-bold">판단 근거</h4>

                  <p className="text-sm leading-relaxed text-gray-600 whitespace-pre-line">
                    {item.description}
                  </p>
                </div>
              )}

              {/* 권장사항 */}
              {item.recommendation && (
                <div className="p-4 rounded-lg bg-gray-50">
                  <h4 className="mb-2 text-sm font-bold">
                    추가 확인 및 권장사항
                  </h4>

                  <p className="text-sm leading-relaxed text-gray-600 whitespace-pre-line">
                    {item.recommendation}
                  </p>
                </div>
              )}
              {/* 부동산 용어 상세 설명 */}
              {term && (
                <div className="pt-3 mt-4 border-t border-gray-200">
                  <TermDetail term={term} />
                </div>
              )}
            </article>
          );
        })}
      </div>

      {/* 안내 문구 */}
      <p className="mt-6 text-xs leading-relaxed text-gray-500">
        각 항목은 수집된 공공데이터와 입력한 계약정보를 기준으로 평가됩니다.
        미확인 항목은 관련 서류를 통해 직접 확인해 주세요.
      </p>
    </section>
  );
}

export default DiagnosisItemList;
