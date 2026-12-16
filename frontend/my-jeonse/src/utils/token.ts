// JWT 메모리 저장
let accessToken: string | null = null;

// 토큰 저장
export const setAccessToken = (token: string): void => {
  accessToken = token;
};

// 토큰 조회
export const getAccessToken = (): string | null => {
  return accessToken;
};

// 토큰 삭제
export const clearAccessToken = (): void => {
  accessToken = null;
};
