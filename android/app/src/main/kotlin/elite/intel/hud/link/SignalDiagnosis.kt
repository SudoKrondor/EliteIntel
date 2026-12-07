package elite.intel.hud.link

import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLException

/**
 * Why the phone has no picture from the PC, in the terms the signal-lost screen explains to the commander
 * (docs/MOBILE_HUD.md, "Signal lost, and why"). A commander who sees the reason can fix it, instead of reporting a bug
 * nobody can trace.
 *
 * @param retry whether the phone keeps trying by itself; the others need the commander to do something first
 */
enum class LostReason(val retry: Boolean) {
    /** The phone is not on Wi-Fi or Ethernet: mobile data cannot reach a PC at home. */
    NO_WIFI(true),

    /** Android 17 and later: the commander has not let the app reach devices on the local network. */
    LOCAL_NETWORK_PERMISSION(false),

    /** None of the PC's addresses is on the phone's network: a guest Wi-Fi, usually. */
    DIFFERENT_NETWORK(true),

    /** The PC answered, but nothing listens on the port: Elite Intel is not running, or the switch is off. */
    NOT_LISTENING(true),

    /** No answer at all: a firewall on the PC, or a router that keeps Wi-Fi devices apart. */
    BLOCKED(true),

    /** The PC answered with another certificate: Elite Intel was reinstalled, or this is another PC. */
    PC_CHANGED(false),

    /** The commander forgot this phone on the PC. */
    FORGOTTEN(false),

    /** The pairing code had been used, or its dialog closed. */
    PAIRING_EXPIRED(false),

    /** The PC speaks a newer protocol than this app. */
    UPDATE_APP(false),

    /** This app speaks a newer protocol than the PC. */
    UPDATE_PC(false),

    /** The commander turned "Show the HUD on my phone" off while the phone was connected. */
    TURNED_OFF(true),

    /** A working link went quiet or dropped. */
    LINK_LOST(true),

    /** The PC refused something this app sent: a bug in the app. */
    CLIENT_BUG(true),

    UNKNOWN(true),
}

/** How one attempt to reach one of the PC's addresses failed. */
enum class AttemptFailure { REFUSED, TIMEOUT, UNREACHABLE, CERTIFICATE, TLS, OTHER }

/**
 * What the phone can see of its own network.
 *
 * @param onLocalNetwork on Wi-Fi or Ethernet
 * @param localNetworkAllowed false only on Android 17 and later, without the local network permission
 * @param subnets the phone's own IPv4 networks
 */
data class NetworkFacts(
    val onLocalNetwork: Boolean,
    val localNetworkAllowed: Boolean,
    val subnets: List<Ipv4Subnet>,
)

data class Ipv4Subnet(val address: Int, val prefixLength: Int) {

    fun contains(other: Int): Boolean {
        if (prefixLength <= 0) return true
        val mask = if (prefixLength >= 32) -1 else (-1 shl (32 - prefixLength))
        return (address and mask) == (other and mask)
    }

    companion object {
        fun of(bytes: ByteArray, prefixLength: Int): Ipv4Subnet = Ipv4Subnet(toInt(bytes), prefixLength)

        fun toInt(bytes: ByteArray): Int =
            bytes.fold(0) { value, byte -> (value shl 8) or (byte.toInt() and 0xFF) }

        /** A dotted IPv4 address, or null for anything else, IPv6 included. */
        fun parse(text: String): Int? {
            val parts = text.split('.')
            if (parts.size != 4) return null
            var value = 0
            for (part in parts) {
                val octet = part.toIntOrNull()?.takeIf { it in 0..255 } ?: return null
                value = (value shl 8) or octet
            }
            return value
        }
    }
}

object SignalDiagnosis {

    /**
     * Why none of the PC's addresses could be reached, from what failed and what the phone can see. The order is the
     * order of certainty: what the phone knows about itself first, then what the PC's answers prove, then guesses.
     */
    fun diagnose(facts: NetworkFacts, failures: List<AttemptFailure>, pcAddresses: List<String>): LostReason {
        if (!facts.onLocalNetwork) return LostReason.NO_WIFI
        if (!facts.localNetworkAllowed) return LostReason.LOCAL_NETWORK_PERMISSION
        if (AttemptFailure.CERTIFICATE in failures) return LostReason.PC_CHANGED
        // Something at the PC's address said no: the PC is there, its port is not.
        if (AttemptFailure.REFUSED in failures) return LostReason.NOT_LISTENING
        // A loopback address is this phone itself (a USB port forward when testing): it says nothing about networks.
        val pcIpv4 = pcAddresses.mapNotNull(Ipv4Subnet::parse).filter { it ushr 24 != 127 }
        if (pcIpv4.isNotEmpty() && facts.subnets.isNotEmpty() &&
            pcIpv4.none { pc -> facts.subnets.any { it.contains(pc) } }
        ) return LostReason.DIFFERENT_NETWORK
        if (AttemptFailure.TIMEOUT in failures || AttemptFailure.UNREACHABLE in failures) return LostReason.BLOCKED
        return LostReason.UNKNOWN
    }

    fun classify(error: Throwable, gotHttpResponse: Boolean): AttemptFailure {
        // Something answered on the port, but not with the HUD's WebSocket: as good as nothing listening.
        if (gotHttpResponse) return AttemptFailure.REFUSED
        var cause: Throwable? = error
        while (cause != null) {
            when {
                cause is CertificateMismatchException -> return AttemptFailure.CERTIFICATE
                cause is SocketTimeoutException -> return AttemptFailure.TIMEOUT
                cause is NoRouteToHostException -> return AttemptFailure.UNREACHABLE
                cause is ConnectException && mentions(cause, "ECONNREFUSED", "refused") -> return AttemptFailure.REFUSED
                cause is ConnectException && mentions(cause, "EHOSTUNREACH", "ENETUNREACH", "unreachable") ->
                    return AttemptFailure.UNREACHABLE

                cause is InterruptedIOException && mentions(cause, "timeout", "timed out") ->
                    return AttemptFailure.TIMEOUT
            }
            cause = cause.cause?.takeIf { it !== cause }
        }
        var tls: Throwable? = error
        while (tls != null) {
            if (tls is SSLException) return AttemptFailure.TLS
            tls = tls.cause?.takeIf { it !== tls }
        }
        return AttemptFailure.OTHER
    }

    /**
     * The PC's close reason for a version refusal names both versions ("version: server 1, client 2"), so the
     * commander can be told which side to update.
     */
    fun versionReason(reason: String?): LostReason {
        val numbers = Regex("server (\\d+), client (\\d+)").find(reason.orEmpty())?.groupValues
        val server = numbers?.getOrNull(1)?.toIntOrNull()
        val client = numbers?.getOrNull(2)?.toIntOrNull()
        return if (server != null && client != null && server < client) LostReason.UPDATE_PC else LostReason.UPDATE_APP
    }

    /** What a close from the PC means (the close codes in the protocol). */
    fun closeReason(code: Int, reason: String?): LostReason = when (code) {
        4001 -> LostReason.FORGOTTEN
        4002 -> LostReason.PAIRING_EXPIRED
        4003 -> versionReason(reason)
        4004 -> LostReason.CLIENT_BUG
        4005 -> LostReason.TURNED_OFF
        else -> LostReason.LINK_LOST
    }

    private fun mentions(error: Throwable, vararg words: String): Boolean {
        val text = error.message.orEmpty()
        return words.any { text.contains(it, ignoreCase = true) }
    }
}
