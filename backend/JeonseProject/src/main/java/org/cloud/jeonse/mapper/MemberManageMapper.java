package org.cloud.jeonse.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MemberManageMapper {

    // 활성 회원 잠금 및 확인
    Long lockActiveMember(
            @Param("memberId") Long memberId
    );

    // 현재 비밀번호 조회
    String findPasswordHash(
            @Param("memberId") Long memberId
    );

    // 현재 닉네임 조회
    String findNickname(
            @Param("memberId") Long memberId
    );

    // 다른 회원의 닉네임 중복 확인
    int countDuplicateNickname(
            @Param("memberId") Long memberId,
            @Param("nickname") String nickname
    );

    // 닉네임 변경
    int updateNickname(
            @Param("memberId") Long memberId,
            @Param("nickname") String nickname
    );

    // 비밀번호 변경
    int updatePassword(
            @Param("memberId") Long memberId,
            @Param("passwordHash") String passwordHash
    );

    // 회원탈퇴
    int withdrawMember(
            @Param("memberId") Long memberId
    );
}