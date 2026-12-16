package org.cloud.jeonse.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class AnalysisTokenUtil {

    private AnalysisTokenUtil() {
    }

    public static String hash(String token) {

        if (token == null || token.isBlank()) {

            throw new IllegalArgumentException(
                    "진단 토큰이 비어 있습니다.");
        }

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(
                            StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "진단 토큰 해싱에 실패했습니다.", e);
        }
    }
}