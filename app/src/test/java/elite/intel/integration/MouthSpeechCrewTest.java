package elite.intel.integration;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.crew.CrewStation;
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
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * FrameShift Command's announcements are VEGA's for now (2026-12-13): the crew does not know FrameShift, so a paired
 * FrameShift speaks in the ship's own voice whatever the crew is set to.
 */
class MouthSpeechCrewTest {

    private static final int SHIP = 9403;

    private TtsProvider previousEngine;

    @AfterEach
    void restore() {
        if (previousEngine != null) SystemSession.getInstance().setTtsProvider(previousEngine);
    }

    @Test
    void frameShiftIsSpokenInVegasVoiceEvenWithAVoicedCrewOn() {
        previousEngine = SystemSession.getInstance().getTtsProvider();
        SystemSession.getInstance().setTtsProvider(TtsProvider.SUPERTONIC);
        flyShipWithCrewOn();
        ShipCrewManager.getInstance().save(SHIP, CrewStation.NAVIGATION,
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
            MouthSpeech speech = new MouthSpeech();
            speech.speak("Market alert.", null, false);
            speech.speak("Hull critical.", null, true);
        } finally {
            GameEventBus.unregister(mouth);
        }

        assertEquals(2, heard.size());
        heard.forEach(request -> assertNull(request.getVoiceName(), "the ship's own voice"));
        heard.forEach(request -> request.handle().complete());
    }

    private static void flyShipWithCrewOn() {
        ShipDao.Ship ship = new ShipDao.Ship();
        ship.setShipId(SHIP);
        ship.setShipName("FrameShift Crew Test");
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
        ShipSettingsDao.ShipSettings settings = ShipSettingsManager.getInstance().getSettings(SHIP);
        settings.setCrewEnabled(true);
        ShipSettingsManager.getInstance().saveShipSettings(settings);
    }
}
