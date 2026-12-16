import { useEffect, useRef, useState } from "react";

import type { FormEvent } from "react";

import { Link } from "react-router-dom";

import { getAdminBatchJobs, retryAdminBatchJob } from "../../api/adminApi";

import type {
  AdminBatchJob,
  AdminBatchJobName,
  AdminBatchStatus,
  AdminBatchSearch,
} from "../../types/admin";

import type { PageResponse } from "../../types/api";

import {
  ADMIN_BATCH_JOB_LABELS,
  ADMIN_BATCH_STATUS_LABELS,
  formatAdminNumber,
} from "../../utils/adminUtil";

import { getApiErrorMessage } from "../../utils/apiError";

import AdminBatchJobTable from "../../components/admin/AdminBatchJobTable";

import AdminBatchDetailModal from "../../components/admin/AdminBatchDetailModal";

const PAGE_SIZE = 10;

const JOB_NAMES = Object.keys(ADMIN_BATCH_JOB_LABELS) as AdminBatchJobName[];

const STATUSES = Object.keys(ADMIN_BATCH_STATUS_LABELS) as AdminBatchStatus[];

function AdminBatchJobsPage() {
  // =====================================
  // 배치 목록 상태
  // =====================================

  const [result, setResult] = useState<PageResponse<AdminBatchJob> | null>(
    null,
  );

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  const [message, setMessage] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 검색 조건
  // =====================================

  const [jobName, setJobName] = useState<AdminBatchJobName | "ALL">("ALL");

  const [status, setStatus] = useState<AdminBatchStatus | "ALL">("ALL");

  const [sggCd, setSggCd] = useState("");

  const [targetYm, setTargetYm] = useState("");

  const [search, setSearch] = useState<AdminBatchSearch>({
    page: 0,
    size: PAGE_SIZE,
  });

  // =====================================
  // 상세 및 재시도 상태
  // =====================================

  const [detailJobId, setDetailJobId] = useState<number | null>(null);

  const [retryingJobId, setRetryingJobId] = useState<number | null>(null);

  const retryRef = useRef(false);

  const mountedRef = useRef(false);

  const isBusy = isLoading || retryingJobId !== null;

  // =====================================
  // 마운트 상태
  // =====================================

  useEffect(() => {
    mountedRef.current = true;

    return () => {
      mountedRef.current = false;
    };
  }, []);

  // =====================================
  // 배치 목록 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadJobs = async () => {
      setIsLoading(true);

      setError("");

      try {
        const data = await getAdminBatchJobs(search);

        if (!active) return;

        setResult(data);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "배치 실행 목록을 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadJobs();

    return () => {
      active = false;
    };
  }, [search, refreshKey]);

  // =====================================
  // 검색
  // =====================================

  const handleSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (isBusy) return;

    setError("");

    setMessage("");

    if (sggCd.trim() && !/^\d{5}$/.test(sggCd.trim())) {
      setError("시군구 코드는 5자리 숫자로 입력해 주세요.");

      return;
    }

    const normalizedYm = targetYm.replace("-", "");

    if (normalizedYm && !/^\d{4}(0[1-9]|1[0-2])$/.test(normalizedYm)) {
      setError("올바른 대상 연월을 입력해 주세요.");

      return;
    }

    setSearch({
      jobName: jobName === "ALL" ? undefined : jobName,

      status: status === "ALL" ? undefined : status,

      sggCd: sggCd.trim() || undefined,

      targetYm: normalizedYm || undefined,

      page: 0,

      size: PAGE_SIZE,
    });
  };

  // =====================================
  // 검색 초기화
  // =====================================

  const handleReset = () => {
    if (isBusy) return;

    setJobName("ALL");

    setStatus("ALL");

    setSggCd("");

    setTargetYm("");

    setMessage("");

    setSearch({
      page: 0,

      size: PAGE_SIZE,
    });
  };

  // =====================================
  // 페이지 이동
  // =====================================

  const handlePageChange = (nextPage: number) => {
    if (isBusy || !result || nextPage < 0 || nextPage >= result.totalPages) {
      return;
    }

    setSearch((prev) => ({
      ...prev,

      page: nextPage,
    }));
  };

  // =====================================
  // 실패 배치 재실행
  // =====================================

  const handleRetry = async (job: AdminBatchJob) => {
    if (
      isBusy ||
      retryRef.current ||
      job.status !== "FAILED" ||
      job.retryCount >= 3
    ) {
      return;
    }

    const confirmed = window.confirm(
      `배치 작업 #${job.batchJobLogId}을 재실행하시겠습니까?\n\n` +
        `작업: ${ADMIN_BATCH_JOB_LABELS[job.jobName]}\n` +
        `대상 지역: ${job.sggCd ?? "-"}\n` +
        `대상 연월: ${job.targetYm ?? "-"}\n\n` +
        "외부 API 호출로 인해 시간이 소요될 수 있습니다.",
    );

    if (!confirmed) return;

    retryRef.current = true;

    setRetryingJobId(job.batchJobLogId);

    setError("");

    setMessage("");

    try {
      await retryAdminBatchJob(job.batchJobLogId);

      if (!mountedRef.current) return;

      setMessage(
        "배치 재실행이 완료되었습니다. 새로운 실행 기록을 확인해 주세요.",
      );
    } catch (error) {
      if (!mountedRef.current) return;

      setError(getApiErrorMessage(error, "배치 작업을 재실행하지 못했습니다."));
    } finally {
      retryRef.current = false;

      if (mountedRef.current) {
        setRetryingJobId(null);

        // 성공 또는 실패와 관계없이
        // 새로운 실행 기록을 확인할 수 있도록 조회

        setJobName("ALL");

        setStatus("ALL");

        setSggCd(job.sggCd ?? "");

        setTargetYm(
          job.targetYm
            ? `${job.targetYm.slice(0, 4)}-${job.targetYm.slice(4, 6)}`
            : "",
        );

        setSearch({
          sggCd: job.sggCd ?? undefined,

          targetYm: job.targetYm ?? undefined,

          page: 0,

          size: PAGE_SIZE,
        });
      }
    }
  };

  const currentPage = result?.page ?? 0;

  const totalPages = result?.totalPages ?? 0;

  return (
    <section className="w-full max-w-full min-w-0 space-y-8">
      {/* 페이지 제목 */}

      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold">배치 작업 관리</h1>

          <p className="mt-3 text-sm text-gray-500">
            데이터 수집 및 통계 계산 작업의 실행 이력을 관리합니다.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <Link to="/admin/data-status" className="btn btn-outline btn-sm">
            데이터 현황
          </Link>

          <button
            type="button"
            className="btn btn-primary btn-sm"
            disabled={isBusy}
            onClick={() => setRefreshKey((prev) => prev + 1)}
          >
            새로고침
          </button>
        </div>
      </div>

      {/* 검색 영역 */}

      <form onSubmit={handleSearch} className="p-6 bg-white border rounded-xl">
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          <div>
            <label
              htmlFor="batchJobName"
              className="block mb-2 text-sm font-medium"
            >
              작업 유형
            </label>

            <select
              id="batchJobName"
              value={jobName}
              disabled={isBusy}
              onChange={(event) =>
                setJobName(event.target.value as AdminBatchJobName | "ALL")
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 작업 유형</option>

              {JOB_NAMES.map((name) => (
                <option key={name} value={name}>
                  {ADMIN_BATCH_JOB_LABELS[name]}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="batchStatus"
              className="block mb-2 text-sm font-medium"
            >
              실행 상태
            </label>

            <select
              id="batchStatus"
              value={status}
              disabled={isBusy}
              onChange={(event) =>
                setStatus(event.target.value as AdminBatchStatus | "ALL")
              }
              className="w-full select select-bordered"
            >
              <option value="ALL">전체 실행 상태</option>

              {STATUSES.map((value) => (
                <option key={value} value={value}>
                  {ADMIN_BATCH_STATUS_LABELS[value]}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="batchSggCd"
              className="block mb-2 text-sm font-medium"
            >
              시군구 코드
            </label>

            <input
              id="batchSggCd"
              type="text"
              inputMode="numeric"
              maxLength={5}
              value={sggCd}
              disabled={isBusy}
              onChange={(event) => setSggCd(event.target.value)}
              placeholder="예: 26410"
              className="w-full input input-bordered"
            />
          </div>

          <div>
            <label
              htmlFor="batchTargetYm"
              className="block mb-2 text-sm font-medium"
            >
              대상 연월
            </label>

            <input
              id="batchTargetYm"
              type="month"
              value={targetYm}
              disabled={isBusy}
              onChange={(event) => setTargetYm(event.target.value)}
              className="w-full input input-bordered"
            />
          </div>
        </div>

        <div className="flex justify-end gap-2 mt-5">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            disabled={isBusy}
            onClick={handleReset}
          >
            초기화
          </button>

          <button
            type="submit"
            className="btn btn-primary btn-sm"
            disabled={isBusy}
          >
            검색
          </button>
        </div>
      </form>

      {/* 재시도 진행 상태 */}

      {retryingJobId !== null && (
        <div
          role="status"
          className="flex items-center gap-4 p-5 text-sm text-blue-700 border border-blue-200 rounded-xl bg-blue-50"
        >
          <span className="loading loading-spinner loading-sm" />

          <div>
            <p className="font-medium">배치 작업 #{retryingJobId} 재실행 중</p>

            <p className="mt-1 text-xs">
              외부 데이터 수집이 완료될 때까지 기다려 주세요.
            </p>
          </div>
        </div>
      )}

      {/* 성공 메시지 */}

      {message && (
        <div
          role="status"
          className="p-4 text-sm text-green-700 border border-green-200 rounded-xl bg-green-50"
        >
          {message}
        </div>
      )}

      {/* 오류 메시지 */}

      {error && (
        <div
          role="alert"
          className="p-4 text-sm text-red-700 border border-red-200 rounded-xl bg-red-50"
        >
          {error}
        </div>
      )}

      {/* 배치 목록 */}

      <article className="w-full max-w-full min-w-0 overflow-hidden bg-white border rounded-xl">
        <div className="flex flex-wrap items-center justify-between gap-4 p-6 border-b">
          <div>
            <h2 className="text-lg font-bold">배치 실행 이력</h2>

            <p className="mt-2 text-sm text-gray-500">
              검색 결과{" "}
              <strong className="text-primary">
                {result ? formatAdminNumber(result.totalElements) : "-"}
              </strong>
              건
            </p>
          </div>

          <span className="text-xs text-gray-400">최신 실행 순</span>
        </div>

        {isLoading ? (
          <div className="flex flex-col items-center justify-center gap-4 py-24">
            <span className="loading loading-spinner loading-lg text-primary" />

            <p className="text-sm text-gray-500">
              배치 실행 이력을 불러오는 중입니다.
            </p>
          </div>
        ) : (
          <AdminBatchJobTable
            jobs={result?.content ?? []}
            retryingJobId={retryingJobId}
            disabled={isBusy}
            onDetail={setDetailJobId}
            onRetry={handleRetry}
          />
        )}

        {/* 페이지네이션 */}

        {!isLoading && totalPages > 0 && (
          <div className="flex items-center justify-center gap-4 p-5 border-t">
            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={isBusy || currentPage === 0}
              onClick={() => handlePageChange(currentPage - 1)}
            >
              이전
            </button>

            <span className="text-sm text-gray-600">
              {currentPage + 1} / {totalPages}
            </span>

            <button
              type="button"
              className="btn btn-outline btn-sm"
              disabled={isBusy || currentPage >= totalPages - 1}
              onClick={() => handlePageChange(currentPage + 1)}
            >
              다음
            </button>
          </div>
        )}
      </article>

      {/* 상세 모달 */}

      {detailJobId !== null && (
        <AdminBatchDetailModal
          key={detailJobId}
          jobId={detailJobId}
          onClose={() => setDetailJobId(null)}
        />
      )}

      <article className="p-5 text-xs leading-6 text-gray-500 border bg-gray-50 rounded-xl">
        <h3 className="mb-2 text-sm font-bold text-gray-700">
          배치 재실행 안내
        </h3>

        <p>실패한 작업만 재실행할 수 있으며 최대 재시도 횟수는 3회입니다.</p>

        <p>
          동일한 대상의 후속 작업이 이미 실행된 경우 기존 배치 서비스의 정책에
          따라 재실행이 제한됩니다.
        </p>

        <p>
          실거래가 수집 작업을 개별 재실행한 경우 지역 통계가 자동으로 다시
          계산되지 않을 수 있습니다.
        </p>
      </article>
    </section>
  );
}

export default AdminBatchJobsPage;
