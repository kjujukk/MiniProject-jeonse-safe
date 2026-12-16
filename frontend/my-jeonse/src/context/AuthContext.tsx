import { createContext, useState, useEffect, useRef, useCallback } from "react";

import type { ReactNode } from "react";

import {
  login as loginApi,
  logout as logoutApi,
  getMyInfo,
} from "../api/authApi";

import { setAccessToken, clearAccessToken } from "../utils/token";

import type { Member, LoginRequest } from "../types/auth";

import { clearDiagnosisDraft } from "../utils/diagnosisDraft";

import { mergeGuestChecklist } from "../utils/checklistMerge";

import { hasGuestChecklist } from "../utils/checklistStorage";

import { getApiErrorMessage } from "../utils/apiError";

// =====================================
// 인증 Context 타입
// =====================================

interface AuthContextType {
  member: Member | null;

  isAuthenticated: boolean;

  isAdmin: boolean;

  isLoading: boolean;

  login: (request: LoginRequest) => Promise<void>;

  logout: () => Promise<void>;

  checklistMergeMessage: string;

  checklistMergeError: string;

  isChecklistMerging: boolean;

  retryChecklistMerge: () => Promise<void>;

  clearChecklistMergeNotice: () => void;

  refreshMember: () => Promise<void>;
}

// =====================================
// Context 생성
// =====================================

export const AuthContext = createContext<AuthContextType | null>(null);

interface Props {
  children: ReactNode;
}

// =====================================
// AuthProvider
// =====================================

export function AuthProvider({ children }: Props) {
  const [member, setMember] = useState<Member | null>(null);

  const [isLoading, setIsLoading] = useState(false);

  const expiryTimer = useRef<number | null>(null);

  // 인증 요청 버전 관리
  const authVersion = useRef(0);

  // 로그인 중복 요청 방지
  const loginRef = useRef(false);

  // 체크리스트 병합 상태
  const [checklistMergeMessage, setChecklistMergeMessage] = useState("");

  const [checklistMergeError, setChecklistMergeError] = useState("");

  const [isChecklistMerging, setIsChecklistMerging] = useState(false);

  const mergingRef = useRef(false);

  // =====================================
  // 체크리스트 병합 메시지 초기화
  // =====================================

  const clearChecklistMergeNotice = useCallback(() => {
    setChecklistMergeMessage("");
    setChecklistMergeError("");
  }, []);

  // =====================================
  // 인증 상태 초기화
  // =====================================

  const clearAuth = useCallback(() => {
    authVersion.current++;

    clearAccessToken();

    setMember(null);

    clearChecklistMergeNotice();

    if (expiryTimer.current !== null) {
      window.clearTimeout(expiryTimer.current);

      expiryTimer.current = null;
    }
  }, [clearChecklistMergeNotice]);

  // =====================================
  // 비회원 체크리스트 병합 실행
  // =====================================

  const runChecklistMerge = async (version: number): Promise<void> => {
    if (
      mergingRef.current ||
      !hasGuestChecklist() ||
      version !== authVersion.current
    ) {
      return;
    }

    mergingRef.current = true;

    setIsChecklistMerging(true);

    clearChecklistMergeNotice();

    try {
      const result = await mergeGuestChecklist(
        () => version === authVersion.current,
      );

      if (version !== authVersion.current) {
        return;
      }

      const messages: string[] = [];

      if (result.mergedCount > 0) {
        messages.push(
          `비회원 체크리스트 ${result.mergedCount}개 항목이 계정에 저장되었습니다.`,
        );
      }

      if (result.preservedCount > 0) {
        messages.push(
          `기존 회원 체크 상태 ${result.preservedCount}개는 유지되었습니다.`,
        );
      }

      if (result.skippedCount > 0) {
        messages.push(
          `유효하지 않은 항목 ${result.skippedCount}개는 제외되었습니다.`,
        );
      }

      setChecklistMergeMessage(messages.join(" "));
    } catch (error) {
      if (version !== authVersion.current) {
        return;
      }

      setChecklistMergeError(
        getApiErrorMessage(
          error,
          "비회원 체크리스트를 계정에 저장하지 못했습니다.",
        ),
      );
    } finally {
      mergingRef.current = false;

      setIsChecklistMerging(false);
    }
  };

  // =====================================
  // 체크리스트 병합 재시도
  // =====================================

  const retryChecklistMerge = async (): Promise<void> => {
    if (!member || isLoading || mergingRef.current) {
      return;
    }

    await runChecklistMerge(authVersion.current);
  };

  // =====================================
  // 로그인 회원정보 갱신
  // =====================================

  const refreshMember = async () => {
    const updatedMember = await getMyInfo();

    setMember(updatedMember);
  };

  // =====================================
  // 로그인
  // =====================================

  const login = async (request: LoginRequest): Promise<void> => {
    if (loginRef.current || mergingRef.current) {
      throw new Error("인증 처리가 진행 중입니다.");
    }

    loginRef.current = true;

    setIsLoading(true);

    clearAuth();

    const version = authVersion.current;

    try {
      // JWT 발급
      const result = await loginApi(request);

      if (version !== authVersion.current) {
        throw new Error("인증 상태가 변경되었습니다.");
      }

      // JWT 저장
      setAccessToken(result.accessToken);

      // 토큰 만료 시간 설정
      if (Number.isFinite(result.expiresIn) && result.expiresIn > 0) {
        expiryTimer.current = window.setTimeout(() => {
          clearDiagnosisDraft();

          clearAuth();
        }, result.expiresIn * 1000);
      }

      // 로그인 회원 정보 조회
      const memberInfo = await getMyInfo();

      if (version !== authVersion.current) {
        throw new Error("인증 상태가 변경되었습니다.");
      }

      // 비회원 체크리스트 병합
      await runChecklistMerge(version);

      // 병합 과정에서 인증이 만료되었는지 확인
      if (version !== authVersion.current) {
        throw new Error("인증이 만료되었습니다. 다시 로그인해 주세요.");
      }

      // 회원 정보 설정
      setMember(memberInfo);
    } catch (error) {
      if (version === authVersion.current) {
        clearAuth();
      }

      throw error;
    } finally {
      loginRef.current = false;

      setIsLoading(false);
    }
  };

  // =====================================
  // 로그아웃
  // =====================================

  const logout = async (): Promise<void> => {
    // 진행 중인 인증 및 병합 작업 무효화
    authVersion.current++;

    try {
      await logoutApi();
    } catch {
      // 서버 요청 실패 시에도 인증 상태 초기화
    } finally {
      clearDiagnosisDraft();

      clearAuth();
    }
  };

  // =====================================
  // 인증 만료 이벤트 처리
  // =====================================

  useEffect(() => {
    const handleAuthExpired = () => {
      clearDiagnosisDraft();

      clearAuth();
    };

    window.addEventListener("auth-expired", handleAuthExpired);

    return () => {
      window.removeEventListener("auth-expired", handleAuthExpired);

      if (expiryTimer.current !== null) {
        window.clearTimeout(expiryTimer.current);
      }
    };
  }, [clearAuth]);

  // =====================================
  // Context 제공
  // =====================================

  return (
    <AuthContext.Provider
      value={{
        member,
        isAuthenticated: member !== null,
        isAdmin: member?.role === "ADMIN",
        isLoading,
        refreshMember,
        login,
        logout,

        checklistMergeMessage,
        checklistMergeError,
        isChecklistMerging,
        retryChecklistMerge,
        clearChecklistMergeNotice,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
