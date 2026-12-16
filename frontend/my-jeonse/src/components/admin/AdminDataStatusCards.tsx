import type { AdminDataStatus } from "../../types/admin";

import { formatAdminNumber, formatAdminYearMonth } from "../../utils/adminUtil";

interface Props {
  items: AdminDataStatus[];
}

const DATA_DESCRIPTIONS: Record<string, string> = {
  LEGAL_DONG: "주소 변환 및 지역 식별에 사용하는 법정동 코드",

  SALE_TRADE: "아파트 및 연립·다세대 매매 실거래가",

  RENT_TRADE: "아파트 및 연립·다세대 전월세 실거래가",

  BUILDING: "건축물대장 표제부 캐시",

  BUILDING_UNIT: "건축물대장 전유부 및 전용면적 캐시",

  OFFICIAL_PRICE: "공동주택 공시가격 캐시",

  REGION_STATS: "법정동 및 주택 유형별 월간 시세 통계",
};

function AdminDataStatusCards({ items }: Props) {
  return (
    <div className="grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3">
      {items.map((item) => (
        <article
          key={item.dataCode}
          className="flex flex-col h-full p-6 bg-white border rounded-xl"
        >
          <div className="flex items-center justify-between gap-3">
            <h2 className="font-bold text-gray-800">{item.dataName}</h2>

            <span
              className={`px-3 py-1 text-xs rounded-full ${
                item.totalCount > 0
                  ? "bg-green-50 text-green-700"
                  : "bg-gray-100 text-gray-500"
              }`}
            >
              {item.totalCount > 0 ? "데이터 보유" : "데이터 없음"}
            </span>
          </div>

          <p className="mt-3 text-xs leading-5 text-gray-500">
            {DATA_DESCRIPTIONS[item.dataCode]}
          </p>

          <p className="mt-6 mb-5 text-3xl font-bold text-primary">
            {formatAdminNumber(item.totalCount)}

            <span className="ml-2 text-sm font-normal text-gray-500">건</span>
          </p>

          <div className="pt-4 mt-auto space-y-3 text-xs border-t">
            <div className="flex flex-wrap justify-between gap-2">
              <span className="text-gray-500">데이터 기간</span>

              <span className="font-medium">
                {item.earliestPeriod && item.latestPeriod
                  ? `${formatAdminYearMonth(
                      item.earliestPeriod,
                    )} ~ ${formatAdminYearMonth(item.latestPeriod)}`
                  : "-"}
              </span>
            </div>

            <div className="flex flex-wrap justify-between gap-2">
              <span className="text-gray-500">최근 갱신</span>

              <span className="font-medium">{item.lastUpdatedAt ?? "-"}</span>
            </div>
          </div>
        </article>
      ))}
    </div>
  );
}

export default AdminDataStatusCards;
