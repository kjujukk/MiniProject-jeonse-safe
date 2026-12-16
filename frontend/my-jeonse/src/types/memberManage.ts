// 닉네임 변경
export interface NicknameUpdateRequest {
  nickname: string;
}

// 비밀번호 변경
export interface PasswordUpdateRequest {
  currentPassword: string;
  newPassword: string;
}

// 회원탈퇴
export interface MemberWithdrawRequest {
  password: string;
}
