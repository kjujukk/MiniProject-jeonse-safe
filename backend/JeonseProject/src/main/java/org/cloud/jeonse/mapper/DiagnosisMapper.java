package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.DiagnosisDTO;
import org.cloud.jeonse.dto.DiagnosisItemDTO;

@Mapper
public interface DiagnosisMapper {

    // 종합 진단 결과 저장
    int insertDiagnosis(DiagnosisDTO diagnosis);

    // 항목별 진단 결과 저장
    int insertDiagnosisItem(DiagnosisItemDTO item);

    // 토큰 중복 저장 확인
    DiagnosisDTO findByTokenHash(
            @Param("analysisTokenHash")
            String analysisTokenHash
    );

    // 회원별 진단 이력 목록 조회
    List<DiagnosisDTO> findByMemberId(
            @Param("memberId") Long memberId,
            @Param("offset") int offset,
            @Param("size") int size
    );

    // 회원별 전체 진단 이력 개수
    long countByMemberId(
            @Param("memberId") Long memberId
    );

    // 본인의 진단 이력 상세 조회
    DiagnosisDTO findByIdAndMemberId(
            @Param("diagnosisId") Long diagnosisId,
            @Param("memberId") Long memberId
    );

    // 본인의 항목별 진단 결과 조회
    List<DiagnosisItemDTO> findItemsByDiagnosisId(
            @Param("diagnosisId") Long diagnosisId,
            @Param("memberId") Long memberId
    );
}