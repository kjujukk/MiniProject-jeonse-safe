import { NavLink } from "react-router-dom";

const ADMIN_MENUS = [
  {
    title: "대시보드",
    path: "/admin",
    end: true,
  },
  {
    title: "회원 관리",
    path: "/admin/members",
    end: false,
  },
  {
    title: "게시글 관리",
    path: "/admin/boards",
    end: false,
  },
  {
    title: "댓글 관리",
    path: "/admin/comments",
    end: false,
  },
  {
    title: "체크리스트 관리",
    path: "/admin/checklists",
    end: false,
  },
  {
    title: "배치 관리",
    path: "/admin/batch-jobs",
    end: false,
  },
];

function AdminSidebar() {
  return (
    <aside className="w-full p-5 bg-white border-b lg:w-64 lg:shrink-0 lg:border-b-0 lg:border-r">
      <h2 className="px-3 mb-5 text-xs font-semibold text-gray-400">
        관리자 메뉴
      </h2>

      <nav aria-label="관리자 메뉴">
        <ul className="grid grid-cols-2 gap-2 sm:grid-cols-3 lg:grid-cols-1">
          {ADMIN_MENUS.map((menu) => (
            <li key={menu.path}>
              <NavLink
                to={menu.path}
                end={menu.end}
                className={({ isActive }) =>
                  `
                    block px-4 py-3 text-sm font-medium
                    rounded-lg transition-colors
                    ${
                      isActive
                        ? "bg-blue-50 text-primary"
                        : "text-gray-600 hover:bg-gray-100"
                    }
                  `
                }
              >
                {menu.title}
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>
    </aside>
  );
}

export default AdminSidebar;
