import instance from "./axiosInstance";

import type { ApiResponse } from "../types/api";

import type { Building, BuildingUnit } from "../types/building";

// =====================================
// PNU 기반 건물 목록 조회
// =====================================

export const getBuildings = async (pnu: string): Promise<Building[]> => {
  const response = await instance.get<ApiResponse<Building[]>>("/buildings", {
    params: {
      pnu,
    },
  });

  if (!response.data.success) {
    throw new Error(response.data.message);
  }

  return response.data.data ?? [];
};

// =====================================
// 건물 ID 기반 호실 목록 조회
// =====================================

export const getBuildingUnits = async (
  buildingId: number,
): Promise<BuildingUnit[]> => {
  const response = await instance.get<ApiResponse<BuildingUnit[]>>(
    `/buildings/${buildingId}/units`,
  );

  if (!response.data.success) {
    throw new Error(response.data.message);
  }

  return response.data.data ?? [];
};
