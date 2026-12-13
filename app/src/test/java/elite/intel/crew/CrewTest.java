package elite.intel.crew;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceGender;
import elite.intel.ai.mouth.subscribers.VocalisationRouter;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.ShipCrewManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.managers.ShipSettingsManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Who speaks a station's line aboard the ship being flown, against the in-memory database.
 * <p>
 * The promise to a commander who never ticks Crew is that nothing changes: every station resolves to VEGA, in the
 * ship's own voice (no voice named), personality and gender, exactly what every line was spoken as before the
 * crew. With Crew on, an officer left untouched follows VEGA, and one given its own voice or personality speaks
 * in that.
 */
class CrewTest {

    private static final int SHIP = 9401;

    private TtsProvider previousEngine;

    @BeforeEach
    void flyAShip() {
        SystemSession session = SystemSession.getInstance();
        previousEngine = session.getTtsProvider();
        session.setTtsProvider(TtsProvider.SUPERTONIC);

        ShipDao.Ship ship = new ShipDao.Ship();
        ship.setShipId(SHIP);
        ship.setShipName("Crew Test");
        ship.setShipIdentifier("cobramkiii");
        ship.setCargoCapacity(0);
        ship.setCommanderName("CMDR Test");
        ship.setVoice(SupertonicVoices.F1.name());
        ship.setPersonality(ShipPersonality.PROFESSIONAL.name());
        ShipManager.getInstance().saveShip(ship);

        ShipLoadOutDto loadout = new ShipLoadOutDto();
        loadout.setShipId(SHIP);
        ShipLoadoutManager.getInstance().clear();
        ShipLoadoutManager.getInstance().save(loadout);

        for (CrewStation officer : CrewStation.OFFICERS) {
            ShipCrewManager.getInstance().save(SHIP, officer, ShipCrewManager.Assignment.FOLLOWS_SHIP);
        }
        setCrew(false);
    }

    @AfterEach
    void restoreEngine() {
        SystemSession.getInstance().setTtsProvider(previousEngine);
    }

    @Test
    void withTheCrewOffEveryStationIsVega() {
        ShipCrewManager.getInstance().save(SHIP, CrewStation.SCIENCE,
                new ShipCrewManager.Assignment(SupertonicVoices.M1.name(), ShipPersonality.ROGUE.name()));

        Crew.Speaker vega = Crew.speaker(CrewStation.VEGA);
        for (CrewStation station : CrewStation.values()) {
            assertEquals(vega, Crew.speaker(station), station + " speaks as VEGA while the crew is off");
            assertEquals(Crew.Voice.VEGA, Crew.voiceOf(station), "heard as VEGA, in the ship's own voice");
        }
        assertEquals(CrewStation.VEGA, vega.station());
        assertEquals(ShipPersonality.PROFESSIONAL, vega.personality());
        assertEquals(VoiceGender.FEMALE, vega.gender());
        assertEquals(Set.of(), Crew.officerVoices());
    }

    @Test
    void anOfficerLeftUntouchedFollowsVega() {
        setCrew(true);

        Crew.Speaker navigator = Crew.speaker(CrewStation.NAVIGATION);

        assertEquals(CrewStation.NAVIGATION, navigator.station());
        assertNull(navigator.voiceName(), "the ship's voice, resolved when the line is spoken");
        assertEquals(ShipPersonality.PROFESSIONAL, navigator.personality());
        assertEquals(VoiceGender.FEMALE, navigator.gender());
        assertEquals(new Crew.Voice(CrewStation.NAVIGATION, null), Crew.voiceOf(CrewStation.NAVIGATION),
                "heard as the navigator, in the ship's voice");
    }

    @Test
    void anOfficerWithItsOwnVoiceAndPersonalitySpeaksInThem() {
        setCrew(true);
        ShipCrewManager.getInstance().save(SHIP, CrewStation.TACTICAL,
                new ShipCrewManager.Assignment(SupertonicVoices.M1.name(), ShipPersonality.ROGUE.name()));

        Crew.Speaker tactical = Crew.speaker(CrewStation.TACTICAL);

        assertEquals(SupertonicVoices.M1.name(), tactical.voiceName());
        assertEquals(ShipPersonality.ROGUE, tactical.personality());
        assertEquals(VoiceGender.MALE, tactical.gender(), "the officer speaks of itself in its own voice's gender");
        assertEquals(new Crew.Voice(CrewStation.TACTICAL, SupertonicVoices.M1.name()), Crew.voiceOf(CrewStation.TACTICAL));
        assertEquals(Set.of(SupertonicVoices.M1.name()), Crew.officerVoices(), "kept off the radio");
        assertEquals(Crew.Voice.VEGA, Crew.voiceOf(CrewStation.VEGA), "VEGA keeps the ship's voice");
    }

    /**
     * A voice another engine named, or a personality this build dropped, can only come from a hand-edited row; the
     * line is spoken as the ship's rather than as an engine default nobody picked.
     */
    @Test
    void aVoiceOrPersonalityThisBuildLacksReadsAsVegas() {
        setCrew(true);
        ShipCrewManager.getInstance().save(SHIP, CrewStation.LOGISTICS,
                new ShipCrewManager.Assignment("EN_US_STANDARD_NOBODY", "NO_SUCH_PERSONALITY"));

        Crew.Speaker quartermaster = Crew.speaker(CrewStation.LOGISTICS);

        assertNull(quartermaster.voiceName());
        assertEquals(ShipPersonality.PROFESSIONAL, quartermaster.personality());
        assertEquals(VoiceGender.FEMALE, quartermaster.gender());
        assertEquals(Set.of(), Crew.officerVoices());
    }

    @Test
    void uncheckingCrewKeepsTheAssignments() {
        setCrew(true);
        ShipCrewManager.Assignment own =
                new ShipCrewManager.Assignment(SupertonicVoices.M2.name(), ShipPersonality.CASUAL.name());
        ShipCrewManager.getInstance().save(SHIP, CrewStation.SCIENCE, own);

        setCrew(false);
        setCrew(true);

        assertEquals(own, ShipCrewManager.getInstance().assignment(SHIP, CrewStation.SCIENCE));
    }

    /** A station back on "Same as VEGA" stores nothing, so a later change to VEGA's voice carries it too. */
    @Test
    void anOfficerSetBackToVegaStoresNothing() {
        ShipCrewManager crew = ShipCrewManager.getInstance();
        crew.save(SHIP, CrewStation.SCIENCE, new ShipCrewManager.Assignment(SupertonicVoices.M2.name(), null));

        crew.save(SHIP, CrewStation.SCIENCE, ShipCrewManager.Assignment.FOLLOWS_SHIP);

        assertTrue(crew.assignment(SHIP, CrewStation.SCIENCE).followsShip());
    }

    /** A TTS engine switch names voices differently, so every officer's own voice goes; personalities stay. */
    @Test
    void anEngineSwitchClearsOfficerVoicesAndKeepsPersonalities() {
        ShipCrewManager crew = ShipCrewManager.getInstance();
        crew.save(SHIP, CrewStation.SCIENCE, new ShipCrewManager.Assignment(SupertonicVoices.M2.name(), null));
        crew.save(SHIP, CrewStation.NAVIGATION,
                new ShipCrewManager.Assignment(SupertonicVoices.M3.name(), ShipPersonality.FRIENDLY.name()));

        crew.clearAllVoices();

        assertTrue(crew.assignment(SHIP, CrewStation.SCIENCE).followsShip());
        assertEquals(new ShipCrewManager.Assignment(null, ShipPersonality.FRIENDLY.name()),
                crew.assignment(SHIP, CrewStation.NAVIGATION));
    }

    /**
     * A subscriber's deterministic callout ({@code EventNarrator}) bypasses the VEGA speech gateway, so the router
     * names the station's voice itself: the XO's target scan in the XO's voice, VEGA's line in the ship's.
     */
    @Test
    void aStationsCalloutReachesTheMouthInTheOfficersVoice() {
        setCrew(true);
        ShipCrewManager.getInstance().save(SHIP, CrewStation.TACTICAL,
                new ShipCrewManager.Assignment(SupertonicVoices.M4.name(), null));
        List<VocalisationRequestEvent> heard = new ArrayList<>();
        Object mouth = new Object() {
            @Subscribe
            public void onRequest(VocalisationRequestEvent request) {
                heard.add(request);
                request.handle().claimForPlayback();
            }
        };
        GameEventBus.register(mouth);
        try {
            VocalisationRouter router = new VocalisationRouter();
            router.onMissionCriticalAnnouncementEvent(
                    new MissionCriticalAnnouncementEvent("wanted contact", CrewStation.TACTICAL));
            router.onAiVoxResponseEvent(new AiVoxResponseEvent("market sold", CrewStation.LOGISTICS));
            router.onMissionCriticalAnnouncementEvent(new MissionCriticalAnnouncementEvent("low oxygen"));
        } finally {
            GameEventBus.unregister(mouth);
        }

        assertEquals(SupertonicVoices.M4.name(), heard.get(0).getVoiceName());
        assertFalse(heard.get(0).canBeInterrupted(), "still mission-critical");
        assertNull(heard.get(1).getVoiceName(), "an officer with no voice of its own speaks in the ship's");
        assertNull(heard.get(2).getVoiceName(), "VEGA's callout names no voice");
        heard.forEach(request -> request.handle().complete());
    }

    /** Remarks are the crew's: ticked on an officer, they speak only while the ship's crew is on, and never VEGA. */
    @Test
    void remarksSpeakOnlyWhileTheCrewIsOn() {
        ShipCrewManager.getInstance().save(SHIP, CrewStation.SCIENCE, new ShipCrewManager.Assignment(null, null, true));

        assertFalse(Crew.remarksOn(CrewStation.SCIENCE), "crew off");
        setCrew(true);
        assertTrue(Crew.remarksOn(CrewStation.SCIENCE));
        assertFalse(Crew.remarksOn(CrewStation.TACTICAL), "not ticked");
        assertFalse(Crew.remarksOn(CrewStation.VEGA));
    }

    /** An officer that only has its remarks on still has something of its own, and an engine switch keeps it. */
    @Test
    void anOfficerWithOnlyItsRemarksOnIsKept() {
        ShipCrewManager crew = ShipCrewManager.getInstance();
        ShipCrewManager.Assignment remarksOnly = new ShipCrewManager.Assignment(null, null, true);
        crew.save(SHIP, CrewStation.LOGISTICS, remarksOnly);

        crew.clearAllVoices();

        assertEquals(remarksOnly, crew.assignment(SHIP, CrewStation.LOGISTICS));
    }

    /**
     * Copy settings to other ships: every other ship gets this ship's VEGA and crew, replacing what it had, and keeps
     * the rest of its settings. A copy, so changing a ship afterwards changes that ship alone.
     */
    @Test
    void copyingGivesTheOtherShipsThisShipsVegaAndCrew() {
        ShipCrewManager crew = ShipCrewManager.getInstance();
        ShipDao.Ship source = ShipManager.getInstance().getShipById(SHIP);
        crew.save(SHIP, CrewStation.SCIENCE,
                new ShipCrewManager.Assignment(SupertonicVoices.M1.name(), ShipPersonality.ROGUE.name(), true));
        ShipDao.Ship explorer = otherShip(SHIP + 1, SupertonicVoices.F3.name(), ShipPersonality.CASUAL.name());
        ShipDao.Ship trader = otherShip(SHIP + 2, SupertonicVoices.M5.name(), ShipPersonality.FRIENDLY.name());
        crew.save(trader.getShipId(), CrewStation.LOGISTICS,
                new ShipCrewManager.Assignment(SupertonicVoices.M2.name(), null, true));
        ShipSettingsDao.ShipSettings traderSettings = ShipSettingsManager.getInstance().getSettings(trader.getShipId());
        traderSettings.setHonkOnJump(true);
        ShipSettingsManager.getInstance().saveShipSettings(traderSettings);

        int copied = crew.copyCrew(source, true, List.of(source, explorer, trader));

        assertEquals(2, copied, "the ship it was copied from is not one of the others");
        for (ShipDao.Ship ship : List.of(explorer, trader)) {
            ShipDao.Ship stored = ShipManager.getInstance().getShipById(ship.getShipId());
            assertEquals(SupertonicVoices.F1.name(), stored.getVoice(), "VEGA's voice");
            assertEquals(ShipPersonality.PROFESSIONAL.name(), stored.getPersonality(), "VEGA's personality");
            assertTrue(crew.isCrewEnabled(ship.getShipId()));
            assertEquals(crew.assignments(SHIP), crew.assignments(ship.getShipId()), "every officer, remarks too");
        }
        assertTrue(ShipSettingsManager.getInstance().getSettings(trader.getShipId()).isHonkOnJump(),
                "the rest of a ship's settings are its own");

        crew.save(explorer.getShipId(), CrewStation.SCIENCE, ShipCrewManager.Assignment.FOLLOWS_SHIP);
        assertFalse(crew.assignment(SHIP, CrewStation.SCIENCE).followsShip(), "a copy, not a shared profile");
    }

    private static ShipDao.Ship otherShip(int shipId, String voice, String personality) {
        ShipDao.Ship ship = new ShipDao.Ship();
        ship.setShipId(shipId);
        ship.setShipName("Crew Test " + shipId);
        ship.setShipIdentifier("asp");
        ship.setCargoCapacity(0);
        ship.setCommanderName("CMDR Test");
        ship.setVoice(voice);
        ship.setPersonality(personality);
        ShipManager.getInstance().saveShip(ship);
        return ship;
    }

    @Test
    void vegaHasNoAssignmentToSave() {
        assertThrows(IllegalArgumentException.class, () -> ShipCrewManager.getInstance()
                .save(SHIP, CrewStation.VEGA, ShipCrewManager.Assignment.FOLLOWS_SHIP));
    }

    private static void setCrew(boolean on) {
        ShipSettingsDao.ShipSettings settings = ShipSettingsManager.getInstance().getSettings(SHIP);
        settings.setCrewEnabled(on);
        ShipSettingsManager.getInstance().saveShipSettings(settings);
    }
}
