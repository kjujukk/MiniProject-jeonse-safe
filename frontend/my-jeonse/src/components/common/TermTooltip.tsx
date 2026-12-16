import { useState, useId } from "react";

import type { RealEstateTerm } from "../../types/realEstateTerm";

interface Props {
  term: RealEstateTerm;
}

function TermTooltip({ term }: Props) {
  const [hovered, setHovered] = useState(false);
  const [opened, setOpened] = useState(false);

  const tooltipId = useId();

  const visible = hovered || opened;

  return (
    <span
      className="relative inline-flex items-center"
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
    >
      <button
        type="button"
        className="inline-flex items-center justify-center w-5 h-5 text-gray-400 transition-colors hover:text-primary focus-visible:text-primary"
        aria-label={`${term.name} 용어 설명`}
        aria-expanded={visible}
        aria-describedby={visible ? tooltipId : undefined}
        onClick={() => setOpened((prev) => !prev)}
        onFocus={() => setHovered(true)}
        onBlur={() => {
          setHovered(false);
          setOpened(false);
        }}
        onKeyDown={(event) => {
          if (event.key === "Escape") {
            setHovered(false);
            setOpened(false);
          }
        }}
      >
        <svg
          xmlns="http://www.w3.org/2000/svg"
          width="18"
          height="18"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.8"
          strokeLinecap="round"
          strokeLinejoin="round"
          aria-hidden="true"
        >
          <circle cx="12" cy="12" r="10" />

          <path d="M9.1 9a3 3 0 0 1 5.8 1c0 2-3 3-3 3" />

          <path d="M12 17h.01" />
        </svg>
      </button>

      {visible && (
        <span
          id={tooltipId}
          role="tooltip"
          className="absolute z-50 w-56 p-3 mb-2 text-left text-white -translate-x-1/2 rounded-lg shadow-lg bottom-full left-1/2 sm:w-64 bg-slate-800"
        >
          <span className="block mb-1 text-sm font-bold">{term.name}이란?</span>

          <span className="block text-xs font-normal leading-relaxed">
            {term.shortDescription}
          </span>

          <span className="absolute w-2 h-2 rotate-45 -translate-x-1/2 bg-slate-800 -bottom-1 left-1/2" />
        </span>
      )}
    </span>
  );
}

export default TermTooltip;
