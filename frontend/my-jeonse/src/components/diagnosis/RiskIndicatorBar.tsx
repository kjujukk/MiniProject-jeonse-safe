interface Props {
  label: string;
  value: number | null;
  riskLevel: string | null;
  max?: number;
}

function RiskIndicatorBar({ label, value, riskLevel, max = 100 }: Props) {
  const hasValue = value !== null && Number.isFinite(value) && value >= 0;

  const scale = Math.max(100, max, hasValue ? Math.ceil(value / 50) * 50 : 0);

  const width = hasValue ? Math.min(100, (value / scale) * 100) : 0;

  const colors: Record<string, string> = {
    SAFE: "#16a34a",
    CAUTION: "#ea580c",
    DANGER: "#dc2626",
    UNKNOWN: "#9ca3af",
  };

  const labels: Record<string, string> = {
    SAFE: "안전",
    CAUTION: "주의",
    DANGER: "위험",
    UNKNOWN: "미확인",
  };

  const level = hasValue ? (riskLevel ?? "UNKNOWN") : "UNKNOWN";

  const color = colors[level] ?? colors.UNKNOWN;
  const status = labels[level] ?? "미확인";

  return (
    <div className="p-4 border rounded-lg">
      <div className="flex items-center justify-between gap-2 mb-3">
        <span className="text-sm font-medium">{label}</span>

        <span className="text-sm font-semibold" style={{ color }}>
          {status}
        </span>
      </div>

      <p className="mb-3 text-2xl font-bold">
        {hasValue ? `${value.toFixed(2)}%` : "미확인"}
      </p>

      <div
        className="w-full h-3 overflow-hidden bg-gray-200 rounded-full"
        role="img"
        aria-label={
          hasValue
            ? `${label} ${value.toFixed(2)}%, ${status}`
            : `${label} 미확인`
        }
      >
        <div
          className="h-full rounded-full"
          style={{
            width: `${width}%`,
            backgroundColor: color,
          }}
        />
      </div>

      <div className="flex justify-between mt-2 text-xs text-gray-500">
        <span>0%</span>
        <span>{scale}%</span>
      </div>
    </div>
  );
}

export default RiskIndicatorBar;
