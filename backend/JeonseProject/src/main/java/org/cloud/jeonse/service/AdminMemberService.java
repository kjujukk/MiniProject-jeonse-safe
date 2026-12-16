package org.cloud.jeonse.service;

import java.util.Map;

import org.cloud.jeonse.dto.AdminMemberSearchDTO;

public interface AdminMemberService {

    // 관리자 회원 목록 조회
    Map<String, Object> getMembers(
            AdminMemberSearchDTO search
    );
}