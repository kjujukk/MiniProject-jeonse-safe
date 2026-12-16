import type { DiagnosisResult } from "../types/diagnosis";

let pendingResult: DiagnosisResult | null = null;

export function setDiagnosisDraft(result: DiagnosisResult) {
  pendingResult = result;
}

export function getDiagnosisDraft(): DiagnosisResult | null {
  return pendingResult;
}

export function clearDiagnosisDraft() {
  pendingResult = null;
}
