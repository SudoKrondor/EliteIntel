package elite.intel.crew;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.brain.commons.PromptFactory;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.brain.vega.prompt.VegaSystemPrompt;
import elite.intel.ai.mouth.TtsProvider;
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

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the LLM is told about who is speaking. A station's persona reaches only the prompts that phrase its lines -
 * narration and query analysis - and only while the crew is on. The commander prompt is VEGA's always: VEGA holds
 * the conversation, crew or no crew. With the crew off, a station's prompts are VEGA's to the byte, so a commander
 * who never ticks Crew gets the prompts they had before it existed.
 */
class CrewPromptTest {

    private static final int SHIP = 9402;

    private final VegaSystemPrompt prompt = new VegaSystemPrompt();
    private TtsProvider previousEngine;

    @BeforeEach
    void flyAShip() {
        SystemSession session = SystemSession.getInstance();
        previousEngine = session.getTtsProvider();
        session.setTtsProvider(TtsProvider.SUPERTONIC);

        ShipDao.Ship ship = new ShipDao.Ship();
        ship.setShipId(SHIP);
        ship.setShipName("Crew Prompt Test");
        ship.setShipIdentifier("cobramkiii");
        ship.setCargoCapacity(0);
        ship.setCommanderName("CMDR Test");
        ship.setVoice(SupertonicVoices.F2.name());
        ship.setPersonality(ShipPersonality.PROFESSIONAL.name());
        ShipManager.getInstance().saveShip(ship);

        ShipLoadOutDto loadout = new ShipLoadOutDto();
        loadout.setShipId(SHIP);
        ShipLoadoutManager.getInstance().clear();
        ShipLoadoutManager.getInstance().save(loadout);

        ShipCrewManager.getInstance().save(SHIP, CrewStation.SCIENCE,
                new ShipCrewManager.Assignment(SupertonicVoices.M1.name(), ShipPersonality.ROGUE.name()));
        setCrew(false);
    }

    @AfterEach
    void restore() {
        setCrew(false);
        SystemSession.getInstance().setTtsProvider(previousEngine);
    }

    @Test
    void withTheCrewOffAStationsPromptsAreVegas() {
        String vegaNarration = prompt.staticRules(ThoughtSource.EVENT);
        String vegaAnalysis = PromptFactory.getInstance().generateAnalysisPrompt();

        assertEquals(vegaNarration, SpeakingStation.get(CrewStation.SCIENCE,
                () -> prompt.staticRules(ThoughtSource.EVENT)));
        assertEquals(vegaAnalysis, SpeakingStation.get(CrewStation.SCIENCE,
                () -> PromptFactory.getInstance().generateAnalysisPrompt()));
    }

    @Test
    void withTheCrewOnAStationNarratesAsItsOfficer() {
        setCrew(true);

        String science = SpeakingStation.get(CrewStation.SCIENCE, () -> prompt.staticRules(ThoughtSource.EVENT));
        String analysis = SpeakingStation.get(CrewStation.SCIENCE,
                () -> PromptFactory.getInstance().generateAnalysisPrompt());

        for (String rendered : new String[]{science, analysis}) {
            assertTrue(rendered.contains("the science officer"), rendered);
            assertTrue(rendered.contains("You are not Vega."), rendered);
            assertTrue(rendered.contains(ShipPersonality.ROGUE.getPersonalityClause()), "its own personality");
            assertFalse(rendered.contains(ShipPersonality.PROFESSIONAL.getPersonalityClause()), "not VEGA's");
        }
    }

    @Test
    void theCommanderPromptIsVegasEvenAsAStation() {
        String vega = prompt.staticRules(ThoughtSource.COMMANDER);
        setCrew(true);

        assertEquals(vega, SpeakingStation.get(CrewStation.SCIENCE, () -> prompt.staticRules(ThoughtSource.COMMANDER)));
    }

    private static void setCrew(boolean on) {
        ShipSettingsDao.ShipSettings settings = ShipSettingsManager.getInstance().getSettings(SHIP);
        settings.setCrewEnabled(on);
        ShipSettingsManager.getInstance().saveShipSettings(settings);
    }
}
