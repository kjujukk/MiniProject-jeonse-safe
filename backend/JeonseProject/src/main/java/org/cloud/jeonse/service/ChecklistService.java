package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.ChecklistResponseDTO;
import org.cloud.jeonse.dto.ChecklistUpdateResponseDTO;
import org.cloud.jeonse.dto.ChecklistMergeRequestDTO;

public interface ChecklistService {

    // 전체 체크리스트 조회
    List<ChecklistResponseDTO> getChecklists();

    // 회원별 체크리스트 조회
    List<ChecklistResponseDTO> getMemberChecklists(
            Long memberId);

    // 개별 체크 상태 변경
    ChecklistUpdateResponseDTO updateChecklist(
            Long memberId,
            Long itemId,
            String checkStatus);

    // 전체 체크 상태 저장 및 병합
    List<ChecklistResponseDTO> mergeChecklists(
            Long memberId,
            ChecklistMergeRequestDTO request);

    // 회원별 체크 상태 초기화
    void resetChecklists(Long memberId);
}