import { Link, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

function AdminHeader() {
  const navigate = useNavigate();

  const { member, logout } = useAuth();

  const handleLogout = async () => {
    const confirmed = window.confirm("로그아웃하시겠습니까?");

    if (!confirmed) return;

    await logout();

    navigate("/", {
      replace: true,
    });
  };

  return (
    <header className="sticky top-0 z-30 bg-white border-b">
      <div className="flex flex-wrap items-center justify-between gap-4 px-6 py-4">
        {/* 관리자 로고 */}

        <Link to="/admin" className="text-xl font-bold text-primary">
          전세안전
          <span className="ml-2 text-sm font-medium text-gray-500">관리자</span>
        </Link>

        {/* 관리자 정보 */}

        <div className="flex flex-wrap items-center gap-4">
          <span className="hidden text-sm text-gray-600 sm:inline">
            {member?.nickname}님
          </span>

          <Link to="/" className="btn btn-outline btn-sm">
            서비스 홈
          </Link>

          <button
            type="button"
            onClick={handleLogout}
            className="btn btn-primary btn-sm"
          >
            로그아웃
          </button>
        </div>
      </div>
    </header>
  );
}

export default AdminHeader;
