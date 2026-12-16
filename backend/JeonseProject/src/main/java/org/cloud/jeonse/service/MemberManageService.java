package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.MemberNicknameUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberPasswordUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberWithdrawRequestDTO;

public interface MemberManageService {

    // 닉네임 변경
    void updateNickname(
            Long memberId,
            MemberNicknameUpdateRequestDTO request
    );

    // 비밀번호 변경
    void updatePassword(
            Long memberId,
            MemberPasswordUpdateRequestDTO request
    );

    // 회원탈퇴
    void withdrawMember(
            Long memberId,
            MemberWithdrawRequestDTO request
    );
}