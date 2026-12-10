package vn.bluemoon.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void bcryptHashAndVerifySuccess() {
        String raw = "BlueMoon@2026";
        String hash = PasswordUtil.hashPassword(raw);

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordUtil.verifyPassword(raw, hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
    }

    @Test
    void sha256SaltedHashAndVerifySuccess() {
        String raw = "Secret123";
        String hash = PasswordUtil.hashSha256WithSalt(raw);

        assertTrue(hash.startsWith("SHA256$"));
        assertTrue(PasswordUtil.verifyPassword(raw, hash));
        assertFalse(PasswordUtil.verifyPassword("Secret124", hash));
    }

    @Test
    void sha256PlainHexVerifySuccess() {
        String hex = PasswordUtil.sha256Hex("123456");
        assertEquals(64, hex.length());
        assertTrue(PasswordUtil.verifyPassword("123456", hex));
        assertFalse(PasswordUtil.verifyPassword("654321", hex));
    }

    @Test
    void validatePasswordRejectsShortOrBlank() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.validatePassword(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.validatePassword("   "));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.validatePassword("12345"));
    }
}
