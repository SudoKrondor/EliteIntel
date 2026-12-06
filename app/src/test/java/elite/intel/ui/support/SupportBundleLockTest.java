package elite.intel.ui.support;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Locks with a key pair made here, never the team's. The shipped public key is checked only for being usable:
 * whether it matches the private key in the keys repository is something only a real round trip can show (see the
 * spec's "Before the first release that ships the key").
 */
class SupportBundleLockTest {

    private static final String KEY_ID = "test-key";

    private static KeyPair team;
    private static KeyPair stranger;

    @TempDir
    Path dir;

    @BeforeAll
    static void makeKeys() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        team = generator.generateKeyPair();
        stranger = generator.generateKeyPair();
    }

    @Test
    void lockedCopyOpensToTheSameBytes() throws Exception {
        Path readable = readableBundle();
        Path locked = lock(readable);
        writeKey(KEY_ID, team.getPrivate());

        assertArrayEquals(Files.readAllBytes(readable), SupportBundleLock.unlock(locked, dir));
    }

    @Test
    void lockedCopyHoldsOnlyTheReadmeAndThePayload() throws Exception {
        Path locked = lock(readableBundle());

        try (ZipFile zip = new ZipFile(locked.toFile())) {
            List<String> names = Collections.list(zip.entries()).stream().map(ZipEntry::getName).toList();
            assertEquals(List.of(SupportBundleLock.README_ENTRY, SupportBundleLock.PAYLOAD_ENTRY), names);
        }
    }

    @Test
    void lockedCopyHoldsNoReadableTraceOfTheBundle() throws Exception {
        Path readable = readableBundle();
        byte[] payload = SupportBundleLock.readPayload(lock(readable));

        String asText = new String(payload, StandardCharsets.ISO_8859_1);
        assertFalse(asText.contains("Commander"), "the journal's text is visible in the locked copy");
        assertFalse(asText.contains("bundle-info.txt"), "the zip's entry names are visible in the locked copy");
    }

    @Test
    void wrappedKeyUsesSha256ForBothOaepHashes() throws Exception {
        SupportBundleLock.Header header = SupportBundleLock.Header.parse(
                SupportBundleLock.readPayload(lock(readableBundle())));

        Cipher rsa = Cipher.getInstance("RSA/ECB/OAEPPadding");
        rsa.init(Cipher.DECRYPT_MODE, team.getPrivate(),
                new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        assertEquals(32, rsa.doFinal(header.wrappedKey()).length);
    }

    /**
     * One flipped bit anywhere after the format version must refuse to open, never hand back altered bytes. The
     * offsets are counted from the end of the header and from the end of the file, so they do not depend on the key
     * size.
     */
    @ParameterizedTest
    @ValueSource(strings = {"wrapped key", "nonce", "ciphertext", "tag"})
    void aFlippedBitRefusesToOpen(String where) throws Exception {
        Path locked = lock(readableBundle());
        writeKey(KEY_ID, team.getPrivate());
        SupportBundleLock.Header header = SupportBundleLock.Header.parse(SupportBundleLock.readPayload(locked));
        int at = switch (where) {
            case "wrapped key" -> header.length() - 12 - 1;
            case "nonce" -> header.length() - 1;
            case "ciphertext" -> header.length() + 10;
            default -> -1;
        };
        rewritePayload(locked, payload -> flip(payload, at < 0 ? payload.length - 1 : at));

        assertThrows(GeneralSecurityException.class, () -> SupportBundleLock.unlock(locked, dir));
    }

    @Test
    void aChangedKeyIdFailsTheTagEvenWhenThatKeyExists() throws Exception {
        Path locked = lock(readableBundle());
        rewritePayload(locked, payload -> {
            int keyIdStart = 4 + 1 + 1;
            payload[keyIdStart] = 'b';
            return payload;
        });
        writeKey("best-key", team.getPrivate());

        assertThrows(GeneralSecurityException.class, () -> SupportBundleLock.unlock(locked, dir));
    }

    @Test
    void theWrongKeySaysSo() throws Exception {
        Path locked = lock(readableBundle());
        writeKey(KEY_ID, stranger.getPrivate());

        GeneralSecurityException e = assertThrows(GeneralSecurityException.class,
                () -> SupportBundleLock.unlock(locked, dir));
        assertTrue(e.getMessage().contains("not the key this bundle was locked to"), e.getMessage());
    }

    @Test
    void aMissingKeyNamesTheKeyIdItLookedFor() throws Exception {
        Path locked = lock(readableBundle());

        IOException e = assertThrows(IOException.class, () -> SupportBundleLock.unlock(locked, dir));
        assertTrue(e.getMessage().contains(KEY_ID), e.getMessage());
    }

    @Test
    void aKeyStillLockedWithItsPassphraseSaysHowToUnlockIt() throws Exception {
        Path locked = lock(readableBundle());
        Files.writeString(dir.resolve("support-key-" + KEY_ID + ".pem"),
                "-----BEGIN ENCRYPTED PRIVATE KEY-----\nAAAA\n-----END ENCRYPTED PRIVATE KEY-----\n");

        IOException e = assertThrows(IOException.class, () -> SupportBundleLock.unlock(locked, dir));
        assertTrue(e.getMessage().contains("passphrase"), e.getMessage());
    }

    @Test
    void aFileThatIsNotALockedBundleIsRefused() throws Exception {
        Path readable = readableBundle();

        assertThrows(IOException.class, () -> SupportBundleLock.unlock(readable, dir));
    }

    @Test
    void theShippedKeyIsAtLeast4096BitRsa() {
        RSAPublicKey key = (RSAPublicKey) SupportBundleLock.shippedKey();

        assertTrue(key.getModulus().bitLength() >= 4096, "key has " + key.getModulus().bitLength() + " bits");
    }

    @Test
    void theShippedKeyLocksUnderTheCurrentKeyId() throws Exception {
        Path locked = dir.resolve("shipped_LOCKED.zip");
        SupportBundleLock.lock(readableBundle(), locked);

        SupportBundleLock.Header header = SupportBundleLock.Header.parse(SupportBundleLock.readPayload(locked));
        assertEquals(SupportBundleLock.CURRENT_KEY_ID, header.keyId());
    }

    @Test
    void lockedCopySitsBesideTheReadableOne() {
        assertEquals(dir.resolve("elite_intel_support_1_LOCKED.zip"),
                SupportBundleLock.lockedCopyOf(dir.resolve("elite_intel_support_1.zip")));
        assertEquals(dir.resolve("report_LOCKED.zip"), SupportBundleLock.lockedCopyOf(dir.resolve("report.ZIP")));
    }

    @Test
    void unlockedCopyReplacesTheLockedSuffix() {
        assertEquals(dir.resolve("elite_intel_support_1_UNLOCKED.zip"),
                SupportBundleUnlock.unlockedCopyOf(dir.resolve("elite_intel_support_1_LOCKED.zip")));
        assertEquals(dir.resolve("renamed_UNLOCKED.zip"), SupportBundleUnlock.unlockedCopyOf(dir.resolve("renamed.zip")));
    }

    private Path readableBundle() throws IOException {
        Path readable = dir.resolve("elite_intel_support_1.zip");
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(readable))) {
            zip.putNextEntry(new ZipEntry("bundle-info.txt"));
            zip.write("Elite Intel support bundle".getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry("Journal.log"));
            zip.write("{ \"event\":\"Commander\", \"Name\":\"Krondor\" }\n".repeat(200).getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return readable;
    }

    private Path lock(Path readable) throws IOException {
        Path locked = SupportBundleLock.lockedCopyOf(readable);
        SupportBundleLock.lock(readable, locked, KEY_ID, team.getPublic());
        return locked;
    }

    private void writeKey(String keyId, PrivateKey key) throws IOException {
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII)).encodeToString(key.getEncoded())
                + "\n-----END PRIVATE KEY-----\n";
        Files.writeString(dir.resolve("support-key-" + keyId + ".pem"), pem);
    }

    private static byte[] flip(byte[] bytes, int at) {
        bytes[at] ^= 0x01;
        return bytes;
    }

    /**
     * Rewrites the locked zip with its payload changed, keeping the README, the way someone editing the file would.
     */
    private static void rewritePayload(Path locked, UnaryOperator<byte[]> change) throws IOException {
        List<byte[]> entries = new ArrayList<>();
        try (ZipFile zip = new ZipFile(locked.toFile())) {
            entries.add(zip.getInputStream(zip.getEntry(SupportBundleLock.README_ENTRY)).readAllBytes());
            entries.add(zip.getInputStream(zip.getEntry(SupportBundleLock.PAYLOAD_ENTRY)).readAllBytes());
        }
        try (OutputStream out = Files.newOutputStream(locked); ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry(SupportBundleLock.README_ENTRY));
            zip.write(entries.get(0));
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry(SupportBundleLock.PAYLOAD_ENTRY));
            zip.write(change.apply(entries.get(1)));
            zip.closeEntry();
        }
    }
}
