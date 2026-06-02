package com.slc.incd.common;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class Argon2Utility {

    // salt=16 bytes, hash=32 bytes, parallelism=1, memory=16MB, iterations=2
    private static final Argon2PasswordEncoder encoder = new Argon2PasswordEncoder(16, 32, 1, 16384, 2);

    public static String hash(String rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        // Idempotency guard: avoid double-hashing an already-hashed value
        if (rawPassword.startsWith("$argon2")) {
            return rawPassword;
        }
        return encoder.encode(rawPassword);
    }

    public static boolean verify(String storedHash, String rawPassword) {
        if (storedHash == null || rawPassword == null) {
            return false;
        }
        if (!storedHash.startsWith("$argon2")) {
            return false;
        }
        return encoder.matches(rawPassword, storedHash);
    }
}
