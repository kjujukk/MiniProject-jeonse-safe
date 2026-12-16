import { Link } from "react-router-dom";

// 프로젝트 진단 알고리즘 설계 기준
const criteria = [
  {
    name: "전세가율",
    score: 20,
    description: "추정 매매가 대비 전세보증금의 비율을 분석합니다.",
  },
  {
    name: "선순위채권 포함 위험",
    score: 25,
    description: "전세보증금과 선순위채권을 합산하여 추정 매매가와 비교합니다.",
  },
  {
    name: "주변 전세 시세 비교",
    score: 15,
    description: "주변 유사 주택의 전세 시세와 입력 보증금을 비교합니다.",
  },
  {
    name: "호실 주거용 여부",
    score: 10,
    description: "건축물대장에 기록된 호실 용도를 확인합니다.",
  },
  {
    name: "위반건축물 여부",
    score: 10,
    description:
      "확인 가능한 위반건축물 정보를 분석하며, 정보가 없으면 미확인으로 처리합니다.",
  },
  {
    name: "반환보증 참고 기준",
    score: 15,
    description:
      "공시가격 등에 기반한 프로젝트의 참고 기준과 보증금을 비교합니다.",
  },
  {
    name: "신축 건물 시세 불확실성",
    score: 5,
    description: "신축 건물의 거래 표본 및 시세 추정 신뢰도를 확인합니다.",
  },
];

const grades = [
  {
    label: "안전",
    code: "SAFE",
    range: "80점 이상",
    description: "내부 평가 기준상 상대적으로 낮은 위험",
    style: "border-green-200 bg-green-50 text-green-800",
  },
  {
    label: "주의",
    code: "CAUTION",
    range: "60점 이상 ~ 80점 미만",
    description: "추가 확인이 필요한 위험 요소가 있음",
    style: "border-orange-200 bg-orange-50 text-orange-800",
  },
  {
    label: "위험",
    code: "DANGER",
    range: "60점 미만",
    description: "중요한 위험 요소가 확인되거나 점수가 낮음",
    style: "border-red-200 bg-red-50 text-red-800",
  },
  {
    label: "판단 보류",
    code: "UNKNOWN",
    range: "정보 부족",
    description: "핵심 정보 또는 평가에 필요한 데이터가 부족함",
    style: "border-gray-200 bg-gray-50 text-gray-700",
  },
];

const estimates = [
  {
    name: "동일 건물 · 유사 면적",
    description:
      "대상 주택과 면적이 비슷한 동일 건물의 매매 실거래가를 우선 활용합니다.",
    confidence: "높음",
  },
  {
    name: "동일 건물 · 면적 환산",
    description:
      "동일 건물의 단위면적당 거래 가격을 대상 주택 면적으로 환산합니다.",
    confidence: "보통",
  },
  {
    name: "동일 법정동 · 유사 주택",
    description:
      "같은 법정동에서 주택 유형과 면적 등이 유사한 거래를 활용합니다.",
    confidence: "낮음",
  },
  {
    name: "공시가격 기반 추정",
    description:
      "실거래가 자료가 부족할 때 공시가격을 활용한 참고 추정값을 제공합니다.",
    confidence: "참고",
  },
];

const dataSources = [
  {
    name: "행정안전부",
    data: "도로명주소 및 법정동코드",
    purpose: "주소 검색, 지역 코드 매칭",
  },
  {
    name: "국토교통부",
    data: "매매·전월세 실거래가",
    purpose: "시세 추정, 주변 전세 비교, 지역 통계",
  },
  {
    name: "국토교통부",
    data: "건축물대장 정보",
    purpose: "건물 및 호실 용도·면적 등 확인",
  },
  {
    name: "V-World",
    data: "공동주택 공시가격",
    purpose: "공시가격 조회 및 참고 지표 산출",
  },
  {
    name: "카카오맵",
    data: "지도 및 지역 위치",
    purpose: "선택한 법정동의 위치 표시",
  },
];

const steps = [
  {
    name: "주소 및 건물 선택",
    description: "도로명주소를 검색하고 진단 대상 건물과 호실을 선택합니다.",
  },
  {
    name: "계약정보 입력",
    description: "전세보증금과 확인된 선순위채권 정보를 입력합니다.",
  },
  {
    name: "진단 결과 확인",
    description:
      "종합 점수, 항목별 분석 결과, 데이터 확인율 및 권장사항을 확인합니다.",
  },
  {
    name: "계약 체크리스트 활용",
    description: "계약 단계별로 직접 확인해야 하는 사항을 점검합니다.",
  },
];

function AboutPage() {
  return (
    <article className="w-full max-w-6xl min-w-0 px-4 py-12 mx-auto sm:px-6">
      <header className="p-6 mb-8 border border-blue-100 rounded-xl bg-blue-50 sm:p-10">
        <h1 className="mb-4 text-3xl font-bold text-blue-900 sm:text-4xl">
          전세안전 서비스 소개
        </h1>
        <p className="max-w-3xl text-base leading-relaxed text-gray-700">
          전세안전은 공공데이터와 사용자가 입력한 계약정보를 바탕으로 전세
          계약의 위험 요소를 분석하고, 계약 전후 확인해야 하는 사항을 안내하는
          서비스입니다.
        </p>
        <div className="flex flex-wrap gap-3 mt-6">
          <Link to="/diagnosis" className="btn btn-primary">
            전세 안전 진단하기
          </Link>
          <Link
            to="/checklist"
            className="bg-white btn btn-outline btn-primary"
          >
            체크리스트 보기
          </Link>
        </div>
      </header>

      <nav
        aria-label="서비스 소개 목차"
        className="flex flex-wrap pb-4 mb-8 text-sm font-medium text-gray-600 border-b gap-x-6 gap-y-3"
      >
        <a href="#about-how" className="hover:text-blue-600">
          이용 방법
        </a>
        <a href="#about-criteria" className="hover:text-blue-600">
          진단 기준
        </a>
        <a href="#about-estimation" className="hover:text-blue-600">
          시세 추정 방식
        </a>
        <a href="#about-sources" className="hover:text-blue-600">
          데이터 출처
        </a>
        <a href="#about-notice" className="hover:text-blue-600">
          유의사항
        </a>
      </nav>

      <section id="about-how" className="mb-8 scroll-mt-6">
        <h2 className="mb-4 text-2xl font-bold">서비스 이용 방법</h2>
        <ol className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {steps.map((step, index) => (
            <li key={step.name} className="p-5 bg-white border rounded-xl">
              <span className="inline-flex items-center justify-center w-8 h-8 mb-3 font-bold text-blue-700 bg-blue-100 rounded-full">
                {index + 1}
              </span>
              <h3 className="mb-2 font-bold">{step.name}</h3>
              <p className="text-sm leading-relaxed text-gray-600">
                {step.description}
              </p>
            </li>
          ))}
        </ol>
        <p className="mt-4 text-sm leading-relaxed text-gray-500">
          진단과 체크리스트는 비회원도 이용할 수 있습니다. 회원은 진단 이력 저장
          및 계정별 체크리스트 관리 기능을 사용할 수 있습니다.
        </p>
      </section>

      <section
        id="about-criteria"
        className="min-w-0 p-5 mb-8 bg-white border rounded-xl scroll-mt-6 sm:p-7"
      >
        <h2 className="mb-2 text-2xl font-bold">전세 안전 진단 기준</h2>
        <p className="mb-5 text-sm leading-relaxed text-gray-600">
          프로젝트의 자체 평가 기준에 따라 7개 항목을 분석합니다. 확인 가능한
          항목의 위험 감점을 반영하며, 정보가 없는 항목을 안전으로 간주하지
          않습니다.
        </p>

        <div className="w-full min-w-0 overflow-x-auto">
          <table className="w-full table min-w-[560px]">
            <thead className="text-gray-600 bg-gray-50">
              <tr>
                <th>진단 항목</th>
                <th className="text-center whitespace-nowrap">최대 감점</th>
                <th>분석 내용</th>
              </tr>
            </thead>
            <tbody>
              {criteria.map((item) => (
                <tr key={item.name}>
                  <th scope="row" className="font-medium whitespace-nowrap">
                    {item.name}
                  </th>
                  <td className="text-center whitespace-nowrap">
                    {item.score}점
                  </td>
                  <td className="text-sm leading-relaxed text-gray-600">
                    {item.description}
                  </td>
                </tr>
              ))}
            </tbody>
            <tfoot className="bg-gray-50">
              <tr>
                <th>합계</th>
                <td className="font-bold text-center">
                  {criteria.reduce((sum, item) => sum + item.score, 0)}점
                </td>
                <td />
              </tr>
            </tfoot>
          </table>
        </div>

        <h3 className="mt-8 mb-3 text-lg font-bold">
          위험등급과 기본 점수 기준
        </h3>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {grades.map((grade) => (
            <article
              key={grade.code}
              className={"p-4 border rounded-lg " + grade.style}
            >
              <h4 className="font-bold">{grade.label}</h4>
              <p className="mt-2 text-sm font-semibold">{grade.range}</p>
              <p className="mt-2 text-sm leading-relaxed">
                {grade.description}
              </p>
            </article>
          ))}
        </div>
        <p className="p-4 mt-4 text-sm leading-relaxed text-blue-900 rounded-lg bg-blue-50">
          위 점수 구간은 기본 설계 기준입니다. 최종 위험등급은 주요 위험 요소 및
          데이터 확인율에 따라 보정될 수 있습니다. 종합 점수와 함께 항목별 평가
          및 미확인 정보를 확인해야 합니다.
        </p>
      </section>

      <section
        id="about-estimation"
        className="p-5 mb-8 bg-white border rounded-xl scroll-mt-6 sm:p-7"
      >
        <h2 className="mb-2 text-2xl font-bold">매매가 추정 방식</h2>
        <p className="mb-5 text-sm leading-relaxed text-gray-600">
          거래 데이터의 확보 여부에 따라 다음 방식으로 순차적으로 매매가 추정을
          시도합니다.
        </p>
        <ol className="border divide-y rounded-lg">
          {estimates.map((item, index) => (
            <li key={item.name} className="flex items-start gap-4 p-4">
              <span className="flex items-center justify-center w-8 h-8 font-bold text-blue-700 bg-blue-100 rounded-full shrink-0">
                {index + 1}
              </span>
              <div className="flex-1 min-w-0">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h3 className="font-bold">{item.name}</h3>
                  <span className="px-2 py-1 text-xs font-medium text-gray-600 bg-gray-100 rounded-full">
                    신뢰도: {item.confidence}
                  </span>
                </div>
                <p className="mt-2 text-sm leading-relaxed text-gray-600">
                  {item.description}
                </p>
              </div>
            </li>
          ))}
        </ol>
        <p className="mt-4 text-sm leading-relaxed text-gray-500">
          모든 방식에 필요한 자료가 부족하면 매매가를 추정하지 않습니다.
          추정값은 실제 거래 가격이나 감정평가 금액과 다를 수 있습니다.
        </p>
      </section>

      <section
        id="about-sources"
        className="min-w-0 p-5 mb-8 bg-white border rounded-xl scroll-mt-6 sm:p-7"
      >
        <h2 className="mb-4 text-2xl font-bold">데이터 출처</h2>
        <div className="w-full min-w-0 overflow-x-auto">
          <table className="w-full table min-w-[560px]">
            <thead className="text-gray-600 bg-gray-50">
              <tr>
                <th>제공 기관·서비스</th>
                <th>데이터</th>
                <th>활용 목적</th>
              </tr>
            </thead>
            <tbody>
              {dataSources.map((item) => (
                <tr key={item.data}>
                  <th scope="row" className="font-medium whitespace-nowrap">
                    {item.name}
                  </th>
                  <td>{item.data}</td>
                  <td className="text-gray-600">{item.purpose}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <p className="mt-4 text-sm leading-relaxed text-gray-500">
          데이터 제공 시점과 수집 주기에 따라 실제 현황과 차이가 있을 수
          있습니다. 지역별 시세는 수집·집계된 지역과 기간에 한하여 제공됩니다.
        </p>
        <Link
          to="/region-stats"
          className="mt-4 btn btn-outline btn-primary btn-sm"
        >
          지역별 시세 보기
        </Link>
      </section>

      <section
        id="about-notice"
        className="p-5 mb-8 border border-amber-200 rounded-xl bg-amber-50 scroll-mt-6 sm:p-7"
      >
        <h2 className="mb-3 text-xl font-bold text-amber-900">
          이용 시 유의사항
        </h2>
        <ul className="pl-5 space-y-2 text-sm leading-relaxed list-disc text-amber-950">
          <li>진단 대상은 현재 아파트 및 연립·다세대주택의 전세 계약입니다.</li>
          <li>
            진단 결과는 계약 검토를 돕는 참고 정보로, 계약의 안전이나 보증금
            반환을 보장하지 않습니다.
          </li>
          <li>
            선순위채권 등 확인하지 못한 정보는 없는 것으로 입력하지 말고 미확인
            상태로 남겨 주세요.
          </li>
          <li>
            반환보증 관련 결과는 참고 지표이며 실제 보증 가입 가능 여부를
            확정하지 않습니다.
          </li>
          <li>
            계약에 필요한 최신 서류와 실제 권리관계는 직접 확인해야 합니다.
          </li>
        </ul>
      </section>

      <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
        <Link to="/diagnosis" className="btn btn-primary">
          전세 안전 진단 시작하기
        </Link>
        <Link to="/" className="btn btn-outline">
          홈으로 돌아가기
        </Link>
      </div>
    </article>
  );
}

export default AboutPage;
