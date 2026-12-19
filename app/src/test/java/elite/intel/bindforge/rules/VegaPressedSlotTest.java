package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser;
import elite.intel.bindforge.io.KeyBindingsParser.BindingSlots;
import elite.intel.bindforge.io.KeyBindingsParser.KeyBinding;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which slot VEGA presses, and whether VEGA can drive the game with a file ({@link VegaControlsReadiness}) - Frontier's
 * stock keyboard preset puts UI navigation on W/A/S/D, which also pan the galaxy map, and the arrows in the Secondary
 * slots (Krondor, 2026-12-03).
 */
class VegaPressedSlotTest {

    private static final Set<String> VEGA = Set.of("UI_Up", "UI_Select");
    private static final VegaControls VEGA_CONTROLS = new VegaControls(VEGA, Set.of());
    private static final Set<String> FIRE_TRIGGERS = Set.of("PrimaryFire", "SecondaryFire");

    /** The stock keyboard preset's shape: UI_Up on W, Up Arrow second; the galaxy map pans forward on W. */
    private static Map<String, BindingSlots> stockLike() {
        Map<String, BindingSlots> slots = new HashMap<>();
        slots.put("UI_Up", new BindingSlots(key("Key_W"), key("Key_UpArrow")));
        slots.put("CamTranslateForward", new BindingSlots(key("Key_W"), null));
        slots.put("UI_Select", new BindingSlots(key("Key_Space"), null));
        return slots;
    }

    @Test
    void theCleanSecondaryIsPressedWhenThePrimaryPansTheMap() {
        Map<String, KeyBinding> pressed = BindingConflictScanner.pressedBindings(stockLike());

        assertEquals("Key_UpArrow", pressed.get("UI_Up").key);
        assertEquals("Key_W", pressed.get("CamTranslateForward").key);
        assertEquals("Key_Space", pressed.get("UI_Select").key);
    }

    @Test
    void aClashOnASlotVegaDoesNotPressIsNotBlocking() {
        assertTrue(BindingConflictScanner.blockingOnPressed(stockLike(), VEGA).isEmpty());
        assertTrue(VegaControlsReadiness.of(stockLike(), VEGA_CONTROLS).ready());
    }

    @Test
    void thePrimaryStaysWhenBothSlotsClash() {
        Map<String, BindingSlots> slots = stockLike();
        slots.put("CamTranslateBackward", new BindingSlots(key("Key_UpArrow"), null));

        assertEquals("Key_W", BindingConflictScanner.pressedBindings(slots).get("UI_Up").key);
        assertEquals(Set.of("UI_Up"), BindingConflictScanner.blockedRequired(slots, VEGA));
        assertFalse(VegaControlsReadiness.of(slots, VEGA_CONTROLS).ready());
    }

    @Test
    void aBlockedPrimaryWithNoSecondaryIsNotReady() {
        Map<String, BindingSlots> slots = stockLike();
        slots.put("UI_Up", new BindingSlots(key("Key_W"), null));

        VegaControlsReadiness readiness = VegaControlsReadiness.of(slots, VEGA_CONTROLS);

        assertFalse(readiness.ready());
        assertEquals(1, readiness.blocking().size());
        assertTrue(readiness.missing().isEmpty());
    }

    @Test
    void anUnboundControlVegaPressesIsMissing() {
        Map<String, BindingSlots> slots = stockLike();
        slots.remove("UI_Select");

        VegaControlsReadiness readiness = VegaControlsReadiness.of(slots, VEGA_CONTROLS);

        assertEquals(List.of("UI_Select"), readiness.missing());
        assertFalse(readiness.ready());
    }

    /**
     * The fire triggers only honk: with neither on a key VEGA still starts, and the honk says it has no key (Krondor,
     * 2026-12-19). Auto-assign still fills them - {@link VegaControls#essential()} leaves them only out of the
     * judgement.
     */
    @Test
    void unboundFireTriggersDoNotHoldVegaBack() {
        VegaControls withFire = new VegaControls(Set.of("UI_Up", "UI_Select", "PrimaryFire", "SecondaryFire"),
                FIRE_TRIGGERS);

        VegaControlsReadiness readiness = VegaControlsReadiness.of(stockLike(), withFire);

        assertTrue(readiness.ready());
        assertTrue(readiness.missing().isEmpty());
        assertEquals(Set.of("UI_Up", "UI_Select"), withFire.essential());
    }

    @Test
    void anEssentialControlStillHoldsWhenTheFireTriggersAreUnbound() {
        Map<String, BindingSlots> slots = stockLike();
        slots.remove("UI_Select");

        VegaControlsReadiness readiness = VegaControlsReadiness.of(slots,
                new VegaControls(Set.of("UI_Select", "PrimaryFire"), Set.of("PrimaryFire")));

        assertEquals(List.of("UI_Select"), readiness.missing());
    }

    /**
     * A fire trigger that is not optional - one a custom command presses ({@code BindingsMonitor.vegaControls}) - holds
     * VEGA back without a key like any other control, rather than being let off as "only for the honk" (Krondor,
     * 2026-12-19).
     */
    @Test
    void aFireTriggerThatIsNotOptionalIsMissing() {
        VegaControls withFire = new VegaControls(Set.of("UI_Up", "UI_Select", "PrimaryFire", "SecondaryFire"),
                Set.of("PrimaryFire"));

        VegaControlsReadiness readiness = VegaControlsReadiness.of(stockLike(), withFire);

        assertEquals(List.of("SecondaryFire"), readiness.missing());
        assertFalse(readiness.ready());
    }

    @Test
    void noFileIsNeverReady() {
        assertFalse(VegaControlsReadiness.UNREADABLE.ready());
    }

    /**
     * HoloMe, the commander creator, takes the whole interface: its keys clash with no ship, SRV, on-foot or map control
     * (Krondor, 2026-12-03). Interface Mode included, though the game's matrix says YES there.
     */
    @Test
    void holoMeControlsClashOnlyWithEachOther() {
        assertTrue(BindingConflictRules.isSafeOverlap("CommanderCreator_Undo", "LandingGearToggle"));
        assertTrue(BindingConflictRules.isSafeOverlap("CommanderCreator_Rotation_MouseToggle", "GalaxyMapOpen"));
        assertTrue(BindingConflictRules.isSafeOverlap("CommanderCreator_Redo", "HumanoidJumpButton"));
        // Not even against Interface Mode, whatever the game's rebind check says (Krondor, 2026-12-03).
        assertTrue(BindingConflictRules.isSafeOverlap("CommanderCreator_Undo", "UI_Left"));
        assertFalse(BindingConflictRules.isSafeOverlap("CommanderCreator_Undo", "CommanderCreator_Redo"));
        Map<String, BindingSlots> slots = Map.of(
                "CommanderCreator_Redo", new BindingSlots(key("Key_L"), null),
                "LandingGearToggle", new BindingSlots(key("Key_L"), null));
        assertTrue(BindingConflictScanner.scanSlots(slots).isEmpty());
    }

    /** The Bind Editor does not flag W on UI Panel Up while VEGA presses the clean Up Arrow (Krondor, 2026-12-03). */
    @Test
    void theBindEditorDropsABlockingClashVegaStepsAround() {
        List<BindingConflictScanner.Conflict> all = BindingConflictScanner.scanSlots(stockLike());
        assertEquals(1, all.size());

        assertTrue(BindingConflictScanner.withoutAvoidedBlocking(all, stockLike(), VEGA).isEmpty());

        Map<String, BindingSlots> noArrow = stockLike();
        noArrow.put("UI_Up", new BindingSlots(key("Key_W"), null));
        assertEquals(1, BindingConflictScanner.withoutAvoidedBlocking(
                BindingConflictScanner.scanSlots(noArrow), noArrow, VEGA).size());
    }

    /**
     * On foot is off while the galaxy map or Holo-Me is up, so no on-foot control clashes with one of theirs (Krondor,
     * 2026-12-03) - pinned across the whole control name table.
     */
    @Test
    void noOnFootControlClashesWithTheGalaxyMapOrHoloMe() throws Exception {
        java.util.List<String> onFoot = new java.util.ArrayList<>();
        java.util.List<String> screens = new java.util.ArrayList<>();
        java.util.Properties names = new java.util.Properties();
        try (var in = getClass().getResourceAsStream("/bindings/ed_control_names.properties")) {
            names.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        }
        for (String id : names.stringPropertyNames()) {
            String where = names.getProperty(id);
            if (where.startsWith("ON_FOOT|")) onFoot.add(id);
            if (where.startsWith("GENERAL|Galaxy Map|") || where.startsWith("GENERAL|Holo-Me|")) screens.add(id);
        }
        assertFalse(onFoot.isEmpty());
        assertFalse(screens.isEmpty());
        for (String screen : screens) {
            for (String foot : onFoot) {
                assertTrue(BindingConflictRules.isSafeOverlap(screen, foot), screen + " <> " + foot);
            }
        }
    }

    private static KeyBinding key(String key) {
        return KeyBindingsParser.getInstance().new KeyBinding(key, new String[0], false);
    }

    /**
     * Screens of their own clash only inside themselves, and Reload / Toggle Tool Mode is one key that does whichever
     * the hand holds - the pairs Krondor flagged on a fresh KeyboardMouseOnly file (2026-12-03).
     */
    @Test
    void ownScreensAndContextKeysAreNotConflicts() {
        assertTrue(BindingConflictRules.isSafeOverlap("HumanoidReloadButton", "HumanoidToggleToolModeButton"));
        assertTrue(BindingConflictRules.isSafeOverlap("FStopDec", "IncreaseSystemsPower"));
        assertTrue(BindingConflictRules.isSafeOverlap("StoreCamZoomOut", "CyclePreviousPage"));
        assertTrue(BindingConflictRules.isSafeOverlap("MultiCrewPrimaryFire", "PrimaryFire"));
        assertTrue(BindingConflictRules.isSafeOverlap("ExplorationSAAChangeScannedAreaViewToggle", "HeadLookToggle"));
        assertTrue(BindingConflictRules.isSafeOverlap("CommanderCreator_Rotation_MouseToggle", "UI_Back"));
        // Inside one screen, two controls on one key do clash.
        assertFalse(BindingConflictRules.isSafeOverlap("FStopDec", "FStopInc"));
        // E acts on what is in front of the commander (2026-12-04).
        assertTrue(BindingConflictRules.isSafeOverlap("HumanoidPrimaryInteractButton", "HumanoidToggleMissionHelpPanelButton"));
        // The real ones Frontier's KeyboardMouseOnly ships stay (Krondor confirmed them in the game, 2026-12-04).
        assertFalse(BindingConflictRules.isSafeOverlap("CycleNextSubsystem", "TriggerColonisationModule"));
        assertFalse(BindingConflictRules.isSafeOverlap("BuggyRollLeftButton", "SteerLeftButton"));
        assertFalse(BindingConflictRules.isSafeOverlap("BuggySecondaryFireButton", "SelectTarget_Buggy"));
    }

    /**
     * Controls Frontier's file carries but the game's controls screen does not show - Pulse Scan, the suit modules,
     * Suit Ability, Focus Distance - clash with nothing: the commander cannot see or change them (2026-12-04).
     */
    @Test
    void controlsOffTheGamesScreenClashWithNothing() {
        assertTrue(BindingConflictRules.isSafeOverlap("HumanoidPulseScanButton", "HumanoidEmoteSlot1"));
        assertTrue(BindingConflictRules.isSafeOverlap("HumanoidActivateSuitAbilityButton", "HumanoidToggleFlashlightButton"));
        assertTrue(BindingConflictRules.isSafeOverlap("HumanoidToggleWeaponBoosterModuleButton", "HumanoidHealthPack"));
        assertTrue(BindingConflictRules.isSafeOverlap("FocusDistanceInc", "FreeCamZoomIn"));
    }
}
