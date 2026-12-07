package elite.intel.mobilehud;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.Locale;

/**
 * The PC's own certificate for the phone link, and the private key that goes with it.
 * <p>
 * Self-signed, because nobody else can vouch for a PC on a home network. A phone trusts it by its fingerprint, which
 * it reads from the QR code when it pairs, and trusts nothing else: no certificate authority, no hostname. So the
 * certificate never expires in practice (30 years), and its name is only a label.
 * <p>
 * WHY BouncyCastle: the JDK can sign a certificate but has no public API to lay one out. BouncyCastle's builder does
 * that, and the JDK's own crypto makes the key and the signature, so no BouncyCastle security provider is installed.
 */
public final class MobileHudIdentity {

    private static final String ALIAS = "elite-intel-hud";
    /**
     * WHY a fixed password: the keystore is kept in the database, so a password stored next to it would protect
     * nothing a fixed one does not. PKCS12 simply requires one.
     */
    private static final char[] PASSWORD = "elite-intel-hud".toCharArray();
    private static final Duration VALIDITY = Duration.ofDays(365L * 30);

    private final KeyStore keyStore;
    private final X509Certificate certificate;

    private MobileHudIdentity(KeyStore keyStore) throws GeneralSecurityException {
        this.keyStore = keyStore;
        this.certificate = (X509Certificate) keyStore.getCertificate(ALIAS);
        if (certificate == null) throw new GeneralSecurityException("No certificate under " + ALIAS);
    }

    /**
     * A new key pair (EC P-256, which every Android version the app supports can verify) and its certificate.
     */
    public static MobileHudIdentity create() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair keys = generator.generateKeyPair();

        X500Name name = new X500Name("CN=Elite Intel HUD");
        Instant now = Instant.now();
        X509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(name,
                new BigInteger(63, new SecureRandom()),
                // A day back, so a phone whose clock runs a little behind does not see a certificate from the future.
                Date.from(now.minus(Duration.ofDays(1))), Date.from(now.plus(VALIDITY)),
                name, keys.getPublic());
        X509Certificate certificate;
        try {
            certificate = new JcaX509CertificateConverter()
                    .getCertificate(builder.build(new JcaContentSignerBuilder("SHA256withECDSA").build(keys.getPrivate())));
        } catch (OperatorCreationException e) {
            throw new GeneralSecurityException("Could not sign the phone HUD certificate", e);
        }

        KeyStore store = KeyStore.getInstance("PKCS12");
        try {
            store.load(null, null);
        } catch (IOException e) {
            throw new GeneralSecurityException("Could not start an empty keystore", e);
        }
        store.setKeyEntry(ALIAS, keys.getPrivate(), PASSWORD, new Certificate[]{certificate});
        return new MobileHudIdentity(store);
    }

    /**
     * The identity {@link #toPkcs12} stored.
     */
    public static MobileHudIdentity load(byte[] pkcs12) throws GeneralSecurityException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        try {
            store.load(new ByteArrayInputStream(pkcs12), PASSWORD);
        } catch (IOException e) {
            throw new GeneralSecurityException("The stored phone HUD keystore cannot be read", e);
        }
        return new MobileHudIdentity(store);
    }

    public byte[] toPkcs12() throws GeneralSecurityException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            keyStore.store(out, PASSWORD);
        } catch (IOException e) {
            throw new GeneralSecurityException("Could not write the phone HUD keystore", e);
        }
        return out.toByteArray();
    }

    /**
     * SHA-256 of the certificate, as upper-case hex pairs joined by colons - the form the QR code carries.
     */
    public String fingerprint() {
        try {
            return fingerprintOf(certificate);
        } catch (GeneralSecurityException e) {
            // SHA-256 and an encodable certificate are both guaranteed here: this certificate was just read or made.
            throw new IllegalStateException("Cannot fingerprint the phone HUD certificate", e);
        }
    }

    static String fingerprintOf(X509Certificate certificate) throws GeneralSecurityException {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded());
        return HexFormat.ofDelimiter(":").formatHex(digest).toUpperCase(Locale.ROOT);
    }

    public X509Certificate certificate() {
        return certificate;
    }

    /**
     * A TLS context that serves this certificate.
     */
    public SSLContext sslContext() throws GeneralSecurityException {
        KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keys.init(keyStore, PASSWORD);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(keys.getKeyManagers(), null, null);
        return context;
    }
}
