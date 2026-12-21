package elite.intel.gameapi;

import com.google.common.eventbus.Subscribe;
import com.google.gson.JsonParser;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.gameapi.journal.events.FSSDiscoveryScanEvent;
import elite.intel.session.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The honk refuses a trigger VEGA cannot press - no keyboard key, or one that clashes - before it presses anything: not
 * the switch to analysis mode, not the fire group, not the trigger (Krondor, 2026-12-19). The bus is synchronous, so
 * whatever the honk would press is recorded by the time it returns.
 */
class DiscoveryScannerTest {

    private final Recorder recorder = new Recorder();

    @BeforeEach
    void listen() {
        GameControllerBus.register(recorder);
    }

    @AfterEach
    void stopListening() {
        GameControllerBus.unregister(recorder);
    }

    @ParameterizedTest
    @EnumSource(value = KeyAccess.class, names = {"NO_KEY", "CLASHES"})
    void aTriggerVegaCannotPressHonksNothing(KeyAccess refused) {
        assertEquals(refused, DiscoveryScanner.honk(settings(1), control -> refused));
        assertEquals(refused, DiscoveryScanner.honk(settings(2), control -> refused));

        assertTrue(recorder.published.isEmpty(), () -> "pressed " + recorder.published);
    }

    /** The trigger the ship's setting names is the one judged: 1 Primary Fire, 2 Secondary Fire. */
    @Test
    void theShipsTriggerIsTheOneJudged() {
        List<String> asked = new ArrayList<>();

        DiscoveryScanner.honk(settings(1), control -> {
            asked.add(control);
            return KeyAccess.NO_KEY;
        });
        DiscoveryScanner.honk(settings(2), control -> {
            asked.add(control);
            return KeyAccess.CLASHES;
        });

        assertEquals(List.of("PrimaryFire", "SecondaryFire"), asked);
    }

    /**
     * A trigger VEGA can press is held until the scan registers, between a switch to analysis mode and back - here the
     * scan registers the moment the trigger goes down, so the test does not wait out the safety cap. The ship is already
     * in the settings' fire group, so no cycling either.
     */
    @Test
    void aPressableTriggerIsHeldUntilTheScanRegisters() {
        GameEvents.StatusEvent saved = Status.getInstance().getStatus();
        long savedFlags = saved.getFlags();
        int savedFireGroup = saved.getFireGroup();
        ScanOnTriggerDown scanner = new ScanOnTriggerDown();
        GameControllerBus.register(scanner);
        try {
            setStatus(0L, FireGroups.fireGroupInSettings(settings(2)));

            assertEquals(KeyAccess.PRESSABLE, DiscoveryScanner.honk(settings(2), control -> KeyAccess.PRESSABLE));

            assertEquals(List.of("BINDING_TAP PlayerHUDModeToggle", "BINDING_DOWN SecondaryFire",
                    "BINDING_UP SecondaryFire", "BINDING_TAP PlayerHUDModeToggle"), recorder.steps());
        } finally {
            GameControllerBus.unregister(scanner);
            setStatus(savedFlags, savedFireGroup);
        }
    }

    private static void setStatus(long flags, int fireGroup) {
        GameEvents.StatusEvent status = Status.getInstance().getStatus();
        status.setFlags(flags);
        status.setFireGroup(fireGroup);
        Status.getInstance().setStatus(status);
    }

    private static ShipSettingsDao.ShipSettings settings(int honkTrigger) {
        ShipSettingsDao.ShipSettings settings = new ShipSettingsDao.ShipSettings();
        settings.setHonkTrigger(honkTrigger);
        settings.setHonkFireGroup("A");
        return settings;
    }

    /** Everything published on the controller bus. Public, so Guava can call it. */
    public static final class Recorder {
        final List<Object> published = new ArrayList<>();

        @Subscribe
        public void on(Object event) {
            published.add(event);
        }

        /** Each input step published, as its type and binding. */
        List<String> steps() {
            return published.stream()
                    .filter(GameInputSequenceEvent.class::isInstance)
                    .flatMap(event -> ((GameInputSequenceEvent) event).getSteps().stream())
                    .map(step -> step.getType() + " " + step.getBindingId())
                    .toList();
        }
    }

    /** Reports the discovery scan as the game would, the moment a fire trigger goes down. Public, so Guava can call it. */
    public static final class ScanOnTriggerDown {
        @Subscribe
        public void on(GameInputSequenceEvent event) {
            if (event.getSteps().stream().anyMatch(step -> step.getType() == GameInputStep.Type.BINDING_DOWN)) {
                GameEventBus.publish(new FSSDiscoveryScanEvent(JsonParser.parseString("""
                        {"timestamp": "2026-12-19T12:00:00Z", "event": "FSSDiscoveryScan", "Progress": 1.0,
                         "BodyCount": 3, "NonBodyCount": 0, "SystemName": "Test", "SystemAddress": 1}""")
                        .getAsJsonObject()));
            }
        }
    }
}
