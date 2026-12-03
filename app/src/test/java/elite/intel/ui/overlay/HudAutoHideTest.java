package elite.intel.ui.overlay;

import elite.intel.session.window.GameWindowFocus;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.StatusFlags.GuiFocus;
import elite.intel.session.window.GameWindowFocus.State;
import elite.intel.ui.overlay.HudAutoHide.Rules;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static elite.intel.ui.overlay.HudAutoHide.shouldHide;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class HudAutoHideTest {

    private static final Rules ALL = new Rules(true, true, true);
    private static final Rules MAP = new Rules(true, false, false);
    private static final Rules SERVICES = new Rules(false, true, false);
    private static final Rules UNFOCUSED = new Rules(false, false, true);

    @Test
    void withNoRuleOnNothingHidesAndTheWindowIsNeverAsked() {
        for (GuiFocus screen : GuiFocus.values()) {
            assertFalse(shouldHide(Rules.NONE, screen, true, () -> fail("window asked with its rule off")), screen.name());
        }
    }

    @Test
    void theMapRuleCoversGalaxyMapSystemMapAndOrreryOnly() {
        assertTrue(shouldHide(MAP, GuiFocus.GALAXY_MAP, false, () -> State.GAME));
        assertTrue(shouldHide(MAP, GuiFocus.SYSTEM_MAP, false, () -> State.GAME));
        assertTrue(shouldHide(MAP, GuiFocus.ORRERY, false, () -> State.GAME));
        for (GuiFocus other : List.of(GuiFocus.NO_FOCUS, GuiFocus.STATION_SERVICES, GuiFocus.FSS_MODE,
                GuiFocus.CODEX, GuiFocus.INTERNAL_PANEL, GuiFocus.UNKNOWN)) {
            assertFalse(shouldHide(MAP, other, false, () -> State.GAME), other.name());
        }
    }

    @Test
    void onFootTheGalaxyMapIsKnownOnlyByItsMusic() {
        assertTrue(shouldHide(MAP, GuiFocus.NO_FOCUS, true, () -> State.GAME));
        assertFalse(shouldHide(SERVICES, GuiFocus.NO_FOCUS, true, () -> State.GAME));
    }

    @Test
    void theStationServicesRuleCoversStationServicesOnly() {
        assertTrue(shouldHide(SERVICES, GuiFocus.STATION_SERVICES, false, () -> State.GAME));
        assertFalse(shouldHide(SERVICES, GuiFocus.GALAXY_MAP, false, () -> State.GAME));
    }

    @Test
    void theFocusRuleHidesOnlyWhenAnotherWindowIsKnownToHaveIt() {
        assertTrue(shouldHide(UNFOCUSED, GuiFocus.NO_FOCUS, false, () -> State.ELSEWHERE));
        assertFalse(shouldHide(UNFOCUSED, GuiFocus.NO_FOCUS, false, () -> State.GAME));
        assertFalse(shouldHide(UNFOCUSED, GuiFocus.NO_FOCUS, false, () -> State.UNKNOWN),
                "a platform that cannot tell must never leave the HUD hidden for good");
    }

    @Test
    void aScreenRuleDecidesWithoutAskingTheWindow() {
        assertTrue(shouldHide(ALL, GuiFocus.GALAXY_MAP, false, () -> fail("window asked needlessly")));
    }

    @Test
    void theOverlayIsToldOnlyOnAChange() {
        List<Boolean> sent = new ArrayList<>();
        AtomicReference<State> window = new AtomicReference<>(State.GAME);
        HudAutoHide autoHide = new HudAutoHide(sent::add, () -> UNFOCUSED, () -> GuiFocus.NO_FOCUS,
                () -> false, focus(window));

        autoHide.evaluate();
        assertEquals(List.of(), sent, "a fresh overlay is already shown");
        window.set(State.ELSEWHERE);
        autoHide.reloadRules();
        autoHide.evaluate();
        assertEquals(List.of(true), sent);
        window.set(State.GAME);
        autoHide.evaluate();
        autoHide.evaluate();
        assertEquals(List.of(true, false), sent);
    }

    @Test
    void aStatusEventActsAtOnce() {
        List<Boolean> sent = new ArrayList<>();
        HudAutoHide autoHide = new HudAutoHide(sent::add, () -> MAP, () -> GuiFocus.NO_FOCUS,
                () -> false, focus(new AtomicReference<>(State.GAME)));
        autoHide.reloadRules();

        autoHide.onStatus(status(GuiFocus.GALAXY_MAP));
        autoHide.onStatus(status(GuiFocus.NO_FOCUS));
        assertEquals(List.of(true, false), sent);
    }

    @Test
    void turningARuleOffBringsTheHudBack() {
        List<Boolean> sent = new ArrayList<>();
        AtomicBoolean mapRule = new AtomicBoolean(true);
        HudAutoHide autoHide = new HudAutoHide(sent::add, () -> new Rules(mapRule.get(), false, false),
                () -> GuiFocus.SYSTEM_MAP, () -> false, focus(new AtomicReference<>(State.GAME)));
        autoHide.reloadRules();
        autoHide.onStatus(status(GuiFocus.SYSTEM_MAP));

        mapRule.set(false);
        autoHide.reloadRules();
        assertEquals(List.of(true, false), sent);
    }

    @Test
    void unreadableSettingsShowTheHud() {
        List<Boolean> sent = new ArrayList<>();
        HudAutoHide autoHide = new HudAutoHide(sent::add, () -> {
            throw new IllegalStateException("no database");
        }, () -> GuiFocus.GALAXY_MAP, () -> false, focus(new AtomicReference<>(State.ELSEWHERE)));
        autoHide.reloadRules();
        assertEquals(List.of(), sent);
    }

    private static GameEvents.StatusEvent status(GuiFocus screen) {
        GameEvents.StatusEvent event = new GameEvents.StatusEvent();
        event.setGuiFocus(screen.getValue());
        return event;
    }

    private static GameWindowFocus focus(AtomicReference<State> state) {
        return new GameWindowFocus() {
            @Override
            public State current() {
                return state.get();
            }

            @Override
            public void close() {
            }
        };
    }
}
