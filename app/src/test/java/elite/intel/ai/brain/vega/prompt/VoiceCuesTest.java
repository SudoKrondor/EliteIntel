package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Where a laugh is offered: answering a commander who jokes, and the laughing side of a mocking event line. Nowhere
 * else, or VEGA laughs at her own quips.
 */
class VoiceCuesTest {

    private static final int SHIP_ID = 9002;

    private final VegaSystemPrompt prompt = new VegaSystemPrompt();
    private TtsProvider previousProvider;

    @BeforeEach
    void flyAShipWithAVoiceThatCanLaugh() {
        previousProvider = SystemSession.getInstance().getTtsProvider();
        SystemSession.getInstance().setTtsProvider(TtsProvider.SUPERTONIC);
        fly(ShipPersonality.CASUAL);
    }

    @AfterEach
    void restore() {
        ShipLoadoutManager.getInstance().clear();
        SystemSession.getInstance().setTtsProvider(previousProvider);
    }

    @Test
    void theLaughingSideOfTheFlipInvitesALaughThatOpensTheLine() {
        assertEquals("Gloat. You may open it with one <laugh>, untranslated.", VoiceCues.coinFlipped("Gloat.", true));
    }

    @Test
    void theDrySideOfTheFlipNeverMentionsTheLaugh() {
        assertEquals("Gloat.", VoiceCues.coinFlipped("Gloat.", false));
    }

    @Test
    void aReplyToTheCommanderMayLaughAtTheCommandersJoke() {
        assertTrue(prompt.staticRules(ThoughtSource.COMMANDER).contains(VoiceCues.RULE));
        assertTrue(prompt.staticRules(ThoughtSource.COMMANDER).contains(VoiceCues.CHAT_CUE));
    }

    @Test
    void narrationsAndRewordedAnnouncementsAreNotOfferedALaugh() {
        assertFalse(prompt.staticRules(ThoughtSource.EVENT).contains("<laugh>"));
        assertFalse(prompt.narrationRulesTo("RayRay").contains("<laugh>"));
        assertFalse(prompt.rephraseRules().contains("<laugh>"));
    }

    @Test
    void aPersonalityThatDoesNotLaughIsNotOfferedOne() {
        fly(ShipPersonality.PROFESSIONAL);
        assertFalse(prompt.staticRules(ThoughtSource.COMMANDER).contains("<laugh>"));
    }

    @Test
    void aVoiceThatCannotLaughIsNotOfferedOne() {
        SystemSession session = SystemSession.getInstance();
        String previousKey = session.getTtsApiKey();
        try {
            session.setTtsApiKey("test-key"); // Google without a key falls back to Supertonic
            session.setTtsProvider(TtsProvider.GOOGLE);
            assertFalse(prompt.staticRules(ThoughtSource.COMMANDER).contains("<laugh>"));
        } finally {
            session.setTtsApiKey(previousKey);
        }
    }

    private static void fly(ShipPersonality personality) {
        ShipDao.Ship ship = new ShipDao.Ship();
        ship.setShipId(SHIP_ID);
        ship.setShipName("Voice Cue Test Ship");
        ship.setShipIdentifier("cobramkiii");
        ship.setCargoCapacity(0);
        ship.setVoice(SupertonicVoices.BELLA.name());
        ship.setPersonality(personality.name());
        ship.setCommanderName("CMDR Test");
        ShipManager.getInstance().saveShip(ship);

        ShipLoadOutDto loadout = new ShipLoadOutDto();
        loadout.setShipId(SHIP_ID);
        ShipLoadoutManager.getInstance().clear();
        ShipLoadoutManager.getInstance().save(loadout);
    }
}
