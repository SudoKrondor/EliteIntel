package elite.intel.mobilehud;

import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The pieces the phone link is built from: the certificate, the tokens, the pairing code and the addresses in the QR
 * code.
 */
class MobileHudPartsTest {

    @Test
    void theCertificateSurvivesBeingStoredAndKeepsItsFingerprint() throws GeneralSecurityException {
        MobileHudIdentity made = MobileHudIdentity.create();

        MobileHudIdentity loaded = MobileHudIdentity.load(made.toPkcs12());

        assertEquals(made.fingerprint(), loaded.fingerprint());
        assertTrue(made.fingerprint().matches("([0-9A-F]{2}:){31}[0-9A-F]{2}"), made.fingerprint());
        assertTrue(loaded.certificate().getNotAfter().getTime() > System.currentTimeMillis() + 20L * 365 * 86_400_000,
                "a pinned certificate must not expire under a paired phone");
        loaded.sslContext();
    }

    @Test
    void everyPcGetsItsOwnCertificate() throws GeneralSecurityException {
        assertNotEquals(MobileHudIdentity.create().fingerprint(), MobileHudIdentity.create().fingerprint());
    }

    @Test
    void tokensAreUniqueAndOnlyTheirHashIsKept() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 100; i++) tokens.add(DeviceTokens.newToken());
        assertEquals(100, tokens.size());

        String token = tokens.iterator().next();
        assertEquals(43, token.length(), "32 bytes of base64url");
        assertEquals(DeviceTokens.hash(token), DeviceTokens.hash(token));
        assertEquals(64, DeviceTokens.hash(token).length());
        assertFalse(DeviceTokens.hash(token).contains(token));
    }

    @Test
    void aPairingCodeWorksOnceAndOnlyWhileOpen() {
        PairingCode pairing = new PairingCode();
        assertFalse(pairing.redeem("ABCD-EFGH"), "no dialog open");

        String code = pairing.issue();
        assertTrue(code.matches("[2-9A-HJKMNP-Z]{4}-[2-9A-HJKMNP-Z]{4}"), code);
        assertFalse(pairing.redeem("WRNG-CODE"));
        assertTrue(pairing.redeem(code));
        assertFalse(pairing.redeem(code), "used up");

        String next = pairing.issue();
        pairing.withdraw();
        assertFalse(pairing.redeem(next), "the dialog closed");
    }

    @Test
    void theWiredAddressComesBeforeTheWiFiOneWhateverOrderTheSystemListsThem() throws UnknownHostException {
        List<LanAddresses.Candidate> candidates = List.of(
                candidate("wlo1", "wlo1", "10.1.1.3"),
                candidate("enp39s0", "enp39s0", "10.1.1.2"),
                candidate("eth1", "Intel(R) Wi-Fi 6 AX201 160MHz", "10.1.1.4"));

        assertEquals(List.of("10.1.1.2", "10.1.1.3", "10.1.1.4"), LanAddresses.order(candidates));
    }

    @Test
    void homeNetworkAddressesComeFirstAndBridgesIntoThisPcAreLeftOut() throws UnknownHostException {
        List<LanAddresses.Candidate> candidates = List.of(
                candidate("docker0", "docker0", "172.17.0.1"),
                candidate("tun0", "tun0", "100.64.3.7"),
                candidate("eth0", "eth0", "fe80::1"),
                candidate("eth0", "eth0", "2001:db8::20"),
                candidate("eth0", "eth0", "192.168.1.20"),
                candidate("eth9", "vEthernet (WSL)", "172.29.16.1"),
                candidate("lo", "lo", "127.0.0.1"),
                candidate("wlan0", "wlan0", "10.0.0.5"));

        assertEquals(List.of("192.168.1.20", "10.0.0.5", "100.64.3.7", "[2001:db8:0:0:0:0:0:20]"),
                LanAddresses.order(candidates));
    }

    @Test
    void theQrCodeCarriesEverythingAPhoneNeedsToFindAndTrustThePc() {
        String uri = MobileHudServer.pairingUri(List.of("192.168.1.20", "10.0.0.5"), 7498, "K7Q2-9XFM", "3A:5F",
                "Battle station");

        assertEquals("eliteintel-hud://pair?v=1&a=192.168.1.20,10.0.0.5&p=7498&c=K7Q2-9XFM&f=3A:5F&n=Battle+station",
                uri);
    }

    @Test
    void windowsPublicNetworksAreReadFromPowerShellsLines() {
        String printed = "\uFEFFHomeNet\tPrivate\r\nCafé Wi-Fi\tPublic\r\nCORP\tDomainAuthenticated\r\n"
                + "Network 3\tPublic\r\n\r\nWARNING: something\r\n";

        assertEquals(List.of("Café Wi-Fi", "Network 3"), WindowsNetworkProfiles.parse(printed));
        assertEquals(List.of(), WindowsNetworkProfiles.parse(""));
    }

    @Test
    void theAdvertisementAnswersOncePerSubnetOnItsBestAddress() {
        // Wired and Wi-Fi on the same home network answer once, on the wired address that LanAddresses put first.
        assertEquals(List.of("10.1.1.2", "192.168.50.4"), MobileHudAdvertiser.onePerSubnet(
                List.of("10.1.1.2", "10.1.1.3", "192.168.50.4", "[2001:db8:0:0:0:0:0:20]")));
        assertEquals(List.of(), MobileHudAdvertiser.onePerSubnet(List.of("[2001:db8:0:0:0:0:0:20]")));
    }

    @Test
    void theAdvertisementCarriesWhatAPhoneChecksBeforeTrustingIt() {
        assertEquals("3A:5F", MobileHudAdvertiser.txt("3A:5F").get("f"));
        assertEquals(String.valueOf(MobileHudMessages.VERSION), MobileHudAdvertiser.txt("3A:5F").get("v"));
        assertEquals("Battle-station", MobileHudAdvertiser.hostName("Battle station"));
        assertEquals("elite-intel", MobileHudAdvertiser.hostName("\u2603"));
        assertEquals(63, MobileHudAdvertiser.hostName("x".repeat(80)).length());
    }

    private static LanAddresses.Candidate candidate(String name, String display, String address)
            throws UnknownHostException {
        return new LanAddresses.Candidate(name, display, InetAddress.getByName(address));
    }
}
