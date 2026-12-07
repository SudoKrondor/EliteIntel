package elite.intel.hud.link

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import javax.net.ssl.SSLHandshakeException

class SignalDiagnosisTest {

    private val home = listOf(Ipv4Subnet(Ipv4Subnet.parse("10.1.1.40")!!, 24))
    private val onWifi = NetworkFacts(onLocalNetwork = true, localNetworkAllowed = true, subnets = home)
    private val pc = listOf("10.1.1.2", "10.1.1.3")

    @Test
    fun whatThePhoneKnowsOfItselfComesFirst() {
        assertEquals(LostReason.NO_WIFI, SignalDiagnosis.diagnose(onWifi.copy(onLocalNetwork = false),
            listOf(AttemptFailure.TIMEOUT), pc))
        assertEquals(LostReason.LOCAL_NETWORK_PERMISSION, SignalDiagnosis.diagnose(onWifi.copy(localNetworkAllowed = false),
            listOf(AttemptFailure.TIMEOUT), pc))
    }

    @Test
    fun anotherCertificateMeansAnotherPc() {
        assertEquals(LostReason.PC_CHANGED,
            SignalDiagnosis.diagnose(onWifi, listOf(AttemptFailure.TIMEOUT, AttemptFailure.CERTIFICATE), pc))
    }

    @Test
    fun aRefusalMeansThePcIsThereButNotListening() {
        assertEquals(LostReason.NOT_LISTENING,
            SignalDiagnosis.diagnose(onWifi, listOf(AttemptFailure.REFUSED, AttemptFailure.TIMEOUT), pc))
    }

    @Test
    fun noAddressOnThePhonesNetworkIsADifferentNetwork() {
        val guest = onWifi.copy(subnets = listOf(Ipv4Subnet(Ipv4Subnet.parse("192.168.50.7")!!, 24)))

        assertEquals(LostReason.DIFFERENT_NETWORK, SignalDiagnosis.diagnose(guest, listOf(AttemptFailure.TIMEOUT), pc))
    }

    @Test
    fun aLoopbackAddressSaysNothingAboutWhichNetworkThePhoneIsOn() {
        assertEquals(LostReason.BLOCKED,
            SignalDiagnosis.diagnose(onWifi, listOf(AttemptFailure.TIMEOUT), listOf("127.0.0.1")))
    }

    @Test
    fun silenceOnTheSameNetworkIsAFirewallOrTheRouter() {
        assertEquals(LostReason.BLOCKED,
            SignalDiagnosis.diagnose(onWifi, listOf(AttemptFailure.TIMEOUT, AttemptFailure.UNREACHABLE), pc))
        assertEquals(LostReason.UNKNOWN, SignalDiagnosis.diagnose(onWifi, listOf(AttemptFailure.OTHER), pc))
    }

    @Test
    fun failuresAreReadFromTheirCauses() {
        assertEquals(AttemptFailure.REFUSED,
            SignalDiagnosis.classify(ConnectException("failed to connect to /10.1.1.2 (port 7498): connect failed: ECONNREFUSED (Connection refused)"), false))
        assertEquals(AttemptFailure.TIMEOUT, SignalDiagnosis.classify(SocketTimeoutException("connect timed out"), false))
        assertEquals(AttemptFailure.UNREACHABLE, SignalDiagnosis.classify(NoRouteToHostException("No route"), false))
        assertEquals(AttemptFailure.CERTIFICATE,
            SignalDiagnosis.classify(SSLHandshakeException("handshake").apply { initCause(CertificateMismatchException()) }, false))
        assertEquals(AttemptFailure.TLS, SignalDiagnosis.classify(SSLHandshakeException("handshake"), false))
        assertEquals(AttemptFailure.REFUSED, SignalDiagnosis.classify(java.io.IOException("Expected HTTP 101"), true),
        )
    }

    @Test
    fun theCloseCodesMeanWhatTheProtocolSays() {
        assertEquals(LostReason.FORGOTTEN, SignalDiagnosis.closeReason(4001, "unknown token"))
        assertEquals(LostReason.PAIRING_EXPIRED, SignalDiagnosis.closeReason(4002, "pairing code expired"))
        assertEquals(LostReason.UPDATE_APP, SignalDiagnosis.closeReason(4003, "version: server 2, client 1"))
        assertEquals(LostReason.UPDATE_PC, SignalDiagnosis.closeReason(4003, "version: server 1, client 2"))
        assertEquals(LostReason.CLIENT_BUG, SignalDiagnosis.closeReason(4004, "bad message"))
        assertEquals(LostReason.TURNED_OFF, SignalDiagnosis.closeReason(4005, "turned off"))
        assertEquals(LostReason.LINK_LOST, SignalDiagnosis.closeReason(1001, ""))
    }

    @Test
    fun subnetsMatchByTheirPrefix() {
        val subnet = Ipv4Subnet(Ipv4Subnet.parse("10.1.1.40")!!, 24)

        assertEquals(true, subnet.contains(Ipv4Subnet.parse("10.1.1.2")!!))
        assertEquals(false, subnet.contains(Ipv4Subnet.parse("10.1.2.2")!!))
        assertEquals(null, Ipv4Subnet.parse("[2001:db8::1]"))
    }
}
