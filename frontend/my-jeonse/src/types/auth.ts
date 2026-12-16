// 회원 권한
export type MemberRole = "USER" | "ADMIN";

// 회원가입 요청
export interface SignupRequest {
  email: string;
  password: string;
  nickname: string;
}

// 로그인 요청
export interface LoginRequest {
  email: string;
  password: string;
}

// 회원 정보
export interface Member {
  memberId: number;
  email: string;
  nickname: string;
  role: MemberRole;
}

// 로그인 응답
export interface LoginResponse extends Member {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
}
