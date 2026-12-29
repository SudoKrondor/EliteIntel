package elite.intel.announcements;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.brain.vega.VegaNarrator;
import elite.intel.ai.brain.vega.VegaRuntimeTestSupport;
import elite.intel.ai.mouth.subscribers.events.AiVoxResponseEvent;
import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.eventbus.GameEventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Which way a fixed announcement goes: as written, or through the model, and in the same voice either way.
 */
class AnnouncerTest {

    private static final String LINE = "Touchdown (announcer test)";

    private final AnnouncementManager announcements = AnnouncementManager.getInstance();
    private final List<String> heard = new CopyOnWriteArrayList<>();

    @Subscribe
    public void onSay(AiVoxResponseEvent event) {
        if (event.getText().contains(LINE)) heard.add("say " + event.station() + " " + event.getText());
    }

    @Subscribe
    public void onCritical(MissionCriticalAnnouncementEvent event) {
        if (event.getText().contains(LINE)) heard.add("critical " + event.station() + " " + event.getText());
    }

    @BeforeEach
    void listen() {
        VegaRuntimeTestSupport.clearInstalledGraph();
        GameEventBus.register(this);
    }

    @AfterEach
    void restore() {
        GameEventBus.unregister(this);
        VegaRuntimeTestSupport.clearInstalledGraph();
        announcements.setWordingVaried(false);
    }

    @Test
    void spokenAsWrittenWhileTheOptionIsOff() {
        VegaRuntimeTestSupport.installNarrator(new RewordingNarrator());

        sayAllThree();

        assertEquals(List.of("say LOGISTICS " + LINE, "critical NAVIGATION " + LINE, "announce urgent " + LINE), heard);
    }

    @Test
    void rewordedInTheSameVoiceWhileTheOptionIsOn() {
        announcements.setWordingVaried(true);
        VegaRuntimeTestSupport.installNarrator(new RewordingNarrator());

        sayAllThree();

        assertEquals(List.of("say LOGISTICS new " + LINE, "critical NAVIGATION new, critical " + LINE,
                "filler urgent new " + LINE), heard);
    }

    @Test
    void theOptionNeverSilencesALineWhenVegaIsNotRunning() {
        announcements.setWordingVaried(true);

        Announcer.critical(CrewStation.NAVIGATION, LINE);

        assertEquals(List.of("critical NAVIGATION " + LINE), heard);
    }

    @Test
    void aSetFormatGivesWayToAFreshCueWhileTheOptionIsOn() {
        assertEquals("Use this format.", Announcer.wordingOf("Use this format."));

        announcements.setWordingVaried(true);

        assertFalse(Announcer.wordingOf("Use this format.").contains("Use this format."));
        assertFalse(Announcer.wordingOf("Use this format.").isBlank());
    }

    private static void sayAllThree() {
        Announcer.say(CrewStation.LOGISTICS, LINE);
        Announcer.critical(CrewStation.NAVIGATION, LINE);
        Announcer.announce(CrewStation.SCIENCE, LINE, true);
    }

    private final class RewordingNarrator implements VegaNarrator {
        @Override
        public void filler(String text, boolean urgent) {
            heard.add("filler " + (urgent ? "urgent " : "") + text);
        }

        @Override
        public void narrate(String data, String instructions) {
            fail("a finished line is never narrated as data");
        }

        @Override
        public void announce(String phrase, boolean urgent) {
            heard.add("announce " + (urgent ? "urgent " : "") + phrase);
        }

        @Override
        public void rephrase(String phrase, List<String> names, boolean critical, Consumer<String> voice) {
            voice.accept((critical ? "new, critical " : "new ") + phrase);
        }
    }
}
