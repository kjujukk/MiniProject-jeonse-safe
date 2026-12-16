package org.cloud.jeonse.service;

import java.time.Instant;
import java.util.UUID;

import org.cloud.jeonse.dto.MemberDTO;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    @Value("${jwt.expiration-seconds}")
    private long expirationSeconds;

    @Value("${jwt.issuer}")
    private String issuer;


    // Access Token 발급
    public String generateToken(MemberDTO member) {

        Instant now = Instant.now();

        JwtClaimsSet claims =
                JwtClaimsSet.builder()

                    .issuer(issuer)

                    .subject(
                        member.getMemberId().toString())

                    .issuedAt(now)

                    .expiresAt(
                        now.plusSeconds(expirationSeconds))

                    .id(UUID.randomUUID().toString())

                    .claim("role", member.getRole())

                    .build();

        JwsHeader header =
                JwsHeader
                    .with(MacAlgorithm.HS256)
                    .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header, claims)
        ).getTokenValue();
    }


    // 토큰 유효기간 조회
    public long getExpirationSeconds() {

        return expirationSeconds;
    }
}