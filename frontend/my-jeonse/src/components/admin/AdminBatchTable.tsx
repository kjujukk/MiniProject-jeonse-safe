import type { BatchJobLog } from "../../types/admin";

import {
  BATCH_JOB_LABELS,
  BATCH_STATUS_LABELS,
  BATCH_STATUS_STYLES,
  formatAdminNumber,
  formatAdminDateTime,
  formatTargetYm,
} from "../../utils/adminUtil";

interface Props {
  jobs: BatchJobLog[];
}

function AdminBatchTable({ jobs }: Props) {
  if (jobs.length === 0) {
    return (
      <div className="py-12 text-sm text-center text-gray-400">
        배치 실행 이력이 없습니다.
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="table w-full">
        <thead>
          <tr className="text-gray-500 bg-gray-50">
            <th>작업명</th>

            <th>지역 코드</th>

            <th>대상 년월</th>

            <th>실행 상태</th>

            <th className="text-right">저장 건수</th>

            <th className="text-right">실패 건수</th>

            <th>실행 시각</th>
          </tr>
        </thead>

        <tbody>
          {jobs.map((job) => (
            <tr key={job.batchJobLogId} className="hover:bg-gray-50">
              <td className="font-medium whitespace-nowrap">
                {BATCH_JOB_LABELS[job.jobName] ?? job.jobName}
              </td>

              <td>{job.sggCd}</td>

              <td className="whitespace-nowrap">
                {formatTargetYm(job.targetYm)}
              </td>

              <td>
                <span
                  className={`
                    inline-flex px-3 py-1
                    text-xs font-medium rounded-full
                    whitespace-nowrap
                    ${
                      BATCH_STATUS_STYLES[job.status] ??
                      "bg-gray-100 text-gray-600"
                    }
                  `}
                >
                  {BATCH_STATUS_LABELS[job.status] ?? job.status}
                </span>
              </td>

              <td className="text-right">
                {formatAdminNumber(job.savedCount)}
              </td>

              <td className="text-right">
                {formatAdminNumber(job.failedCount)}
              </td>

              <td className="text-xs text-gray-500 whitespace-nowrap">
                {formatAdminDateTime(job.startedAt)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default AdminBatchTable;
