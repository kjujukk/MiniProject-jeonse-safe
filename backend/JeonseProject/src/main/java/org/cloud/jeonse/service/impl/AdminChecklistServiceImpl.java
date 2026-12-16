package org.cloud.jeonse.service.impl;

import java.net.URI;
import java.util.List;
import java.util.Set;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.AdminChecklistRequestDTO;
import org.cloud.jeonse.dto.AdminChecklistResponseDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.AdminChecklistMapper;

import org.cloud.jeonse.service.AdminChecklistService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminChecklistServiceImpl
        implements AdminChecklistService {

    private final AdminChecklistMapper adminChecklistMapper;


    private static final Set<String> VALID_STAGES =
            Set.of(
                    "BEFORE_CONTRACT",
                    "CONTRACT_DAY",
                    "AFTER_CONTRACT",
                    "MOVE_IN"
            );

    private static final Set<String> VALID_REQUIREMENT_TYPES =
            Set.of(
                    "REQUIRED",
                    "OPTIONAL",
                    "CONDITIONAL"
            );


    // =====================================
    // 전체 체크리스트 조회
    // =====================================

    @Override
    @Transactional(readOnly = true)
    public List<AdminChecklistResponseDTO> getItems() {

        return adminChecklistMapper.findAllItems();
    }


    // =====================================
    // 체크리스트 신규 등록
    // =====================================

    @Override
    @Transactional
    public AdminChecklistResponseDTO createItem(
            AdminChecklistRequestDTO request) {

        validateRequest(request);

        validateSortOrder(
                request.getStage(),
                request.getSortOrder(),
                null
        );

        AdminChecklistResponseDTO item =
                new AdminChecklistResponseDTO();

        applyRequest(item, request);

        // 신규 등록 항목은 기본 활성화
        item.setIsActive(true);

        try {

            adminChecklistMapper.insertItem(item);

        } catch (DuplicateKeyException e) {

            throw duplicateSortOrderException();
        }

        return findItem(item.getItemId());
    }


    // =====================================
    // 체크리스트 수정
    // =====================================

    @Override
    @Transactional
    public AdminChecklistResponseDTO updateItem(
            Long itemId,
            AdminChecklistRequestDTO request) {

        validateRequest(request);

        AdminChecklistResponseDTO item =
                findItemForUpdate(itemId);

        validateSortOrder(
                request.getStage(),
                request.getSortOrder(),
                itemId
        );

        // 기존 회원 기록과 필수 여부 충돌 방지

        if ("REQUIRED".equals(request.getRequirementType())
                && !"REQUIRED".equals(item.getRequirementType())) {

            int notApplicableCount =
                    adminChecklistMapper
                        .countNotApplicableRecords(itemId);

            if (notApplicableCount > 0) {

                throw new BusinessException(
                        ErrorCode.INVALID_INPUT,
                        "해당 없음으로 저장된 회원 기록이 있어 "
                        + "필수 항목으로 변경할 수 없습니다."
                );
            }
        }

        applyRequest(item, request);

        try {

            adminChecklistMapper.updateItem(item);

        } catch (DuplicateKeyException e) {

            throw duplicateSortOrderException();
        }

        return findItem(itemId);
    }


    // =====================================
    // 활성화 여부 변경
    // =====================================

    @Override
    @Transactional
    public AdminChecklistResponseDTO updateStatus(
            Long itemId,
            Boolean isActive) {

        if (isActive == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "활성화 여부를 입력해 주세요."
            );
        }

        AdminChecklistResponseDTO item =
                findItemForUpdate(itemId);

        // 현재 상태와 같으면 그대로 반환

        if (isActive.equals(item.getIsActive())) {

            return item;
        }

        adminChecklistMapper.updateStatus(
                itemId,
                isActive
        );

        return findItem(itemId);
    }


    // =====================================
    // 항목 조회
    // =====================================

    private AdminChecklistResponseDTO findItem(
            Long itemId) {

        validateItemId(itemId);

        AdminChecklistResponseDTO item =
                adminChecklistMapper.findById(itemId);

        if (item == null) {

            throw new BusinessException(
                    ErrorCode.CHECKLIST_ITEM_NOT_FOUND,
                    "존재하지 않는 체크리스트 항목입니다."
            );
        }

        return item;
    }


    private AdminChecklistResponseDTO findItemForUpdate(
            Long itemId) {

        validateItemId(itemId);

        AdminChecklistResponseDTO item =
                adminChecklistMapper.findByIdForUpdate(itemId);

        if (item == null) {

            throw new BusinessException(
                    ErrorCode.CHECKLIST_ITEM_NOT_FOUND,
                    "존재하지 않는 체크리스트 항목입니다."
            );
        }

        return item;
    }


    private void validateItemId(Long itemId) {

        if (itemId == null || itemId <= 0) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 체크리스트 ID입니다."
            );
        }
    }


    // =====================================
    // 정렬 순서 중복 확인
    // =====================================

    private void validateSortOrder(
            String stage,
            Integer sortOrder,
            Long excludeItemId) {

        int count =
                adminChecklistMapper.countDuplicateSortOrder(
                        stage,
                        sortOrder,
                        excludeItemId
                );

        if (count > 0) {

            throw duplicateSortOrderException();
        }
    }


    private BusinessException duplicateSortOrderException() {

        return new BusinessException(
                ErrorCode.INVALID_INPUT,
                "같은 계약 단계에 이미 사용 중인 정렬 순서입니다."
        );
    }


    // =====================================
    // 요청 데이터 검증
    // =====================================

    private void validateRequest(
            AdminChecklistRequestDTO request) {

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "체크리스트 정보를 입력해 주세요."
            );
        }

        if (request.getStage() == null
                || !VALID_STAGES.contains(request.getStage())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 계약 단계입니다."
            );
        }

        if (request.getRequirementType() == null
                || !VALID_REQUIREMENT_TYPES.contains(
                        request.getRequirementType())) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 필수 여부입니다."
            );
        }

        String title = normalizeText(request.getTitle());

        if (title == null || title.length() > 100) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "항목명은 1~100자로 입력해 주세요."
            );
        }

        String description =
                normalizeText(request.getDescription());

        if (description != null
                && description.length() > 500) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "설명은 500자 이하여야 합니다."
            );
        }

        Integer sortOrder = request.getSortOrder();

        if (sortOrder == null
                || sortOrder < 1
                || sortOrder > 32767) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "정렬 순서는 1~32767 사이여야 합니다."
            );
        }

        String linkUrl =
                normalizeText(request.getLinkUrl());

        validateLinkUrl(linkUrl);

        request.setTitle(title);

        request.setDescription(description);

        request.setLinkUrl(linkUrl);
    }


    // =====================================
    // 참고 링크 검증
    // =====================================

    private void validateLinkUrl(String linkUrl) {

        if (linkUrl == null) {

            return;
        }

        if (linkUrl.length() > 500) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "참고 링크는 500자 이하여야 합니다."
            );
        }

        try {

            URI uri = URI.create(linkUrl);

            String scheme = uri.getScheme();

            boolean validScheme =
                    "http".equalsIgnoreCase(scheme)
                    || "https".equalsIgnoreCase(scheme);

            if (!validScheme
                    || uri.getHost() == null
                    || uri.getUserInfo() != null) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "참고 링크는 올바른 HTTP 또는 HTTPS 주소여야 합니다."
            );
        }
    }


    // =====================================
    // 요청 데이터를 DTO에 반영
    // =====================================

    private void applyRequest(
            AdminChecklistResponseDTO item,
            AdminChecklistRequestDTO request) {

        item.setStage(request.getStage());

        item.setTitle(request.getTitle());

        item.setDescription(request.getDescription());

        item.setLinkUrl(request.getLinkUrl());

        item.setRequirementType(
                request.getRequirementType()
        );

        item.setSortOrder(request.getSortOrder());
    }


    private String normalizeText(String value) {

        if (value == null) {

            return null;
        }

        String normalized = value.trim();

        return normalized.isEmpty()
                ? null
                : normalized;
    }
}