package com.slc.incd.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Argon2UtilityTest {

    @Test
    void hash_returnsNonNullAndPrefixWithArgon2() {
        String hash = Argon2Utility.hash("password123");
        assertThat(hash).isNotNull();
        assertThat(hash).startsWith("$argon2");
    }

    @Test
    void hash_isNonDeterministicDueToRandomSalt() {
        String hash1 = Argon2Utility.hash("hello");
        String hash2 = Argon2Utility.hash("hello");
        assertThat(hash1).isNotEqualTo(hash2);
    }

    @Test
    void verify_succeedsWithCorrectPassword() {
        String rawPassword = "securePassword";
        String hash = Argon2Utility.hash(rawPassword);
        assertThat(Argon2Utility.verify(hash, rawPassword)).isTrue();
    }

    @Test
    void verify_failsWithIncorrectPassword() {
        String rawPassword = "securePassword";
        String hash = Argon2Utility.hash(rawPassword);
        assertThat(Argon2Utility.verify(hash, "wrongPassword")).isFalse();
    }

    @Test
    void verify_failsWithNullOrEmpty() {
        assertThat(Argon2Utility.verify(null, "password")).isFalse();
        assertThat(Argon2Utility.verify("$argon2id$v=19$m=16384,t=2,p=1$...", null)).isFalse();
    }

    @Test
    void verify_rejectsNonArgon2Hash() {
        // Any non-Argon2 hash format (e.g., legacy SHA-1) must be rejected outright
        assertThat(Argon2Utility.verify("W6ph5Mm5Pz8GgiULbPgzG37mj9g=", "password")).isFalse();
    }

    @Test
    void hash_isIdempotentForAlreadyHashedPassword() {
        String rawPassword = "mySecurePassword";
        String firstHash = Argon2Utility.hash(rawPassword);
        String secondHash = Argon2Utility.hash(firstHash);
        assertThat(secondHash).isEqualTo(firstHash);
        String thirdHash = Argon2Utility.hash(secondHash);
        assertThat(thirdHash).isEqualTo(firstHash);
    }
}
