import instance from "./axiosInstance";
import type { ApiResponse } from "../types/api";
import type {
  RegionOption, RegionStats, RegionHouseType, RegionStatsPeriod,
} from "../types/regionStats";

export async function getRegionOptions(signal?: AbortSignal): Promise<RegionOption[]> {
  const { data } = await instance.get<ApiResponse<RegionOption[]>>(
    "/region-stats/regions", { signal },
  );
  if (!data.success || !data.data) {
    throw new Error(data.message || "지역 목록 조회에 실패했습니다.");
  }
  return data.data;
}

export async function getRegionStats(
  fullCd: string,
  houseType: RegionHouseType,
  months: RegionStatsPeriod,
  signal?: AbortSignal,
): Promise<RegionStats[]> {
  const { data } = await instance.get<ApiResponse<RegionStats[]>>(
    "/region-stats", { params: { fullCd, houseType, months }, signal },
  );
  if (!data.success || !data.data) {
    throw new Error(data.message || "지역 시세 조회에 실패했습니다.");
  }
  return data.data;
}
