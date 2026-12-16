package org.cloud.jeonse.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.AdminDataStatusDTO;
import org.cloud.jeonse.dto.AdminBatchSearchDTO;
import org.cloud.jeonse.dto.BatchJobLogDTO;

import org.cloud.jeonse.service.AdminDataService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDataController {

    private final AdminDataService adminDataService;


    // =====================================
    // ADMIN-API-12
    // 외부 데이터 적재 현황
    // =====================================

    @GetMapping("/data-status")
    public ResponseEntity<
            ApiResponse<List<AdminDataStatusDTO>>>
            getDataStatus() {

        return ResponseEntity.ok(

            ApiResponse.success(
                "외부 데이터 현황 조회에 성공했습니다.",
                adminDataService.getDataStatus()
            )
        );
    }


    // =====================================
    // ADMIN-API-13
    // 배치 실행 목록
    // =====================================

    @GetMapping("/batch-jobs")
    public ResponseEntity<
            ApiResponse<Map<String, Object>>>
            getBatchJobs(

            @RequestParam(
                name = "jobName",
                required = false
            )
            String jobName,

            @RequestParam(
                name = "status",
                required = false
            )
            String status,

            @RequestParam(
                name = "sggCd",
                required = false
            )
            String sggCd,

            @RequestParam(
                name = "targetYm",
                required = false
            )
            String targetYm,

            @RequestParam(
                name = "page",
                defaultValue = "0"
            )
            Integer page,

            @RequestParam(
                name = "size",
                defaultValue = "10"
            )
            Integer size
    ) {

        AdminBatchSearchDTO search =
                new AdminBatchSearchDTO();

        search.setJobName(jobName);

        search.setStatus(status);

        search.setSggCd(sggCd);

        search.setTargetYm(targetYm);

        search.setPage(page);

        search.setSize(size);

        return ResponseEntity.ok(

            ApiResponse.success(
                "배치 실행 목록 조회에 성공했습니다.",
                adminDataService.getBatchJobs(search)
            )
        );
    }


    // =====================================
    // ADMIN-API-14
    // 배치 실행 상세
    // =====================================

    @GetMapping("/batch-jobs/{jobId}")
    public ResponseEntity<
            ApiResponse<BatchJobLogDTO>>
            getBatchJobDetail(

            @PathVariable("jobId")
            Long jobId
    ) {

        return ResponseEntity.ok(

            ApiResponse.success(
                "배치 실행 상세 조회에 성공했습니다.",
                adminDataService.getBatchJobDetail(jobId)
            )
        );
    }


    // =====================================
    // ADMIN-API-15
    // 실패한 배치 재실행
    // =====================================

    @PostMapping("/batch-jobs/{jobId}/retry")
    public ResponseEntity<ApiResponse<Void>>
            retryBatchJob(

            @PathVariable("jobId")
            Long jobId
    ) {

        adminDataService.retryBatchJob(jobId);

        return ResponseEntity.ok(

            ApiResponse.<Void>success(
                "배치 재실행이 완료되었습니다.",
                null
            )
        );
    }
}