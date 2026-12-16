package org.cloud.jeonse.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${jwt.secret}") String secret) {

        byte[] keyBytes =
                Base64.getDecoder().decode(secret);

        if (keyBytes.length < 32) {

            throw new IllegalArgumentException(
                    "JWT 비밀키는 32바이트 이상이어야 합니다.");
        }

        return new SecretKeySpec(
                keyBytes,
                "HmacSHA256"
        );
    }


    // JWT 토큰 발급
    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey jwtSecretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey)
        );
    }


    // JWT 토큰 검증
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSecretKey,
            @Value("${jwt.issuer}") String issuer) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                    .withSecretKey(jwtSecretKey)
                    .macAlgorithm(MacAlgorithm.HS256)
                    .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        issuer));

        return decoder;
    }
}