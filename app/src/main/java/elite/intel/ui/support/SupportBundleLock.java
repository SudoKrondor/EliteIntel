package elite.intel.ui.support;

import elite.intel.io.AtomicFiles;

import javax.crypto.AEADBadTagException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Makes the locked copy of a {@link SupportBundle}: the one a commander may attach to a public GitHub issue, which
 * only the Elite Intel team can open. Design and file format: {@code docs/SUPPORT_BUNDLE_LOCKING.md}.
 * <p>
 * The readable zip is encrypted whole with a fresh AES-256-GCM key, and that key is wrapped with the team's RSA
 * public key, which ships in the jar. The private key never ships: the team keeps it passphrase-locked in a private
 * repository, and {@link SupportBundleUnlock} opens a bundle with an unlocked working copy of it.
 * <p>
 * The locked copy is a zip holding a {@code README.txt} and the encrypted {@code bundle.locked}, because GitHub
 * refuses issue attachments with an extension it does not know.
 */
public final class SupportBundleLock {

    /**
     * The team key bundles are locked to. A new key gets a new id and a new resource; the old private keys are
     * kept forever, because issues filed from older app versions stay locked to them.
     */
    public static final String CURRENT_KEY_ID = "2026-12";

    static final String README_ENTRY = "README.txt";
    static final String PAYLOAD_ENTRY = "bundle.locked";

    private static final String LOCKED_SUFFIX = "_LOCKED.zip";
    private static final byte[] MAGIC = "EILK".getBytes(StandardCharsets.US_ASCII);
    private static final int FORMAT_VERSION = 1;
    private static final int AES_KEY_BYTES = 32;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;

    // WHY: spelled out rather than left to the transformation's name. "OAEPWithSHA-256AndMGF1Padding" alone gives
    // MGF1 with SHA-1 in Java, which the keys repository's Python fallback does not assume, and it could not open
    // what this wrote.
    private static final OAEPParameterSpec OAEP = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    private static final String README = """
            This is an Elite Intel Support Bundle, locked.

            Only the Elite Intel team can open it, so it is safe to attach to a public GitHub issue.
            Nobody else can read the logs, game journal or settings inside it.

            If you saved it yourself: your readable copy is the file beside it with the same name,
            without _LOCKED. That one is yours to read. Do not post it publicly.

            How it is locked: docs/SUPPORT_BUNDLE_LOCKING.md in https://github.com/SudoKrondor/EliteIntel
            """;

    private static final SecureRandom RANDOM = new SecureRandom();

    private SupportBundleLock() {
    }

    /**
     * Where the locked copy of {@code readableZip} goes: beside it, {@code <name>_LOCKED.zip}.
     */
    public static Path lockedCopyOf(Path readableZip) {
        String name = readableZip.getFileName().toString();
        String stem = name.toLowerCase(Locale.ROOT).endsWith(".zip") ? name.substring(0, name.length() - 4) : name;
        return readableZip.resolveSibling(stem + LOCKED_SUFFIX);
    }

    /**
     * Writes the locked copy of {@code readableZip} to {@code lockedZip}, locked to the team key that ships in the
     * jar. The file is replaced whole, so a failure never leaves a half-written locked copy behind.
     */
    public static void lock(Path readableZip, Path lockedZip) throws IOException {
        lock(readableZip, lockedZip, CURRENT_KEY_ID, shippedKey());
    }

    static void lock(Path readableZip, Path lockedZip, String keyId, PublicKey key) throws IOException {
        byte[] payload = seal(Files.readAllBytes(readableZip), keyId, key);
        AtomicFiles.write(lockedZip, outerZip(payload));
    }

    /**
     * Opens a locked copy and returns the readable zip's bytes.
     *
     * @param keyDir the folder holding the unlocked private keys, each named {@code support-key-<keyId>.pem}
     * @throws IOException              the file is not a locked bundle, or no usable key for it is in {@code keyDir}
     * @throws GeneralSecurityException the key is not the one it was locked to, or the file was changed or damaged
     */
    public static byte[] unlock(Path lockedZip, Path keyDir) throws IOException, GeneralSecurityException {
        byte[] payload = readPayload(lockedZip);
        Header header = Header.parse(payload);
        PrivateKey key = privateKey(keyDir.resolve("support-key-" + header.keyId() + ".pem"), header.keyId());
        return open(payload, header, key);
    }

    private static byte[] seal(byte[] plain, String keyId, PublicKey key) {
        byte[] aesKey = randomBytes(AES_KEY_BYTES);
        byte[] nonce = randomBytes(NONCE_BYTES);
        try {
            Cipher rsa = Cipher.getInstance("RSA/ECB/OAEPPadding");
            rsa.init(Cipher.ENCRYPT_MODE, key, OAEP);
            byte[] header = Header.write(keyId, rsa.doFinal(aesKey), nonce);

            Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
            aes.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new GCMParameterSpec(TAG_BITS, nonce));
            // WHY: the header is the associated data, so a changed key id, wrapped key or nonce fails the tag
            // instead of opening to garbage.
            aes.updateAAD(header);
            byte[] sealed = Arrays.copyOf(header, header.length + aes.getOutputSize(plain.length));
            aes.doFinal(plain, 0, plain.length, sealed, header.length);
            return sealed;
        } catch (GeneralSecurityException e) {
            // WHY: every algorithm used here is one that Java SE requires, so this can only mean the shipped key is
            // unusable - a bug in the build, not something the commander's machine can cause.
            throw new IllegalStateException("Could not lock the support bundle with key " + keyId, e);
        }
    }

    private static byte[] open(byte[] payload, Header header, PrivateKey key) throws GeneralSecurityException {
        byte[] aesKey;
        try {
            Cipher rsa = Cipher.getInstance("RSA/ECB/OAEPPadding");
            rsa.init(Cipher.DECRYPT_MODE, key, OAEP);
            aesKey = rsa.doFinal(header.wrappedKey());
        } catch (BadPaddingException e) {
            throw new GeneralSecurityException("the key file for " + header.keyId()
                    + " is not the key this bundle was locked to", e);
        }
        try {
            Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
            aes.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey, "AES"),
                    new GCMParameterSpec(TAG_BITS, header.nonce()));
            aes.updateAAD(payload, 0, header.length());
            return aes.doFinal(payload, header.length(), payload.length - header.length());
        } catch (AEADBadTagException e) {
            throw new GeneralSecurityException("the bundle is damaged, or was changed after it was locked", e);
        }
    }

    private static byte[] outerZip(byte[] payload) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(payload.length + 2048);
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            // WHY: encrypted bytes do not compress, and deflating tens of MB for nothing is a pause the commander
            // would wait through.
            zip.setLevel(Deflater.NO_COMPRESSION);
            writeEntry(zip, README_ENTRY, README.getBytes(StandardCharsets.UTF_8));
            writeEntry(zip, PAYLOAD_ENTRY, payload);
        }
        return bytes.toByteArray();
    }

    private static void writeEntry(ZipOutputStream zip, String name, byte[] content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content);
        zip.closeEntry();
    }

    static byte[] readPayload(Path lockedZip) throws IOException {
        try (ZipFile zip = new ZipFile(lockedZip.toFile())) {
            ZipEntry entry = zip.getEntry(PAYLOAD_ENTRY);
            if (entry == null) {
                throw new IOException(lockedZip + " holds no " + PAYLOAD_ENTRY + ", so it is not a locked Support Bundle");
            }
            try (InputStream in = zip.getInputStream(entry)) {
                return in.readAllBytes();
            }
        }
    }

    static PublicKey shippedKey() {
        String resource = "/support/support-bundle-key-" + CURRENT_KEY_ID + ".pem";
        try (InputStream in = SupportBundleLock.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException("The support bundle key " + resource + " is not in the jar");
            String pem = new String(in.readAllBytes(), StandardCharsets.US_ASCII);
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(pemBody(pem, "PUBLIC KEY")));
        } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalStateException("The support bundle key " + resource + " cannot be read", e);
        }
    }

    private static PrivateKey privateKey(Path file, String keyId) throws IOException, GeneralSecurityException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("no key for key ID " + keyId + ": expected " + file
                    + " (see the README of the team's keys repository)");
        }
        String pem = Files.readString(file, StandardCharsets.US_ASCII);
        if (pem.contains("BEGIN ENCRYPTED PRIVATE KEY")) {
            throw new IOException(file + " is still locked with its passphrase. Make the unlocked working copy: "
                    + "openssl pkey -in support-key-" + keyId + ".locked.pem -out " + file);
        }
        try {
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(pemBody(pem, "PRIVATE KEY")));
        } catch (IllegalArgumentException e) {
            throw new IOException(file + " is not an unlocked PKCS#8 private key (BEGIN PRIVATE KEY)", e);
        }
    }

    private static byte[] pemBody(String pem, String label) {
        String begin = "-----BEGIN " + label + "-----";
        String end = "-----END " + label + "-----";
        int from = pem.indexOf(begin);
        int to = pem.indexOf(end);
        if (from < 0 || to < from) throw new IllegalArgumentException("no " + begin + " block");
        return Base64.getMimeDecoder().decode(pem.substring(from + begin.length(), to));
    }

    private static byte[] randomBytes(int count) {
        byte[] bytes = new byte[count];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    /**
     * The plain front of {@code bundle.locked}: magic, format version, key id, wrapped AES key and nonce, all
     * big-endian. {@code length} is where the ciphertext starts.
     */
    record Header(String keyId, byte[] wrappedKey, byte[] nonce, int length) {

        static byte[] write(String keyId, byte[] wrappedKey, byte[] nonce) {
            byte[] id = keyId.getBytes(StandardCharsets.UTF_8);
            if (id.length > 0xFF) throw new IllegalArgumentException("key id longer than 255 bytes: " + keyId);
            ByteBuffer out = ByteBuffer.allocate(MAGIC.length + 2 + id.length + 2 + wrappedKey.length + nonce.length);
            out.put(MAGIC).put((byte) FORMAT_VERSION)
                    .put((byte) id.length).put(id)
                    .putShort((short) wrappedKey.length).put(wrappedKey)
                    .put(nonce);
            return out.array();
        }

        static Header parse(byte[] payload) throws IOException {
            ByteBuffer in = ByteBuffer.wrap(payload);
            try {
                byte[] magic = new byte[MAGIC.length];
                in.get(magic);
                if (!Arrays.equals(magic, MAGIC)) throw new IOException("not a locked Support Bundle (no EILK header)");
                int version = Byte.toUnsignedInt(in.get());
                if (version != FORMAT_VERSION) {
                    throw new IOException("locked with format version " + version
                            + ", and this tool reads version " + FORMAT_VERSION);
                }
                byte[] keyId = new byte[Byte.toUnsignedInt(in.get())];
                in.get(keyId);
                byte[] wrappedKey = new byte[Short.toUnsignedInt(in.getShort())];
                in.get(wrappedKey);
                byte[] nonce = new byte[NONCE_BYTES];
                in.get(nonce);
                return new Header(new String(keyId, StandardCharsets.UTF_8), wrappedKey, nonce, in.position());
            } catch (BufferUnderflowException e) {
                throw new IOException("the locked bundle is cut short", e);
            }
        }
    }
}
