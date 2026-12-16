// 건물 정보
export interface Building {
  buildingId: number;

  mgmBldrgstPk: string;

  buildingName: string | null;

  pnu: string;

  mainPurpose: string | null;

  useApprovalDate: string | null;

  householdCount: number | null;
}

// 건물 호실 정보
export interface BuildingUnit {
  unitId: number;

  buildingId: number | null;

  dongName: string | null;

  hoName: string | null;

  floor: number | null;

  exclusiveArea: number | null;

  houseType: string | null;

  houseSubType: string | null;

  mainPurpose: string | null;
}
