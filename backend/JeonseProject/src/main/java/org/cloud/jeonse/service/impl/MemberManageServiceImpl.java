package org.cloud.jeonse.service.impl;

import java.nio.charset.StandardCharsets;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.cloud.jeonse.dto.MemberNicknameUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberPasswordUpdateRequestDTO;
import org.cloud.jeonse.dto.MemberWithdrawRequestDTO;

import org.cloud.jeonse.exception.BusinessException;
import org.cloud.jeonse.exception.ErrorCode;

import org.cloud.jeonse.mapper.MemberManageMapper;
import org.cloud.jeonse.service.MemberManageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberManageServiceImpl
        implements MemberManageService {

    private final MemberManageMapper memberManageMapper;

    private final PasswordEncoder passwordEncoder;

    // =====================================
    // 닉네임 변경
    // =====================================

    @Override
    @Transactional
    public void updateNickname(
            Long memberId,
            MemberNicknameUpdateRequestDTO request
    ) {

        validateActiveMember(memberId);

        if (request == null
                || request.getNickname() == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "닉네임을 입력해주세요."
            );
        }

        String nickname =
                request.getNickname().trim();

        if (nickname.length() < 2
                || nickname.length() > 20) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "닉네임은 2~20자 사이여야 합니다."
            );
        }

        // 현재 닉네임과 동일하면 변경하지 않음

        String currentNickname =
                memberManageMapper.findNickname(memberId);

        if (nickname.equals(currentNickname)) {
            return;
        }

        // 다른 회원의 닉네임 중복 확인

        int duplicateCount =
                memberManageMapper.countDuplicateNickname(
                        memberId,
                        nickname
                );

        if (duplicateCount > 0) {

            throw new BusinessException(
                    ErrorCode.DUPLICATE_NICKNAME,
                    "이미 사용 중인 닉네임입니다."
            );
        }

        // 동시 요청에 의한 UNIQUE 제약조건 위반 처리

        try {

            memberManageMapper.updateNickname(
                    memberId,
                    nickname
            );

        } catch (DuplicateKeyException e) {

            throw new BusinessException(
                    ErrorCode.DUPLICATE_NICKNAME,
                    "이미 사용 중인 닉네임입니다."
            );
        }
    }

    // =====================================
    // 비밀번호 변경
    // =====================================

    @Override
    @Transactional
    public void updatePassword(
            Long memberId,
            MemberPasswordUpdateRequestDTO request
    ) {

        validateActiveMember(memberId);

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "비밀번호 변경 정보를 입력해주세요."
            );
        }

        String currentPassword =
                request.getCurrentPassword();

        String newPassword =
                request.getNewPassword();

        validateNewPassword(newPassword);

        // 현재 비밀번호 검증

        verifyPassword(
                memberId,
                currentPassword
        );

        // 기존 비밀번호와 동일한지 확인

        if (currentPassword.equals(newPassword)) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "기존 비밀번호와 다른 비밀번호를 입력해주세요."
            );
        }

        // 새 비밀번호 암호화

        String passwordHash =
                passwordEncoder.encode(newPassword);

        memberManageMapper.updatePassword(
                memberId,
                passwordHash
        );
    }

    // =====================================
    // 회원탈퇴
    // =====================================

    @Override
    @Transactional
    public void withdrawMember(
            Long memberId,
            MemberWithdrawRequestDTO request
    ) {

        validateActiveMember(memberId);

        if (request == null) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "비밀번호를 입력해주세요."
            );
        }

        // 현재 비밀번호 검증

        verifyPassword(
                memberId,
                request.getPassword()
        );

        // 논리 삭제

        memberManageMapper.withdrawMember(memberId);
    }

    // =====================================
    // 활성 회원 검증
    // =====================================

    private void validateActiveMember(Long memberId) {

        if (memberId == null || memberId <= 0) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "로그인이 필요한 서비스입니다."
            );
        }

        Long activeMemberId =
                memberManageMapper.lockActiveMember(
                        memberId
                );

        if (activeMemberId == null) {

            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "유효하지 않은 회원입니다."
            );
        }
    }

    // =====================================
    // 현재 비밀번호 검증
    // =====================================

    private void verifyPassword(
            Long memberId,
            String password
    ) {

        if (password == null || password.isBlank()) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재 비밀번호를 입력해주세요."
            );
        }

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "올바르지 않은 비밀번호입니다."
            );
        }

        String passwordHash =
                memberManageMapper.findPasswordHash(
                        memberId
                );

        if (passwordHash == null
                || passwordHash.isBlank()) {

            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "비밀번호 인증을 사용할 수 없는 계정입니다."
            );
        }

        if (!passwordEncoder.matches(
                password,
                passwordHash
        )) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "현재 비밀번호가 일치하지 않습니다."
            );
        }
    }

    // =====================================
    // 새 비밀번호 검증
    // =====================================

    private void validateNewPassword(
            String password
    ) {

        if (password == null
                || password.isBlank()
                || password.length() < 8) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "비밀번호는 8자 이상이어야 합니다."
            );
        }

        int byteLength =
                password.getBytes(
                        StandardCharsets.UTF_8
                ).length;

        if (byteLength > 72) {

            throw new BusinessException(
                    ErrorCode.INVALID_INPUT,
                    "비밀번호는 72바이트 이하여야 합니다."
            );
        }
    }
}