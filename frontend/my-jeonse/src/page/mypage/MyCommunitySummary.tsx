import { useEffect, useState } from "react";

import { Link } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { getMemberActivitySummary } from "../../api/memberActivityApi";

import type { MemberActivitySummary } from "../../types/memberActivity";

import { getApiErrorMessage } from "../../utils/apiError";

// =====================================
// 커뮤니티 활동 요약
// =====================================

function MyCommunitySummary() {
  const { member, isAuthenticated } = useAuth();

  const [summary, setSummary] = useState<MemberActivitySummary | null>(null);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // =====================================
  // 활동 요약 조회
  // =====================================

  useEffect(() => {
    if (!isAuthenticated) {
      setSummary(null);
      setLoading(false);
      return;
    }

    let active = true;

    setSummary(null);
    setLoading(true);
    setError("");

    const loadSummary = async () => {
      try {
        const result = await getMemberActivitySummary();

        if (active) {
          setSummary(result);
        }
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "활동 정보를 불러오지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadSummary();

    return () => {
      active = false;
    };
  }, [member?.memberId, isAuthenticated, refreshKey]);

  // =====================================
  // 활동 카드 데이터
  // =====================================

  const activities = [
    {
      title: "작성한 게시글",
      count: summary?.boardCount ?? 0,
      path: "/mypage/community?tab=boards",
      description: "내가 작성한 게시글 확인",
    },
    {
      title: "작성한 댓글",
      count: summary?.commentCount ?? 0,
      path: "/mypage/community?tab=comments",
      description: "댓글 및 대댓글 확인",
    },
    {
      title: "좋아요한 게시글",
      count: summary?.likeCount ?? 0,
      path: "/mypage/community?tab=likes",
      description: "관심 있는 게시글 확인",
    },
  ];

  if (!isAuthenticated) {
    return null;
  }

  return (
    <section className="mt-8">
      {/* 제목 */}
      <div className="mb-5">
        <h2 className="text-xl font-bold">나의 커뮤니티 활동</h2>

        <p className="mt-2 text-sm text-gray-500">
          작성한 게시글과 댓글, 좋아요한 게시글을 확인할 수 있습니다.
        </p>
      </div>

      {/* 로딩 */}
      {loading && (
        <div className="flex justify-center py-12">
          <span className="loading loading-spinner loading-md text-primary" />
        </div>
      )}

      {/* 오류 */}
      {!loading && error && (
        <div className="p-5 text-center bg-white border rounded-xl">
          <p className="mb-4 text-sm text-red-500">{error}</p>

          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => setRefreshKey((previous) => previous + 1)}
          >
            다시 불러오기
          </button>
        </div>
      )}

      {/* 활동 카드 */}
      {!loading && !error && summary && (
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          {activities.map((activity) => (
            <Link
              key={activity.path}
              to={activity.path}
              className="flex flex-col p-6 transition-colors bg-white border rounded-xl hover:border-primary hover:bg-blue-50"
            >
              <h3 className="font-semibold text-gray-700">{activity.title}</h3>

              <p className="my-4 text-3xl font-bold text-primary">
                {activity.count.toLocaleString("ko-KR")}

                <span className="ml-1 text-base font-normal">개</span>
              </p>

              <p className="mb-4 text-xs text-gray-500">
                {activity.description}
              </p>

              <span className="mt-auto text-sm font-medium text-primary">
                목록 보기 →
              </span>
            </Link>
          ))}
        </div>
      )}
    </section>
  );
}

export default MyCommunitySummary;
