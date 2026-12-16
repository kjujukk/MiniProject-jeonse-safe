export type RegionHouseType = "APT" | "ROW_HOUSE";
export type RegionStatsPeriod = 6 | 12 | 24;

export interface RegionOption {
  fullCd: string;
  fullNm: string;
  sidoNm: string;
  sigunguNm: string | null;
  umdNm: string | null;
}

export interface RegionStats {
  statYm: string;
  avgSalePrice: number | null;
  medianSalePrice: number | null;
  avgSalePricePerM2: number | null;
  avgJeonseDeposit: number | null;
  medianJeonseDeposit: number | null;
  avgJeonsePricePerM2: number | null;
  avgJeonseRatio: number | null;
  saleCount: number;
  jeonseCount: number;
  calculatedAt: string;
}
