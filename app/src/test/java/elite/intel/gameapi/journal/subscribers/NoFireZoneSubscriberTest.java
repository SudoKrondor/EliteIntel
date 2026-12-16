package elite.intel.gameapi.journal.subscribers;

import com.google.gson.JsonParser;
import elite.intel.gameapi.journal.events.LoadGameEvent;
import elite.intel.gameapi.journal.events.ReceiveTextEvent;
import elite.intel.gameapi.journal.events.SupercruiseEntryEvent;
import elite.intel.gameapi.journal.events.UndockedEvent;
import elite.intel.session.NoFireZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whether the ship is inside a station's no-fire zone, from the journal - Status.json has no flag for it.
 * A commander who asked for the landing gear got the hardpoints there and was destroyed by station security,
 * so deploying them is refused while this says inside.
 * <p>
 * The fixtures are the shape of real lines from a 2017-2026 journal archive.
 */
class NoFireZoneSubscriberTest {

    private final NoFireZoneSubscriber subscriber = new NoFireZoneSubscriber();

    @BeforeEach
    @AfterEach
    void outside() {
        NoFireZone.getInstance().left();
    }

    private static ReceiveTextEvent stationSays(String symbol, String localised) {
        String json = """
                { "timestamp":"2026-03-02T18:40:11Z", "event":"ReceiveText", "From":"Jameson Memorial",
                  "Message":"%s", "Message_Localised":"%s", "Channel":"npc" }
                """.formatted(symbol, localised);
        return new ReceiveTextEvent(JsonParser.parseString(json).getAsJsonObject());
    }

    private static UndockedEvent undockedFrom(String stationType) {
        String json = """
                { "timestamp":"2026-03-02T18:55:03Z", "event":"Undocked", "StationName":"Jameson Memorial",
                  "StationType":"%s", "MarketID":128666762, "Taxi":false, "Multicrew":false }
                """.formatted(stationType);
        return new UndockedEvent(JsonParser.parseString(json).getAsJsonObject());
    }

    private static SupercruiseEntryEvent supercruise() {
        String json = """
                { "timestamp":"2026-03-02T18:57:40Z", "event":"SupercruiseEntry", "Taxi":false,
                  "Multicrew":false, "StarSystem":"Shinrarta Dezhra", "SystemAddress":3932277478106 }
                """;
        return new SupercruiseEntryEvent(JsonParser.parseString(json).getAsJsonObject());
    }

    private static LoadGameEvent loadGame() {
        String json = """
                { "timestamp":"2026-03-02T19:10:00Z", "event":"LoadGame", "Ship":"Python", "ShipID":5,
                  "GameMode":"Open", "Credits":1000, "Loan":0 }
                """;
        return new LoadGameEvent(JsonParser.parseString(json).getAsJsonObject());
    }

    @Test
    void theStationsWelcomeEntersTheZone() {
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_entered;", "No fire zone entered."));

        assertTrue(NoFireZone.getInstance().isInside());
    }

    @Test
    void enteringWithTheHardpointsOutIsStillAnEntry() {
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_entered_deployed;",
                "No fire zone entered, weapons must be stowed."));

        assertTrue(NoFireZone.getInstance().isInside());
    }

    @Test
    void theStationsFarewellLeavesIt() {
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_entered;", "No fire zone entered."));
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_exited;", "No fire zone left."));

        assertFalse(NoFireZone.getInstance().isInside());
    }

    @Test
    void otherTrafficControlLinesChangeNothing() {
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_entered;", "No fire zone entered."));
        subscriber.onReceiveText(stationSays("$STATION_docking_granted;", "Docking request granted."));

        assertTrue(NoFireZone.getInstance().isInside());
    }

    /**
     * Loading the game on a pad sends no entry, yet the ship that undocks is inside the zone until the exit.
     */
    @Test
    void undockingEntersTheZoneWithNoWelcomeHeard() {
        subscriber.onUndocked(undockedFrom("Coriolis"));

        assertTrue(NoFireZone.getInstance().isInside());
    }

    @Test
    void aFleetCarrierHasAZoneToo() {
        subscriber.onUndocked(undockedFrom("FleetCarrier"));

        assertTrue(NoFireZone.getInstance().isInside());
    }

    /**
     * Settlements and construction depots never sent a zone message in the archive, and a settlement is where
     * a commander runs the hardpoints out on purpose.
     */
    @Test
    void aPortWithoutAZoneLeavesTheHardpointsFree() {
        subscriber.onUndocked(undockedFrom("OnFootSettlement"));
        assertFalse(NoFireZone.getInstance().isInside());

        subscriber.onUndocked(undockedFrom("SpaceConstructionDepot"));
        assertFalse(NoFireZone.getInstance().isInside());
    }

    /**
     * A high wake out of the zone often sends no exit at all.
     */
    @Test
    void supercruiseLeavesItWithNoFarewellHeard() {
        subscriber.onUndocked(undockedFrom("Orbis"));
        subscriber.onSupercruiseEntry(supercruise());

        assertFalse(NoFireZone.getInstance().isInside());
    }

    @Test
    void aReloadStartsOutside() {
        subscriber.onReceiveText(stationSays("$STATION_NoFireZone_entered;", "No fire zone entered."));
        subscriber.onLoadGame(loadGame());

        assertFalse(NoFireZone.getInstance().isInside(),
                "the game re-sends the entry on load when the ship is still inside");
    }
}
