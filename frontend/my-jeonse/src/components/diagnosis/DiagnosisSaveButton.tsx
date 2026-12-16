import { useState, useRef } from "react";
import { Link, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { saveDiagnosis } from "../../api/diagnosisApi";

import { getApiErrorMessage } from "../../utils/apiError";

import {
  setDiagnosisDraft,
  clearDiagnosisDraft,
} from "../../utils/diagnosisDraft";

import type { DiagnosisResult } from "../../types/diagnosis";

interface Props {
  result: DiagnosisResult;
}

function DiagnosisSaveButton({ result }: Props) {
  const { isAuthenticated, isLoading } = useAuth();

  const issuedAsMember = useRef(isAuthenticated);

  const navigate = useNavigate();

  const [saving, setSaving] = useState(false);

  const [savedId, setSavedId] = useState<number | null>(null);

  const [error, setError] = useState("");

  const savingRef = useRef(false);

  // =====================================
  // 로그인 페이지 이동
  // =====================================

  const handleLogin = () => {
    if (issuedAsMember.current) {
      setError("로그인 상태가 변경되었습니다. 다시 진단해 주세요.");

      return;
    }

    setDiagnosisDraft(result);

    navigate("/login", {
      state: {
        from: "/diagnosis",
      },
    });
  };

  // =====================================
  // 진단 결과 저장
  // =====================================

  const handleSave = async () => {
    if (savingRef.current || savedId !== null) {
      return;
    }

    if (!isAuthenticated) {
      handleLogin();
      return;
    }

    if (!result.analysisToken) {
      setError("저장 가능한 진단 결과가 없습니다.");
      return;
    }

    savingRef.current = true;

    setSaving(true);
    setError("");

    try {
      const response = await saveDiagnosis(result.analysisToken);

      setSavedId(response.diagnosisId);

      clearDiagnosisDraft();
    } catch (error) {
      setError(getApiErrorMessage(error, "진단 결과 저장에 실패했습니다."));
    } finally {
      savingRef.current = false;
      setSaving(false);
    }
  };

  // =====================================
  // 저장 완료 화면
  // =====================================

  if (savedId !== null) {
    return (
      <section className="p-6 border border-green-200 rounded-xl bg-green-50">
        <h2 className="mb-2 text-lg font-bold text-green-700">
          진단 결과 저장 완료
        </h2>

        <p className="mb-4 text-sm text-gray-600">
          저장한 진단 결과는 마이페이지에서 다시 확인할 수 있습니다.
        </p>

        <div className="flex flex-wrap gap-3">
          <Link to={`/mypage/diagnoses/${savedId}`} className="btn btn-success">
            저장된 결과 보기
          </Link>

          <Link to="/mypage" className="btn btn-outline">
            마이페이지
          </Link>
        </div>
      </section>
    );
  }

  // =====================================
  // 진단 결과 저장 화면
  // =====================================

  return (
    <section className="p-6 bg-white border rounded-xl">
      <h2 className="mb-2 text-xl font-bold">진단 결과 저장</h2>

      <p className="mb-4 text-sm text-gray-500">
        진단 결과를 저장하고 마이페이지에서 다시 확인하세요.
      </p>

      {!isAuthenticated && (
        <p className="mb-4 text-sm text-blue-600">
          로그인 후 진단 결과를 저장할 수 있습니다.
        </p>
      )}

      {error && (
        <div className="mb-4 alert alert-error" role="alert">
          <span>{error}</span>
        </div>
      )}

      <button
        type="button"
        className="w-full btn btn-primary"
        disabled={saving || isLoading || !result.analysisToken}
        onClick={isAuthenticated ? handleSave : handleLogin}
      >
        {saving && <span className="loading loading-spinner loading-sm" />}

        {saving
          ? "저장 중..."
          : isAuthenticated
            ? "진단 결과 저장하기"
            : "로그인 후 저장하기"}
      </button>

      <p className="mt-3 text-xs text-gray-500">
        진단 결과는 분석 완료 후 30분 이내에 저장할 수 있습니다.
      </p>
    </section>
  );
}

export default DiagnosisSaveButton;
