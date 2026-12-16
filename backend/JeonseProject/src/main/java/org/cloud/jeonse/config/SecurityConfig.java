package org.cloud.jeonse.config;

import java.util.List;

import org.cloud.jeonse.dto.MemberDTO;
import org.cloud.jeonse.mapper.MemberMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.SecurityFilterChain;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final MemberMapper memberMapper;


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // 쿠키 기반 인증을 사용하지 않는 JWT API
            .csrf(csrf -> csrf.disable())

            // 세션 사용하지 않음
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))

            // 기본 로그인 화면 비활성화
            .formLogin(form -> form.disable())

            // HTTP Basic 인증 비활성화
            .httpBasic(basic -> basic.disable())

            // Spring Security 기본 로그아웃 비활성화
            .logout(logout -> logout.disable())

            // 요청 권한 설정
            .authorizeHttpRequests(auth -> auth

                // 임시 개발용 테스트 API
                .requestMatchers("/api/test/**")
                .permitAll()

                // 비회원 회원가입 및 로그인
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/signup",
                    "/api/auth/login"
                ).permitAll()

                // 비회원 조회 가능 API
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/addresses",
                    "/api/buildings",
                    "/api/buildings/*/units"
                ).permitAll()

                // 비회원 전세 안전 진단
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/diagnoses/analyze"
                ).permitAll()

                // 관리자 전용 API
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // 전체 체크리스트 조회 (비회원 허용)
                .requestMatchers(
                        HttpMethod.GET,
                        "/api/checklists"
                ).permitAll()
                
                // 게시판 및 댓글 공개 API
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/boards",
                    "/api/boards/*",
                    "/api/boards/*/comments"
                ).permitAll()
                
                // 이메일 및 닉네임 중복 확인
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/check-email",
                    "/api/auth/check-nickname"
                ).permitAll()

                // 지역별 시세 통계 조회 (비회원 허용)
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/region-stats",
                    "/api/region-stats/regions"
                ).permitAll()
                
                // 나머지 API는 인증 필요
                .anyRequest()
                .authenticated()
            )

            // JWT 인증
            .oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt -> jwt
                    .jwtAuthenticationConverter(
                        this::convertJwt))

                .authenticationEntryPoint(
                    (request, response, exception) -> {

                        response.setStatus(401);

                        response.setContentType(
                            "application/json;charset=UTF-8");

                        response.setHeader(
                            "WWW-Authenticate", "Bearer");

                        response.getWriter().write(
                            """
                            {
                              "success": false,
                              "message": "로그인이 필요하거나 토큰이 유효하지 않습니다.",
                              "errorCode": "UNAUTHORIZED",
                              "data": null
                            }
                            """
                        );
                    }
                )
            )

            // 접근 권한 오류 응답
            .exceptionHandling(exception -> exception

                .accessDeniedHandler(
                    (request, response, e) -> {

                        response.setStatus(403);

                        response.setContentType(
                            "application/json;charset=UTF-8");

                        response.getWriter().write(
                            """
                            {
                              "success": false,
                              "message": "접근 권한이 없습니다.",
                              "errorCode": "FORBIDDEN",
                              "data": null
                            }
                            """
                        );
                    }
                )
            );

        return http.build();
    }


    // JWT 인증 정보 변환
    private JwtAuthenticationToken convertJwt(
            Jwt jwt) {

        Long memberId;

        try {

            memberId = Long.valueOf(jwt.getSubject());

        } catch (NumberFormatException e) {

            throw new InvalidBearerTokenException(
                    "올바르지 않은 회원 ID입니다.");
        }

        // 현재 DB의 회원 정보 확인
        MemberDTO member =
                memberMapper.findById(memberId);

        if (member == null
                || Boolean.TRUE.equals(member.getIsDeleted())) {

            throw new InvalidBearerTokenException(
                    "유효하지 않은 회원입니다.");
        }

        String role = member.getRole();

        if (!"USER".equals(role)
                && !"ADMIN".equals(role)) {

            throw new InvalidBearerTokenException(
                    "유효하지 않은 회원 권한입니다.");
        }

        // DB의 현재 권한을 기준으로 인증
        return new JwtAuthenticationToken(

                jwt,

                List.of(
                    new SimpleGrantedAuthority(
                        "ROLE_" + role)
                ),

                memberId.toString()
        );
    }
}