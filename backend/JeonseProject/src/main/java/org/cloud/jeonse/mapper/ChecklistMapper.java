package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.ChecklistItemDTO;
import org.cloud.jeonse.dto.ChecklistResponseDTO;
import org.cloud.jeonse.dto.MemberChecklistDTO;

@Mapper
public interface ChecklistMapper {

    // 전체 활성 체크리스트 조회
    List<ChecklistResponseDTO> findActiveItems();

    // 회원별 체크리스트 및 상태 조회
    List<ChecklistResponseDTO> findMemberItems(
            @Param("memberId") Long memberId);

    // 개별 체크리스트 항목 조회
    ChecklistItemDTO findActiveItemById(
            @Param("itemId") Long itemId);

    // 회원별 체크 상태 저장 및 수정
    int upsertMemberChecklist(MemberChecklistDTO dto);

    // 회원의 개별 체크 상태 조회
    MemberChecklistDTO findMemberChecklist(
            @Param("memberId") Long memberId,
            @Param("itemId") Long itemId);
	 
    // 회원별 체크 상태 전체 초기화
	    int deleteByMemberId(
	            @Param("memberId") Long memberId);
}