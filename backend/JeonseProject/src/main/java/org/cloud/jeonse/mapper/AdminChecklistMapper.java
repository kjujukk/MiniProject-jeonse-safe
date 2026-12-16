package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.AdminChecklistResponseDTO;

@Mapper
public interface AdminChecklistMapper {

    // 전체 체크리스트 조회
    List<AdminChecklistResponseDTO> findAllItems();

    // 특정 항목 조회
    AdminChecklistResponseDTO findById(
            @Param("itemId") Long itemId
    );

    // 수정 대상 항목 잠금
    AdminChecklistResponseDTO findByIdForUpdate(
            @Param("itemId") Long itemId
    );

    // 같은 단계의 정렬 순서 중복 확인
    int countDuplicateSortOrder(
            @Param("stage") String stage,
            @Param("sortOrder") Integer sortOrder,
            @Param("excludeItemId") Long excludeItemId
    );

    // 해당 없음 상태인 회원 기록 수
    int countNotApplicableRecords(
            @Param("itemId") Long itemId
    );

    // 체크리스트 등록
    int insertItem(
            AdminChecklistResponseDTO item
    );

    // 체크리스트 수정
    int updateItem(
            AdminChecklistResponseDTO item
    );

    // 활성화 여부 변경
    int updateStatus(
            @Param("itemId") Long itemId,
            @Param("isActive") Boolean isActive
    );
}