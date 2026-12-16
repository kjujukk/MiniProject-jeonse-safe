package org.cloud.jeonse.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.AdminChecklistRequestDTO;
import org.cloud.jeonse.dto.AdminChecklistResponseDTO;
import org.cloud.jeonse.dto.AdminChecklistStatusRequestDTO;

import org.cloud.jeonse.service.AdminChecklistService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/checklists")
@RequiredArgsConstructor
public class AdminChecklistController {

    private final AdminChecklistService adminChecklistService;


    // =====================================
    // 전체 체크리스트 조회
    // ADMIN-API-08
    // =====================================

    @GetMapping
    public ResponseEntity<
            ApiResponse<List<AdminChecklistResponseDTO>>>
            getItems() {

        List<AdminChecklistResponseDTO> result =
                adminChecklistService.getItems();

        return ResponseEntity.ok(

                ApiResponse.success(
                        "체크리스트 목록 조회에 성공했습니다.",
                        result
                )
        );
    }


    // =====================================
    // 체크리스트 신규 등록
    // ADMIN-API-09
    // =====================================

    @PostMapping
    public ResponseEntity<
            ApiResponse<AdminChecklistResponseDTO>>
            createItem(

            @Valid
            @RequestBody
            AdminChecklistRequestDTO request
    ) {

        AdminChecklistResponseDTO result =
                adminChecklistService.createItem(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(

                    ApiResponse.success(
                            "체크리스트가 등록되었습니다.",
                            result
                    )
                );
    }


    // =====================================
    // 체크리스트 수정
    // ADMIN-API-10
    // =====================================

    @PutMapping("/{itemId}")
    public ResponseEntity<
            ApiResponse<AdminChecklistResponseDTO>>
            updateItem(

            @PathVariable("itemId")
            Long itemId,

            @Valid
            @RequestBody
            AdminChecklistRequestDTO request
    ) {

        AdminChecklistResponseDTO result =
                adminChecklistService.updateItem(
                        itemId,
                        request
                );

        return ResponseEntity.ok(

                ApiResponse.success(
                        "체크리스트가 수정되었습니다.",
                        result
                )
        );
    }


    // =====================================
    // 활성화 및 비활성화
    // ADMIN-API-11
    // =====================================

    @PatchMapping("/{itemId}/status")
    public ResponseEntity<
            ApiResponse<AdminChecklistResponseDTO>>
            updateStatus(

            @PathVariable("itemId")
            Long itemId,

            @Valid
            @RequestBody
            AdminChecklistStatusRequestDTO request
    ) {

        AdminChecklistResponseDTO result =
                adminChecklistService.updateStatus(
                        itemId,
                        request.getIsActive()
                );

        String message =
                Boolean.TRUE.equals(result.getIsActive())
                    ? "체크리스트가 활성화되었습니다."
                    : "체크리스트가 비활성화되었습니다.";

        return ResponseEntity.ok(

                ApiResponse.success(
                        message,
                        result
                )
        );
    }
}