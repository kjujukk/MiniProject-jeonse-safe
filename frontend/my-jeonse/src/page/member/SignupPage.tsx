import { useState } from "react";
import type { FormEvent } from "react";

import { Link, Navigate, useNavigate } from "react-router-dom";

import { signup } from "../../api/authApi";

import { useAuth } from "../../hooks/useAuth";

import { getApiErrorMessage } from "../../utils/apiError";

function SignupPage() {
  const navigate = useNavigate();

  const { isAuthenticated } = useAuth();

  const [email, setEmail] = useState("");
  const [nickname, setNickname] = useState("");
  const [password, setPassword] = useState("");

  const [passwordConfirm, setPasswordConfirm] = useState("");

  const [showPassword, setShowPassword] = useState(false);

  const [isLoading, setIsLoading] = useState(false);

  const [error, setError] = useState("");

  // 로그인된 회원 접근 제한
  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  // 회원가입 처리
  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    setError("");

    if (!email.trim()) {
      setError("이메일을 입력해 주세요.");
      return;
    }

    if (nickname.trim().length < 2 || nickname.trim().length > 20) {
      setError("닉네임은 2~20자로 입력해 주세요.");

      return;
    }

    if (password.length < 8) {
      setError("비밀번호는 8자 이상 입력해 주세요.");

      return;
    }

    if (password !== passwordConfirm) {
      setError("비밀번호가 일치하지 않습니다.");

      return;
    }

    setIsLoading(true);

    try {
      await signup({
        email: email.trim(),
        nickname: nickname.trim(),
        password,
      });

      navigate("/login", {
        replace: true,
        state: {
          signupSuccess: true,
        },
      });
    } catch (error) {
      setError(getApiErrorMessage(error, "회원가입에 실패했습니다."));
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <section className="max-w-lg px-6 py-16 mx-auto">
      {/* 페이지 제목 */}

      <header className="mb-8 text-center">
        <h1 className="mb-3 text-3xl font-bold">회원가입</h1>

        <p className="text-gray-500">
          전세안전의 다양한 회원 기능을 이용해 보세요.
        </p>
      </header>

      <div className="p-8 bg-white border shadow-sm rounded-xl">
        <form onSubmit={handleSubmit} className="space-y-5">
          {/* 이메일 */}

          <div>
            <label htmlFor="email" className="block mb-2 font-medium">
              이메일 *
            </label>

            <input
              id="email"
              type="email"
              className="w-full input input-bordered"
              placeholder="example@email.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              maxLength={100}
              disabled={isLoading}
              required
            />
          </div>

          {/* 닉네임 */}

          <div>
            <label htmlFor="nickname" className="block mb-2 font-medium">
              닉네임 *
            </label>

            <input
              id="nickname"
              type="text"
              className="w-full input input-bordered"
              placeholder="닉네임을 입력해 주세요."
              value={nickname}
              onChange={(e) => setNickname(e.target.value)}
              autoComplete="nickname"
              maxLength={20}
              disabled={isLoading}
              required
            />

            <p className="mt-2 text-xs text-gray-500">
              2~20자로 입력해 주세요.
            </p>
          </div>

          {/* 비밀번호 */}

          <div>
            <label htmlFor="password" className="block mb-2 font-medium">
              비밀번호 *
            </label>

            <div className="flex gap-2">
              <input
                id="password"
                type={showPassword ? "text" : "password"}
                className="flex-1 min-w-0 input input-bordered"
                placeholder="비밀번호를 입력해 주세요."
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                autoComplete="new-password"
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

            <p className="mt-2 text-xs text-gray-500">
              8자 이상 입력해 주세요.
            </p>
          </div>

          {/* 비밀번호 확인 */}

          <div>
            <label htmlFor="passwordConfirm" className="block mb-2 font-medium">
              비밀번호 확인 *
            </label>

            <input
              id="passwordConfirm"
              type={showPassword ? "text" : "password"}
              className={`w-full input input-bordered ${
                passwordConfirm && password !== passwordConfirm
                  ? "input-error"
                  : ""
              }`}
              placeholder="비밀번호를 다시 입력해 주세요."
              value={passwordConfirm}
              onChange={(e) => setPasswordConfirm(e.target.value)}
              autoComplete="new-password"
              disabled={isLoading}
              required
            />

            {passwordConfirm && (
              <p
                className={`mt-2 text-xs ${
                  password === passwordConfirm
                    ? "text-green-600"
                    : "text-red-600"
                }`}
              >
                {password === passwordConfirm
                  ? "비밀번호가 일치합니다."
                  : "비밀번호가 일치하지 않습니다."}
              </p>
            )}
          </div>

          {/* 오류 메시지 */}

          {error && (
            <div className="alert alert-error">
              <span className="text-sm">{error}</span>
            </div>
          )}

          {/* 회원가입 버튼 */}

          <button
            type="submit"
            className="w-full btn btn-primary"
            disabled={isLoading}
          >
            {isLoading ? (
              <>
                <span className="loading loading-spinner loading-sm" />
                가입 처리 중...
              </>
            ) : (
              "회원가입"
            )}
          </button>
        </form>

        <div className="divider" />

        <p className="text-sm text-center text-gray-500">
          이미 회원이신가요?
          <Link
            to="/login"
            className="ml-2 font-medium text-blue-600 hover:underline"
          >
            로그인
          </Link>
        </p>
      </div>
    </section>
  );
}

export default SignupPage;
