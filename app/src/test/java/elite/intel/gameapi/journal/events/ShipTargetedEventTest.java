package elite.intel.gameapi.journal.events;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ShipTargeted changed shape in Elite 4.5.0.0 (Law & Disorder): {@code Bounty} became {@code GlobalBounty},
 * a wanted ship's {@code LegalStatus} became {@code Hunter} and a clean one's {@code Unknown}. Both shapes
 * must read the same.
 */
class ShipTargetedEventTest {

    @Test
    void preLawAndDisorderWantedReadsItsBountyAndIsWanted() {
        ShipTargetedEvent event = scan("Wanted", "Bounty", 85_174);

        assertEquals(85_174, event.getBounty());
        assertTrue(event.isWanted());
        assertEquals(BaseEvent.Importance.NORMAL, event.importance());
    }

    @Test
    void preLawAndDisorderCleanIsNotWanted() {
        ShipTargetedEvent event = scan("Clean", null, 0);

        assertFalse(event.isWanted());
        assertEquals(BaseEvent.Importance.LOW, event.importance());
    }

    @Test
    void lawAndDisorderHunterWithAGlobalBountyIsWanted() {
        ShipTargetedEvent event = scan("Hunter", "GlobalBounty", 235_350);

        assertEquals(235_350, event.getBounty());
        assertTrue(event.isWanted());
        assertEquals(BaseEvent.Importance.NORMAL, event.importance());
    }

    @Test
    void lawAndDisorderHunterIsWantedEvenWithoutABounty() {
        ShipTargetedEvent event = scan("Hunter", "GlobalBounty", 0);

        assertTrue(event.isWanted());
        assertEquals(BaseEvent.Importance.NORMAL, event.importance());
    }

    @Test
    void wantedStillCountsInALawAndDisorderShapedScan() {
        ShipTargetedEvent event = scan("Wanted", "GlobalBounty", 12_000);

        assertEquals(12_000, event.getBounty());
        assertTrue(event.isWanted());
    }

    @Test
    void lawAndDisorderUnknownWithNoBountyIsNotWanted() {
        ShipTargetedEvent event = scan("Unknown", "GlobalBounty", 0);

        assertEquals(0, event.getBounty());
        assertFalse(event.isWanted());
        assertEquals(BaseEvent.Importance.LOW, event.importance());
    }

    private static ShipTargetedEvent scan(String legalStatus, String bountyField, int bounty) {
        JsonObject json = new JsonObject();
        json.addProperty("timestamp", "2026-12-13T21:48:37Z");
        json.addProperty("event", "ShipTargeted");
        json.addProperty("TargetLocked", true);
        json.addProperty("Ship", "diamondbackxl");
        json.addProperty("ScanStage", 3);
        json.addProperty("PilotName", "$npc_name_decorate:#name=Mark Murphy;");
        json.addProperty("PilotRank", "Master");
        json.addProperty("Faction", "Ganebucae Gold Dragons");
        json.addProperty("LegalStatus", legalStatus);
        if (bountyField != null) json.addProperty(bountyField, bounty);
        return new ShipTargetedEvent(json);
    }
}
