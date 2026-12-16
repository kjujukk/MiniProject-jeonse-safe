import { Routes, Route, Link } from "react-router-dom";

// =====================================
// 레이아웃 및 접근 제어
// =====================================

import MainLayout from "./components/layout/MainLayout";
import AdminLayout from "./components/layout/AdminLayout";

import ProtectedRoute from "./components/common/ProtectedRoute";
import AdminRoute from "./components/common/AdminRoute";

// =====================================
// 일반 서비스 페이지
// =====================================

import HomePage from "./page/home/HomePage";
import DiagnosisPage from "./page/diagnosis/DiagnosisPage";
import ChecklistPage from "./page/checklist/ChecklistPage";
import AboutPage from "./page/about/AboutPage";
import RegionStatsPage from "./page/regionStats/RegionStatsPage";

// =====================================
// 회원 페이지
// =====================================

import LoginPage from "./page/member/LoginPage";
import SignupPage from "./page/member/SignupPage";

// =====================================
// 커뮤니티 페이지
// =====================================

import BoardPage from "./page/board/BoardPage";
import BoardDetailPage from "./page/board/BoardDetailPage";
import BoardWritePage from "./page/board/BoardWritePage";
import BoardEditPage from "./page/board/BoardEditPage";

// =====================================
// 마이페이지
// =====================================

import MyPage from "./page/mypage/MyPage";
import DiagnosisHistoryPage from "./page/mypage/DiagnosisHistoryPage";
import DiagnosisHistoryDetailPage from "./page/mypage/DiagnosisHistoryDetailPage";
import MyCommunityPage from "./page/mypage/MyCommunityPage";
import MemberManagePage from "./page/mypage/MemberManagePage";

// =====================================
// 관리자 페이지
// =====================================

import AdminDashboardPage from "./page/admin/AdminDashboardPage";
import AdminMemberPage from "./page/admin/AdminMemberPage";
import AdminBoardPage from "./page/admin/AdminBoardPage";
import AdminCommentPage from "./page/admin/AdminCommentPage";
import AdminChecklistPage from "./page/admin/AdminChecklistPage";
import AdminDataStatusPage from "./page/admin/AdminDataStatusPage";
import AdminBatchJobsPage from "./page/admin/AdminBatchJobsPage";

function App() {
  return (
    <Routes>
      {/* =====================================
          일반 서비스 레이아웃
          ===================================== */}

      <Route element={<MainLayout />}>
        {/* 비회원 접근 가능 페이지 */}

        <Route index element={<HomePage />} />

        <Route path="/diagnosis" element={<DiagnosisPage />} />

        <Route path="/checklist" element={<ChecklistPage />} />

        <Route path="/board" element={<BoardPage />} />

        <Route path="/board/:boardId" element={<BoardDetailPage />} />

        <Route path="/about" element={<AboutPage />} />

        <Route path="/login" element={<LoginPage />} />

        <Route path="/signup" element={<SignupPage />} />

        <Route path="/region-stats" element={<RegionStatsPage />} />

        {/* 로그인 회원 전용 페이지 */}

        <Route element={<ProtectedRoute />}>
          <Route path="/board/write" element={<BoardWritePage />} />

          <Route path="/board/:boardId/edit" element={<BoardEditPage />} />

          <Route path="/mypage" element={<MyPage />} />

          <Route path="/mypage/diagnoses" element={<DiagnosisHistoryPage />} />

          <Route
            path="/mypage/diagnoses/:diagnosisId"
            element={<DiagnosisHistoryDetailPage />}
          />

          <Route path="/mypage/community" element={<MyCommunityPage />} />

          <Route path="/mypage/settings" element={<MemberManagePage />} />
        </Route>

        {/* 존재하지 않는 페이지 */}

        <Route
          path="*"
          element={
            <section className="py-24 text-center">
              <h1 className="mb-4 text-4xl font-bold">404</h1>

              <p className="mb-6">존재하지 않는 페이지입니다.</p>

              <Link to="/" className="btn btn-primary">
                홈으로 돌아가기
              </Link>
            </section>
          }
        />
      </Route>

      {/* =====================================
          관리자 전용 레이아웃
          ===================================== */}

      <Route element={<AdminRoute />}>
        <Route path="/admin" element={<AdminLayout />}>
          {/* 관리자 대시보드 */}

          <Route index element={<AdminDashboardPage />} />

          {/* 회원 관리 */}

          <Route path="members" element={<AdminMemberPage />} />

          {/* 게시글 관리 */}

          <Route path="boards" element={<AdminBoardPage />} />

          {/* 댓글 관리 */}

          <Route path="comments" element={<AdminCommentPage />} />

          {/* 체크리스트 관리 */}

          <Route path="checklists" element={<AdminChecklistPage />} />

          {/* 배치 관리 */}

          <Route path="data-status" element={<AdminDataStatusPage />} />

          <Route path="batch-jobs" element={<AdminBatchJobsPage />} />

          {/* 관리자 페이지 404 */}

          <Route
            path="*"
            element={
              <section className="py-24 text-center">
                <h1 className="mb-4 text-3xl font-bold">404</h1>

                <p className="mb-6">존재하지 않는 관리자 페이지입니다.</p>

                <Link to="/admin" className="btn btn-primary">
                  대시보드 돌아가기
                </Link>
              </section>
            }
          />
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
