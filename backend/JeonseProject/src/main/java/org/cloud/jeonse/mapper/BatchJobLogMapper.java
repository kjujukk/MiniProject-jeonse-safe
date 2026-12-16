package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.BatchJobLogDTO;

@Mapper
public interface BatchJobLogMapper {

    // 배치 작업 시작 기록
    int insertJob(BatchJobLogDTO job);

    // 배치 작업 종료 기록
    int updateJob(BatchJobLogDTO job);

    // 배치 ID로 조회
    BatchJobLogDTO findById(
            @Param("batchJobLogId")
            Long batchJobLogId
    );

    // 최근 배치 이력 조회
    List<BatchJobLogDTO> findRecentJobs(
            @Param("limit") int limit
    );

    // 실패한 배치 이력 조회
    List<BatchJobLogDTO> findFailedJobs(
            @Param("limit") int limit
    );
    
 // 동일한 수집 범위의 후속 실행 이력 확인
    int countLaterJobs(BatchJobLogDTO job);
}