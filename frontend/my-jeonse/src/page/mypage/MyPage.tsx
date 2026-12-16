import { Link } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import MyChecklistSummary from "../../components/mypage/MyChecklistSummary";

import MyCommunitySummary from "./MyCommunitySummary";

// =====================================
// 마이페이지
// =====================================

function MyPage() {
  const { member } = useAuth();

  if (!member) {
    return null;
  }

  return (
    <section className="max-w-4xl px-6 py-12 mx-auto">
      {/* 페이지 제목 */}
      <header className="mb-8">
        <h1 className="mb-3 text-3xl font-bold">마이페이지</h1>

        <p className="text-gray-500">
          회원 정보와 서비스 이용 내역을 확인합니다.
        </p>
      </header>

      {/* 회원 정보 */}
      <section className="p-6 mb-6 bg-white border rounded-xl">
        <h2 className="mb-6 text-xl font-bold">내 회원 정보</h2>

        <dl className="space-y-5">
          <div>
            <dt className="text-sm text-gray-500">이메일</dt>

            <dd className="mt-1 font-medium">{member.email}</dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">닉네임</dt>

            <dd className="mt-1 font-medium">{member.nickname}</dd>
          </div>

          <div>
            <dt className="text-sm text-gray-500">회원 유형</dt>

            <dd className="mt-1">
              {member.role === "ADMIN" ? "관리자" : "일반 회원"}
            </dd>
          </div>

          <div className="flex justify-end mt-5">
            <Link
              to="/mypage/settings"
              className="btn btn-outline btn-primary btn-sm"
            >
              회원정보 관리
            </Link>
          </div>
        </dl>
      </section>

      {/* 진단 이력 */}
      <section className="p-6 mb-6 bg-white border rounded-xl">
        <h2 className="mb-3 text-xl font-bold">전세 안전 진단 이력</h2>

        <p className="mb-4 text-sm text-gray-500">
          저장한 전세 안전 진단 결과와 항목별 위험도를 다시 확인할 수 있습니다.
        </p>

        <div className="flex flex-wrap gap-3">
          <Link to="/mypage/diagnoses" className="btn btn-primary btn-sm">
            나의 진단 이력 보기
          </Link>

          <Link to="/diagnosis" className="btn btn-outline btn-sm">
            전세 안전 진단하기
          </Link>
        </div>
      </section>

      {/* 체크리스트 진행 현황 */}
      <MyChecklistSummary />

      {/* 나의 커뮤니티 활동 */}
      <MyCommunitySummary />
    </section>
  );
}

export default MyPage;
