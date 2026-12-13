package elite.intel.crew;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.VoiceGender;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.managers.ShipCrewManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.managers.ShipSettingsManager;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
            assertNull(Crew.voiceOf(station), "no voice named: the ship's own voice speaks");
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
        assertEquals(SupertonicVoices.M1.name(), Crew.voiceOf(CrewStation.TACTICAL));
        assertEquals(Set.of(SupertonicVoices.M1.name()), Crew.officerVoices(), "kept off the radio");
        assertNull(Crew.voiceOf(CrewStation.VEGA), "VEGA keeps the ship's voice");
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
