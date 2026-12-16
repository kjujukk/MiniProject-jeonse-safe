import type { AdminMember } from "../../types/admin";

import {
  MEMBER_ROLE_LABELS,
  MEMBER_ROLE_STYLES,
  MEMBER_PROVIDER_LABELS,
  MEMBER_STATUS_LABELS,
  MEMBER_STATUS_STYLES,
  formatAdminDateTime,
} from "../../utils/adminUtil";

interface Props {
  members: AdminMember[];
}

function AdminMemberTable({ members }: Props) {
  if (members.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="font-medium text-gray-600">조회된 회원이 없습니다.</p>

        <p className="mt-2 text-sm text-gray-400">
          검색 조건을 변경한 후 다시 조회해 주세요.
        </p>
      </div>
    );
  }

  return (
    <div className="admin-table-wrapper">
      <table className="table admin-table">
        <thead>
          <tr className="text-gray-500 bg-gray-50">
            <th>회원 ID</th>
            <th>회원 정보</th>
            <th>권한</th>
            <th>가입 방식</th>
            <th>회원 상태</th>
            <th>가입 일시</th>
            <th>수정 일시</th>
          </tr>
        </thead>

        <tbody>
          {members.map((member) => {
            const status = member.isDeleted ? "DELETED" : "ACTIVE";

            return (
              <tr key={member.memberId} className="hover:bg-gray-50">
                <td className="text-gray-500">{member.memberId}</td>

                <td className="min-w-48">
                  <p className="font-medium text-gray-800">{member.nickname}</p>

                  <p className="mt-1 text-xs text-gray-500 break-all">
                    {member.email}
                  </p>
                </td>

                <td>
                  <span
                    className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                      MEMBER_ROLE_STYLES[member.role] ??
                      "bg-gray-100 text-gray-600"
                    }`}
                  >
                    {MEMBER_ROLE_LABELS[member.role] ?? member.role}
                  </span>
                </td>

                <td className="text-sm whitespace-nowrap">
                  {MEMBER_PROVIDER_LABELS[member.provider] ?? member.provider}
                </td>

                <td>
                  <span
                    className={`inline-flex px-3 py-1 text-xs font-medium rounded-full whitespace-nowrap ${
                      MEMBER_STATUS_STYLES[status]
                    }`}
                  >
                    {MEMBER_STATUS_LABELS[status]}
                  </span>
                </td>

                <td className="text-xs text-gray-500 whitespace-nowrap">
                  {formatAdminDateTime(member.createdAt)}
                </td>

                <td className="text-xs text-gray-500 whitespace-nowrap">
                  {formatAdminDateTime(member.updatedAt)}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}

export default AdminMemberTable;
