import { useEffect, useState } from "react";

import { Link } from "react-router-dom";

import { getAdminDataStatus } from "../../api/adminApi";

import type { AdminDataStatus } from "../../types/admin";

import { getApiErrorMessage } from "../../utils/apiError";

import AdminDataStatusCards from "../../components/admin/AdminDataStatusCards";

function AdminDataStatusPage() {
  const [items, setItems] = useState<AdminDataStatus[]>([]);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 데이터 현황 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadData = async () => {
      setIsLoading(true);

      setError("");

      try {
        const result = await getAdminDataStatus();

        if (!active) return;

        setItems(result);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "외부 데이터 현황을 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadData();

    return () => {
      active = false;
    };
  }, [refreshKey]);

  return (
    <section className="space-y-8">
      {/* 페이지 제목 */}

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">외부 데이터 현황</h1>

          <p className="mt-3 text-sm text-gray-500">
            공공데이터 수집 및 캐시 저장 현황을 확인합니다.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={isLoading}
            onClick={() => setRefreshKey((prev) => prev + 1)}
          >
            새로고침
          </button>

          <Link to="/admin/batch-jobs" className="btn btn-primary btn-sm">
            배치 작업 관리
          </Link>
        </div>
      </div>

      {/* 데이터 수집 방식 안내 */}

      <article className="p-6 bg-white border rounded-xl">
        <h2 className="mb-5 text-lg font-bold">데이터 수집 방식</h2>

        <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
          <div className="p-4 rounded-lg bg-gray-50">
            <p className="font-medium">초기 데이터 적재</p>

            <p className="mt-2 text-xs leading-6 text-gray-500">
              법정동 코드 등 서비스 운영에 필요한 기준 데이터를 저장합니다.
            </p>
          </div>

          <div className="p-4 rounded-lg bg-gray-50">
            <p className="font-medium">정기 배치 수집</p>

            <p className="mt-2 text-xs leading-6 text-gray-500">
              매매 및 전월세 실거래가를 수집하고 지역별 시세 통계를 계산합니다.
            </p>
          </div>

          <div className="p-4 rounded-lg bg-gray-50">
            <p className="font-medium">요청 기반 캐시</p>

            <p className="mt-2 text-xs leading-6 text-gray-500">
              건축물대장 및 공시가격을 사용자 요청에 따라 조회하고 저장합니다.
            </p>
          </div>
        </div>
      </article>

      {/* 로딩 */}

      {isLoading && (
        <div className="flex flex-col items-center justify-center gap-4 py-24">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">
            데이터 현황을 불러오는 중입니다.
          </p>
        </div>
      )}

      {/* 오류 */}

      {!isLoading && error && (
        <div className="p-6 text-sm text-red-700 border border-red-200 rounded-xl bg-red-50">
          <p>{error}</p>

          <button
            type="button"
            className="mt-4 btn btn-outline btn-sm"
            onClick={() => setRefreshKey((prev) => prev + 1)}
          >
            다시 조회
          </button>
        </div>
      )}

      {/* 데이터 현황 카드 */}

      {!isLoading && !error && <AdminDataStatusCards items={items} />}

      <p className="text-xs leading-6 text-gray-400">
        적재 건수는 현재 데이터베이스에 저장된 레코드 수를 기준으로 표시됩니다.
        데이터 보유 상태가 외부 API의 정상 작동이나 전국 데이터 수집 완료를
        의미하지는 않습니다.
      </p>
    </section>
  );
}

export default AdminDataStatusPage;
