import { useState } from "react";
import type { FormEvent } from "react";

import type { ContractInfo } from "../../types/diagnosis";

import TermTooltip from "../common/TermTooltip";
import TermDetail from "../common/TermDetail";

import { getRealEstateTerm } from "../../data/realEstateTerms";

interface Props {
  onSubmit: (contract: ContractInfo) => void;
}

function ContractInput({ onSubmit }: Props) {
  const seniorClaimTerm = getRealEstateTerm("SENIOR_CLAIM");

  // 기존 상태 관리 코드 유지

  // =====================================
  // 상태 관리
  // =====================================

  const [deposit, setDeposit] = useState("");

  const [seniorClaims, setSeniorClaims] = useState("");

  const [claimStatus, setClaimStatus] = useState<"KNOWN" | "NONE" | "UNKNOWN">(
    "UNKNOWN",
  );

  const [error, setError] = useState("");

  // =====================================
  // 금액 입력 검증
  // =====================================

  const handleMoneyChange = (
    value: string,
    setter: (value: string) => void,
  ) => {
    // 숫자 및 소수점만 허용
    // 소수점 이하 최대 4자리 (1원 단위)
    if (/^\d*(\.\d{0,4})?$/.test(value)) {
      setter(value);
      setError("");
    }
  };

  // =====================================
  // 만원 → 원 변환
  // =====================================

  const toWon = (value: string) => {
    return Math.round(Number(value) * 10000);
  };

  // =====================================
  // 원 단위 금액 표시
  // =====================================

  const formatWon = (value: string) => {
    const amount = toWon(value);

    if (!Number.isSafeInteger(amount) || amount < 0) {
      return "-";
    }

    return amount.toLocaleString("ko-KR") + "원";
  };

  // =====================================
  // 선순위채권 상태 변경
  // =====================================

  const handleClaimStatusChange = (status: "KNOWN" | "NONE" | "UNKNOWN") => {
    setClaimStatus(status);
    setError("");

    if (status !== "KNOWN") {
      setSeniorClaims("");
    }
  };

  // =====================================
  // 계약정보 확인 및 제출
  // =====================================

  const handleSubmit = (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError("");

    const depositWon = toWon(deposit);

    // 전세보증금 검증
    if (
      !deposit.trim() ||
      !Number.isSafeInteger(depositWon) ||
      depositWon <= 0
    ) {
      setError("올바른 전세보증금을 입력해 주세요.");
      return;
    }

    let seniorClaimsWon: number | null = null;

    // 선순위채권 없음
    if (claimStatus === "NONE") {
      seniorClaimsWon = 0;
    }

    // 선순위채권 금액을 알고 있는 경우
    if (claimStatus === "KNOWN") {
      seniorClaimsWon = toWon(seniorClaims);

      if (
        !seniorClaims.trim() ||
        !Number.isSafeInteger(seniorClaimsWon) ||
        seniorClaimsWon <= 0
      ) {
        setError("올바른 선순위채권 금액을 입력해 주세요.");
        return;
      }
    }

    // 선순위채권 미확인 시 null 유지

    onSubmit({
      deposit: depositWon,
      seniorClaims: seniorClaimsWon,
    });
  };

  // =====================================
  // 화면 출력
  // =====================================

  return (
    <section className="p-6 mt-6 bg-white border rounded-xl">
      <h2 className="mb-2 text-xl font-bold">4. 계약정보 입력</h2>

      <p className="mb-6 text-sm text-gray-500">
        계약 예정인 전세보증금과 선순위채권 정보를 입력해 주세요.
      </p>

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* 전세보증금 */}
        <div>
          <label htmlFor="deposit" className="block mb-2 font-medium">
            전세보증금 *
          </label>

          <div className="flex items-center gap-3">
            <input
              id="deposit"
              type="text"
              inputMode="decimal"
              autoComplete="off"
              className="flex-1 min-w-0 input input-bordered"
              value={deposit}
              onChange={(e) => handleMoneyChange(e.target.value, setDeposit)}
              placeholder="예: 15000"
              required
            />

            <span>만원</span>
          </div>

          {deposit && (
            <p className="mt-2 text-sm text-blue-600">{formatWon(deposit)}</p>
          )}
        </div>

        {/* 선순위채권 */}
        <div>
          <div className="flex items-center gap-2 mb-3">
            <span className="font-medium">선순위채권</span>

            {seniorClaimTerm && <TermTooltip term={seniorClaimTerm} />}
          </div>

          <div className="space-y-3">
            {/* 채권 금액을 알고 있음 */}
            <label className="flex items-center gap-3 cursor-pointer">
              <input
                type="radio"
                name="claimStatus"
                className="radio radio-primary"
                checked={claimStatus === "KNOWN"}
                onChange={() => handleClaimStatusChange("KNOWN")}
              />

              <span>채권 금액을 알고 있음</span>
            </label>

            {/* 선순위채권 없음 */}
            <label className="flex items-center gap-3 cursor-pointer">
              <input
                type="radio"
                name="claimStatus"
                className="radio radio-primary"
                checked={claimStatus === "NONE"}
                onChange={() => handleClaimStatusChange("NONE")}
              />

              <span>선순위채권 없음</span>
            </label>

            {/* 선순위채권 미확인 */}
            <label className="flex items-center gap-3 cursor-pointer">
              <input
                type="radio"
                name="claimStatus"
                className="radio radio-primary"
                checked={claimStatus === "UNKNOWN"}
                onChange={() => handleClaimStatusChange("UNKNOWN")}
              />

              <span>선순위채권 확인하지 못함</span>
            </label>
          </div>
        </div>

        {/* 채권 금액 입력 */}
        {claimStatus === "KNOWN" && (
          <div>
            <label htmlFor="seniorClaims" className="block mb-2 font-medium">
              선순위채권 금액 *
            </label>

            <div className="flex items-center gap-3">
              <input
                id="seniorClaims"
                type="text"
                inputMode="decimal"
                autoComplete="off"
                className="flex-1 min-w-0 input input-bordered"
                value={seniorClaims}
                onChange={(e) =>
                  handleMoneyChange(e.target.value, setSeniorClaims)
                }
                placeholder="예: 3000"
                required
              />

              <span>만원</span>
            </div>

            {seniorClaims && (
              <p className="mt-2 text-sm text-blue-600">
                {formatWon(seniorClaims)}
              </p>
            )}
          </div>
        )}

        {/* 선순위채권 미확인 경고 */}
        {claimStatus === "UNKNOWN" && (
          <div className="alert alert-warning">
            <span className="text-sm">
              선순위채권을 확인하지 못한 경우 정확한 보증금 회수 위험도 판단이
              어려울 수 있습니다. 등기사항증명서 등 관련 자료를 확인해 주세요.
            </span>
          </div>
        )}

        {/* 선순위채권 상세 설명 */}
        {seniorClaimTerm && (
          <div className="p-4 border border-blue-200 rounded-lg bg-blue-50/50">
            <p className="text-sm leading-relaxed text-gray-600">
              {seniorClaimTerm.shortDescription}
            </p>

            <TermDetail term={seniorClaimTerm} />

            <a
              href="https://www.iros.go.kr"
              target="_blank"
              rel="noopener noreferrer"
              className="inline-block mt-3 text-sm link link-primary"
            >
              인터넷등기소 바로가기 ↗
            </a>
          </div>
        )}

        {/* 입력 오류 */}
        {error && (
          <div className="alert alert-error" role="alert">
            <span>{error}</span>
          </div>
        )}

        {/* 진단 실행 버튼 */}
        <button type="submit" className="w-full btn btn-primary">
          전세 안전 진단하기
        </button>
      </form>
    </section>
  );
}

export default ContractInput;
