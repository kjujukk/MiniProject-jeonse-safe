import { Navigate, Outlet, useLocation } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

function AdminRoute() {
  const { isAuthenticated, isAdmin, isLoading } = useAuth();

  const location = useLocation();

  // 인증 정보 확인 중
  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-screen">
        <span className="loading loading-spinner loading-lg text-primary" />
      </div>
    );
  }

  // 비회원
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

  // 일반 회원
  if (!isAdmin) {
    return <Navigate to="/" replace />;
  }

  // 관리자
  return <Outlet />;
}

export default AdminRoute;
