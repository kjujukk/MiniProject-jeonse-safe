import ScoreGauge from "./ScoreGauge";
import RiskIndicatorBar from "./RiskIndicatorBar";

interface Indicator {
  value: number | null;
  riskLevel: string | null;
}

interface Props {
  score: number | null;
  riskLevel: string | null;
  coverageRate: number | null;

  jeonseRatio: Indicator;
  debtRatio: Indicator;
  rentCompareRatio: Indicator;
  guaranteeRatio: Indicator;
}

function DiagnosisCharts({
  score,
  riskLevel,
  coverageRate,
  jeonseRatio,
  debtRatio,
  rentCompareRatio,
  guaranteeRatio,
}: Props) {
  const hasCoverage = coverageRate !== null && Number.isFinite(coverageRate);

  const coverage = hasCoverage ? Math.max(0, Math.min(100, coverageRate)) : 0;

  return (
    <section className="space-y-6">
      {/* 종합 진단 점수 */}
      <section className="p-6 bg-white border rounded-xl">
        <h2 className="mb-4 text-xl font-bold text-center">종합 진단 결과</h2>

        <ScoreGauge score={score} riskLevel={riskLevel} />

        {/* 데이터 확인율 */}
        <div className="max-w-md mx-auto mt-6">
          <div className="flex justify-between mb-2">
            <span className="text-sm font-medium">데이터 확인율</span>

            <span className="font-bold">
              {hasCoverage ? `${coverageRate.toFixed(2)}%` : "미확인"}
            </span>
          </div>

          <div
            className="w-full h-3 overflow-hidden bg-gray-200 rounded-full"
            role="img"
            aria-label={
              hasCoverage
                ? `데이터 확인율 ${coverageRate}%`
                : "데이터 확인율 미확인"
            }
          >
            <div
              className="h-full bg-blue-600 rounded-full"
              style={{ width: `${coverage}%` }}
            />
          </div>

          <p className="mt-3 text-xs text-gray-500">
            전체 평가 배점 중 확인 가능한 항목의 배점 비율입니다.
          </p>
        </div>

        <p className="mt-6 text-sm text-center text-gray-500">
          진단 결과는 참고용이며 실제 보증금 반환을 보장하지 않습니다.
        </p>
      </section>

      {/* 주요 위험 지표 */}
      <section className="p-6 bg-white border rounded-xl">
        <h2 className="mb-2 text-xl font-bold">주요 위험 지표</h2>

        <p className="mb-5 text-sm text-gray-500">
          주요 계약 위험 요소를 확인할 수 있습니다.
        </p>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <RiskIndicatorBar
            label="전세가율"
            value={jeonseRatio.value}
            riskLevel={jeonseRatio.riskLevel}
          />

          <RiskIndicatorBar
            label="채권비율"
            value={debtRatio.value}
            riskLevel={debtRatio.riskLevel}
          />

          <RiskIndicatorBar
            label="주변 전세 시세 대비"
            value={rentCompareRatio.value}
            riskLevel={rentCompareRatio.riskLevel}
            max={150}
          />

          <RiskIndicatorBar
            label="반환보증 참고 기준 대비"
            value={guaranteeRatio.value}
            riskLevel={guaranteeRatio.riskLevel}
            max={150}
          />
        </div>

        <p className="mt-4 text-xs text-gray-500">
          위험등급은 각 진단 항목의 평가 기준에 따라 결정됩니다.
        </p>
      </section>
    </section>
  );
}

export default DiagnosisCharts;
