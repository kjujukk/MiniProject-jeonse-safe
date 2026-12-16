import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import { getDiagnosisHistory } from "../../api/diagnosisApi";

import { getApiErrorMessage } from "../../utils/apiError";

import type { DiagnosisHistoryItem } from "../../types/diagnosis";

import type { PageResponse } from "../../types/api";

// =====================================
// 금액 표시
// =====================================

const formatMoney = (value: number | null) => {
  return value == null ? "미확인" : `${value.toLocaleString("ko-KR")}원`;
};

// =====================================
// 위험등급 표시
// =====================================

const getRiskLabel = (riskLevel: string) => {
  switch (riskLevel) {
    case "SAFE":
      return "안전";

    case "CAUTION":
      return "주의";

    case "DANGER":
      return "위험";

    default:
      return "미확인";
  }
};

const getRiskClass = (riskLevel: string) => {
  switch (riskLevel) {
    case "SAFE":
      return "badge-success";

    case "CAUTION":
      return "badge-warning";

    case "DANGER":
      return "badge-error";

    default:
      return "badge-ghost";
  }
};

function DiagnosisHistoryPage() {
  const [page, setPage] = useState(0);

  const [data, setData] = useState<PageResponse<DiagnosisHistoryItem> | null>(
    null,
  );

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [reload, setReload] = useState(0);

  const size = 10;

  // =====================================
  // 진단 이력 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadHistory = async () => {
      setLoading(true);
      setError("");

      try {
        const response = await getDiagnosisHistory(page, size);

        if (active) {
          setData(response);
        }
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "진단 이력을 조회하지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadHistory();

    return () => {
      active = false;
    };
  }, [page, reload]);

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="max-w-4xl px-6 py-12 mx-auto">
      <header className="mb-8">
        <Link to="/mypage" className="mb-4 btn btn-ghost btn-sm">
          ← 마이페이지
        </Link>

        <h1 className="mb-3 text-3xl font-bold">전세 안전 진단 이력</h1>

        <p className="text-gray-500">
          저장한 전세 안전 진단 결과를 확인할 수 있습니다.
        </p>
      </header>

      {/* 조회 중 */}

      {loading && (
        <div className="py-16 text-center" role="status">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="mt-4 text-gray-500">진단 이력을 불러오는 중입니다.</p>
        </div>
      )}

      {/* 조회 오류 */}

      {!loading && error && (
        <div className="space-y-4">
          <div className="alert alert-error" role="alert">
            <span>{error}</span>
          </div>

          <button
            type="button"
            className="btn btn-outline"
            onClick={() => setReload((value) => value + 1)}
          >
            다시 조회하기
          </button>
        </div>
      )}

      {/* 조회 성공 */}

      {!loading && !error && data && (
        <>
          <div className="flex items-center justify-between mb-5">
            <p className="text-sm text-gray-500">총 {data.totalElements}건</p>

            <Link to="/diagnosis" className="btn btn-primary btn-sm">
              새로운 진단
            </Link>
          </div>

          {/* 저장된 진단 이력이 없는 경우 */}

          {data.content.length === 0 && (
            <section className="p-12 text-center bg-white border rounded-xl">
              <h2 className="mb-3 text-xl font-bold">
                저장된 진단 이력이 없습니다.
              </h2>

              <p className="mb-6 text-gray-500">
                전세 안전 진단을 실행하고 결과를 저장해 보세요.
              </p>

              <Link to="/diagnosis" className="btn btn-primary">
                전세 안전 진단하기
              </Link>
            </section>
          )}

          {/* 진단 이력 목록 */}

          <div className="space-y-4">
            {data.content.map((item) => (
              <article
                key={item.diagnosisId}
                className="p-6 bg-white border rounded-xl"
              >
                <div className="flex items-start justify-between gap-4 mb-4">
                  <div>
                    <h2 className="mb-1 text-lg font-bold">
                      {item.buildingName || "주택"} {item.dongName ?? ""}{" "}
                      {item.hoName ?? ""}
                    </h2>

                    <p className="text-sm text-gray-500">{item.address}</p>
                  </div>

                  <span className={`badge ${getRiskClass(item.riskLevel)}`}>
                    {getRiskLabel(item.riskLevel)}
                  </span>
                </div>

                <dl className="grid grid-cols-1 gap-4 p-4 rounded-lg sm:grid-cols-2 bg-gray-50">
                  <div>
                    <dt className="text-sm text-gray-500">종합 안전 점수</dt>

                    <dd className="mt-1 text-xl font-bold">
                      {item.totalScore ?? "미확인"}

                      {item.maxScore != null && (
                        <span className="text-sm font-normal text-gray-500">
                          {" / "}
                          {item.maxScore}
                        </span>
                      )}
                    </dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">데이터 확인율</dt>

                    <dd className="mt-1 font-medium">
                      {item.dataCoverage == null
                        ? "미확인"
                        : `${item.dataCoverage}%`}
                    </dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">전세보증금</dt>

                    <dd className="mt-1 font-medium">
                      {formatMoney(item.deposit)}
                    </dd>
                  </div>

                  <div>
                    <dt className="text-sm text-gray-500">추정 매매가격</dt>

                    <dd className="mt-1 font-medium">
                      {formatMoney(item.estimatedPrice)}
                    </dd>
                  </div>
                </dl>

                <div className="flex flex-wrap items-center justify-between gap-3 pt-4 mt-4 border-t">
                  <p className="text-sm text-gray-500">
                    진단일: {item.analyzedAt.replace("T", " ").substring(0, 16)}
                  </p>

                  <Link
                    to={`/mypage/diagnoses/${item.diagnosisId}`}
                    className="btn btn-outline btn-sm"
                  >
                    상세 결과 보기
                  </Link>
                </div>
              </article>
            ))}
          </div>

          {/* 페이지네이션 */}

          {data.totalPages > 1 && (
            <nav
              className="flex items-center justify-center gap-3 mt-8"
              aria-label="진단 이력 페이지"
            >
              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={page === 0}
                onClick={() => setPage((value) => Math.max(0, value - 1))}
              >
                이전
              </button>

              <span className="text-sm">
                {page + 1} / {data.totalPages}
              </span>

              <button
                type="button"
                className="btn btn-outline btn-sm"
                disabled={page >= data.totalPages - 1}
                onClick={() => setPage((value) => value + 1)}
              >
                다음
              </button>
            </nav>
          )}
        </>
      )}
    </section>
  );
}

export default DiagnosisHistoryPage;
