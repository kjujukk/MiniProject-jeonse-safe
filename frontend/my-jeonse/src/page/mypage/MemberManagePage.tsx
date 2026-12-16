import { useEffect, useRef, useState } from "react";
import type { FormEvent } from "react";

import { Link, useNavigate } from "react-router-dom";

import { useAuth } from "../../hooks/useAuth";

import {
  updateNickname,
  updatePassword,
  withdrawMember,
} from "../../api/memberManageApi";

import { getApiErrorMessage } from "../../utils/apiError";

type ActionType = "nickname" | "password" | "withdraw" | null;

function MemberManagePage() {
  const navigate = useNavigate();

  const { member, logout, refreshMember } = useAuth();

  // =====================================
  // 입력값
  // =====================================

  const [nickname, setNickname] = useState(member?.nickname ?? "");

  const [currentPassword, setCurrentPassword] = useState("");

  const [newPassword, setNewPassword] = useState("");

  const [confirmPassword, setConfirmPassword] = useState("");

  const [withdrawPassword, setWithdrawPassword] = useState("");

  const [withdrawAgreed, setWithdrawAgreed] = useState(false);

  const [showWithdraw, setShowWithdraw] = useState(false);

  // =====================================
  // 요청 상태
  // =====================================

  const [action, setAction] = useState<ActionType>(null);

  const actionRef = useRef(false);

  const [nicknameError, setNicknameError] = useState("");

  const [nicknameMessage, setNicknameMessage] = useState("");

  const [passwordError, setPasswordError] = useState("");

  const [withdrawError, setWithdrawError] = useState("");

  const busy = action !== null;

  // 회원정보 변경 시 입력값 동기화

  useEffect(() => {
    setNickname(member?.nickname ?? "");
  }, [member?.nickname]);

  // =====================================
  // 중복 요청 방지
  // =====================================

  const startAction = (nextAction: Exclude<ActionType, null>) => {
    if (actionRef.current) {
      return false;
    }

    actionRef.current = true;
    setAction(nextAction);

    return true;
  };

  const finishAction = () => {
    actionRef.current = false;
    setAction(null);
  };

  // =====================================
  // 닉네임 변경
  // =====================================

  const handleNicknameSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (actionRef.current) return;

    setNicknameError("");
    setNicknameMessage("");

    const trimmedNickname = nickname.trim();

    if (trimmedNickname.length < 2 || trimmedNickname.length > 20) {
      setNicknameError("닉네임은 2~20자 사이여야 합니다.");
      return;
    }

    if (trimmedNickname === member?.nickname) {
      setNicknameError("현재 닉네임과 동일합니다.");
      return;
    }

    if (!startAction("nickname")) return;

    try {
      await updateNickname({
        nickname: trimmedNickname,
      });

      setNickname(trimmedNickname);

      try {
        await refreshMember();

        setNicknameMessage("닉네임이 변경되었습니다.");
      } catch {
        setNicknameMessage(
          "닉네임은 변경되었으나 회원정보 갱신에 실패했습니다. 다시 로그인해주세요.",
        );
      }
    } catch (error) {
      setNicknameError(
        getApiErrorMessage(error, "닉네임 변경에 실패했습니다."),
      );
    } finally {
      finishAction();
    }
  };

  // =====================================
  // 비밀번호 변경
  // =====================================

  const handlePasswordSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (actionRef.current) return;

    setPasswordError("");

    if (!currentPassword.trim()) {
      setPasswordError("현재 비밀번호를 입력해주세요.");
      return;
    }

    if (!newPassword.trim() || newPassword.length < 8) {
      setPasswordError("새 비밀번호는 8자 이상이어야 합니다.");
      return;
    }

    const encoder = new TextEncoder();

    if (
      encoder.encode(currentPassword).length > 72 ||
      encoder.encode(newPassword).length > 72
    ) {
      setPasswordError("비밀번호는 72바이트 이하여야 합니다.");
      return;
    }

    if (currentPassword === newPassword) {
      setPasswordError("기존 비밀번호와 다른 비밀번호를 입력해주세요.");
      return;
    }

    if (newPassword !== confirmPassword) {
      setPasswordError("새 비밀번호가 일치하지 않습니다.");
      return;
    }

    const confirmed = window.confirm(
      "비밀번호를 변경하시겠습니까?\n변경 후 다시 로그인해야 합니다.",
    );

    if (!confirmed) return;

    if (!startAction("password")) return;

    try {
      await updatePassword({
        currentPassword,
        newPassword,
      });

      setCurrentPassword("");
      setNewPassword("");
      setConfirmPassword("");

      window.alert("비밀번호가 변경되었습니다. 다시 로그인해주세요.");

      await logout();

      navigate("/login", {
        replace: true,
      });
    } catch (error) {
      setPasswordError(
        getApiErrorMessage(error, "비밀번호 변경에 실패했습니다."),
      );
    } finally {
      finishAction();
    }
  };

  // =====================================
  // 회원탈퇴
  // =====================================

  const handleWithdrawSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();

    if (actionRef.current) return;

    setWithdrawError("");

    if (!withdrawPassword.trim()) {
      setWithdrawError("현재 비밀번호를 입력해주세요.");
      return;
    }

    if (new TextEncoder().encode(withdrawPassword).length > 72) {
      setWithdrawError("올바른 비밀번호를 입력해주세요.");
      return;
    }

    if (!withdrawAgreed) {
      setWithdrawError("회원탈퇴 안내 사항에 동의해주세요.");
      return;
    }

    const confirmed = window.confirm(
      "정말 회원탈퇴를 진행하시겠습니까?\n탈퇴한 계정은 다시 사용할 수 없습니다.",
    );

    if (!confirmed) return;

    if (!startAction("withdraw")) return;

    try {
      await withdrawMember({
        password: withdrawPassword,
      });

      setWithdrawPassword("");

      window.alert("회원탈퇴가 완료되었습니다.");

      await logout();

      navigate("/", {
        replace: true,
      });
    } catch (error) {
      setWithdrawError(getApiErrorMessage(error, "회원탈퇴에 실패했습니다."));
    } finally {
      finishAction();
    }
  };

  // =====================================
  // 탈퇴 영역 닫기
  // =====================================

  const handleWithdrawCancel = () => {
    if (busy) return;

    setShowWithdraw(false);
    setWithdrawPassword("");
    setWithdrawAgreed(false);
    setWithdrawError("");
  };

  if (!member) {
    return null;
  }

  return (
    <section className="max-w-3xl px-6 py-12 mx-auto sm:px-10">
      {/* 마이페이지 이동 */}

      <Link to="/mypage" className="mb-6 btn btn-outline btn-sm">
        ← 마이페이지
      </Link>

      {/* 페이지 제목 */}

      <div className="mb-8">
        <h1 className="text-3xl font-bold">회원정보 관리</h1>

        <p className="mt-3 text-sm text-gray-500">
          회원정보와 비밀번호를 변경하거나 계정을 관리할 수 있습니다.
        </p>
      </div>

      <div className="space-y-6">
        {/* =====================================
            기본 회원정보
            ===================================== */}

        <div className="p-6 bg-white border rounded-xl sm:p-8">
          <h2 className="mb-6 text-xl font-bold">기본 회원정보</h2>

          <form onSubmit={handleNicknameSubmit} className="space-y-5">
            {/* 이메일 */}

            <div>
              <label
                htmlFor="member-email"
                className="block mb-2 text-sm font-medium"
              >
                이메일
              </label>

              <input
                id="member-email"
                type="email"
                value={member.email}
                readOnly
                className="w-full bg-gray-100 input input-bordered"
              />

              <p className="mt-2 text-xs text-gray-500">
                이메일은 변경할 수 없습니다.
              </p>
            </div>

            {/* 닉네임 */}

            <div>
              <label
                htmlFor="member-nickname"
                className="block mb-2 text-sm font-medium"
              >
                닉네임
              </label>

              <input
                id="member-nickname"
                type="text"
                value={nickname}
                maxLength={20}
                autoComplete="nickname"
                disabled={busy}
                onChange={(event) => {
                  setNickname(event.target.value);
                  setNicknameError("");
                  setNicknameMessage("");
                }}
                className="w-full input input-bordered"
              />

              <p className="mt-2 text-xs text-gray-500">
                닉네임은 2~20자 사이로 입력해주세요.
              </p>
            </div>

            {/* 닉네임 오류 */}

            {nicknameError && (
              <p role="alert" className="text-sm text-red-500">
                {nicknameError}
              </p>
            )}

            {/* 닉네임 변경 성공 */}

            {nicknameMessage && (
              <p role="status" className="text-sm text-green-600">
                {nicknameMessage}
              </p>
            )}

            <div className="flex justify-end">
              <button
                type="submit"
                disabled={busy || nickname.trim() === member.nickname}
                className="text-white btn btn-primary"
              >
                {action === "nickname" ? "변경 중..." : "닉네임 변경"}
              </button>
            </div>
          </form>
        </div>

        {/* =====================================
            비밀번호 변경
            ===================================== */}

        <div className="p-6 bg-white border rounded-xl sm:p-8">
          <h2 className="mb-6 text-xl font-bold">비밀번호 변경</h2>

          <form onSubmit={handlePasswordSubmit} className="space-y-5">
            {/* 현재 비밀번호 */}

            <div>
              <label
                htmlFor="current-password"
                className="block mb-2 text-sm font-medium"
              >
                현재 비밀번호
              </label>

              <input
                id="current-password"
                type="password"
                autoComplete="current-password"
                value={currentPassword}
                maxLength={72}
                disabled={busy}
                onChange={(event) => setCurrentPassword(event.target.value)}
                placeholder="현재 비밀번호 입력"
                className="w-full input input-bordered"
              />
            </div>

            {/* 새 비밀번호 */}

            <div>
              <label
                htmlFor="new-password"
                className="block mb-2 text-sm font-medium"
              >
                새 비밀번호
              </label>

              <input
                id="new-password"
                type="password"
                autoComplete="new-password"
                value={newPassword}
                maxLength={72}
                disabled={busy}
                onChange={(event) => setNewPassword(event.target.value)}
                placeholder="새 비밀번호 입력"
                className="w-full input input-bordered"
              />

              <p className="mt-2 text-xs text-gray-500">
                8자 이상, 최대 72바이트까지 입력할 수 있습니다.
              </p>
            </div>

            {/* 새 비밀번호 확인 */}

            <div>
              <label
                htmlFor="confirm-password"
                className="block mb-2 text-sm font-medium"
              >
                새 비밀번호 확인
              </label>

              <input
                id="confirm-password"
                type="password"
                autoComplete="new-password"
                value={confirmPassword}
                maxLength={72}
                disabled={busy}
                onChange={(event) => setConfirmPassword(event.target.value)}
                placeholder="새 비밀번호 다시 입력"
                className="w-full input input-bordered"
              />

              {confirmPassword && (
                <p
                  className={`mt-2 text-xs ${
                    newPassword === confirmPassword
                      ? "text-green-600"
                      : "text-red-500"
                  }`}
                >
                  {newPassword === confirmPassword
                    ? "비밀번호가 일치합니다."
                    : "비밀번호가 일치하지 않습니다."}
                </p>
              )}
            </div>

            {/* 비밀번호 오류 */}

            {passwordError && (
              <p role="alert" className="text-sm text-red-500">
                {passwordError}
              </p>
            )}

            <p className="text-xs text-gray-500">
              비밀번호 변경 후 다시 로그인해야 합니다.
            </p>

            <div className="flex justify-end">
              <button
                type="submit"
                disabled={busy}
                className="text-white btn btn-primary"
              >
                {action === "password" ? "변경 중..." : "비밀번호 변경"}
              </button>
            </div>
          </form>
        </div>

        {/* =====================================
            회원탈퇴
            ===================================== */}

        <div className="p-6 bg-white border rounded-xl sm:p-8">
          <h2 className="mb-3 text-xl font-bold text-red-600">회원탈퇴</h2>

          <p className="text-sm leading-relaxed text-gray-500">
            회원탈퇴 시 기존 계정으로 로그인할 수 없으며, 진단 이력 및
            체크리스트에 접근할 수 없습니다.
          </p>

          {!showWithdraw && (
            <div className="flex justify-end mt-5">
              <button
                type="button"
                disabled={busy}
                onClick={() => setShowWithdraw(true)}
                className="btn btn-outline btn-error"
              >
                회원탈퇴
              </button>
            </div>
          )}

          {/* 탈퇴 확인 영역 */}

          {showWithdraw && (
            <form onSubmit={handleWithdrawSubmit} className="mt-6 space-y-5">
              {/* 안내 사항 */}

              <div className="p-4 text-sm leading-relaxed text-red-700 border border-red-200 rounded-lg bg-red-50">
                <p className="mb-3 font-semibold">회원탈퇴 전 확인해주세요.</p>

                <ul className="pl-5 space-y-2 list-disc">
                  <li>탈퇴한 계정은 복구할 수 없습니다.</li>

                  <li>기존 이메일과 닉네임은 재사용할 수 없습니다.</li>

                  <li>
                    저장한 진단 이력과 체크리스트를 더 이상 조회할 수 없습니다.
                  </li>

                  <li>
                    작성한 게시글과 댓글은 유지되며, 작성자는 탈퇴회원으로
                    표시됩니다.
                  </li>
                </ul>
              </div>

              {/* 비밀번호 확인 */}

              <div>
                <label
                  htmlFor="withdraw-password"
                  className="block mb-2 text-sm font-medium"
                >
                  현재 비밀번호
                </label>

                <input
                  id="withdraw-password"
                  type="password"
                  autoComplete="current-password"
                  value={withdrawPassword}
                  maxLength={72}
                  disabled={busy}
                  onChange={(event) => setWithdrawPassword(event.target.value)}
                  placeholder="본인 확인을 위한 비밀번호"
                  className="w-full input input-bordered"
                />
              </div>

              {/* 탈퇴 동의 */}

              <label className="flex items-center gap-3 cursor-pointer">
                <input
                  type="checkbox"
                  checked={withdrawAgreed}
                  disabled={busy}
                  onChange={(event) => setWithdrawAgreed(event.target.checked)}
                  className="checkbox checkbox-error checkbox-sm"
                />

                <span className="text-sm">
                  위 안내 사항을 확인했으며 회원탈퇴에 동의합니다.
                </span>
              </label>

              {/* 탈퇴 오류 */}

              {withdrawError && (
                <p role="alert" className="text-sm text-red-500">
                  {withdrawError}
                </p>
              )}

              <div className="flex justify-end gap-3">
                <button
                  type="button"
                  disabled={busy}
                  onClick={handleWithdrawCancel}
                  className="btn btn-outline"
                >
                  취소
                </button>

                <button
                  type="submit"
                  disabled={busy || !withdrawAgreed || !withdrawPassword}
                  className="text-white btn btn-error"
                >
                  {action === "withdraw" ? "탈퇴 처리 중..." : "회원탈퇴 확정"}
                </button>
              </div>
            </form>
          )}
        </div>
      </div>
    </section>
  );
}

export default MemberManagePage;
