import { useState } from "react";
import type { FormEvent } from "react";

import { Link, Navigate, useNavigate, useLocation } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import { getApiErrorMessage } from "../../utils/apiError";

function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();

  const { login, isAuthenticated, isLoading } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const [showPassword, setShowPassword] = useState(false);

  const [error, setError] = useState("");

  const signupSuccess = location.state?.signupSuccess === true;

  // 로그인 후 이동할 페이지
  const from = location.state?.from;

  const redirectTo =
    typeof from === "string" &&
    from.startsWith("/") &&
    !from.startsWith("//") &&
    !from.includes("\\") &&
    from !== "/login" &&
    from !== "/signup"
      ? from
      : "/";

  // 로그인된 회원 접근 처리
  if (isAuthenticated) {
    return <Navigate to={redirectTo} replace />;
  }

  // 로그인 처리
  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    setError("");

    if (!email.trim() || !password) {
      setError("이메일과 비밀번호를 입력해 주세요.");

      return;
    }

    try {
      await login({
        email: email.trim(),
        password,
      });

      navigate(redirectTo, {
        replace: true,
      });
    } catch (error) {
      setError(
        getApiErrorMessage(
          error,
          "로그인에 실패했습니다. 이메일과 비밀번호를 확인해 주세요.",
        ),
      );
    }
  };

  return (
    <section className="max-w-md px-6 py-16 mx-auto">
      {/* 페이지 제목 */}

      <header className="mb-8 text-center">
        <h1 className="mb-3 text-3xl font-bold">로그인</h1>

        <p className="text-gray-500">전세안전 서비스에 오신 것을 환영합니다.</p>
      </header>

      {/* 회원가입 완료 메시지 */}

      {signupSuccess && (
        <div className="mb-6 alert alert-success">
          <span>회원가입이 완료되었습니다. 로그인해 주세요.</span>
        </div>
      )}

      <div className="p-8 bg-white border shadow-sm rounded-xl">
        <form onSubmit={handleSubmit} className="space-y-5">
          {/* 이메일 */}

          <div>
            <label htmlFor="email" className="block mb-2 font-medium">
              이메일
            </label>

            <input
              id="email"
              type="email"
              className="w-full input input-bordered"
              placeholder="이메일을 입력해 주세요."
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              maxLength={100}
              disabled={isLoading}
              required
            />
          </div>

          {/* 비밀번호 */}

          <div>
            <label htmlFor="password" className="block mb-2 font-medium">
              비밀번호
            </label>

            <div className="flex gap-2">
              <input
                id="password"
                type={showPassword ? "text" : "password"}
                className="flex-1 min-w-0 input input-bordered"
                placeholder="비밀번호를 입력해 주세요."
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                autoComplete="current-password"
                disabled={isLoading}
                required
              />

              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? "숨기기" : "보기"}
              </button>
            </div>
          </div>

          {/* 오류 메시지 */}

          {error && (
            <div className="alert alert-error">
              <span className="text-sm">{error}</span>
            </div>
          )}

          {/* 로그인 버튼 */}

          <button
            type="submit"
            className="w-full btn btn-primary"
            disabled={isLoading}
          >
            {isLoading ? (
              <>
                <span className="loading loading-spinner loading-sm" />
                로그인 중...
              </>
            ) : (
              "로그인"
            )}
          </button>
        </form>

        <div className="divider" />

        <p className="text-sm text-center text-gray-500">
          아직 회원이 아니신가요?
          <Link
            to="/signup"
            className="ml-2 font-medium text-blue-600 hover:underline"
          >
            회원가입
          </Link>
        </p>
      </div>
    </section>
  );
}

export default LoginPage;
