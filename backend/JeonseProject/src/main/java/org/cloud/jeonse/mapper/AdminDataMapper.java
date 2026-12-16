package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.AdminDataStatusDTO;
import org.cloud.jeonse.dto.AdminBatchSearchDTO;
import org.cloud.jeonse.dto.BatchJobLogDTO;

@Mapper
public interface AdminDataMapper {

    // 외부 데이터 적재 현황
    List<AdminDataStatusDTO> findDataStatus();

    // 배치 실행 목록
    List<BatchJobLogDTO> findBatchJobs(
            AdminBatchSearchDTO search
    );

    // 배치 실행 전체 개수
    long countBatchJobs(
            AdminBatchSearchDTO search
    );

    // 배치 실행 상세
    BatchJobLogDTO findBatchJobById(
            @Param("jobId") Long jobId
    );
}