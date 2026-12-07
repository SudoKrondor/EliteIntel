package elite.intel.hud.protocol

import java.net.URLDecoder

/**
 * What the PC's QR code says: where to find it, how to recognise it, and the one-time code to pair with.
 *
 * @param addresses the PC's addresses, best first; IPv6 ones in brackets
 * @param fingerprint SHA-256 of the PC's certificate, upper-case hex pairs joined by colons
 */
data class PairingOffer(
    val addresses: List<String>,
    val port: Int,
    val code: String,
    val fingerprint: String,
    val pcName: String,
)

sealed interface OfferResult {
    data class Ok(val offer: PairingOffer) : OfferResult

    /** A code from a PC that speaks a newer protocol: this app needs updating. */
    data class NewerProtocol(val version: Int) : OfferResult

    /** Not an Elite Intel pairing code at all, or a damaged one. */
    data object NotOurs : OfferResult
}

object PairingUri {

    const val PREFIX = "eliteintel-hud://pair?"
    private val FINGERPRINT = Regex("([0-9A-F]{2}:){31}[0-9A-F]{2}")

    fun parse(text: String): OfferResult {
        val trimmed = text.trim()
        if (!trimmed.startsWith(PREFIX, ignoreCase = true)) return OfferResult.NotOurs
        val fields = trimmed.substring(PREFIX.length).split('&').mapNotNull { pair ->
            val at = pair.indexOf('=')
            if (at <= 0) null else pair.substring(0, at) to decode(pair.substring(at + 1))
        }.toMap()

        val version = fields["v"]?.toIntOrNull() ?: return OfferResult.NotOurs
        if (version > PROTOCOL_VERSION) return OfferResult.NewerProtocol(version)
        if (version < PROTOCOL_VERSION) return OfferResult.NotOurs

        val addresses = fields["a"].orEmpty().split(',').map(String::trim).filter(String::isNotEmpty)
        val port = fields["p"]?.toIntOrNull()?.takeIf { it in 1..65535 }
        val code = fields["c"]?.trim().orEmpty()
        val fingerprint = fields["f"]?.trim()?.uppercase().orEmpty()
        if (addresses.isEmpty() || port == null || code.isEmpty() || !FINGERPRINT.matches(fingerprint)) {
            return OfferResult.NotOurs
        }
        val pcName = fields["n"]?.trim().orEmpty().ifEmpty { "PC" }
        return OfferResult.Ok(PairingOffer(addresses, port, code, fingerprint, pcName))
    }

    // WHY the charset name: URLDecoder.decode(String, Charset) arrived only in Android 13, and the app runs on 9.
    private fun decode(value: String): String = try {
        URLDecoder.decode(value, "UTF-8")
    } catch (e: IllegalArgumentException) {
        value
    }
}
