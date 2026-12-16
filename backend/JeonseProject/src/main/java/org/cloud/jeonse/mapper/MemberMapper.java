package org.cloud.jeonse.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import org.cloud.jeonse.dto.MemberDTO;

@Mapper
public interface MemberMapper {

    // 회원 등록
    int insertMember(MemberDTO member);

    // 이메일 중복 확인
    int countByEmail(
            @Param("email") String email);

    // 닉네임 중복 확인
    int countByNickname(
            @Param("nickname") String nickname);

    // 이메일로 회원 조회
    MemberDTO findByEmail(
            @Param("email") String email);

    // 회원 ID로 조회
    MemberDTO findById(
            @Param("memberId") Long memberId);
}