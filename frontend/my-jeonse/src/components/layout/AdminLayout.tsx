import { Outlet } from "react-router-dom";

import AdminHeader from "./AdminHeader";
import AdminSidebar from "./AdminSidebar";

function AdminLayout() {
  return (
    <div className="flex flex-col min-h-screen bg-gray-50">
      {/* 관리자 상단 헤더 */}

      <AdminHeader />

      {/* 관리자 메뉴 및 콘텐츠 */}

      <div className="flex flex-col flex-1 lg:flex-row">
        <AdminSidebar />

        <main className="flex-1 min-w-0 p-6 lg:p-10">
          <Outlet />
        </main>
      </div>

      {/* 관리자 하단 영역 */}

      <footer className="px-6 py-4 text-xs text-center text-gray-400 bg-white border-t">
        전세안전 관리자 시스템
      </footer>
    </div>
  );
}

export default AdminLayout;
