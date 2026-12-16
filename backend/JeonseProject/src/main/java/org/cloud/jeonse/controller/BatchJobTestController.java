package org.cloud.jeonse.controller;

import java.util.List;
import java.util.Map;

import org.cloud.jeonse.dto.ApiResponse;
import org.cloud.jeonse.dto.BatchJobLogDTO;

import org.cloud.jeonse.service.BatchJobService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test/batch-jobs")
@RequiredArgsConstructor
public class BatchJobTestController {

    private final BatchJobService batchJobService;


    // 최근 배치 이력 조회
    @GetMapping
    public ApiResponse<List<BatchJobLogDTO>> getJobs(

            @RequestParam(
                    value = "limit",
                    defaultValue = "100")
            int limit) {

        return ApiResponse.success(
                "배치 수집 이력 조회 완료",
                batchJobService.getRecentJobs(limit)
        );
    }


    // 실패 이력 조회
    @GetMapping("/failed")
    public ApiResponse<List<BatchJobLogDTO>> getFailedJobs(

            @RequestParam(
                    value = "limit",
                    defaultValue = "100")
            int limit) {

        return ApiResponse.success(
                "실패한 배치 이력 조회 완료",
                batchJobService.getFailedJobs(limit)
        );
    }


    // 실패 작업 재실행
    @PostMapping("/{batchJobLogId}/retry")
    public ApiResponse<Map<String, Object>> retryJob(

            @PathVariable("batchJobLogId")
            Long batchJobLogId) {

        return ApiResponse.success(
                "배치 작업 재실행 완료",
                batchJobService.retryJob(
                        batchJobLogId)
        );
    }
}