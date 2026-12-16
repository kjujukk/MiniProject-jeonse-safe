package org.cloud.jeonse.util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class TradeHashUtil {

    private TradeHashUtil() {
    }


    public static String generate(Object... values) {

        try {

            StringBuilder builder =
                    new StringBuilder();

            for (Object value : values) {

                if (value == null) {

                    builder.append("-1:");

                } else {

                    String text;

                    if (value instanceof BigDecimal decimal) {

                        text = decimal
                                .stripTrailingZeros()
                                .toPlainString();

                    } else {

                        text = value.toString().trim();
                    }

                    builder.append(text.length())
                           .append(":")
                           .append(text);
                }
            }

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    builder.toString()
                           .getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "거래 식별 해시 생성에 실패했습니다.",
                    e
            );
        }
    }

}