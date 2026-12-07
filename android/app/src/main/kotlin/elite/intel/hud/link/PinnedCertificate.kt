package elite.intel.hud.link

import android.annotation.SuppressLint
import java.security.MessageDigest
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.X509TrustManager

/** The PC answered with a certificate other than the one this phone paired with. */
class CertificateMismatchException : CertificateException("not the paired PC")

/**
 * Trusts exactly one certificate: the PC's, known by the fingerprint the QR code carried. No certificate authority
 * and no host name is involved: a PC on a home network has neither, and the fingerprint already says which PC it is.
 */
// WHY suppressed: lint warns of trust managers that skip validation. This one validates more strictly than the default:
// one certificate, by its SHA-256, refused otherwise.
@SuppressLint("CustomX509TrustManager")
class PinnedCertificate(private val fingerprint: String) : X509TrustManager {

    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        val leaf = chain?.firstOrNull() ?: throw CertificateMismatchException()
        if (fingerprintOf(leaf) != fingerprint) throw CertificateMismatchException()
    }

    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        throw CertificateException("this app accepts no connections")
    }

    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()

    /**
     * Checks the same fingerprint again in place of a host name, which an address on a home network does not have.
     * A real check, never a blanket yes.
     */
    fun hostnameVerifier(): HostnameVerifier = HostnameVerifier { _, session ->
        try {
            session.peerCertificates.firstOrNull()?.let { fingerprintOf(it) == fingerprint } ?: false
        } catch (e: javax.net.ssl.SSLPeerUnverifiedException) {
            false
        }
    }

    companion object {
        /** SHA-256 of the certificate, upper-case hex pairs joined by colons: the form the QR code carries. */
        fun fingerprintOf(certificate: Certificate): String = fingerprintOf(certificate.encoded)

        fun fingerprintOf(encoded: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(encoded).joinToString(":") { "%02X".format(it) }
    }
}
