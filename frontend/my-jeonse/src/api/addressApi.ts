import instance from "./axiosInstance";

import type { ApiResponse, PageResponse } from "../types/api";

import type { Address } from "../types/address";

export const searchAddresses = async (
  keyword: string,
  page: number = 0,
  size: number = 10,
): Promise<PageResponse<Address>> => {
  const response = await instance.get<ApiResponse<PageResponse<Address>>>(
    "/addresses",
    {
      params: {
        keyword,
        page,
        size,
      },
    },
  );

  if (!response.data.success || !response.data.data) {
    throw new Error(response.data.message || "주소 검색에 실패했습니다.");
  }

  return response.data.data;
};
