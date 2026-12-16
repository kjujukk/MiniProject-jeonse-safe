package org.cloud.jeonse.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import org.cloud.jeonse.dto.AdminMemberResponseDTO;
import org.cloud.jeonse.dto.AdminMemberSearchDTO;

@Mapper
public interface AdminMemberMapper {

    // 관리자 회원 목록 조회
    List<AdminMemberResponseDTO> findMembers(
            AdminMemberSearchDTO search
    );

    // 검색 조건에 해당하는 전체 회원 수
    long countMembers(
            AdminMemberSearchDTO search
    );
}