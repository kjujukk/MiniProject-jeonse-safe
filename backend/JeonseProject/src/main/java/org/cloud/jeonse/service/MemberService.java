package org.cloud.jeonse.service;

import org.cloud.jeonse.dto.LoginRequestDTO;
import org.cloud.jeonse.dto.LoginResponseDTO;
import org.cloud.jeonse.dto.MemberResponseDTO;
import org.cloud.jeonse.dto.SignupRequestDTO;

public interface MemberService {

    // 회원가입
    MemberResponseDTO signup(
            SignupRequestDTO request);

    // 로그인
    LoginResponseDTO login(
            LoginRequestDTO request);

    // 로그인 회원 정보 조회
    MemberResponseDTO getMyInfo(
            Long memberId);
}