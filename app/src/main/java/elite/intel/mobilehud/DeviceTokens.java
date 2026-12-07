package elite.intel.mobilehud;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * A paired phone's token: what the phone sends on every connection, and what the PC keeps of it.
 * <p>
 * The PC keeps only the SHA-256 of a token. Someone who copies the database learns which phones were paired, but
 * cannot pretend to be one of them.
 */
final class DeviceTokens {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_BYTES = 32;

    private DeviceTokens() {
    }

    /**
     * 32 random bytes, base64url without padding.
     */
    static String newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * What the database keeps of a token: its SHA-256, lower-case hex.
     */
    static String hash(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            // Every Java runtime is required to have SHA-256.
            throw new IllegalStateException("SHA-256 is missing from this Java runtime", e);
        }
    }
}
