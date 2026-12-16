import { Navigate, Outlet, useLocation } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

interface Props {
  adminOnly?: boolean;
}

function ProtectedRoute({ adminOnly = false }: Props) {
  const { isAuthenticated, isAdmin, isLoading } = useAuth();

  const location = useLocation();

  // 인증 처리 중
  if (isLoading) {
    return (
      <section className="py-24 text-center">
        <span className="loading loading-spinner loading-lg" />

        <p className="mt-4">인증 정보를 확인하고 있습니다.</p>
      </section>
    );
  }

  // 비회원 접근 차단
  if (!isAuthenticated) {
    return (
      <Navigate
        to="/login"
        replace
        state={{
          from: location.pathname + location.search,
        }}
      />
    );
  }

  // 관리자 전용 페이지 접근 제한
  if (adminOnly && !isAdmin) {
    return (
      <section className="py-24 text-center">
        <h1 className="mb-4 text-3xl font-bold">접근 권한이 없습니다.</h1>

        <p>관리자만 접근할 수 있는 페이지입니다.</p>
      </section>
    );
  }

  return <Outlet />;
}

export default ProtectedRoute;
