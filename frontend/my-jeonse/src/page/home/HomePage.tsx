import { Link } from "react-router-dom";
import RecentBoardList from "../../components/home/RecentBoardList";

function HomePage() {
  return (
    <>
      <section className="px-6 py-24 text-center bg-blue-50">
        <p className="mb-4 font-medium text-blue-600">
          안전한 전세 계약의 시작
        </p>

        <h1 className="mb-6 text-4xl font-bold text-gray-900">
          내 전세보증금, 안전할까요?
        </h1>

        <p className="mb-8 text-gray-600">
          공공데이터를 활용하여 전세 계약의 위험도를 확인하세요.
        </p>

        <Link to="/diagnosis" className="text-white btn btn-primary">
          전세 안전 진단 시작하기
        </Link>
      </section>

      <section className="px-6 py-12 mx-auto max-w-7xl sm:px-10 lg:px-16">
        <h2 className="mb-8 text-2xl font-bold text-center">주요 서비스</h2>

        <div className="grid items-stretch grid-cols-1 gap-6 md:grid-cols-2">
          {/* 전세 안전 진단 */}

          <div className="flex flex-col h-full p-8 bg-white border rounded-xl">
            <h3 className="mb-3 text-xl font-bold">전세 안전 진단</h3>

            <p className="mb-5 leading-relaxed text-gray-600">
              실거래가와 건축물 정보를 활용하여 전세 계약의 위험도를 분석합니다.
            </p>

            <div className="mt-auto">
              <Link to="/diagnosis" className="btn btn-outline btn-primary">
                진단하기
              </Link>
            </div>
          </div>

          {/* 체크리스트 */}

          <div className="flex flex-col h-full p-8 bg-white border rounded-xl">
            <h3 className="mb-3 text-xl font-bold">체크리스트</h3>

            <p className="mb-5 leading-relaxed text-gray-600">
              전세 계약 전 반드시 확인해야 할 항목을 점검합니다.
            </p>

            <div className="mt-auto">
              <Link to="/checklist" className="btn btn-outline btn-primary">
                확인하기
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* 최근 커뮤니티 게시글 */}
      <RecentBoardList />
    </>
  );
}

export default HomePage;
