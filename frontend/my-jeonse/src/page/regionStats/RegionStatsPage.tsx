import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import RegionMap from "../../components/regionStats/RegionMap";
import { getRegionOptions, getRegionStats } from "../../api/regionStatsApi";
import type {
  RegionOption, RegionStats, RegionHouseType, RegionStatsPeriod,
} from "../../types/regionStats";
import { getApiErrorMessage } from "../../utils/apiError";

type Metric = "TOTAL" | "AREA" | "RATIO";

const formatMonth = (ym: string) =>
  ym.slice(0, 4) + "." + ym.slice(4, 6);

const money = (value: number | null | undefined) =>
  value == null ? "-" : (value / 10000).toLocaleString("ko-KR", {
    maximumFractionDigits: 1,
  }) + "만원";

const ratio = (value: number | null | undefined) =>
  value == null ? "-" : value.toLocaleString("ko-KR", {
    maximumFractionDigits: 1,
  }) + "%";

// 누락된 월은 0원이 아니라 미집계로 표시
function fillMonths(rows: RegionStats[], count: number) {
  if (!rows.length) return [];
  const latest = rows[rows.length - 1].statYm;
  const year = Number(latest.slice(0, 4));
  const month = Number(latest.slice(4, 6));
  const map = new Map(rows.map((row) => [row.statYm, row]));

  return Array.from({ length: count }, (_, i) => {
    const date = new Date(Date.UTC(year, month - count + i, 1));
    const ym = String(date.getUTCFullYear()) +
      String(date.getUTCMonth() + 1).padStart(2, "0");
    return { ym, row: map.get(ym) };
  });
}

function getValues(row: RegionStats | undefined, metric: Metric) {
  if (metric === "RATIO") return [row?.avgJeonseRatio ?? null];
  if (metric === "AREA") {
    return [row?.avgSalePricePerM2 ?? null, row?.avgJeonsePricePerM2 ?? null];
  }
  return [row?.avgSalePrice ?? null, row?.avgJeonseDeposit ?? null];
}

function RegionStatsPage() {
  const [regions, setRegions] = useState<RegionOption[]>([]);
  const [fullCd, setFullCd] = useState("");
  const [houseType, setHouseType] = useState<RegionHouseType>("APT");
  const [months, setMonths] = useState<RegionStatsPeriod>(12);
  const [metric, setMetric] = useState<Metric>("AREA");

  const [rows, setRows] = useState<RegionStats[]>([]);
  const [regionsLoading, setRegionsLoading] = useState(true);
  const [statsLoading, setStatsLoading] = useState(false);
  const [regionsError, setRegionsError] = useState("");
  const [statsError, setStatsError] = useState("");
  const [loadedKey, setLoadedKey] = useState("");
  const [retry, setRetry] = useState(0);

  const queryKey = [fullCd, houseType, months, retry].join(":");

  useEffect(() => {
    const controller = new AbortController();

    getRegionOptions(controller.signal)
      .then((data) => {
        if (controller.signal.aborted) return;
        setRegions(data);
        setFullCd(data[0]?.fullCd ?? "");
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setRegionsError(getApiErrorMessage(error, "지역 목록을 불러오지 못했습니다."));
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setRegionsLoading(false);
      });

    return () => controller.abort();
  }, []);

  useEffect(() => {
    if (!fullCd) return;

    const controller = new AbortController();
    setStatsLoading(true);
    setStatsError("");
    setRows([]);

    getRegionStats(fullCd, houseType, months, controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) setRows(data);
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setStatsError(getApiErrorMessage(error, "지역 시세를 불러오지 못했습니다."));
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoadedKey(queryKey);
          setStatsLoading(false);
        }
      });

    return () => controller.abort();
  }, [fullCd, houseType, months, queryKey]);

  const selected = regions.find((item) => item.fullCd === fullCd);
  const sido = selected?.sidoNm ?? "";
  const sigungu = selected?.sigunguNm ?? "";
  const sidos = [...new Set(regions.map((item) => item.sidoNm))];
  const districts = [...new Set(regions
    .filter((item) => item.sidoNm === sido)
    .map((item) => item.sigunguNm ?? ""))];
  const towns = regions.filter((item) =>
    item.sidoNm === sido && (item.sigunguNm ?? "") === sigungu,
  );

  const pending = !!fullCd && (statsLoading || loadedKey !== queryKey);
  const displayedRows = pending ? [] : rows;
  const latest = displayedRows[displayedRows.length - 1];
  const monthly = fillMonths(displayedRows, months);
  const max = Math.max(
    1,
    ...monthly.flatMap(({ row }) =>
      getValues(row, metric).map((value) => value ?? 0),
    ),
  );

  const formatMetric = metric === "RATIO" ? ratio : money;

  return (
    <section className="min-w-0 max-w-6xl px-4 py-12 mx-auto sm:px-6">
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold text-gray-900">지역별 시세</h1>
        <p className="text-gray-500">
          법정동별 매매·전세 실거래가와 전세가율의 월별 변화를 확인합니다.
        </p>
      </header>

      <section className="p-5 mb-6 bg-white border rounded-xl sm:p-6">
        <h2 className="mb-4 text-lg font-bold">조회 조건</h2>

        {regionsLoading ? (
          <p className="text-sm text-gray-500">지역 목록을 불러오는 중입니다...</p>
        ) : regionsError ? (
          <p role="alert" className="text-sm text-red-600">{regionsError}</p>
        ) : !regions.length ? (
          <p className="text-sm text-gray-500">아직 집계된 지역이 없습니다.</p>
        ) : (
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
            <label className="min-w-0">
              <span className="block mb-2 text-sm font-medium">시·도</span>
              <select className="w-full select select-bordered" value={sido}
                onChange={(e) => setFullCd(regions.find((r) => r.sidoNm === e.target.value)?.fullCd ?? "")}>
                {sidos.map((name) => <option key={name} value={name}>{name}</option>)}
              </select>
            </label>

            <label className="min-w-0">
              <span className="block mb-2 text-sm font-medium">시·군·구</span>
              <select className="w-full select select-bordered" value={sigungu}
                onChange={(e) => setFullCd(regions.find((r) =>
                  r.sidoNm === sido && (r.sigunguNm ?? "") === e.target.value,
                )?.fullCd ?? "")}>
                {districts.map((name) => <option key={name} value={name}>{name || "해당 없음"}</option>)}
              </select>
            </label>

            <label className="min-w-0">
              <span className="block mb-2 text-sm font-medium">법정동</span>
              <select className="w-full select select-bordered" value={fullCd}
                onChange={(e) => setFullCd(e.target.value)}>
                {towns.map((town) => <option key={town.fullCd} value={town.fullCd}>{town.fullNm}</option>)}
              </select>
            </label>

            <label className="min-w-0">
              <span className="block mb-2 text-sm font-medium">주택 유형</span>
              <select className="w-full select select-bordered" value={houseType}
                onChange={(e) => setHouseType(e.target.value as RegionHouseType)}>
                <option value="APT">아파트</option>
                <option value="ROW_HOUSE">연립·다세대</option>
              </select>
            </label>

            <label className="min-w-0">
              <span className="block mb-2 text-sm font-medium">조회 기간</span>
              <select className="w-full select select-bordered" value={months}
                onChange={(e) => setMonths(Number(e.target.value) as RegionStatsPeriod)}>
                <option value={6}>6개월</option>
                <option value={12}>12개월</option>
                <option value={24}>24개월</option>
              </select>
            </label>
          </div>
        )}

        <p className="mt-4 text-xs leading-relaxed text-gray-500">
          수집·집계된 지역만 선택할 수 있으며, 기간은 선택한 지역과 주택 유형의 최신 집계월부터 계산합니다.
        </p>
      </section>

      {selected && <RegionMap key={selected.fullCd} region={selected} />}

      {pending ? (
        <section className="p-12 text-center border rounded-xl" role="status">
          시세를 불러오는 중입니다...
        </section>
      ) : statsError ? (
        <section className="p-6 border border-red-200 rounded-xl">
          <p role="alert" className="mb-3 text-sm text-red-600">{statsError}</p>
          <button type="button" className="btn btn-outline btn-sm"
            onClick={() => setRetry((n) => n + 1)}>다시 조회</button>
        </section>
      ) : fullCd && !latest ? (
        <section className="p-12 text-center border rounded-xl">
          <p className="font-medium">선택한 조건에 해당하는 시세가 없습니다.</p>
          <p className="mt-2 text-sm text-gray-500">다른 지역 또는 주택 유형을 선택해 주세요.</p>
        </section>
      ) : latest && (
        <>
          <section className="mb-6">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
              <h2 className="text-xl font-bold">{selected?.fullNm} 시세 요약</h2>
              <span className="text-sm text-gray-500">{formatMonth(latest.statYm)} 집계 기준</span>
            </div>
            <div className="grid gap-4 sm:grid-cols-3">
              {[
                { label: "평균 매매가", value: money(latest.avgSalePrice), note: "매매 " + latest.saleCount + "건" },
                { label: "평균 전세보증금", value: money(latest.avgJeonseDeposit), note: "전세 " + latest.jeonseCount + "건" },
                { label: "지역 집계 전세가율", value: ratio(latest.avgJeonseRatio), note: "㎡당 평균 가격 기준" },
              ].map((card) => (
                <article key={card.label} className="min-w-0 p-5 bg-white border rounded-xl">
                  <p className="text-sm text-gray-500">{card.label}</p>
                  <p className="mt-2 text-2xl font-bold text-blue-700 break-words">{card.value}</p>
                  <p className="mt-2 text-xs text-gray-500">{card.note}</p>
                </article>
              ))}
            </div>
          </section>

          <section className="p-5 mb-6 bg-white border rounded-xl sm:p-6">
            <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
              <h2 className="text-xl font-bold">월별 시세 추이</h2>
              <select aria-label="그래프 표시 기준" value={metric}
                className="select select-bordered select-sm"
                onChange={(e) => setMetric(e.target.value as Metric)}>
                <option value="AREA">㎡당 평균 가격</option>
                <option value="TOTAL">평균 거래 금액</option>
                <option value="RATIO">지역 집계 전세가율</option>
              </select>
            </div>

            <div className="flex flex-wrap items-center gap-4 mb-4 text-sm text-gray-600">
              {metric === "RATIO" ? (
                <span className="flex items-center gap-2"><span className="w-3 h-3 bg-blue-600 rounded-sm" /> 전세가율</span>
              ) : (
                <>
                  <span className="flex items-center gap-2"><span className="w-3 h-3 bg-blue-600 rounded-sm" /> 매매</span>
                  <span className="flex items-center gap-2"><span className="w-3 h-3 bg-sky-400 rounded-sm" /> 전세</span>
                </>
              )}
              <span className="ml-auto text-xs text-gray-500">공통 눈금: 0 ~ {formatMetric(max)}</span>
            </div>

            <div className="space-y-3" aria-label="월별 시세 막대 그래프">
              {monthly.map(({ ym, row }) => (
                <div key={ym} className="grid grid-cols-[62px_minmax(0,1fr)] gap-3 items-center">
                  <span className="text-xs text-gray-600 whitespace-nowrap">{formatMonth(ym)}</span>
                  <div className="space-y-1">
                    {getValues(row, metric).map((value, i) => (
                      <div key={i} className="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-2"
                        title={(metric === "RATIO" ? "전세가율" : i === 0 ? "매매" : "전세") + ": " + (value == null ? "데이터 없음" : formatMetric(value))}>
                        <div className="w-full h-3 bg-gray-100 rounded">
                          {value != null && (
                            <div className={i === 0 ? "h-full rounded bg-blue-600" : "h-full rounded bg-sky-400"}
                              style={{ width: Math.min(100, Math.max(0, value / max * 100)) + "%" }} />
                          )}
                        </div>
                        <span className="w-28 text-xs text-right text-gray-600 tabular-nums">
                          {value == null ? (row ? "거래 없음·미확인" : "미집계") : formatMetric(value)}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </section>

          <section className="min-w-0 p-5 mb-6 bg-white border rounded-xl sm:p-6">
            <h2 className="mb-4 text-xl font-bold">월별 상세 통계</h2>
            <div className="w-full min-w-0 overflow-x-auto">
              <table className="table w-full min-w-max">
                <thead className="text-gray-500 bg-gray-50">
                  <tr>
                    {["기준월", "평균 매매가", "평균 전세보증금", "㎡당 매매가", "㎡당 전세가", "전세가율", "매매 건수", "전세 건수"]
                      .map((title) => <th key={title} className="text-center whitespace-nowrap">{title}</th>)}
                  </tr>
                </thead>
                <tbody>
                  {[...monthly].reverse().map(({ ym, row }) => (
                    <tr key={ym} className="hover:bg-gray-50">
                      <td className="text-center whitespace-nowrap">{formatMonth(ym)}</td>
                      {!row ? (
                        <td colSpan={7} className="text-center text-gray-400">미집계</td>
                      ) : (
                        [
                          money(row.avgSalePrice), money(row.avgJeonseDeposit),
                          money(row.avgSalePricePerM2), money(row.avgJeonsePricePerM2),
                          ratio(row.avgJeonseRatio), row.saleCount.toLocaleString("ko-KR"),
                          row.jeonseCount.toLocaleString("ko-KR"),
                        ].map((value, i) => <td key={i} className="text-center whitespace-nowrap">{value}</td>)
                      )}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <aside className="p-5 mb-6 text-sm leading-relaxed bg-blue-50 rounded-xl text-blue-900">
            지역 집계 전세가율은 ㎡당 평균 전세가를 ㎡당 평균 매매가로 나눈 비율입니다.
            개별 주택의 전세가율이나 보증금 회수 가능성을 의미하지 않습니다.
            거래 표본이 적으면 월별 평균의 변동이 클 수 있습니다.
          </aside>
          <Link to="/diagnosis" className="btn btn-primary">내 전세 안전 진단하기</Link>
        </>
      )}
    </section>
  );
}

export default RegionStatsPage;
