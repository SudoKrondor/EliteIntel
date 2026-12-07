package elite.intel.mobilehud;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * The one-time code in the QR code a phone scans to pair.
 * <p>
 * It works once, and only while the pairing dialog that shows it is open: opening the dialog makes a code, closing it
 * or pairing a phone with it throws the code away. Eight characters from an alphabet with no 0/O or 1/I/L, in two
 * groups of four, so a commander can still read it off the screen if a phone ever has to type it.
 */
final class PairingCode {

    private static final String ALPHABET = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    private String current;

    /**
     * Makes a new code, replacing any other.
     */
    synchronized String issue() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == 4) code.append('-');
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        current = code.toString();
        return current;
    }

    synchronized void withdraw() {
        current = null;
    }

    synchronized boolean isOpen() {
        return current != null;
    }

    /**
     * True, and the code is used up, when {@code offered} is the open code.
     */
    synchronized boolean redeem(String offered) {
        if (current == null || offered == null) return false;
        // Constant time, so how long a wrong guess takes says nothing about how close it was.
        boolean match = MessageDigest.isEqual(current.getBytes(StandardCharsets.UTF_8),
                offered.trim().getBytes(StandardCharsets.UTF_8));
        if (match) current = null;
        return match;
    }
}
