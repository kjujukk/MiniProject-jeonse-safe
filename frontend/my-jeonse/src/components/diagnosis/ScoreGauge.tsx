interface Props {
  score: number | null;
  riskLevel: string | null;
}

function ScoreGauge({ score, riskLevel }: Props) {
  const hasScore = score !== null && Number.isFinite(score);

  const safeScore = hasScore ? Math.min(100, Math.max(0, score)) : 0;

  const colors: Record<string, string> = {
    SAFE: "#16a34a",
    CAUTION: "#ea580c",
    DANGER: "#dc2626",
    UNKNOWN: "#6b7280",
  };

  const labels: Record<string, string> = {
    SAFE: "안전",
    CAUTION: "주의",
    DANGER: "위험",
    UNKNOWN: "미확인",
  };

  const level = riskLevel ?? "UNKNOWN";
  const color = colors[level] ?? colors.UNKNOWN;
  const label = labels[level] ?? "미확인";

  return (
    <div className="w-full max-w-xs mx-auto">
      <svg
        viewBox="0 0 240 155"
        className="w-full"
        role="img"
        aria-label={`종합 진단 점수 ${
          hasScore ? score.toFixed(2) : "미확인"
        }, ${label}`}
      >
        {/* 게이지 배경 */}
        <path
          d="M 25 115 A 95 95 0 0 1 215 115"
          fill="none"
          stroke="#e5e7eb"
          strokeWidth="16"
          strokeLinecap="round"
        />

        {/* 실제 점수 */}
        {hasScore && safeScore > 0 && (
          <path
            d="M 25 115 A 95 95 0 0 1 215 115"
            fill="none"
            stroke={color}
            strokeWidth="16"
            strokeLinecap="round"
            pathLength="100"
            strokeDasharray={`${safeScore} 100`}
          />
        )}

        {/* 점수 */}
        <text
          x="120"
          y="85"
          textAnchor="middle"
          fontSize="32"
          fontWeight="bold"
          fill="#111827"
        >
          {hasScore ? score.toFixed(2) : "-"}
        </text>

        <text x="120" y="105" textAnchor="middle" fontSize="12" fill="#6b7280">
          / 100점
        </text>

        {/* 위험등급 */}
        <text
          x="120"
          y="140"
          textAnchor="middle"
          fontSize="19"
          fontWeight="bold"
          fill={color}
        >
          {label}
        </text>

        <text x="20" y="140" fontSize="11" fill="#6b7280">
          0
        </text>

        <text x="205" y="140" fontSize="11" fill="#6b7280">
          100
        </text>
      </svg>
    </div>
  );
}

export default ScoreGauge;
