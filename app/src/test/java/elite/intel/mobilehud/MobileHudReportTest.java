package elite.intel.mobilehud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import elite.intel.db.dao.MobileHudDao.Device;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobileHudReportTest {

    private static final long DEC_6_2200 = 1_765_058_400_000L;

    private static MobileHudServer.State on(Set<String> connected) {
        return new MobileHudServer.State(true, true, true, null, 7498, List.of("10.1.1.2", "10.1.1.3"),
                List.of("Alex's Pixel"), connected, Optional.empty(), 1, List.of("Guest Wi-Fi"));
    }

    @Test
    void aPhoneIsDescribedByWhatItSaidAndNeverByItsName() throws Exception {
        // What the server keeps: the hello's diagnostics, with the app version added.
        JsonObject kept = JsonParser.parseString(MobileHudMessagesTest.fixture("hello-diagnostics.json"))
                .getAsJsonObject().getAsJsonObject("diagnostics");
        kept.addProperty("client", "elite-intel-android");
        kept.addProperty("app", "1.0.0");
        Device pixel = new Device("hash-1", "Alex's Pixel", DEC_6_2200, DEC_6_2200 + 60_000, kept.toString());

        String report = MobileHudReport.describe(on(Set.of("hash-1")), List.of(pixel), List.of(),
                List.of("10.1.1.2"), ZoneOffset.UTC);

        assertFalse(report.contains("Alex"), "the owner's name stays out of a bundle");
        assertTrue(report.contains("Phone 1: paired 2025-12-06 22:00:00, last connected 2025-12-06 22:01:00, connected now"),
                report);
        assertTrue(report.contains("elite-intel-android 1.0.0 on Google Pixel 7 Pro, Android 17 (API 37), effects FULL, screen 1440x3120 560dpi"), report);
        assertTrue(report.contains("network vpn+wifi, local network permission allowed"), report);
        assertTrue(report.contains("reached the PC at 192.168.1.20 (address 2 of its list, rediscovered)"), report);
        assertTrue(report.contains("before that connection: BLOCKED x3, LINK_LOST x1 over 42 s"), report);
        assertTrue(report.contains("Advertised over mDNS on: 10.1.1.2"), report);
        assertTrue(report.contains("Public (firewall usually blocks phones): Guest Wi-Fi"), report);
    }

    @Test
    void aClientThatIsNotOursIsNamedAsSomeoneElses() {
        JsonObject iphone = new JsonObject();
        iphone.addProperty("client", "someone-ios");
        iphone.addProperty("app", "0.3");
        iphone.addProperty("model", "iPhone 15");
        iphone.addProperty("ios", "18.2");
        iphone.addProperty("screen", "1179x2556 460ppi");
        JsonObject bare = new JsonObject();
        bare.addProperty("client", "someone-ios");
        bare.addProperty("app", "0.1");
        List<Device> devices = List.of(new Device("hash-3", "iPhone", DEC_6_2200, DEC_6_2200, iphone.toString()),
                new Device("hash-4", "iPad", DEC_6_2200, DEC_6_2200, bare.toString()));

        String report = MobileHudReport.describe(on(Set.of()), devices, List.of(), List.of(), ZoneOffset.UTC);

        assertTrue(report.contains("someone-ios 0.3 (not ours: someone else's app) on iPhone 15, iOS 18.2, screen 1179x2556 460ppi"),
                report);
        assertFalse(report.contains("Android"), "an iOS phone is not described as Android");
        assertFalse(report.contains("shader failed"), "a client that names no shader did not fail one");
        assertTrue(report.contains("someone-ios 0.1 (not ours: someone else's app), sent no details about itself"), report);
    }

    @Test
    void aPhoneKeptBeforeTheClientWasRecordedIsOurs() {
        JsonObject old = new JsonObject();
        old.addProperty("app", "1.0.0");
        old.addProperty("model", "Galaxy A53");
        old.addProperty("android", "13");
        old.addProperty("sdk", 33);

        String report = MobileHudReport.describe(on(Set.of()),
                List.of(new Device("hash-5", "Galaxy", DEC_6_2200, DEC_6_2200, old.toString())), List.of(), List.of(),
                ZoneOffset.UTC);

        assertTrue(report.contains("elite-intel-android 1.0.0 on Galaxy A53, Android 13 (API 33)"), report);
        assertFalse(report.contains("not ours"), report);
    }

    @Test
    void refusalsAndPhonesWithNothingToSayAreReportedPlainly() {
        Device quiet = new Device("hash-2", "Galaxy", DEC_6_2200, 0, null);
        MobileHudServer.Refusal refusal =
                new MobileHudServer.Refusal(DEC_6_2200, "10.1.1.219", MobileHudServer.CLOSE_UNKNOWN_TOKEN, "unknown token");

        String report = MobileHudReport.describe(on(Set.of()), List.of(quiet), List.of(refusal), List.of(),
                ZoneOffset.UTC);

        assertTrue(report.contains("2025-12-06 22:00:00  from 10.1.1.219  4001 unknown token"), report);
        assertTrue(report.contains("last connected never"), report);
        assertTrue(report.contains("no details: it has not connected since this PC began keeping them"), report);
        assertTrue(report.contains("Advertised over mDNS on: none"), report);
    }
}
