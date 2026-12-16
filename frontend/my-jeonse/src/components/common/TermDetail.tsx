import { useState, useId } from "react";

import type { RealEstateTerm } from "../../types/realEstateTerm";

interface Props {
  term: RealEstateTerm;
}

function TermDetail({ term }: Props) {
  const [expanded, setExpanded] = useState(false);

  const detailId = useId();

  return (
    <div className="mt-3">
      <button
        type="button"
        aria-expanded={expanded}
        aria-controls={detailId}
        onClick={() => setExpanded((prev) => !prev)}
        className="inline-flex items-center gap-1 text-sm font-medium text-primary hover:underline"
      >
        {expanded ? "설명 접기" : "더 알아보기"}

        <svg
          xmlns="http://www.w3.org/2000/svg"
          width="16"
          height="16"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className={`transition-transform ${expanded ? "rotate-180" : ""}`}
          aria-hidden="true"
        >
          <path d="m6 9 6 6 6-6" />
        </svg>
      </button>

      {expanded && (
        <section
          id={detailId}
          className="p-5 mt-3 space-y-5 border border-blue-200 rounded-lg bg-blue-50/70"
        >
          {/* 용어 정의 */}

          <div>
            <h4 className="mb-2 text-sm font-bold text-blue-900">
              {term.name}이란?
            </h4>

            <p className="text-sm leading-relaxed text-gray-700">
              {term.description}
            </p>
          </div>

          {/* 확인 이유 */}

          <div>
            <h4 className="mb-2 text-sm font-bold text-blue-900">
              왜 확인해야 하나요?
            </h4>

            <p className="text-sm leading-relaxed text-gray-700">
              {term.whyImportant}
            </p>
          </div>

          {/* 이해하기 쉬운 예시 */}

          {term.example && (
            <div className="p-4 bg-white border border-blue-100 rounded-lg">
              <h4 className="mb-2 text-sm font-bold text-blue-900">
                쉽게 이해하는 예시
              </h4>

              <p className="text-sm leading-relaxed text-gray-700">
                {term.example}
              </p>
            </div>
          )}

          {/* 확인 방법 */}

          <div>
            <h4 className="mb-2 text-sm font-bold text-blue-900">
              어떻게 확인하나요?
            </h4>

            <p className="text-sm leading-relaxed text-gray-700">
              {term.howToCheck}
            </p>
          </div>

          {/* 주의 사항 */}

          {term.caution && (
            <div className="p-4 border rounded-lg border-amber-200 bg-amber-50">
              <h4 className="mb-2 text-sm font-bold text-amber-800">
                주의 사항
              </h4>

              <p className="text-sm leading-relaxed text-amber-900">
                {term.caution}
              </p>
            </div>
          )}
        </section>
      )}
    </div>
  );
}

export default TermDetail;
