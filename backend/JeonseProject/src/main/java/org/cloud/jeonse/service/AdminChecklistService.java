package org.cloud.jeonse.service;

import java.util.List;

import org.cloud.jeonse.dto.AdminChecklistRequestDTO;
import org.cloud.jeonse.dto.AdminChecklistResponseDTO;

public interface AdminChecklistService {

    // 전체 항목 조회
    List<AdminChecklistResponseDTO> getItems();

    // 신규 항목 등록
    AdminChecklistResponseDTO createItem(
            AdminChecklistRequestDTO request
    );

    // 기존 항목 수정
    AdminChecklistResponseDTO updateItem(
            Long itemId,
            AdminChecklistRequestDTO request
    );

    // 활성화 여부 변경
    AdminChecklistResponseDTO updateStatus(
            Long itemId,
            Boolean isActive
    );
}