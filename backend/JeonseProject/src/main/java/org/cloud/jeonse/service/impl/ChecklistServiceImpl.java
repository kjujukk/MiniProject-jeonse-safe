package org.cloud.jeonse.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.cloud.jeonse.dto.ChecklistItemDTO;
import org.cloud.jeonse.dto.ChecklistResponseDTO;
import org.cloud.jeonse.dto.ChecklistUpdateResponseDTO;
import org.cloud.jeonse.dto.ChecklistMergeItemDTO;
import org.cloud.jeonse.dto.ChecklistMergeRequestDTO;
import org.cloud.jeonse.dto.MemberChecklistDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.ChecklistMapper;
import org.cloud.jeonse.service.ChecklistService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChecklistServiceImpl
        implements ChecklistService {

    private final ChecklistMapper checklistMapper;

    private static final ZoneId KOREA_ZONE =
            ZoneId.of("Asia/Seoul");

    // 허용되는 체크 상태
    private static final Set<String> VALID_STATUSES =
            Set.of(
                    "PENDING",
                    "COMPLETED",
                    "NOT_APPLICABLE"
            );


    // =====================================
    // 전체 체크리스트 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<ChecklistResponseDTO> getChecklists() {

        return checklistMapper.findActiveItems();
    }


    // =====================================
    // 회원별 체크리스트 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<ChecklistResponseDTO> getMemberChecklists(
            Long memberId) {

        validateMemberId(memberId);

        return checklistMapper.findMemberItems(memberId);
    }


    // =====================================
    // 개별 체크 상태 변경
    // =====================================

    @Override
    @Transactional
    public ChecklistUpdateResponseDTO updateChecklist(
            Long memberId,
            Long itemId,
            String checkStatus) {

        validateMemberId(memberId);

        ChecklistItemDTO item =
                validateItem(itemId);

        validateCheckStatus(
                item,
                checkStatus
        );

        saveChecklist(
                memberId,
                itemId,
                checkStatus
        );

        // 실제 DB에 저장된 상태 조회
        MemberChecklistDTO saved =
                checklistMapper.findMemberChecklist(
                        memberId,
                        itemId
                );

        if (saved == null) {

            throw new IllegalStateException(
                    "체크리스트 저장 결과를 확인할 수 없습니다."
            );
        }

        return toUpdateResponse(saved);
    }


    // =====================================
    // 전체 체크 상태 저장 및 병합
    // =====================================

    @Override
    @Transactional
    public List<ChecklistResponseDTO> mergeChecklists(
            Long memberId,
            ChecklistMergeRequestDTO request) {

        validateMemberId(memberId);

        if (request == null
                || request.getItems() == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "저장할 체크리스트 정보가 없습니다."
            );
        }

        List<ChecklistMergeItemDTO> items =
                request.getItems();

        // 비정상적으로 많은 요청 방지
        if (items.size() > 1000) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "체크리스트 요청 항목이 너무 많습니다."
            );
        }

        Set<Long> itemIds = new HashSet<>();

        // 1. 전체 요청 검증
        for (ChecklistMergeItemDTO mergeItem : items) {

            if (mergeItem == null) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "잘못된 체크리스트 항목입니다."
                );
            }

            Long itemId = mergeItem.getItemId();

            ChecklistItemDTO item =
                    validateItem(itemId);

            // 동일 항목 중복 요청 차단
            if (!itemIds.add(itemId)) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "중복된 체크리스트 항목이 있습니다."
                );
            }

            validateCheckStatus(
                    item,
                    mergeItem.getCheckStatus()
            );
        }

        // 2. 검증 완료된 항목만 저장
        // 항목 ID 순서로 저장하여 교착상태 가능성 감소
        List<ChecklistMergeItemDTO> sortedItems =
                items.stream()
                        .sorted((a, b) ->
                                a.getItemId()
                                        .compareTo(b.getItemId()))
                        .toList();

        for (ChecklistMergeItemDTO mergeItem : sortedItems) {

            saveChecklist(
                    memberId,
                    mergeItem.getItemId(),
                    mergeItem.getCheckStatus()
            );
        }

        log.info(
                "체크리스트 병합 완료. memberId={}, count={}",
                memberId,
                items.size()
        );

        // 3. 변경된 전체 체크리스트 반환
        return checklistMapper.findMemberItems(memberId);
    }


    // =====================================
    // 회원별 체크 상태 초기화
    // =====================================

    @Override
    @Transactional
    public void resetChecklists(Long memberId) {

        validateMemberId(memberId);

        int deletedCount =
                checklistMapper.deleteByMemberId(memberId);

        log.info(
                "체크리스트 초기화 완료. memberId={}, count={}",
                memberId,
                deletedCount
        );
    }


    // =====================================
    // 체크 상태 저장 공통 처리
    // =====================================

    private void saveChecklist(
            Long memberId,
            Long itemId,
            String checkStatus) {

        MemberChecklistDTO dto =
                new MemberChecklistDTO();

        dto.setMemberId(memberId);

        dto.setChecklistItemId(itemId);

        dto.setCheckStatus(checkStatus);

        // 완료 상태에서만 완료 시각 기록
        if ("COMPLETED".equals(checkStatus)) {

            dto.setCheckedAt(
                    LocalDateTime.now(KOREA_ZONE)
                            .withNano(0)
            );

        } else {

            dto.setCheckedAt(null);
        }

        checklistMapper.upsertMemberChecklist(dto);
    }


    // =====================================
    // 회원 ID 검증
    // =====================================

    private void validateMemberId(Long memberId) {

        if (memberId == null || memberId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "유효하지 않은 회원 정보입니다."
            );
        }
    }


    // =====================================
    // 체크리스트 항목 검증
    // =====================================

    private ChecklistItemDTO validateItem(Long itemId) {

        if (itemId == null || itemId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "유효하지 않은 체크리스트 항목입니다."
            );
        }

        ChecklistItemDTO item =
                checklistMapper.findActiveItemById(itemId);

        if (item == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "존재하지 않거나 비활성화된 항목입니다."
            );
        }

        return item;
    }


    // =====================================
    // 체크 상태 검증
    // =====================================

    private void validateCheckStatus(
            ChecklistItemDTO item,
            String checkStatus) {

        if (checkStatus == null
                || !VALID_STATUSES.contains(checkStatus)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "유효하지 않은 체크 상태입니다."
            );
        }

        // 필수 항목은 해당 없음 선택 불가
        if ("REQUIRED".equals(item.getRequirementType())
                && "NOT_APPLICABLE".equals(checkStatus)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "필수 확인 항목은 해당 없음으로 "
                    + "변경할 수 없습니다."
            );
        }
    }


    // =====================================
    // 상태 변경 응답 DTO 변환
    // =====================================

    private ChecklistUpdateResponseDTO toUpdateResponse(
            MemberChecklistDTO saved) {

        ChecklistUpdateResponseDTO response =
                new ChecklistUpdateResponseDTO();

        response.setItemId(
                saved.getChecklistItemId()
        );

        response.setCheckStatus(
                saved.getCheckStatus()
        );

        if (saved.getCheckedAt() != null) {

            response.setCheckedAt(
                    saved.getCheckedAt()
                            .atZone(KOREA_ZONE)
                            .toOffsetDateTime()
            );

        } else {

            response.setCheckedAt(null);
        }

        return response;
    }
}