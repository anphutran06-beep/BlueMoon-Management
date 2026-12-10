package vn.bluemoon.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Tiện ích mã hóa và kiểm tra mật khẩu hỗ trợ BCrypt (mặc định) và SHA-256.
 */
public final class PasswordUtil {

    private static final int BCRYPT_COST = 10;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 100;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Kiểm tra tính hợp lệ của mật khẩu thô trước khi lưu.
     */
    public static void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        if (rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
        if (rawPassword.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu không được vượt quá " + MAX_PASSWORD_LENGTH + " ký tự.");
        }
    }

    /**
     * Mã hóa mật khẩu bằng BCrypt ($2a$10$...).
     */
    public static String hashPassword(String rawPassword) {
        validatePassword(rawPassword);
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    /**
     * Mã hóa mật khẩu bằng SHA-256 kèm salt ngẫu nhiên (định dạng SHA256$salt$hex).
     */
    public static String hashSha256WithSalt(String rawPassword) {
        validatePassword(rawPassword);
        byte[] saltBytes = new byte[16];
        SECURE_RANDOM.nextBytes(saltBytes);
        String saltBase64 = Base64.getEncoder().encodeToString(saltBytes);
        String hex = sha256Hex(saltBase64 + ":" + rawPassword);
        return "SHA256$" + saltBase64 + "$" + hex;
    }

    /**
     * Tính mã băm SHA-256 dạng chuỗi hex 64 ký tự.
     */
    public static String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thuật toán SHA-256 không khả dụng.", e);
        }
    }

    /**
     * Đối chiếu mật khẩu người dùng nhập với chuỗi hash lưu trong cơ sở dữ liệu.
     * Hỗ trợ BCrypt ($2a$, $2b$, $2y$) và SHA-256 (có salt hoặc hex thuần 64 ký tự).
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || rawPassword.isEmpty() || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String hash = storedHash.trim();

        if (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$")) {
            String normalized = hash.startsWith("$2a$") ? hash : "$2a$" + hash.substring(4);
            try {
                return BCrypt.checkpw(rawPassword, normalized);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        if (hash.startsWith("SHA256$")) {
            String[] parts = hash.split("\\$");
            if (parts.length != 3) {
                return false;
            }
            String actualHex = sha256Hex(parts[1] + ":" + rawPassword);
            return MessageDigest.isEqual(
                    actualHex.getBytes(StandardCharsets.UTF_8),
                    parts[2].toLowerCase().getBytes(StandardCharsets.UTF_8)
            );
        }

        if (hash.matches("^[0-9a-fA-F]{64}$")) {
            String actualHex = sha256Hex(rawPassword);
            return MessageDigest.isEqual(
                    actualHex.getBytes(StandardCharsets.UTF_8),
                    hash.toLowerCase().getBytes(StandardCharsets.UTF_8)
            );
        }

        return false;
    }
}
