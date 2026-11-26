package org.delcom.ifs25008springbootcashflow.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Hash & verifikasi password dengan SHA-256 (hex). */
public final class PasswordHasher {
    private PasswordHasher() {
    }

    public static String hash(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Password tidak boleh null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(plain.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    public static boolean verify(String plain, String hash) {
        return plain != null && hash != null && hash(plain).equalsIgnoreCase(hash);
    }
}
