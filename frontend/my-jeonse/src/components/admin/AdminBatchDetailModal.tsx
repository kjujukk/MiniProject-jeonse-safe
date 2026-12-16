import { useEffect, useRef, useState } from "react";

import { getAdminBatchJobDetail } from "../../api/adminApi";

import type { AdminBatchJob } from "../../types/admin";

import {
  ADMIN_BATCH_JOB_LABELS,
  ADMIN_BATCH_STATUS_LABELS,
  ADMIN_BATCH_STATUS_STYLES,
  formatAdminDateTime,
  formatAdminNumber,
  formatAdminYearMonth,
  formatBatchDuration,
} from "../../utils/adminUtil";

import { getApiErrorMessage } from "../../utils/apiError";

interface Props {
  jobId: number;

  onClose: () => void;
}

function AdminBatchDetailModal({ jobId, onClose }: Props) {
  const dialogRef = useRef<HTMLDialogElement>(null);

  const [job, setJob] = useState<AdminBatchJob | null>(null);

  const [isLoading, setIsLoading] = useState(true);

  const [error, setError] = useState("");

  // =====================================
  // 모달 열기
  // =====================================

  useEffect(() => {
    const dialog = dialogRef.current;

    if (dialog && !dialog.open) {
      dialog.showModal();
    }

    return () => {
      if (dialog?.open) {
        dialog.close();
      }
    };
  }, []);

  // =====================================
  // 배치 상세 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadDetail = async () => {
      setIsLoading(true);

      setError("");

      try {
        const result = await getAdminBatchJobDetail(jobId);

        if (!active) return;

        setJob(result);
      } catch (error) {
        if (!active) return;

        setError(
          getApiErrorMessage(error, "배치 상세 정보를 조회하지 못했습니다."),
        );
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    };

    void loadDetail();

    return () => {
      active = false;
    };
  }, [jobId]);

  const detailItems = job
    ? [
        {
          label: "배치 ID",
          value: job.batchJobLogId,
        },
        {
          label: "작업 유형",
          value: ADMIN_BATCH_JOB_LABELS[job.jobName] ?? job.jobName,
        },
        {
          label: "시군구 코드",
          value: job.sggCd ?? "-",
        },
        {
          label: "대상 연월",
          value: formatAdminYearMonth(job.targetYm),
        },
        {
          label: "전체 건수",
          value:
            job.totalCount == null ? "-" : formatAdminNumber(job.totalCount),
        },
        {
          label: "수집 건수",
          value: formatAdminNumber(job.fetchedCount),
        },
        {
          label: "저장 건수",
          value: formatAdminNumber(job.savedCount),
        },
        {
          label: "실패 건수",
          value: formatAdminNumber(job.failedCount),
        },
        {
          label: "재시도 횟수",
          value: `${job.retryCount}회`,
        },
        {
          label: "소요 시간",
          value: formatBatchDuration(job.startedAt, job.finishedAt),
        },
        {
          label: "시작 일시",
          value: formatAdminDateTime(job.startedAt),
        },
        {
          label: "종료 일시",
          value: job.finishedAt ? formatAdminDateTime(job.finishedAt) : "-",
        },
      ]
    : [];

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="batchDetailTitle"
      onCancel={(event) => {
        event.preventDefault();

        onClose();
      }}
    >
      <div className="w-11/12 max-w-2xl modal-box">
        <div className="flex items-center justify-between gap-4">
          <h2 id="batchDetailTitle" className="text-xl font-bold">
            배치 실행 상세
          </h2>

          <button
            type="button"
            className="btn btn-ghost btn-circle btn-sm"
            onClick={onClose}
            aria-label="닫기"
          >
            ✕
          </button>
        </div>

        <div className="divider" />

        {isLoading && (
          <div className="flex justify-center py-20">
            <span className="loading loading-spinner loading-lg text-primary" />
          </div>
        )}

        {error && (
          <div className="p-4 text-sm text-red-700 rounded-lg bg-red-50">
            {error}
          </div>
        )}

        {!isLoading && !error && job && (
          <>
            <div className="flex items-center gap-3 mb-6">
              <span className="text-sm text-gray-500">실행 상태</span>

              <span
                className={`px-3 py-1 text-xs font-medium rounded-full ${
                  ADMIN_BATCH_STATUS_STYLES[job.status]
                }`}
              >
                {ADMIN_BATCH_STATUS_LABELS[job.status]}
              </span>
            </div>

            <dl className="grid grid-cols-1 gap-5 sm:grid-cols-2">
              {detailItems.map((item) => (
                <div key={item.label} className="p-4 rounded-lg bg-gray-50">
                  <dt className="text-xs text-gray-500">{item.label}</dt>

                  <dd className="mt-2 text-sm font-medium break-all">
                    {item.value}
                  </dd>
                </div>
              ))}
            </dl>

            <div className="mt-6">
              <h3 className="mb-3 text-sm font-bold">오류 메시지</h3>

              <div
                className={`p-4 text-sm leading-6 whitespace-pre-wrap break-all rounded-lg ${
                  job.errorMessage
                    ? "bg-red-50 text-red-700"
                    : "bg-gray-50 text-gray-500"
                }`}
              >
                {job.errorMessage || "기록된 오류가 없습니다."}
              </div>
            </div>
          </>
        )}

        <div className="modal-action">
          <button type="button" className="btn btn-outline" onClick={onClose}>
            닫기
          </button>
        </div>
      </div>

      <form
        method="dialog"
        className="modal-backdrop"
        onSubmit={(event) => {
          event.preventDefault();

          onClose();
        }}
      >
        <button type="submit">닫기</button>
      </form>
    </dialog>
  );
}

export default AdminBatchDetailModal;
