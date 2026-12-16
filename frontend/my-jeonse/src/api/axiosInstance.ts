import axios from "axios";

import { getAccessToken, clearAccessToken } from "../utils/token";

const instance = axios.create({
  baseURL: "/api",
  headers: {
    "Content-Type": "application/json",
  },
});

// =====================================
// 요청 인터셉터
// =====================================

instance.interceptors.request.use(
  (config) => {
    const token = getAccessToken();

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },

  (error) => Promise.reject(error),
);

// =====================================
// 응답 인터셉터
// =====================================

instance.interceptors.response.use(
  (response) => response,

  (error) => {
    if (error.response?.status === 401 && getAccessToken()) {
      clearAccessToken();

      window.dispatchEvent(new Event("auth-expired"));
    }

    return Promise.reject(error);
  },
);

export default instance;
