package elite.intel.ai.brain.vega.memory.facts.sources;

import elite.intel.ai.brain.vega.memory.facts.MemoryFactContext;
import elite.intel.ai.brain.vega.memory.facts.RegisterMemoryFactSource;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.model.Urgency;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSituation;
import elite.intel.session.Status;
import elite.intel.session.StatusFlags;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CurrentSituationFactSourceTest {

    private final long savedFlags = Status.getInstance().getStatus().getFlags();
    private final long savedFlags2 = Status.getInstance().getStatus().getFlags2();
    private final Language savedLanguage = SystemSession.getInstance().getLanguage();
    private final CurrentSituationFactSource source = new CurrentSituationFactSource();
    private ShipLoadOutDto savedLoadout;

    @BeforeEach
    void startWithNoShip() {
        savedLoadout = ShipLoadoutManager.getInstance().get();
        ShipLoadoutManager.getInstance().clear();
    }

    @AfterEach
    void restoreStatus() {
        setStatus(savedFlags, savedFlags2);
        SystemSession.getInstance().setLanguage(savedLanguage);
        ShipLoadoutManager.getInstance().clear();
        if (savedLoadout != null) {
            ShipLoadoutManager.getInstance().save(savedLoadout);
        }
    }

    @Test
    void isAutomaticallyRegisteredAndRelevantToEveryCommanderTurn() {
        assertTrue(CurrentSituationFactSource.class.isAnnotationPresent(RegisterMemoryFactSource.class));
        assertTrue(source.isRelevant(MemoryFactContext.forCommanderInput("deploy landing gear")));
        assertFalse(source.isRelevant(new MemoryFactContext("event", ThoughtSource.EVENT, Urgency.NORMAL)));
    }

    @Test
    void reportsRepresentativeLiveSituationsFromStatusFlags() {
        assertLiveFact(PlayerSituation.IN_SHIP_DOCKED);
        assertLiveFact(PlayerSituation.ON_FOOT_STATION);
        assertLiveFact(PlayerSituation.IN_SHIP_SUPERCRUISE);
    }

    @Test
    void resolvesEverySituationThroughItsEnglishLocalizationKey() {
        String label = EventsTextProvider.getText(Language.EN, "game.situation.label");
        assertNotEquals("game.situation.label", label);
        for (PlayerSituation situation : PlayerSituation.values()) {
            String description = EventsTextProvider.getText(Language.EN, situation.i18nKey());
            assertNotEquals(situation.i18nKey(), description);
            assertEquals(label + ": " + description, CurrentSituationFactSource.format(situation));
        }
    }

    @Test
    void usesEnglishFactRegardlessOfCommanderLanguage() {
        SystemSession.getInstance().setLanguage(Language.RU);
        long[] flags = StatusFlags.flagsForSituation(PlayerSituation.IN_SHIP_SUPERCRUISE);
        setStatus(flags[0], flags[1]);

        assertEquals(List.of("Game situation: In ship · supercruise"),
                source.factsFor(MemoryFactContext.forCommanderInput("status")));
    }

    @Test
    void saysTheGameIsNotLoadedWhenNoFlagIsRaised() {
        setStatus(0, 0);

        assertEquals(List.of(CurrentSituationFactSource.NOT_IN_GAME),
                source.factsFor(MemoryFactContext.forCommanderInput("deploy hardpoints")));
    }

    @Test
    void namesTheShipFromTheNewestLoadoutAfterASwap() {
        long[] flags = StatusFlags.flagsForSituation(PlayerSituation.IN_SHIP_DOCKED);
        setStatus(flags[0], flags[1]);
        String docked = CurrentSituationFactSource.format(PlayerSituation.IN_SHIP_DOCKED);

        ShipLoadoutManager.getInstance().save(loadout("federation_corvette", "grayKillZ"));
        assertEquals(List.of(docked + ". Current ship: grayKillZ (Federal Corvette)"),
                source.factsFor(MemoryFactContext.forCommanderInput("what is my ship")));

        ShipLoadoutManager.getInstance().save(loadout("krait_light", "Grayfarmer"));
        assertEquals(List.of(docked + ". Current ship: Grayfarmer (Krait Phantom)"),
                source.factsFor(MemoryFactContext.forCommanderInput("what is my ship")));
    }

    @Test
    void speaksTheReadableHullNeverTheJournalCode() {
        assertEquals("Current ship: Diamondback Explorer",
                CurrentSituationFactSource.shipClause(loadout("diamondbackxl", null)));
        assertEquals("Current ship: Diamondback Explorer",
                CurrentSituationFactSource.shipClause(loadout("DiamondBackXL", "Diamondback Explorer")));
        assertEquals("Current ship: Gray Reaper (Type-10 Defender)",
                CurrentSituationFactSource.shipClause(loadout("type9_military", "GRAY REAPER")));
    }

    @Test
    void leavesAnUnknownHullOutRatherThanSpeakingItsCode() {
        assertEquals("Current ship: Graystreak",
                CurrentSituationFactSource.shipClause(loadout("not_a_real_ship", "Graystreak")));
        assertNull(CurrentSituationFactSource.shipClause(loadout("not_a_real_ship", " ")));
        assertNull(CurrentSituationFactSource.shipClause(null));
    }

    @Test
    void saysNothingAboutAShipWhenTheGameIsNotLoaded() {
        ShipLoadoutManager.getInstance().save(loadout("krait_light", "Grayfarmer"));
        setStatus(0, 0);

        assertEquals(List.of(CurrentSituationFactSource.NOT_IN_GAME),
                source.factsFor(MemoryFactContext.forCommanderInput("what is my ship")));
    }

    private static ShipLoadOutDto loadout(String make, String name) {
        ShipLoadOutDto dto = new ShipLoadOutDto();
        dto.setShipId(10);
        dto.setShipMake(make);
        dto.setShipName(name);
        return dto;
    }

    private void assertLiveFact(PlayerSituation situation) {
        long[] flags = StatusFlags.flagsForSituation(situation);
        setStatus(flags[0], flags[1]);
        assertEquals(List.of(CurrentSituationFactSource.format(situation)),
                source.factsFor(MemoryFactContext.forCommanderInput("status")));
    }

    private static void setStatus(long flags, long flags2) {
        GameEvents.StatusEvent snapshot = Status.getInstance().getStatus();
        snapshot.setFlags(flags);
        snapshot.setFlags2(flags2);
        Status.getInstance().setStatus(snapshot);
    }
}
