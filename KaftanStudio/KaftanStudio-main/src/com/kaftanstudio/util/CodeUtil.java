package com.kaftanstudio.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class CodeUtil {
    private CodeUtil() {}

    public static String generate() {
        return String.format("%06d", new SecureRandom().nextInt(1_000_000));
    }

    public static String hash(String code) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
