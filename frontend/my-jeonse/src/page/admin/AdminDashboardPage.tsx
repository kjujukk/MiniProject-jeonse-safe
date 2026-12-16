import { useEffect, useState } from "react";

import { Link } from "react-router-dom";

import { getAdminDashboard } from "../../api/adminApi";

import type { AdminDashboard } from "../../types/admin";

import AdminStatCard from "../../components/admin/AdminStatCard";

import AdminBatchTable from "../../components/admin/AdminBatchTable";

import { getApiErrorMessage } from "../../utils/apiError";

import {
  formatAdminNumber,
  formatAdminDateTime,
  calculatePercentage,
} from "../../utils/adminUtil";

function AdminDashboardPage() {
  // =====================================
  // 상태 관리
  // =====================================

  const [dashboard, setDashboard] = useState<AdminDashboard | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 대시보드 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadDashboard = async () => {
      setIsLoading(true);

      setError("");

      try {
        const result = await getAdminDashboard();

        if (!active) return;

        setDashboard(result);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "관리자 대시보드를 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadDashboard();

    return () => {
      active = false;
    };
  }, [refreshKey]);

  // =====================================
  // 새로고침
  // =====================================

  const handleRefresh = () => {
    if (isLoading) return;

    setRefreshKey((prev) => prev + 1);
  };

  const stats = dashboard?.stats;

  const activeMemberPercentage = stats
    ? calculatePercentage(stats.activeMemberCount, stats.totalMemberCount)
    : 0;

  const completedBatchCount = stats
    ? stats.successBatchCount + stats.failedBatchCount
    : 0;

  const batchSuccessRate = stats
    ? calculatePercentage(stats.successBatchCount, completedBatchCount)
    : 0;

  const publicDataStats = stats
    ? [
        {
          title: "매매 실거래가",
          count: stats.saleTradeCount,
        },
        {
          title: "전월세 실거래가",
          count: stats.rentTradeCount,
        },
        {
          title: "지역 통계",
          count: stats.regionStatsCount,
        },
      ]
    : [];

  const maxPublicDataCount = Math.max(
    1,
    ...publicDataStats.map((item) => item.count),
  );

  return (
    <section className="space-y-8">
      {/* =====================================
          페이지 제목
          ===================================== */}

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">관리자 대시보드</h1>

          <p className="mt-3 text-sm text-gray-500">
            전세안전 서비스의 전체 운영 현황을 확인합니다.
          </p>
        </div>

        <div className="flex flex-col items-end gap-2">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={handleRefresh}
            disabled={isLoading}
          >
            {isLoading && (
              <span className="loading loading-spinner loading-xs" />
            )}
            새로고침
          </button>

          {dashboard && (
            <p className="text-xs text-gray-400">
              최근 조회: {formatAdminDateTime(dashboard.generatedAt)}
            </p>
          )}
        </div>
      </div>

      {/* =====================================
          로딩 상태
          ===================================== */}

      {isLoading && !dashboard && (
        <div className="flex flex-col items-center justify-center gap-4 py-24">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="text-sm text-gray-500">
            서비스 운영 현황을 불러오는 중입니다.
          </p>
        </div>
      )}

      {/* =====================================
          오류 상태
          ===================================== */}

      {error && (
        <div
          role="alert"
          className="p-6 border border-red-200 rounded-xl bg-red-50"
        >
          <p className="text-sm font-medium text-red-700">{error}</p>

          {dashboard && (
            <p className="mt-2 text-xs text-red-600">
              아래 통계는 마지막으로 조회한 데이터입니다.
            </p>
          )}

          <button
            type="button"
            onClick={handleRefresh}
            disabled={isLoading}
            className="mt-4 btn btn-sm btn-outline"
          >
            다시 시도
          </button>
        </div>
      )}

      {/* =====================================
          대시보드 데이터
          ===================================== */}

      {dashboard && stats && (
        <>
          {/* 주요 서비스 통계 */}

          <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 xl:grid-cols-4">
            <AdminStatCard
              title="전체 가입 회원"
              value={stats.totalMemberCount}
              unit="명"
              description="탈퇴 회원 포함"
            />

            <AdminStatCard
              title="누적 저장 진단"
              value={stats.diagnosisCount}
              unit="건"
              description="회원이 저장한 진단 이력"
            />

            <AdminStatCard
              title="활성 게시글"
              value={stats.boardCount}
              unit="개"
              description="삭제되지 않은 게시글"
            />

            <AdminStatCard
              title="활성 댓글"
              value={stats.commentCount}
              unit="개"
              description="현재 활성 게시글의 댓글"
            />
          </div>

          {/* 회원 및 커뮤니티 현황 */}

          <div className="grid grid-cols-1 gap-6 xl:grid-cols-2">
            {/* 회원 현황 */}

            <article className="p-6 bg-white border rounded-xl">
              <div className="flex items-center justify-between gap-3 mb-6">
                <h2 className="text-lg font-bold">회원 현황</h2>

                <Link
                  to="/admin/members"
                  className="text-sm text-primary hover:underline"
                >
                  회원 관리
                </Link>
              </div>

              <div className="space-y-4">
                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">활성 회원</span>

                  <strong>
                    {formatAdminNumber(stats.activeMemberCount)}명
                  </strong>
                </div>

                <progress
                  className="w-full progress progress-primary"
                  value={activeMemberPercentage}
                  max={100}
                  aria-label="활성 회원 비율"
                />

                <div className="flex justify-between text-sm">
                  <span className="text-gray-500">탈퇴 회원</span>

                  <strong>
                    {formatAdminNumber(stats.deletedMemberCount)}명
                  </strong>
                </div>

                <div className="flex justify-between pt-4 text-sm border-t">
                  <span className="text-gray-500">활성 관리자</span>

                  <strong className="text-primary">
                    {formatAdminNumber(stats.adminMemberCount)}명
                  </strong>
                </div>

                <p className="text-xs text-gray-400">
                  관리자는 활성 회원 수에 포함됩니다.
                </p>
              </div>
            </article>

            {/* 커뮤니티 및 체크리스트 현황 */}

            <article className="p-6 bg-white border rounded-xl">
              <h2 className="mb-6 text-lg font-bold">서비스 이용 현황</h2>

              <div className="space-y-5">
                {[
                  {
                    title: "활성 게시글",
                    count: stats.boardCount,
                    path: "/admin/boards",
                  },
                  {
                    title: "활성 댓글",
                    count: stats.commentCount,
                    path: "/admin/comments",
                  },
                  {
                    title: "누적 좋아요",
                    count: stats.likeCount,
                    path: null,
                  },
                  {
                    title: "활성 체크리스트 항목",
                    count: stats.checklistItemCount,
                    path: "/admin/checklists",
                  },
                ].map((item) => (
                  <div
                    key={item.title}
                    className="flex items-center justify-between gap-4 pb-3 border-b last:border-b-0"
                  >
                    {item.path ? (
                      <Link
                        to={item.path}
                        className="text-sm text-gray-600 hover:text-primary"
                      >
                        {item.title}
                      </Link>
                    ) : (
                      <span className="text-sm text-gray-600">
                        {item.title}
                      </span>
                    )}

                    <strong>{formatAdminNumber(item.count)}개</strong>
                  </div>
                ))}
              </div>
            </article>
          </div>

          {/* 공공데이터 수집 현황 */}

          <article className="p-6 bg-white border rounded-xl">
            <h2 className="mb-2 text-lg font-bold">공공데이터 수집 현황</h2>

            <p className="mb-6 text-sm text-gray-400">
              현재 데이터베이스에 저장된 데이터 건수입니다.
            </p>

            <div className="space-y-6">
              {publicDataStats.map((item) => (
                <div key={item.title}>
                  <div className="flex justify-between gap-3 mb-2 text-sm">
                    <span className="text-gray-600">{item.title}</span>

                    <strong>{formatAdminNumber(item.count)}건</strong>
                  </div>

                  <progress
                    className="w-full progress progress-primary"
                    value={item.count}
                    max={maxPublicDataCount}
                    aria-label={`${item.title} 저장 건수`}
                  />
                </div>
              ))}
            </div>

            <p className="mt-5 text-xs text-gray-400">
              막대 길이는 데이터 종류별 저장 건수의 상대적인 크기를 나타냅니다.
            </p>
          </article>

          {/* 배치 실행 현황 */}

          <article className="p-6 bg-white border rounded-xl">
            <div className="flex items-center justify-between gap-3 mb-6">
              <h2 className="text-lg font-bold">누적 배치 실행 현황</h2>

              <Link
                to="/admin/batch-jobs"
                className="text-sm text-primary hover:underline"
              >
                배치 관리
              </Link>
            </div>

            <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
              {[
                {
                  title: "전체 실행",
                  count: stats.totalBatchCount,
                  color: "text-gray-800",
                },
                {
                  title: "성공",
                  count: stats.successBatchCount,
                  color: "text-green-600",
                },
                {
                  title: "실패",
                  count: stats.failedBatchCount,
                  color: "text-red-600",
                },
                {
                  title: "실행 중",
                  count: stats.runningBatchCount,
                  color: "text-primary",
                },
              ].map((item) => (
                <div
                  key={item.title}
                  className="p-5 text-center border rounded-lg"
                >
                  <p className="text-sm text-gray-500">{item.title}</p>

                  <p className={`mt-3 text-2xl font-bold ${item.color}`}>
                    {formatAdminNumber(item.count)}
                  </p>
                </div>
              ))}
            </div>

            <div className="pt-6 mt-6 border-t">
              <div className="flex justify-between mb-3 text-sm">
                <span className="text-gray-500">완료된 배치 성공률</span>

                <strong className="text-green-600">
                  {completedBatchCount > 0
                    ? `${batchSuccessRate.toFixed(1)}%`
                    : "-"}
                </strong>
              </div>

              <progress
                className="w-full progress progress-success"
                value={batchSuccessRate}
                max={100}
                aria-label="완료된 배치 성공률"
              />

              <p className="mt-3 text-xs text-gray-400">
                성공률은 성공 및 실패한 배치만을 기준으로 계산합니다. 재실행
                이전의 실패 이력도 누적 통계에 포함됩니다.
              </p>
            </div>
          </article>

          {/* 최근 배치 실행 이력 */}

          <article className="p-6 bg-white border rounded-xl">
            <div className="flex items-center justify-between gap-3 mb-6">
              <h2 className="text-lg font-bold">최근 배치 실행 이력</h2>

              <Link
                to="/admin/batch-jobs"
                className="text-sm text-primary hover:underline"
              >
                전체 보기
              </Link>
            </div>

            <AdminBatchTable jobs={dashboard.recentBatchJobs} />
          </article>
        </>
      )}
    </section>
  );
}

export default AdminDashboardPage;
