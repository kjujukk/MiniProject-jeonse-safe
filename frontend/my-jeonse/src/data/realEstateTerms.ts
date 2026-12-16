import type { RealEstateTerm } from "../types/realEstateTerm";

export const REAL_ESTATE_TERMS: RealEstateTerm[] = [
  {
    termId: "DEBT_RATIO",
    name: "선순위채권 포함 위험",
    keywords: ["선순위채권 포함 위험", "부채비율", "채권비율"],

    shortDescription:
      "전세보증금과 선순위채권의 합계를 추정 매매가격과 비교한 비율입니다.",

    description:
      "전세보증금과 선순위채권을 합산한 뒤 추정 매매가격으로 나누어 계산합니다.",

    whyImportant:
      "전세가율이 낮더라도 선순위채권이 많으면 보증금을 전부 돌려받기 어려울 수 있습니다.",

    howToCheck:
      "전세보증금과 선순위채권 금액을 확인하고 추정 매매가격과 비교합니다.",

    example:
      "추정 매매가격이 2억 원, 전세보증금이 1억 2천만 원, 선순위채권이 5천만 원이라면 비율은 85%입니다.",

    caution:
      "선순위채권을 정확히 확인하지 못했다면 평가 결과에도 한계가 있습니다.",
  },

  {
    termId: "NEARBY_RENT_RATIO",
    name: "주변 전세 시세 비교",
    keywords: ["주변 전세 시세 비교", "주변 전세가 비교", "주변 보증금 비교"],

    shortDescription:
      "계약하려는 주택의 전세보증금을 주변 유사 주택의 전세 시세와 비교한 값입니다.",

    description:
      "주변 유사 주택의 전세 실거래가를 기준으로 계약하려는 주택의 보증금 수준을 비교합니다.",

    whyImportant:
      "주변 시세보다 지나치게 높은 보증금으로 계약하는 위험을 확인하는 데 도움이 됩니다.",

    howToCheck:
      "유사한 주택 유형과 전용면적의 최근 전세 실거래가를 비교합니다.",

    example:
      "주변 전세보증금 기준값이 1억 원이고 계약 보증금이 1억 2천만 원이면 비교 비율은 120%입니다.",

    caution:
      "층수, 내부 상태, 위치 및 거래 표본 수에 따라 실제 적정 가격은 달라질 수 있습니다.",
  },

  {
    termId: "OFFICIAL_PRICE",
    name: "공시가격",
    keywords: ["공시가격", "공동주택 공시가격"],

    shortDescription: "정부가 조사하고 공시하는 부동산의 가격입니다.",

    description:
      "공동주택 공시가격은 아파트, 연립주택, 다세대주택 등에 대해 정부가 조사하여 공시하는 가격입니다.",

    whyImportant:
      "세금 산정과 일부 전세보증금 반환보증 심사 기준 등에 활용됩니다.",

    howToCheck: "부동산공시가격 알리미에서 해당 주택의 공시가격을 확인합니다.",

    caution: "공시가격은 실제 매매가격과 동일하지 않습니다.",
  },

  {
    termId: "ESTIMATED_PRICE",
    name: "추정 매매가격",
    keywords: ["추정 매매가격", "추정 매매가", "추정 시세"],

    shortDescription:
      "실거래가와 공시가격 등의 데이터를 활용하여 산출한 예상 주택 가격입니다.",

    description:
      "동일 건물의 실거래가, 주변 유사 주택의 거래 정보 및 공시가격 등을 활용하여 산출한 참고 가격입니다.",

    whyImportant:
      "전세가율과 선순위채권 포함 위험을 평가하는 기준 가격으로 사용됩니다.",

    howToCheck:
      "진단 결과에서 추정 가격과 산출 방식, 사용된 거래 표본 수 및 신뢰도를 확인합니다.",

    caution:
      "실제 감정평가액이나 매매가격을 보장하지 않으며 거래 데이터가 부족하면 오차가 커질 수 있습니다.",
  },
  {
    termId: "SENIOR_CLAIM",
    name: "선순위채권",
    keywords: ["선순위채권", "선순위 채권", "선순위 권리"],

    shortDescription: "내 전세보증금보다 우선하여 변제받을 수 있는 채권입니다.",

    description:
      "주택이 경매 등으로 처분될 때 임차인의 보증금보다 먼저 변제받을 수 있는 채권을 의미합니다. 먼저 설정된 근저당권이나 선순위 임차보증금 등이 해당할 수 있습니다.",

    whyImportant:
      "선순위채권이 많으면 주택이 경매로 넘어갔을 때 내 전세보증금을 전부 돌려받지 못할 수 있습니다.",

    howToCheck:
      "등기부등본의 을구에서 근저당권과 채권최고액을 확인합니다. 선순위 임차보증금 및 임대인의 세금 체납 여부도 별도로 확인해야 합니다.",

    caution: "등기부등본만으로 모든 선순위채권을 확인할 수 있는 것은 아닙니다.",

    example:
      "주택이 2억 원에 매각되고 선순위채권이 8천만 원이라면 남은 금액은 1억 2천만 원입니다. 내 보증금이 1억 5천만 원이라면 3천만 원이 부족할 수 있습니다. 경매 비용과 기타 권리관계를 제외한 단순 예시입니다.",
  },

  {
    termId: "REGISTRY",
    name: "등기부등본",
    keywords: ["등기부등본", "등기사항증명서"],

    shortDescription: "부동산의 소유자와 권리관계를 확인할 수 있는 서류입니다.",

    description:
      "정식 명칭은 등기사항증명서입니다. 표제부에는 부동산의 기본 정보, 갑구에는 소유권 관련 사항, 을구에는 근저당권 등 소유권 이외의 권리가 기록됩니다.",

    whyImportant:
      "실제 소유자와 계약하는지, 주택에 압류나 근저당권 등 위험 요소가 있는지 확인할 수 있습니다.",

    howToCheck:
      "인터넷등기소에서 계약하려는 주택의 등기사항증명서를 열람하거나 발급받습니다. 계약 전과 잔금 지급 직전에 다시 확인하는 것이 좋습니다.",

    caution:
      "등기사항증명서는 열람 시점의 정보를 제공하므로 이후 권리관계가 변경될 수 있습니다.",
  },

  {
    termId: "MORTGAGE",
    name: "근저당권",
    keywords: ["근저당권", "채권최고액"],

    shortDescription: "채무를 담보하기 위해 부동산에 설정하는 권리입니다.",

    description:
      "채무자가 돈을 갚지 못하면 채권자가 담보 부동산의 매각대금에서 우선적으로 변제받을 수 있는 권리입니다.",

    whyImportant:
      "임차인보다 우선하는 근저당권이 많으면 보증금 회수에 불리할 수 있습니다.",

    howToCheck:
      "등기부등본 을구에서 근저당권자, 설정일, 채권최고액을 확인합니다.",

    caution: "채권최고액은 실제 남은 대출금과 동일하지 않을 수 있습니다.",
  },

  {
    termId: "BUILDING_REGISTER",
    name: "건축물대장",
    keywords: ["건축물대장"],

    shortDescription:
      "건축물의 용도, 면적, 구조 등을 확인하는 공적 서류입니다.",

    description:
      "건축물의 주소, 주용도, 면적, 층수, 사용승인일 등의 정보가 기록된 서류입니다.",

    whyImportant:
      "계약하려는 주택의 실제 용도와 공부상 용도가 일치하는지, 위반건축물 여부 등을 확인할 수 있습니다.",

    howToCheck:
      "정부24 또는 세움터에서 건축물대장을 발급받아 계약 대상 호실과 비교합니다.",

    caution:
      "집합건축물은 표제부뿐만 아니라 계약 대상 호실의 전유부도 확인해야 합니다.",
  },

  {
    termId: "VIOLATION",
    name: "위반건축물",
    keywords: ["위반건축물", "불법건축물"],

    shortDescription: "건축 관련 법령을 위반한 건축물입니다.",

    description:
      "허가받지 않은 증축이나 용도 변경 등 건축 관련 법령을 위반한 건축물을 의미합니다.",

    whyImportant:
      "시정명령이나 원상복구 문제가 발생할 수 있으며, 대출 및 반환보증 가입에도 영향을 줄 수 있습니다.",

    howToCheck:
      "건축물대장의 위반건축물 표시와 실제 주택의 구조 및 용도를 확인합니다.",

    caution: "위반 표시가 없더라도 실제 위반 사항이 존재할 가능성이 있습니다.",
  },

  {
    termId: "JEONSE_RATIO",
    name: "전세가율",
    keywords: ["전세가율", "주변 시세", "전세 시세"],

    shortDescription: "주택 매매가격 대비 전세보증금의 비율입니다.",

    description: "전세보증금을 주택 매매가격으로 나눈 뒤 100을 곱한 값입니다.",

    whyImportant:
      "전세가율이 높으면 주택 가격이 하락했을 때 보증금을 돌려받기 어려워질 수 있습니다.",

    howToCheck:
      "국토교통부 실거래가 공개시스템이나 전세 안전 진단 서비스를 통해 매매가격과 전세가격을 비교합니다.",

    example:
      "매매가격이 2억 원이고 전세보증금이 1억 6천만 원이면 전세가율은 80%입니다.",

    caution:
      "전세가율이 낮더라도 선순위채권 등 다른 위험 요소를 함께 확인해야 합니다.",
  },

  {
    termId: "TAX_ARREARS",
    name: "임대인 세금 체납",
    keywords: ["세금 체납", "국세 체납", "지방세 체납", "미납 세금"],

    shortDescription: "임대인이 납부 기한까지 납부하지 않은 세금입니다.",

    description:
      "임대인이 납부해야 할 국세 또는 지방세를 납부하지 않은 상태입니다.",

    whyImportant:
      "세금의 종류와 법정기일 등 권리관계에 따라 임차인의 보증금 회수에 영향을 줄 수 있습니다.",

    howToCheck:
      "임대인에게 국세 및 지방세 납세증명서를 요청하거나 법령상 요건에 따라 미납세금 열람 제도를 이용합니다.",

    caution:
      "세금이 항상 임차보증금보다 우선하는 것은 아니며 구체적인 권리관계에 따라 달라집니다.",
  },

  {
    termId: "FIXED_DATE",
    name: "확정일자",
    keywords: ["확정일자"],

    shortDescription:
      "임대차계약서가 특정 날짜에 존재했음을 공적으로 확인하는 제도입니다.",

    description: "주택 임대차계약서에 공적으로 날짜를 부여하는 제도입니다.",

    whyImportant:
      "주택 인도 및 주민등록 등 대항요건과 함께 갖추면 우선변제권을 취득하는 데 중요한 역할을 합니다.",

    howToCheck:
      "주민센터 또는 인터넷등기소 등을 통해 확정일자를 신청하고 부여 여부를 확인합니다.",

    caution:
      "확정일자만 받는다고 모든 보증금 보호 요건이 충족되는 것은 아닙니다.",
  },

  {
    termId: "OPPOSABILITY",
    name: "대항력",
    keywords: ["대항력", "전입신고"],

    shortDescription:
      "임차권을 새로운 주택 소유자 등 제3자에게 주장할 수 있는 효력입니다.",

    description:
      "주택임대차보호법상 주택의 인도와 주민등록을 마치면 원칙적으로 그 다음 날부터 제3자에 대한 대항력이 발생합니다.",

    whyImportant:
      "주택의 소유자가 변경되는 경우에도 일정한 요건에 따라 임차권을 주장할 수 있습니다.",

    howToCheck:
      "실제 주택에 입주하고 전입신고를 완료한 뒤 주민등록 정보를 확인합니다.",

    caution:
      "대항력 발생 전 설정된 권리관계에 따라 보증금 보호 범위가 달라질 수 있습니다.",
  },

  {
    termId: "PRIORITY_REPAYMENT",
    name: "우선변제권",
    keywords: ["우선변제권"],

    shortDescription:
      "일정한 요건을 갖춘 임차인이 후순위 권리자보다 우선하여 변제받을 권리입니다.",

    description:
      "주택의 인도, 주민등록 및 확정일자 등의 요건을 갖춘 임차인이 경매나 공매 시 후순위 권리자보다 우선하여 보증금을 변제받을 수 있는 권리입니다.",

    whyImportant:
      "임대차 주택이 경매로 넘어갔을 때 보증금을 회수하는 데 중요한 권리입니다.",

    howToCheck: "실제 입주 여부, 전입신고 및 확정일자 취득 여부를 확인합니다.",

    caution:
      "선순위 권리나 배당 절차에 따라 실제 회수 가능한 금액은 달라질 수 있습니다.",
  },

  {
    termId: "RETURN_GUARANTEE",
    name: "전세보증금 반환보증",
    keywords: ["반환보증", "보증보험", "HUG", "보증 가입"],

    shortDescription:
      "일정한 요건에 따라 반환받지 못한 전세보증금을 보증기관이 지급하는 제도입니다.",

    description:
      "임대인이 계약 종료 후 보증금을 반환하지 못하는 경우 보증약관과 지급 요건에 따라 보증기관이 보증금을 지급하는 상품입니다.",

    whyImportant:
      "임대인의 보증금 반환 불이행으로 인한 경제적 피해를 줄이는 데 도움이 됩니다.",

    howToCheck:
      "HUG, HF, SGI 등 보증기관에서 주택 유형, 보증금, 신청 기한 및 가입 가능 여부를 확인합니다.",

    caution:
      "기관마다 가입 및 지급 요건이 다르며, 가입 가능 여부와 실제 보증금 지급 여부는 별도로 판단됩니다.",
  },

  {
    termId: "CONTRACT_SPECIAL",
    name: "계약 특약",
    keywords: ["특약"],

    shortDescription:
      "임대인과 임차인이 별도로 합의하여 계약서에 추가하는 조건입니다.",

    description:
      "일반적인 임대차계약 내용 외에 계약 당사자가 추가로 합의한 사항입니다.",

    whyImportant:
      "추가 근저당권 설정 제한이나 반환보증 가입 불가 시 계약 처리 등 분쟁 예방에 도움이 될 수 있습니다.",

    howToCheck: "계약서에 합의한 특약이 구체적으로 기재되어 있는지 확인합니다.",

    caution:
      "특약의 법적 효력은 구체적인 내용과 관련 법령에 따라 달라질 수 있습니다.",
  },

  {
    termId: "AGENT_REGISTRATION",
    name: "공인중개사 등록",
    keywords: ["공인중개사", "중개사무소"],

    shortDescription: "정상적으로 등록된 중개사무소인지 확인하는 절차입니다.",

    description:
      "부동산 계약을 중개하는 사무소의 개설등록 여부와 중개업 관련 정보를 확인하는 것입니다.",

    whyImportant:
      "무등록 중개업자나 자격을 사칭하는 사람을 통한 계약 피해를 예방하는 데 도움이 됩니다.",

    howToCheck:
      "관할 지방자치단체 또는 부동산 중개업 조회 서비스를 통해 등록 정보를 확인합니다.",
  },

  {
    termId: "NEARBY_DEPOSIT",
    name: "주변 전세 시세",
    keywords: ["주변 전세 시세"],

    shortDescription:
      "주변 유사 주택의 전세 실거래가를 활용하여 산출한 참고 보증금입니다.",

    description:
      "주택 유형, 전용면적 등의 조건이 유사한 주변 주택의 전세 실거래가를 활용한 기준 금액입니다.",

    whyImportant:
      "계약하려는 전세보증금이 주변 시세보다 지나치게 높은지 판단하는 데 도움이 됩니다.",

    howToCheck: "주변 전세 실거래가와 계약 예정인 전세보증금을 비교합니다.",

    caution:
      "주택의 상태, 위치, 거래 시점 및 표본 수에 따라 실제 시세와 차이가 발생할 수 있습니다.",
  },

  {
    termId: "GUARANTEE_LIMIT",
    name: "반환보증 참고 기준",
    keywords: ["반환보증 참고 기준"],

    shortDescription:
      "전세보증금 반환보증 심사와 관련하여 서비스에서 산출한 참고 금액입니다.",

    description:
      "공시가격 등을 활용하여 전세보증금 반환보증 관련 위험을 평가하기 위해 산출한 참고 기준입니다.",

    whyImportant:
      "계약 예정인 보증금과 선순위채권이 반환보증 관련 기준을 초과할 가능성을 확인하는 데 도움이 됩니다.",

    howToCheck:
      "진단 결과를 참고한 뒤 실제 보증기관의 가입 조건과 심사 기준을 확인합니다.",

    caution:
      "서비스에서 산출한 참고 기준은 실제 반환보증 가입 가능 금액이나 승인 결과를 보장하지 않습니다.",
  },
];

// =====================================
// 용어 ID로 조회
// =====================================

export function getRealEstateTerm(termId: string): RealEstateTerm | undefined {
  return REAL_ESTATE_TERMS.find((term) => term.termId === termId);
}

// =====================================
// 체크리스트 제목으로 용어 검색
// =====================================

export function findRealEstateTerm(title: string): RealEstateTerm | undefined {
  const normalize = (value: string) => value.replace(/\s+/g, "").toLowerCase();

  const normalizedTitle = normalize(title);

  let matchedTerm: RealEstateTerm | undefined;
  let longestMatch = 0;

  for (const term of REAL_ESTATE_TERMS) {
    for (const keyword of term.keywords) {
      const normalizedKeyword = normalize(keyword);

      if (
        normalizedKeyword.length > longestMatch &&
        normalizedTitle.includes(normalizedKeyword)
      ) {
        matchedTerm = term;
        longestMatch = normalizedKeyword.length;
      }
    }
  }

  return matchedTerm;
}

// =====================================
// 진단 항목 코드와 용어 ID 매핑
// =====================================

const DIAGNOSIS_TERM_MAP: Record<string, string> = {
  JEONSE_RATIO: "JEONSE_RATIO",
  DEBT_RATIO: "DEBT_RATIO",
  MARKET_COMPARE: "NEARBY_RENT_RATIO",
  HUG_LIMIT: "RETURN_GUARANTEE",
};

// =====================================
// 진단 항목에 해당하는 용어 조회
// =====================================

export function findDiagnosisTerm(
  itemCode: string,
  itemName: string,
): RealEstateTerm | undefined {
  const termId = DIAGNOSIS_TERM_MAP[itemCode];

  if (termId) {
    const term = getRealEstateTerm(termId);

    if (term) {
      return term;
    }
  }

  return findRealEstateTerm(itemName);
}
