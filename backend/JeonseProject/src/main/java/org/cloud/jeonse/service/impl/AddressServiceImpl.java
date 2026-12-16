package org.cloud.jeonse.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.cloud.jeonse.dto.AddressDTO;
import org.cloud.jeonse.dto.JusoApiResponse;
import org.cloud.jeonse.dto.PageResponse;
import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;
import org.cloud.jeonse.external.AddressApiClient;
import org.cloud.jeonse.service.AddressService;
import org.cloud.jeonse.util.AddressUtil;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressApiClient addressApiClient;

    @Override
    public PageResponse<AddressDTO> search(
            String keyword, int page, int size) {

        // 검색어 검증
        if (keyword == null || keyword.isBlank()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "주소 검색어를 입력해주세요.");
        }

        keyword = keyword.trim();

        if (keyword.length() < 2
                || keyword.length() > 80) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "검색어는 2~80자로 입력해주세요.");
        }

        // 페이징 검증
        if (page < 0 || page == Integer.MAX_VALUE
                || size < 1 || size > 100) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "잘못된 페이징 요청입니다.");
        }

        // 외부 API 호출
        JusoApiResponse response =
                addressApiClient.search(keyword, page, size);

        JusoApiResponse.Results results =
                response.getResults();

        List<AddressDTO> content = new ArrayList<>();

        // 전체 검색 결과 수
        long totalElements;

        try {

            totalElements = Long.parseLong(
                    results.getCommon().getTotalCount());

            if (totalElements < 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            throw new BusinessException(
                    ErrorCode.EXTERNAL_API_ERROR,
                    "전체 검색 결과 수가 올바르지 않습니다.");
        }

        // 검색 결과 변환
        if (results.getJuso() != null) {

            for (JusoApiResponse.Juso juso
                    : results.getJuso()) {

                content.add(convertAddress(juso));
            }
        }

        return new PageResponse<>(
                content,
                page,
                size,
                totalElements
        );
    }

    // 외부 API 응답을 서비스 DTO로 변환
    private AddressDTO convertAddress(
            JusoApiResponse.Juso juso) {

        String fullCd = juso.getAdmCd();

        String bun = AddressUtil.normalizeNumber(
                juso.getLnbrMnnm());

        String ji = AddressUtil.normalizeNumber(
                juso.getLnbrSlno());

        AddressDTO dto = new AddressDTO();

        dto.setRoadAddr(juso.getRoadAddrPart1());
        dto.setJibunAddr(juso.getJibunAddr());

        dto.setFullCd(fullCd);
        dto.setSggCd(AddressUtil.getSggCd(fullCd));
        dto.setUmdCd(AddressUtil.getUmdCd(fullCd));

        dto.setBun(bun);
        dto.setJi(ji);

        dto.setPnu(AddressUtil.createPnu(
                fullCd,
                juso.getMtYn(),
                bun,
                ji
        ));

        return dto;
    }
}