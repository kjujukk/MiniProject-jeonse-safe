import { Link, NavLink, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

const menus = [
  { name: "홈", path: "/" },
  { name: "전세 안전 진단", path: "/diagnosis" },
  { name: "지역별 시세", path: "/region-stats" },
  { name: "체크리스트", path: "/checklist" },
  { name: "커뮤니티", path: "/board" },
  { name: "서비스 소개", path: "/about" },
];

function Header() {
  const navigate = useNavigate();

  const { member, isAuthenticated, isAdmin, logout } = useAuth();

  // 로그아웃 처리
  const handleLogout = async () => {
    await logout();

    navigate("/", { replace: true });
  };

  return (
    <header className="bg-white border-b">
      <div className="px-6 mx-auto max-w-7xl">
        <div className="flex flex-wrap items-center justify-between gap-4 py-5">
          {/* 서비스 로고 */}

          <Link to="/" className="text-2xl font-bold text-blue-700">
            전세안전
          </Link>

          {/* 회원 메뉴 */}

          <div className="flex flex-wrap items-center gap-3">
            {isAuthenticated ? (
              <>
                <span className="mr-2 text-sm text-gray-600">
                  <strong className="text-gray-800">{member?.nickname}</strong>
                  님
                </span>

                {isAdmin && (
                  <>
                    <Link
                      to="/admin"
                      className="text-sm font-medium text-primary hover:underline"
                    >
                      관리자 페이지
                    </Link>

                    <span className="text-gray-300" aria-hidden="true">
                      |
                    </span>
                  </>
                )}

                <Link
                  to="/mypage"
                  className="text-sm font-medium text-gray-600 hover:text-primary"
                >
                  마이페이지
                </Link>

                <span className="text-gray-300" aria-hidden="true">
                  |
                </span>

                <button
                  type="button"
                  onClick={handleLogout}
                  className="text-sm font-medium text-gray-600 hover:text-primary"
                >
                  로그아웃
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-ghost btn-sm">
                  로그인
                </Link>

                <Link to="/signup" className="btn btn-primary btn-sm">
                  회원가입
                </Link>
              </>
            )}
          </div>
        </div>

        {/* 주 메뉴 */}

        <nav aria-label="주 메뉴">
          <ul className="flex flex-wrap gap-6">
            {menus.map((menu) => (
              <li key={menu.path}>
                <NavLink
                  to={menu.path}
                  end={menu.path === "/"}
                  className={({ isActive }) =>
                    `block border-b-2 py-3 ${
                      isActive
                        ? "border-blue-600 font-bold text-blue-600"
                        : "border-transparent text-gray-600 hover:text-blue-600"
                    }`
                  }
                >
                  {menu.name}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
      </div>
    </header>
  );
}

export default Header;
