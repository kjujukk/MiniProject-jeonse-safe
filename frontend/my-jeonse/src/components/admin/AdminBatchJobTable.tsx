import type { AdminBatchJob } from "../../types/admin";

import {
  ADMIN_BATCH_JOB_LABELS,
  ADMIN_BATCH_STATUS_LABELS,
  ADMIN_BATCH_STATUS_STYLES,
  formatAdminNumber,
  formatAdminDateTime,
  formatAdminYearMonth,
} from "../../utils/adminUtil";

interface Props {
  jobs: AdminBatchJob[];
  retryingJobId: number | null;
  disabled: boolean;
  onDetail: (jobId: number) => void;
  onRetry: (job: AdminBatchJob) => void;
}

function AdminBatchJobTable({
  jobs,
  retryingJobId,
  disabled,
  onDetail,
  onRetry,
}: Props) {
  if (jobs.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="font-medium text-gray-600">
          조회된 배치 작업이 없습니다.
        </p>

        <p className="mt-2 text-xs text-gray-400">검색 조건을 변경해 주세요.</p>
      </div>
    );
  }

  return (
    <div className="admin-table-wrapper">
      <table className="table admin-table">
        <thead>
          <tr className="text-gray-500 bg-gray-50">
            <th>ID</th>
            <th>작업 유형</th>
            <th>시군구</th>
            <th>대상 연월</th>
            <th>상태</th>
            <th>수집</th>
            <th>저장</th>
            <th>실패</th>
            <th>재시도</th>
            <th>시작 일시</th>
            <th className="admin-action-cell">관리</th>
          </tr>
        </thead>

        <tbody>
          {jobs.map((job) => (
            <tr key={job.batchJobLogId} className="hover:bg-gray-50">
              <td className="text-gray-500">{job.batchJobLogId}</td>

              <td className="font-medium whitespace-nowrap">
                {ADMIN_BATCH_JOB_LABELS[job.jobName] ?? job.jobName}
              </td>

              <td>{job.sggCd ?? "-"}</td>

              <td className="whitespace-nowrap">
                {formatAdminYearMonth(job.targetYm)}
              </td>

              <td>
                <span
                  className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                    ADMIN_BATCH_STATUS_STYLES[job.status]
                  }`}
                >
                  {ADMIN_BATCH_STATUS_LABELS[job.status] ?? job.status}
                </span>
              </td>

              <td>{formatAdminNumber(job.fetchedCount)}</td>

              <td>{formatAdminNumber(job.savedCount)}</td>

              <td className={job.failedCount > 0 ? "text-red-600" : ""}>
                {formatAdminNumber(job.failedCount)}
              </td>

              <td>{job.retryCount}회</td>

              <td className="text-xs text-gray-500 whitespace-nowrap">
                {formatAdminDateTime(job.startedAt)}
              </td>

              <td className="admin-action-cell">
                <div className="admin-table-actions admin-batch-actions">
                  <button
                    type="button"
                    className="btn btn-outline btn-xs"
                    disabled={disabled}
                    onClick={() => onDetail(job.batchJobLogId)}
                  >
                    상세보기
                  </button>

                  {job.status === "FAILED" && (
                    <button
                      type="button"
                      className="btn btn-outline btn-primary btn-xs"
                      disabled={disabled || job.retryCount >= 3}
                      onClick={() => onRetry(job)}
                    >
                      {retryingJobId === job.batchJobLogId
                        ? "실행 중"
                        : job.retryCount >= 3
                          ? "횟수 초과"
                          : "재시도"}
                    </button>
                  )}
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default AdminBatchJobTable;
