// 주택 정보 입력 방식
export type AreaSource = "BUILDING_REGISTER" | "USER_INPUT";

// 지원 주택 유형
export type HouseType = "APT" | "ROW_HOUSE";

// 직접 입력 주택 정보
export interface ManualUnit {
  buildingName: string;
  dongName: string;
  hoName: string;
  houseType: HouseType;
  exclusiveArea: number;
  buildYear: number | null;
}

// 계약정보
export interface ContractInfo {
  deposit: number;
  seniorClaims: number | null;
}

// =====================================
// 종합 진단 API 요청
// =====================================

export interface DiagnosisRequest {
  // 주소 정보
  pnu: string;
  roadAddr: string;
  jibunAddr: string;
  bdMgtSn: string;

  // 건물 및 호실 정보
  buildingId: number | null;
  unitId: number | null;
  dongName: string | null;
  hoName: string | null;

  // 주택 유형
  houseType: string | null;
  houseSubType: string | null;

  // 전용면적
  exclusiveArea: number | null;
  areaSource: AreaSource;

  // 계약정보 (원)
  deposit: number;
  monthlyRent: number;
  seniorClaim: number | null;

  // 직접 입력 정보
  buildingName: string | null;
  buildYear: number | null;
}

// =====================================
// 항목별 진단 결과
// =====================================

export interface DiagnosisScoreItem {
  itemCode: string;
  itemName: string;
  measuredValue: string | null;
  riskLevel: string | null;

  score: number | null;
  maxScore: number | null;

  description: string | null;
  recommendation: string | null;

  sortOrder: number | null;

  evidence: Record<string, unknown> | null;
}

// =====================================
// 종합 진단 API 응답
// =====================================

export interface DiagnosisResult {
  analysisToken: string | null;
  analyzedAt: string;

  // 진단 대상 정보
  address: string;
  pnu: string;

  buildingId: number | null;
  unitId: number | null;

  buildingName: string | null;
  dongName: string | null;
  hoName: string | null;

  houseType: string | null;
  houseSubType: string | null;

  exclusiveArea: number | null;
  areaSource: string;
  buildYear: number | null;

  // 계약정보
  deposit: number;
  monthlyRent: number;
  seniorClaim: number | null;

  // 추정 매매가격
  estimatedPrice: number | null;
  estimationMethod: string | null;
  estimationConfidence: string | null;
  estimationSampleCount: number | null;
  estimationStep: number | null;
  estimationMessage: string | null;

  // 공시가격
  officialPrice: number | null;
  officialBaseYear: number | null;
  officialBaseMonth: number | null;
  officialPriceStatus: string | null;

  // 전세가율 및 채권비율
  jeonseRatio: number | null;
  debtRatio: number | null;

  // 주변 전세 시세
  nearbyDeposit: number | null;
  nearbySampleCount: number | null;
  nearbyRatio: number | null;

  // 반환보증 참고 기준
  guaranteeLimit: number | null;
  guaranteeRatio: number | null;

  // 종합 점수
  totalScore: number | null;
  maxScore: number | null;
  evaluatedScore: number | null;
  unknownScore: number | null;
  totalDeduction: number | null;

  // 위험등급
  baseRiskLevel: string | null;
  riskLevel: string | null;
  riskAdjusted: boolean | null;

  // 데이터 확인율
  dataCoverage: number | null;

  // 진단 기준 버전
  ruleVersion: string | null;

  // 항목별 진단 결과
  items: DiagnosisScoreItem[] | null;

  // 경고 및 등급 보정 사유
  warnings: string[] | null;
  adjustmentReasons: string[] | null;
}

// 진단 결과 저장 요청
export interface DiagnosisSaveRequest {
  analysisToken: string;
}

// 진단 결과 저장 응답
export interface DiagnosisSaveResult {
  diagnosisId: number;
}

// 진단 이력 목록
export interface DiagnosisHistoryItem {
  diagnosisId: number;
  address: string;
  buildingName: string | null;
  dongName: string | null;
  hoName: string | null;
  houseType: string | null;
  houseSubType: string | null;
  exclusiveArea: number | null;
  deposit: number;
  estimatedPrice: number | null;
  totalScore: number | null;
  maxScore: number | null;
  riskLevel: string;
  dataCoverage: number | null;
  analyzedAt: string;
  createdAt: string;
}

// 진단 이력 상세
export interface DiagnosisHistoryDetail {
  diagnosisId: number;
  createdAt: string;
  result: DiagnosisResult;
}
