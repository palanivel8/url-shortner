package com.urlshortener.service;

import org.springframework.stereotype.Component;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class ShortCodeGenerator {

    private static final int CODE_LENGTH = 7;
    private static final long CODE_SPACE = 78364164096L;

    private static final String BASE36 =
        "0123456789abcdefghijklmnopqrstuvwxyz";

    public String generate(String originalUrl, long counter) {

        try {
            String input = originalUrl + ":" + counter;

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                input.getBytes(StandardCharsets.UTF_8)
            );

            BigInteger hashValue = new BigInteger(1, hash);

            long value = hashValue
                .mod(BigInteger.valueOf(CODE_SPACE))
                .longValue();

            return encode(value);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Short code generation failed", e);
        }
    }

    private String encode(long value) {

        StringBuilder result = new StringBuilder();

        do {
            int remainder = (int) (value % 36);
            result.append(BASE36.charAt(remainder));
            value /= 36;
        } while (value > 0);

        while (result.length() < CODE_LENGTH) {
            result.append('0');
        }

        return result.reverse().toString();
    }
}