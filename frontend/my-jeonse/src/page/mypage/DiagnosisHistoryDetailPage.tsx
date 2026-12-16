import { useEffect, useState } from "react";

import { Link, useParams } from "react-router-dom";

import DiagnosisResult from "../../components/diagnosis/DiagnosisResult";

import { getDiagnosisDetail } from "../../api/diagnosisApi";

import { getApiErrorMessage } from "../../utils/apiError";

import type { DiagnosisHistoryDetail } from "../../types/diagnosis";

function DiagnosisHistoryDetailPage() {
  const { diagnosisId } = useParams();

  const id = Number(diagnosisId);

  const [detail, setDetail] = useState<DiagnosisHistoryDetail | null>(null);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  // =====================================
  // 상세 진단 결과 조회
  // =====================================

  useEffect(() => {
    let active = true;

    const loadDetail = async () => {
      setLoading(true);
      setError("");
      setDetail(null);

      if (!Number.isSafeInteger(id) || id <= 0) {
        setError("올바르지 않은 진단 ID입니다.");
        setLoading(false);
        return;
      }

      try {
        const response = await getDiagnosisDetail(id);

        if (active) {
          setDetail(response);
        }
      } catch (error) {
        if (active) {
          setError(
            getApiErrorMessage(error, "진단 상세 결과를 조회하지 못했습니다."),
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    void loadDetail();

    return () => {
      active = false;
    };
  }, [id]);

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="max-w-4xl px-6 py-12 mx-auto">
      <header className="mb-8">
        <Link to="/mypage/diagnoses" className="mb-4 btn btn-ghost btn-sm">
          ← 진단 이력 목록
        </Link>

        <h1 className="mb-3 text-3xl font-bold">저장된 진단 결과</h1>

        <p className="text-gray-500">진단 당시의 전세 안전 진단 결과입니다.</p>
      </header>

      {/* 조회 중 */}

      {loading && (
        <div className="py-16 text-center" role="status">
          <span className="loading loading-spinner loading-lg text-primary" />

          <p className="mt-4 text-gray-500">진단 결과를 불러오는 중입니다.</p>
        </div>
      )}

      {/* 조회 오류 */}

      {!loading && error && (
        <div className="alert alert-error" role="alert">
          <span>{error}</span>
        </div>
      )}

      {/* 진단 결과 */}

      {!loading && !error && detail && (
        <>
          <section className="p-4 border border-blue-200 rounded-xl bg-blue-50">
            <p className="text-sm text-blue-700">
              저장 일시: {detail.createdAt.replace("T", " ").substring(0, 19)}
            </p>

            <p className="mt-2 text-sm text-gray-600">
              저장된 결과는 진단 당시의 정보를 기준으로 하며, 현재 시세 및
              위험도와 다를 수 있습니다.
            </p>
          </section>

          <DiagnosisResult result={detail.result} showResetButton={false} />

          <Link to="/mypage/diagnoses" className="w-full mt-6 btn btn-outline">
            진단 이력 목록으로 돌아가기
          </Link>
        </>
      )}
    </section>
  );
}

export default DiagnosisHistoryDetailPage;
