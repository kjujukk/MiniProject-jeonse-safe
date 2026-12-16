package org.cloud.jeonse.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.cloud.jeonse.dto.MemberDTO;
import org.cloud.jeonse.dto.MemberResponseDTO;
import org.cloud.jeonse.dto.SignupRequestDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.MemberMapper;
import org.cloud.jeonse.service.MemberService;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import org.cloud.jeonse.dto.LoginRequestDTO;
import org.cloud.jeonse.dto.LoginResponseDTO;
import org.cloud.jeonse.service.JwtService;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl
        implements MemberService {

    private final MemberMapper memberMapper;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    // 회원가입
    @Override
    @Transactional
    public MemberResponseDTO signup(
            SignupRequestDTO request) {

        // 1. 입력값 정리
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String nickname = request.getNickname()
                .trim();

        String password = request.getPassword();


        // 2. 닉네임 검증
        if (nickname.length() < 2
                || nickname.length() > 20) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "닉네임은 2~20자여야 합니다."
            );
        }


        // 3. 비밀번호 검증
        if (password.length() < 8
                || password.getBytes(
                    StandardCharsets.UTF_8).length > 72) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "비밀번호는 8자 이상, "
                    + "72바이트 이하여야 합니다."
            );
        }


        // 4. 이메일 중복 확인
        if (memberMapper.countByEmail(email) > 0) {

            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "이미 사용 중인 이메일입니다."
            );
        }


        // 5. 닉네임 중복 확인
        if (memberMapper.countByNickname(nickname) > 0) {

            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "이미 사용 중인 닉네임입니다."
            );
        }


        // 6. 회원 정보 생성
        MemberDTO member = new MemberDTO();

        member.setEmail(email);

        member.setPasswordHash(
                passwordEncoder.encode(password));

        member.setNickname(nickname);

        member.setRole("USER");

        member.setProvider("LOCAL");

        member.setIsDeleted(false);


        // 7. 회원 정보 저장
        try {

            memberMapper.insertMember(member);

        } catch (DuplicateKeyException e) {

            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "이미 사용 중인 이메일 또는 닉네임입니다."
            );
        }


        // 8. 응답 데이터 생성
        MemberResponseDTO response =
                new MemberResponseDTO();

        response.setMemberId(member.getMemberId());

        response.setEmail(member.getEmail());

        response.setNickname(member.getNickname());

        response.setRole(member.getRole());

        return response;
    }
    
 // 로그인
    @Override
    @Transactional(readOnly = true)
    public LoginResponseDTO login(
            LoginRequestDTO request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = request.getPassword();

        if (password.getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 비밀번호입니다."
            );
        }

        // 1. 회원 조회
        MemberDTO member =
                memberMapper.findByEmail(email);

        // 2. 회원 존재 및 가입 방식 확인
        if (member == null
                || Boolean.TRUE.equals(member.getIsDeleted())
                || !"LOCAL".equals(member.getProvider())
                || member.getPasswordHash() == null) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "이메일 또는 비밀번호가 올바르지 않습니다."
            );
        }

        // 3. 비밀번호 검증
        if (!passwordEncoder.matches(
                password,
                member.getPasswordHash())) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "이메일 또는 비밀번호가 올바르지 않습니다."
            );
        }

        // 4. JWT 발급
        String accessToken =
                jwtService.generateToken(member);

        // 5. 로그인 응답 생성
        LoginResponseDTO response =
                new LoginResponseDTO();

        response.setMemberId(member.getMemberId());

        response.setEmail(member.getEmail());

        response.setNickname(member.getNickname());

        response.setRole(member.getRole());

        response.setAccessToken(accessToken);

        response.setTokenType("Bearer");

        response.setExpiresIn(
                jwtService.getExpirationSeconds());

        return response;
    }


    // 로그인 회원 정보 조회
    @Override
    @Transactional(readOnly = true)
    public MemberResponseDTO getMyInfo(Long memberId) {

        MemberDTO member =
                memberMapper.findById(memberId);

        if (member == null
                || Boolean.TRUE.equals(member.getIsDeleted())) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "유효하지 않은 회원입니다."
            );
        }

        MemberResponseDTO response =
                new MemberResponseDTO();

        response.setMemberId(member.getMemberId());

        response.setEmail(member.getEmail());

        response.setNickname(member.getNickname());

        response.setRole(member.getRole());

        return response;
    }
}