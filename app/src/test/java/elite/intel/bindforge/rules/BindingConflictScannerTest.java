package elite.intel.bindforge.rules;

import elite.intel.bindforge.io.KeyBindingsParser.BindingSlotType;
import elite.intel.bindforge.rules.BindingConflictScanner.CandidateConflict;
import elite.intel.bindforge.rules.BindingConflictScanner.Conflict;
import elite.intel.bindforge.rules.BindingConflictScanner.Recommendation;
import elite.intel.bindforge.rules.BindingConflictScanner.SlotRef;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Encodes Elite's EXACT-chord matching: a binding fires only when its precise key-set is held, so
 * two bindings conflict only when their chords are identical (same context). Bare and modified
 * variants of a key coexist and never conflict.
 */
class BindingConflictScannerTest {

    @SuppressWarnings("unchecked")
    private static Map<String, Set<String>> bindings(Object... pairs) {
        Map<String, Set<String>> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            m.put((String) pairs[i], (Set<String>) pairs[i + 1]);
        }
        return m;
    }

    @Test
    void bareKeyAndModifiedChordOnSameKeyDoNotConflict() {
        // The corrected model: bare Key_Y and Ctrl+Shift+Alt+Y are distinct chords, both fire.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HeadLookReset", Set.of("Key_Y"),
                "GalaxyMapOpen", Set.of("Key_LeftControl", "Key_LeftShift", "Key_LeftAlt", "Key_Y")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void subsetModifiersDoNotConflict() {
        // Ctrl+Y vs Ctrl+Shift+Y: different exact chords, no conflict.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ActionOne", Set.of("Key_LeftControl", "Key_Y"),
                "ActionTwo", Set.of("Key_LeftControl", "Key_LeftShift", "Key_Y")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void identicalChordInSameContextConflicts() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ActionOne", Set.of("Key_LeftControl", "Key_Y"),
                "ActionTwo", Set.of("Key_LeftControl", "Key_Y")));

        assertEquals(1, conflicts.size());
        Conflict c = conflicts.get(0);
        assertEquals("ActionOne", c.actionA()); // ordered A < B
        assertEquals("ActionTwo", c.actionB());
        assertNotNull(c.description());
    }

    @Test
    void slotOrderDoesNotMatterChordIsAKeySet() {
        // Same two keys, primary/modifier roles swapped -> identical chord -> conflict.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ActionOne", Set.of("Key_Y", "Key_LeftControl"),
                "ActionTwo", Set.of("Key_LeftControl", "Key_Y")));

        assertEquals(1, conflicts.size());
    }

    @Test
    void identicalChordInDifferentVehicleStatesNeverConflicts() {
        // Same chord, but one is the SRV (_Buggy) variant: mutually exclusive context.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ToggleCargoScoop", Set.of("Key_Y"),
                "ToggleCargoScoop_Buggy", Set.of("Key_Y")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void identicalChordInACameraSubModeNotFlaggedAgainstShip() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "FreeCamZoomIn", Set.of("Key_Y"),
                "GalaxyMapOpen", Set.of("Key_Y")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void enteringTheFssIsAShipControlThatClashes() {
        // FP-3, confirmed in the game: Enter FSS Mode sits under Mode Switches and is pressed in normal flight, so
        // on the hardpoints' key one press opens the scanner and deploys the hardpoints. The FSS prefix it carries
        // used to clear it as a scanner-screen control.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ExplorationFSSEnter", Set.of("Key_U"),
                "DeployHardpointToggle", Set.of("Key_U")));

        assertEquals(1, conflicts.size(), conflicts.toString());
        assertEquals("DeployHardpointToggle", conflicts.getFirst().actionA());
        assertEquals("ExplorationFSSEnter", conflicts.getFirst().actionB());
    }

    @Test
    void scannerScreenControlsStillDoNotConflictWithMostShipActions() {
        // Inside the FSS or the Detailed Surface Scanner nothing else fires, so their own controls - the DSS's
        // third-person camera included, which drops the Exploration prefix - stay clear of the ship's, except the
        // two groups the game itself complains about. Two controls of one scanner on one key do clash - that screen
        // reads both (Krondor, 2026-12-03) - so the third-person camera has a key of its own here.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ExplorationFSSDiscoveryScan", Set.of("Key_U"),
                "ExplorationSAANextGenus", Set.of("Key_U"),
                "SAAThirdPersonYawLeftButton", Set.of("Key_V"),
                "ToggleCargoScoop", Set.of("Key_U")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    /**
     * The game's rebind check complains about the Detailed Surface Scanner against Weapons and Mode Switches, but the
     * scanner is a screen of its own and nothing outside it fires while it is up (Krondor, 2026-12-03).
     */
    @Test
    void theSurfaceScannerClashesWithNothingOutsideIt() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ExplorationSAANextGenus", Set.of("Key_U"),
                "DeployHardpointToggle", Set.of("Key_U"),
                "SAAThirdPersonYawLeftButton", Set.of("Key_I"),
                "FocusLeftPanel", Set.of("Key_I")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void theGamesMatrixDoesNotReachAModifierShadow() {
        // Mode Switches and the Detailed Surface Scanner warn on the identical key, not on a chord over a bare modifier.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "FocusLeftPanel", Set.of("Key_LeftShift"),
                "SAAThirdPersonFovInButton", Set.of("Key_LeftShift", "Key_F3")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void uiNavigationNeverConflictsWithShipAction() {
        // The panel that has focus is reading that key, so the ship binding on it does not also fire.
        // CycleNextSubsystem (ship) vs UI_Right (interface) is safe.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CycleNextSubsystem", Set.of("Key_RightArrow"),
                "UI_Right", Set.of("Key_RightArrow")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void twoUiActionsOnTheSameChordStillConflict() {
        // UI is a context, not a blanket sub-state: two panel actions on one chord do collide.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Up", Set.of("Key_W"),
                "UI_Down", Set.of("Key_W")));

        assertEquals(1, conflicts.size());
    }

    // --- map camera vs UI navigation: the one overlay where two families are live at once ---

    @Test
    void mapPanKeysConflictWithUiNavigationOnTheSameChord() {
        // Reported in the field: W/A/S/D bound to both map movement and panel navigation, so the
        // galaxy map would not pan. While the map is open both families fire off the same chord.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_W"),
                "UI_Up", Set.of("Key_W")));

        assertEquals(1, conflicts.size());
        assertTrue(conflicts.get(0).description().contains("map"));
    }

    @Test
    void everyMapCameraFamilyConflictsWithUiNavigation() {
        // One chord per family, so the assertion names which pairs collided rather than just counting -
        // a count alone would still pass if one family dropped out and another pair appeared.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateLeft", Set.of("Key_A"),
                "UI_Left", Set.of("Key_A"),
                "CamPitchUp", Set.of("Key_W"),
                "UI_Up", Set.of("Key_W"),
                "CamYawRight", Set.of("Key_D"),
                "UI_Right", Set.of("Key_D"),
                "CamZoomIn", Set.of("Key_S"),
                "UI_Down", Set.of("Key_S"),
                "GalaxyMapHome", Set.of("Key_H"),
                "UI_Select", Set.of("Key_H")));

        assertEquals(
                List.of("CamPitchUp|UI_Up",
                        "CamTranslateLeft|UI_Left",
                        "CamYawRight|UI_Right",
                        "CamZoomIn|UI_Down",
                        "GalaxyMapHome|UI_Select"),
                conflicts.stream().map(c -> c.actionA() + "|" + c.actionB()).sorted().toList());
    }

    @Test
    void mapVersusUiConflictIsMarkedBlocking() {
        // Blocking = EliteIntel cannot drive the game at all, not "may interfere". RoutePlotter walks the
        // galaxy map to its search field with UI_Left/UI_Right/UI_Select; if those chords also pan the map,
        // focus never lands in the field and the system name is typed into nothing.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_W"),
                "UI_Up", Set.of("Key_W")));

        assertEquals(1, conflicts.size());
        assertTrue(conflicts.get(0).blocking());
    }

    @Test
    void selectSharingAKeyWithQuickCommsIsABlockingConflictInEveryVehicle() {
        // UI_Select is context "ui" and QuickCommsPanel is context "ship", so the context model would
        // clear this pair: the comms panel is the exception, reachable while a panel is open. Every tap
        // of Select would also open the chat text box, which then eats what EliteIntel types next.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Select", Set.of("Key_Space"),
                "QuickCommsPanel", Set.of("Key_Space"),
                "QuickCommsPanel_Buggy", Set.of("Key_Space"),
                "QuickCommsPanel_Humanoid", Set.of("Key_Space")));

        assertEquals(
                List.of("QuickCommsPanel*UI_Select",
                        "QuickCommsPanel_Buggy*UI_Select",
                        "QuickCommsPanel_Humanoid*UI_Select"),
                conflicts.stream()
                        .filter(Conflict::blocking)
                        .map(c -> c.actionA() + "*" + c.actionB())
                        .sorted()
                        .toList());
        assertTrue(conflicts.stream().allMatch(Conflict::blocking));
    }

    @Test
    void panelAndMapKeysSharingAChordWithUiNavigationAreBlocking() {
        // The third break in the context model: UI_Down is context "ui" and GalaxyMapOpen_Buggy is
        // context "buggy", so contextOf() would clear this pair - but the panel and map keys are not
        // disabled while a panel is open, which is how a commander switches panels without closing one
        // first. Verbatim from the support bundle of 2026-09-09.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Down", Set.of("Key_LeftControl", "Key_S"),
                "GalaxyMapOpen_Buggy", Set.of("Key_LeftControl", "Key_S"),
                "UI_Right", Set.of("Key_LeftControl", "Key_D"),
                "SystemMapOpen_Buggy", Set.of("Key_LeftControl", "Key_D")));

        assertEquals(
                List.of("GalaxyMapOpen_Buggy*UI_Down",
                        "SystemMapOpen_Buggy*UI_Right"),
                conflicts.stream()
                        .map(c -> c.actionA() + "*" + c.actionB())
                        .sorted()
                        .toList());
        assertTrue(conflicts.stream().allMatch(Conflict::blocking));
    }

    @Test
    void panelFocusKeysSharingAChordWithUiNavigationAreBlockingInEveryContext() {
        // Same rule for the four panel-focus keys, and in whichever vehicle Elite names them for: the
        // walk EliteIntel does through a panel is UI_* taps, and any of these fired mid-walk replaces
        // what it is walking.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Up", Set.of("Key_1"),
                "FocusLeftPanel", Set.of("Key_1"),
                "UI_Left", Set.of("Key_3"),
                "FocusRadarPanel_Buggy", Set.of("Key_3"),
                "UI_Select", Set.of("Key_4"),
                "FocusRightPanel", Set.of("Key_4"),
                "UI_Back", Set.of("Key_2"),
                "FocusCommsPanel_Humanoid", Set.of("Key_2")));

        assertEquals(4, conflicts.size());
        assertTrue(conflicts.stream().allMatch(Conflict::blocking));
    }

    @Test
    void panelAndMapKeysDoNotConflictWithVehicleControlsOrTheirOwnTwins() {
        // The rule pairs the interface-switch family against UI_* only. A ship/SRV twin on one key is
        // the recommended layout, and a vehicle control sharing a key is cleared by the context model
        // as it always was - neither may start being reported because of this.
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "FocusRadarPanel", Set.of("Key_3"),
                "FocusRadarPanel_Buggy", Set.of("Key_3"),
                "GalaxyMapOpen", Set.of("Key_O"),
                "OpenCodexGoToDiscovery_Buggy", Set.of("Key_O"),
                "SystemMapOpen_Buggy", Set.of("Key_LeftControl", "Key_D"),
                "CycleNextSubsystem", Set.of("Key_LeftControl", "Key_D"))).isEmpty());
    }

    // --- Interface Mode controls are their own context, in every vehicle ---

    @Test
    void interfaceModeControlsDoNotConflictWithAnyVehicleControl() {
        // Verbatim from a commander's file of 2026-09-22: pips on the arrow keys with UI navigation in
        // the arrows' secondary slots, panel and page cycles on C/E/Q alongside on-foot tools, Select on
        // Space with jump and the SRV vertical thrusters. Thirteen pairs, every one of them fine in game:
        // the focused panel is reading the key, so the vehicle binding on it does not also fire.
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "UI_Up", Set.of("Key_UpArrow"),
                "IncreaseEnginesPower", Set.of("Key_UpArrow"),
                "IncreaseEnginesPower_Buggy", Set.of("Key_UpArrow"),
                "UI_Down", Set.of("Key_DownArrow"),
                "ResetPowerDistribution", Set.of("Key_DownArrow"),
                "UI_Select", Set.of("Key_Space"),
                "HumanoidJumpButton", Set.of("Key_Space"),
                "VerticalThrustersButton", Set.of("Key_Space"),
                "CycleNextPanel", Set.of("Key_E"),
                "HumanoidToggleMissionHelpPanelButton", Set.of("Key_E"),
                "CycleNextPage", Set.of("Key_C"),
                "HumanoidToggleShieldsButton", Set.of("Key_C"))).isEmpty());
    }

    @Test
    void panelAndPageCyclesAreInterfaceControlsNotShipOnes() {
        // CycleNextPanel carries no UI_ prefix and sits under GENERAL, so the name fallback used to make
        // it context "ship" - reporting it against ship controls it never co-fires with, and clearing it
        // against the SRV and on-foot controls it shares a context with. Both directions, one test.
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "CycleNextPanel", Set.of("Key_E"),
                "RightThrustButton", Set.of("Key_E"))).isEmpty());

        assertEquals(1, BindingConflictScanner.scanKeysets(bindings(
                "CyclePreviousPanel", Set.of("Key_Q"),
                "UI_Left", Set.of("Key_Q"))).size());
    }

    @Test
    void separatingPanelKeysFromUiKeysClearsTheBlockingConflict() {
        // The remedy is separation, exactly as for the map camera: move the SRV map keys off the chords
        // the interface walks on and the pair is gone.
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "UI_Down", Set.of("Key_LeftControl", "Key_S"),
                "UI_Right", Set.of("Key_LeftControl", "Key_D"),
                "GalaxyMapOpen_Buggy", Set.of("Key_RightShift", "Key_O"),
                "SystemMapOpen_Buggy", Set.of("Key_LeftControl", "Key_Z"))).isEmpty());
    }

    @Test
    void quickCommsDoesNotConflictWithOtherUiNavigationKeys() {
        // Only Select is the problem: EliteIntel commits its choices with it. Sharing a key with a
        // direction key is an ordinary same-key overlap, cleared by the context model like any other.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Up", Set.of("Key_Space"),
                "QuickCommsPanel", Set.of("Key_Space")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void ordinaryConflictsAreNotBlocking() {
        // Everything else stays "may interfere": announced once, not on every start.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UI_Up", Set.of("Key_W"),
                "UI_Down", Set.of("Key_W"),
                "DeployHardpointToggle", Set.of("Key_U"),
                "LandingGearToggle", Set.of("Key_U")));

        assertEquals(2, conflicts.size());
        assertTrue(conflicts.stream().noneMatch(Conflict::blocking));
    }

    @Test
    void theFieldReportedWasdLayoutIsBlockingOnAllFourAxes() {
        // Verbatim from the commander bundle of 2026-08-26: UI_* primaries on a gamepad with W/A/S/D added
        // as keyboard secondaries, on top of Frontier's own W/A/S/D map pan. Two plot attempts, every
        // keystroke reporting success, and no NavRoute event in the journal either time.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_W"),
                "CamTranslateBackward", Set.of("Key_S"),
                "CamTranslateLeft", Set.of("Key_A"),
                "CamTranslateRight", Set.of("Key_D"),
                "UI_Up", Set.of("Key_W"),
                "UI_Down", Set.of("Key_S"),
                "UI_Left", Set.of("Key_A"),
                "UI_Right", Set.of("Key_D")));

        assertEquals(4, conflicts.size());
        assertTrue(conflicts.stream().allMatch(Conflict::blocking));
    }

    @Test
    void separatingMapKeysFromUiKeysClearsTheBlockingConflict() {
        // The remedy is separation, not a particular layout: W/A/S/D for the map with the arrow keys for the
        // interface is clean, and so is the reverse. Only sharing the chords is not.
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_W"),
                "CamTranslateLeft", Set.of("Key_A"),
                "UI_Up", Set.of("Key_UpArrow"),
                "UI_Left", Set.of("Key_LeftArrow"))).isEmpty());

        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_UpArrow"),
                "CamTranslateLeft", Set.of("Key_LeftArrow"),
                "UI_Up", Set.of("Key_W"),
                "UI_Left", Set.of("Key_A"))).isEmpty());
    }

    @Test
    void mapCameraStillDoesNotConflictWithAShipAction() {
        // Ship controls ARE disabled while the map is open - only the UI_* overlap is new.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "CamTranslateForward", Set.of("Key_W"),
                "SetSpeed100", Set.of("Key_W")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void unrelatedCameraFamiliesStillDoNotConflictWithUiNavigation() {
        // FreeCam / placement cameras cannot be open alongside a UI panel, so they keep their sub-state
        // exemption; only the map camera loses it to our rule, and the store camera to the game's.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "MoveFreeCamForward", Set.of("Key_W"),
                "MovePlacementCamForward", Set.of("Key_E"),
                "PitchCameraUp", Set.of("Key_T"),
                "UI_Up", Set.of("Key_W"),
                "UI_Down", Set.of("Key_E"),
                "UI_Right", Set.of("Key_T")));

        assertTrue(conflicts.isEmpty());
    }

    /**
     * The game's rebind check complains, but the store's camera is a screen of its own: its keys clash only with each
     * other (Krondor, 2026-12-03).
     */
    @Test
    void theStoreCameraClashesOnlyWithItself() {
        assertTrue(BindingConflictScanner.scanKeysets(bindings(
                "StoreCamZoomIn", Set.of("Key_R"),
                "UI_Left", Set.of("Key_R"))).isEmpty());
        assertEquals(1, BindingConflictScanner.scanKeysets(bindings(
                "StoreCamZoomIn", Set.of("Key_R"),
                "StoreCamZoomOut", Set.of("Key_R"))).size());
    }

    @Test
    void mapCameraCandidateChordIsRejectedAgainstUiNavigation() {
        // The editor save-guard and live keyboard widget see it too.
        Map<String, Set<String>> existing = bindings("UI_Up", Set.of("Key_W"));
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "CamTranslateForward", Set.of("Key_W"), existing);

        assertNotNull(conflict);
        assertEquals("UI_Up", conflict.otherBinding());
    }

    @Test
    void constructionPanelNeverConflictsWithShipAction() {
        // Facility placement takes the HUD over and switches every ship control off.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ChangeConstructionOption", Set.of("Key_J"),
                "Hyperspace", Set.of("Key_J")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void placingAFacilityOnThePrimaryFireTriggerIsNoConflict() {
        // Reported: PlaceSettlement sits under GENERAL and spells no vehicle, so it was read as a ship
        // control and reported against the trigger it is meant to share.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "PlaceSettlement", Set.of("Joy_1"),
                "PrimaryFire", Set.of("Joy_1"),
                "BuggyPrimaryFireButton", Set.of("Joy_1"),
                "HumanoidPrimaryFireButton", Set.of("Joy_1")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void rotatingAFacilityNeverConflictsWithShipSrvOnFootOrMapControls() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "RotateSettlementLeft", Set.of("Key_Q"),
                "RotateSettlementRight", Set.of("Key_E"),
                "RollLeftButton", Set.of("Key_Q"),
                "RollRightButton", Set.of("Key_E"),
                "SteerLeftButton", Set.of("Key_Q"),
                "HumanoidStrafeLeftButton", Set.of("Key_Q"),
                "CamYawLeft", Set.of("Key_Q")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void radialWheelNeverConflictsWithOtherHumanoidAction() {
        // While a radial wheel is shown the game blocks every other control, so the wheel cannot
        // co-fire with another on-foot action even though both are in the humanoid context.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HumanoidItemWheelButton", Set.of("Key_G"),
                "HumanoidPrimaryInteractButton", Set.of("Key_G")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void theGameComplainsAboutAnEmoteOnAnOnFootKey() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HumanoidEmoteWheelButton", Set.of("Key_B"),
                "HumanoidEmoteSlot1", Set.of("Key_B")));

        assertEquals(1, conflicts.size(), conflicts.toString());
    }

    @Test
    void emoteSlotsBelongToTheEmoteWheel() {
        // The commander's own layout: the slots sit on modified 0 and 1. They are picked from the wheel, so the
        // bare modifiers under them are no clash. The identical key on another on-foot control is, since the game
        // complains: see theGameComplainsAboutAnEmoteOnAnOnFootKey.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HumanoidCrouchButton", Set.of("Key_LeftControl"),
                "HumanoidSprintButton", Set.of("Key_LeftShift"),
                "HumanoidWalkButton", Set.of("Key_LeftAlt"),
                "HumanoidEmoteSlot2", Set.of("Key_LeftControl", "Key_0"),
                "HumanoidEmoteSlot3", Set.of("Key_LeftShift", "Key_0"),
                "HumanoidEmoteSlot4", Set.of("Key_LeftAlt", "Key_0")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void theLampsShareOneKeyAcrossEveryContextWithoutComplaint() {
        // The layout commanders actually fly: one key for "the light", wherever they are. Elite names the
        // control three times because it is bound per vehicle, and only one of them can fire at a time.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ShipSpotLightToggle", Set.of("Key_L"),
                "HeadlightsBuggyButton", Set.of("Key_L"),
                "HumanoidToggleFlashlightButton", Set.of("Key_L")));

        assertTrue(conflicts.isEmpty(), "one lamp key for every vehicle is a choice, not a clash: " + conflicts);
    }

    @Test
    void nightVisionSharesOneKeyBetweenVehicleAndFootWithoutComplaint() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "NightVisionToggle", Set.of("Key_N"),
                "HumanoidToggleNightVisionButton", Set.of("Key_N")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void aLampOnTheSameKeyAsNightVisionStillConflicts() {
        // Two different controls, worked separately - and EliteIntel taps both of them before a jump, so
        // on one key its lights-off tap would flip night vision back on.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ShipSpotLightToggle", Set.of("Key_L"),
                "NightVisionToggle", Set.of("Key_L")));

        assertEquals(1, conflicts.size(), "a lamp and night vision are not the same control");
    }

    @Test
    void aLampOnTheSameKeyAsSomethingElseStillConflicts() {
        // Only the other vehicles' controls are cleared - a spot light that also drops the landing gear
        // is still worth a word.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ShipSpotLightToggle", Set.of("Key_L"),
                "LandingGearToggle", Set.of("Key_L")));

        assertEquals(1, conflicts.size(), "only the lamps are exempt, not the key they sit on");
    }

    @Test
    void theSrvLampIsNotRefusedTheKeyTheShipLampAlreadyHas() {
        // The editor's save-guard reads the same rule. The SRV headlights are spelled without a _Buggy
        // suffix; the vehicle comes from the game's controls screen, not from the tag.
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "HeadlightsBuggyButton", Set.of("Key_L"), bindings("ShipSpotLightToggle", Set.of("Key_L")));

        assertNull(conflict);
    }

    @Test
    void oneControlBoundTheSameWayInEveryVehicleIsNeverAConflict() {
        // The commander thinks of one trigger, one fire-group key, one cargo scoop, one right panel, one
        // map - Elite binds each per vehicle, and only one vehicle is ever occupied. The SRV spellings are
        // the trap: BuggyPrimaryFireButton, BuggyCycleFireGroupNext and SteerLeftButton carry no _Buggy
        // suffix, and reading them as ship controls reported the SRV trigger against the ship trigger.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "PrimaryFire", Set.of("Mouse_1"),
                "BuggyPrimaryFireButton", Set.of("Mouse_1"),
                "HumanoidPrimaryFireButton", Set.of("Mouse_1"),
                "SecondaryFire", Set.of("Mouse_2"),
                "BuggySecondaryFireButton", Set.of("Mouse_2"),
                "CycleFireGroupNext", Set.of("Key_N"),
                "BuggyCycleFireGroupNext", Set.of("Key_N"),
                "CycleFireGroupPrevious", Set.of("Key_LeftShift", "Key_N"),
                "BuggyCycleFireGroupPrevious", Set.of("Key_LeftShift", "Key_N"),
                "ToggleCargoScoop", Set.of("Key_Home"),
                "ToggleCargoScoop_Buggy", Set.of("Key_Home"),
                "FocusRightPanel", Set.of("Key_4"),
                "FocusRightPanel_Buggy", Set.of("Key_4"),
                "GalaxyMapOpen", Set.of("Key_M"),
                "GalaxyMapOpen_Buggy", Set.of("Key_M"),
                "GalaxyMapOpen_Humanoid", Set.of("Key_M"),
                "YawLeftButton", Set.of("Key_A"),
                "SteerLeftButton", Set.of("Key_A"),
                "HumanoidStrafeLeftButton", Set.of("Key_A"),
                "UpThrustButton", Set.of("Key_R"),
                "VerticalThrustersButton", Set.of("Key_R"),
                "ToggleFlightAssist", Set.of("Key_Z"),
                "ToggleDriveAssist", Set.of("Key_Z")));

        assertTrue(conflicts.isEmpty(), "a control shared across vehicles is a layout, not a clash: " + conflicts);
    }

    @Test
    void twoSrvControlsOnOneKeyStillConflictWhateverTheirSpelling() {
        // The SRV trigger and the SRV fire-group key really are live together.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "BuggyPrimaryFireButton", Set.of("Key_N"),
                "BuggyCycleFireGroupNext", Set.of("Key_N"),
                "SteerLeftButton", Set.of("Key_A"),
                "ToggleCargoScoop_Buggy", Set.of("Key_A")));

        assertEquals(List.of("BuggyCycleFireGroupNext*BuggyPrimaryFireButton", "SteerLeftButton*ToggleCargoScoop_Buggy"),
                conflicts.stream().map(c -> c.actionA() + "*" + c.actionB()).toList());
    }

    @Test
    void onFootMovementDoesNotConflictWithTheMapCamera() {
        // W/A/S/D walks on foot and pans the galaxy map; the map is a sub-state the walk cannot share.
        // GalaxyMapHome is the one map-section control whose tag does not spell "Cam".
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HumanoidForwardButton", Set.of("Key_W"),
                "CamTranslateForward", Set.of("Key_W"),
                "ForwardKey", Set.of("Key_W"),
                "HumanoidBackwardButton", Set.of("Key_S"),
                "CamTranslateBackward", Set.of("Key_S"),
                "HumanoidStrafeLeftButton", Set.of("Key_A"),
                "CamTranslateLeft", Set.of("Key_A"),
                "HumanoidStrafeRightButton", Set.of("Key_D"),
                "CamTranslateRight", Set.of("Key_D"),
                "HumanoidJumpButton", Set.of("Key_Space"),
                "GalaxyMapHome", Set.of("Key_Space")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    // --- recommendVehicleTwins: nudging ship/SRV twins onto the same key ---

    @Test
    void twinsOnDifferentKeysAreRecommendedToUnify() {
        List<BindingConflictScanner.Recommendation> recs = BindingConflictScanner.recommendVehicleTwinsKeysets(bindings(
                "HeadLookToggle", Set.of("Key_O"),
                "HeadLookToggle_Buggy", Set.of("Key_P")));

        assertEquals(1, recs.size());
        assertEquals("HeadLookToggle", recs.get(0).shipAction());
        assertEquals("HeadLookToggle_Buggy", recs.get(0).buggyAction());
    }

    @Test
    void twinsOnTheSameKeyAreNotRecommended() {
        // Already unified - nothing to nudge. (And the scanner never flags it as a conflict either.)
        List<BindingConflictScanner.Recommendation> recs = BindingConflictScanner.recommendVehicleTwinsKeysets(bindings(
                "HeadLookToggle", Set.of("Key_O"),
                "HeadLookToggle_Buggy", Set.of("Key_O")));

        assertTrue(recs.isEmpty());
    }

    @Test
    void unboundTwinIsNotRecommended() {
        // Only the SRV variant is bound; the ship twin's absence is a missing-binding concern.
        List<BindingConflictScanner.Recommendation> recs = BindingConflictScanner.recommendVehicleTwinsKeysets(bindings(
                "HeadLookToggle_Buggy", Set.of("Key_P")));

        assertTrue(recs.isEmpty());
    }

    @Test
    void nonTwinActionsAreNeverRecommended() {
        List<BindingConflictScanner.Recommendation> recs = BindingConflictScanner.recommendVehicleTwinsKeysets(bindings(
                "GalaxyMapOpen", Set.of("Key_O"),
                "SystemMapOpen", Set.of("Key_P")));

        assertTrue(recs.isEmpty());
    }

    // --- candidateConflict: vetting a single chord before it is saved ---

    @Test
    void candidateConflictsOnlyForAnIdenticalChord() {
        Map<String, Set<String>> existing = bindings("LandingGearToggle", Set.of("Key_LeftControl", "Key_Y"));
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "GalaxyMapOpen", Set.of("Key_LeftControl", "Key_Y"), existing);
        assertNotNull(conflict);
        assertEquals("LandingGearToggle", conflict.otherBinding());
    }

    @Test
    void candidateNamesTheSameBindingWhateverOrderTheSlotsArrivedIn() {
        // Two controls hold the taken chord, so the save-guard has to pick one to name. It sorts by
        // action then slot before answering, which is the only reason the commander is not told a
        // different name each time the dialog opens.
        Map<SlotRef, Set<String>> forwards = new LinkedHashMap<>();
        forwards.put(new SlotRef("ShipSpotLightToggle", BindingSlotType.SECONDARY), Set.of("Key_W"));
        forwards.put(new SlotRef("LandingGearToggle", BindingSlotType.PRIMARY), Set.of("Key_W"));

        Map<SlotRef, Set<String>> backwards = new LinkedHashMap<>();
        backwards.put(new SlotRef("LandingGearToggle", BindingSlotType.PRIMARY), Set.of("Key_W"));
        backwards.put(new SlotRef("ShipSpotLightToggle", BindingSlotType.SECONDARY), Set.of("Key_W"));

        CandidateConflict first = BindingConflictScanner.candidateConflictInSlotKeysets(
                "GalaxyMapOpen", Set.of("Key_W"), forwards);
        CandidateConflict second = BindingConflictScanner.candidateConflictInSlotKeysets(
                "GalaxyMapOpen", Set.of("Key_W"), backwards);

        assertNotNull(first);
        assertEquals("LandingGearToggle", first.otherBinding(), "the first by action order wins");
        assertEquals(first, second, "insertion order must not change which binding is named");
    }

    @Test
    void candidateBareChordIsCleanWhenOnlyModifiedVariantsExist() {
        // bare Y is free even though Ctrl+Shift+Alt+Y is taken (different chord).
        Map<String, Set<String>> existing = bindings(
                "PitchDownButton", Set.of("Key_LeftControl", "Key_LeftAlt", "Key_Y"));
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "GalaxyMapOpen", Set.of("Key_Y"), existing);
        assertNull(conflict);
    }

    @Test
    void candidateNeverConflictsWithItsOwnOtherSlot() {
        Map<String, Set<String>> existing = bindings("GalaxyMapOpen", Set.of("Key_Y"));
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "GalaxyMapOpen", Set.of("Key_Y"), existing);
        assertNull(conflict);
    }

    @Test
    void candidateCleanWhenNothingMatches() {
        Map<String, Set<String>> existing = bindings("SomethingElse", Set.of("Key_LeftShift", "Key_T"));
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "GalaxyMapOpen", Set.of("Key_LeftControl", "Key_Y"), existing);
        assertNull(conflict);
    }

    // --- both slots: chords a single-slot scan could not see ---

    /**
     * Typed fixture builder: one chord per slot, kept in insertion order so a test can also pin what
     * the scan does with arrival order.
     */
    private static final class Slots {
        private final Map<SlotRef, Set<String>> m = new LinkedHashMap<>();

        Slots put(String action, BindingSlotType slot, String... keys) {
            m.put(new SlotRef(action, slot), Set.of(keys));
            return this;
        }

        /**
         * A long-press slot: {@code <Hold Value="1"/>}, shown by Elite as {@code [1](HOLD)}.
         */
        Slots hold(String action, BindingSlotType slot, String... keys) {
            m.put(new SlotRef(action, slot, true), Set.of(keys));
            return this;
        }

        Map<SlotRef, Set<String>> build() {
            return m;
        }
    }

    private static Slots slots() {
        return new Slots();
    }

    @Test
    void chordSharedBetweenOnePrimaryAndAnotherSecondaryConflicts() {
        // The case the action-keyed scan could not express: EliteIntel presses Move Up's Primary F, and
        // Move Down holds the same F in its Secondary. Both fire in-game; nothing reported it.
        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(slots()
                .put("MoveUp", BindingSlotType.PRIMARY, "Key_F")
                .put("MoveDown", BindingSlotType.SECONDARY, "Key_F").build());

        assertEquals(1, conflicts.size());
        assertEquals("MoveDown", conflicts.get(0).actionA()); // still ordered A < B by action name
        assertEquals("MoveUp", conflicts.get(0).actionB());
    }

    @Test
    void mapCameraOnAPrimaryVersusUiNavigationOnASecondaryIsBlocking() {
        // The shape this fix exists for: the map camera and UI navigation are both live in the galaxy
        // map, so a chord they share stops EliteIntel driving it - and splitting that chord across
        // slots is how it used to go unseen.
        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(slots()
                .put("CamTranslateForward", BindingSlotType.PRIMARY, "Key_Z")
                .put("UI_Up", BindingSlotType.SECONDARY, "Key_Z").build());

        assertEquals(1, conflicts.size());
        assertTrue(conflicts.get(0).blocking());
    }

    @Test
    void oneActionHoldingTheSameChordInBothSlotsIsNotAConflict() {
        // Two ways to fire one action is a setup, not a clash.
        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(slots()
                .put("GalaxyMapOpen", BindingSlotType.PRIMARY, "Key_Y")
                .put("GalaxyMapOpen", BindingSlotType.SECONDARY, "Key_Y").build());

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void anActionPairSharingAChordThroughSeveralSlotsIsReportedOnce() {
        // Four slot pairings produce the same clash; the player has one problem, not four.
        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(slots()
                .put("ActionOne", BindingSlotType.PRIMARY, "Key_Y")
                .put("ActionOne", BindingSlotType.SECONDARY, "Key_Y")
                .put("ActionTwo", BindingSlotType.PRIMARY, "Key_Y")
                .put("ActionTwo", BindingSlotType.SECONDARY, "Key_Y").build());

        assertEquals(1, conflicts.size());
    }

    @Test
    void contextRulesStillApplyAcrossSlots() {
        // A ship action and its SRV twin never co-fire, whichever slots hold the chord.
        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(slots()
                .put("HeadLookToggle", BindingSlotType.PRIMARY, "Key_O")
                .put("HeadLookToggle_Buggy", BindingSlotType.SECONDARY, "Key_O").build());

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void candidateChordIsTakenWhenItSitsInAnotherActionsSecondary() {
        // The save-guard's job: a chord parked in someone else's Secondary is not free.
        Map<SlotRef, Set<String>> existing = slots()
                .put("LandingGearToggle", BindingSlotType.SECONDARY, "Key_LeftControl", "Key_Y").build();

        CandidateConflict conflict = BindingConflictScanner.candidateConflictInSlotKeysets(
                "GalaxyMapOpen", Set.of("Key_LeftControl", "Key_Y"), existing);

        assertNotNull(conflict);
        assertEquals("LandingGearToggle", conflict.otherBinding());
    }

    // --- press versus press-and-hold ---

    @Test
    void aChosenHoldIsJudgedAsTheLongPressItWillBe() {
        // The Bind Editor's PRESS AND HOLD box: Turn Right on foot is empty, Turn Left holds Numpad 1 (the
        // commander's file, 2026-11-25), and Jump taps H.
        Map<String, elite.intel.bindforge.io.KeyBindingsParser.BindingSlots> slots = Map.of(
                "HumanoidRotateLeftButton", new elite.intel.bindforge.io.KeyBindingsParser.BindingSlots(
                        elite.intel.bindforge.io.KeyBindingsParser.getInstance().new KeyBinding("Key_Numpad_1", new String[0], true), null),
                "HumanoidJumpButton", new elite.intel.bindforge.io.KeyBindingsParser.BindingSlots(
                        elite.intel.bindforge.io.KeyBindingsParser.getInstance().new KeyBinding("Key_H", new String[0], false), null));

        assertNull(BindingConflictScanner.candidateConflictInSlots(
                "HumanoidRotateRightButton", "Key_Numpad_1", List.of(), false, slots));
        assertNotNull(BindingConflictScanner.candidateConflictInSlots(
                "HumanoidRotateRightButton", "Key_Numpad_1", List.of(), true, slots));
        assertNull(BindingConflictScanner.candidateConflictInSlots(
                "HumanoidRotateRightButton", "Key_H", List.of(), true, slots));
        assertNotNull(BindingConflictScanner.candidateConflictInSlots(
                "HumanoidRotateRightButton", "Key_H", List.of(), false, slots));
    }

    @Test
    void aPressAndALongPressOnOneKeyAreTwoControls() {
        // The commander's on-foot layout, as Elite shows it: 1 selects the primary weapon, [1](HOLD) uses a
        // health pack; 2 and [2](HOLD) the same for the secondary weapon and an energy cell. J and [J](HOLD)
        // are the utility weapon and the suit tool.
        Map<SlotRef, Set<String>> layout = slots()
                .put("HumanoidSelectPrimaryWeaponButton", BindingSlotType.PRIMARY, "Key_1")
                .hold("HumanoidHealthPack", BindingSlotType.PRIMARY, "Key_1")
                .put("HumanoidSelectSecondaryWeaponButton", BindingSlotType.PRIMARY, "Key_2")
                .hold("HumanoidBattery", BindingSlotType.PRIMARY, "Key_2")
                .put("HumanoidSelectUtilityWeaponButton", BindingSlotType.PRIMARY, "Key_J")
                .hold("HumanoidSwitchToSuitTool", BindingSlotType.PRIMARY, "Key_J")
                .build();

        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(layout);

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }

    @Test
    void twoLongPressesOnOneKeyStillClash() {
        Map<SlotRef, Set<String>> layout = slots()
                .hold("HumanoidHealthPack", BindingSlotType.PRIMARY, "Key_1")
                .hold("HumanoidBattery", BindingSlotType.PRIMARY, "Key_1")
                .build();

        assertEquals(1, BindingConflictScanner.scanSlotKeysets(layout).size());
    }

    @Test
    void twoPressesOnAHeldKeyStillClash() {
        Map<SlotRef, Set<String>> layout = slots()
                .put("HumanoidSelectPrimaryWeaponButton", BindingSlotType.PRIMARY, "Key_1")
                .hold("HumanoidHealthPack", BindingSlotType.PRIMARY, "Key_1")
                .put("HumanoidJumpButton", BindingSlotType.PRIMARY, "Key_1")
                .build();

        List<Conflict> conflicts = BindingConflictScanner.scanSlotKeysets(layout);

        assertEquals(1, conflicts.size(), conflicts.toString());
        assertEquals("HumanoidJumpButton", conflicts.getFirst().actionA());
        assertEquals("HumanoidSelectPrimaryWeaponButton", conflicts.getFirst().actionB());
    }

    @Test
    void aPressCandidateIsFreeOnAKeyOnlyHeldElsewhere() {
        Map<SlotRef, Set<String>> existing = slots()
                .hold("HumanoidHealthPack", BindingSlotType.PRIMARY, "Key_1").build();

        assertNull(BindingConflictScanner.candidateConflictInSlotKeysets(
                "HumanoidSelectPrimaryWeaponButton", Set.of("Key_1"), false, existing));
        assertNotNull(BindingConflictScanner.candidateConflictInSlotKeysets(
                        "HumanoidBattery", Set.of("Key_1"), true, existing),
                "a long press is still taken by another long press");
    }

    @Test
    void candidateIgnoresTheEditedBindingsOwnSecondary() {
        Map<SlotRef, Set<String>> existing = slots()
                .put("GalaxyMapOpen", BindingSlotType.SECONDARY, "Key_Y").build();

        assertNull(BindingConflictScanner.candidateConflictInSlotKeysets(
                "GalaxyMapOpen", Set.of("Key_Y"), existing));
    }

    @Test
    void twinsSharingAChordInEitherSlotAreNotRecommended() {
        // Ship on Primary, SRV on Secondary, same key: already unified, so no nudge.
        List<Recommendation> recommendations = BindingConflictScanner.recommendVehicleTwinsFromSlotKeysets(slots()
                .put("HeadLookToggle", BindingSlotType.PRIMARY, "Key_O")
                .put("HeadLookToggle_Buggy", BindingSlotType.SECONDARY, "Key_O").build());

        assertTrue(recommendations.isEmpty());
    }

    @Test
    void twinsWithNoChordInCommonAreStillRecommended() {
        List<Recommendation> recommendations = BindingConflictScanner.recommendVehicleTwinsFromSlotKeysets(slots()
                .put("HeadLookToggle", BindingSlotType.PRIMARY, "Key_O")
                .put("HeadLookToggle_Buggy", BindingSlotType.PRIMARY, "Key_P")
                .put("HeadLookToggle_Buggy", BindingSlotType.SECONDARY, "Key_Q").build());

        assertEquals(1, recommendations.size());
        assertEquals("HeadLookToggle", recommendations.get(0).shipAction());
        assertEquals("HeadLookToggle_Buggy", recommendations.get(0).buggyAction());
    }

    // --- modifier shadow: a chord's modifier bound on its own elsewhere ---

    @Test
    void chordWhoseModifierIsBoundOnItsOwnConflicts() {
        // Field report 2026-09-30: UI Focus (hold) on bare Left Shift, Galaxy Map on Ctrl+Shift+J.
        // Shift goes down first, UI Focus fires, the map never opens.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UIFocus", Set.of("Key_LeftShift"),
                "GalaxyMapOpen", Set.of("Key_LeftShift", "Key_LeftControl", "Key_J")));

        assertEquals(1, conflicts.size());
        Conflict c = conflicts.get(0);
        assertEquals("GalaxyMapOpen", c.actionA());
        assertEquals(Set.of("Key_LeftShift", "Key_LeftControl", "Key_J"), c.chordA());
        assertEquals("UIFocus", c.actionB());
        assertEquals(Set.of("Key_LeftShift"), c.chordB());
        assertEquals(c.chordA(), c.chord(), "the announced chord is the full combination");
        assertFalse(c.blocking());
        assertTrue(c.description().contains("Left Shift"), c.description());
    }

    @Test
    void bareModifierInAnotherVehicleDoesNotShadowTheChord() {
        // On-foot sprint on Left Shift never fires while flying the ship.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "HumanoidSprintButton", Set.of("Key_LeftShift"),
                "GalaxyMapOpen", Set.of("Key_LeftShift", "Key_J")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void bareModifierInASubModeOverlayDoesNotShadowTheChord() {
        // Free camera's HUD toggle on Left Control exists only inside the camera.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "FreeCamToggleHUD", Set.of("Key_LeftControl"),
                "GalaxyMapOpen", Set.of("Key_LeftControl", "Key_J")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void bareMainKeyStillCoexistsWithAModifiedChordOnIt() {
        // Only modifier keys shadow: bare J and Ctrl+J are distinct chords, as before.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "ActionOne", Set.of("Key_J"),
                "ActionTwo", Set.of("Key_LeftControl", "Key_J")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void chordOnADifferentModifierThanTheBareOneIsFree() {
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UIFocus", Set.of("Key_LeftShift"),
                "GalaxyMapOpen", Set.of("Key_RightControl", "Key_J")));

        assertTrue(conflicts.isEmpty());
    }

    @Test
    void candidateHoldingAModifierBoundOnItsOwnIsRejected() {
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "GalaxyMapOpen", Set.of("Key_LeftShift", "Key_LeftControl", "Key_J"),
                bindings("UIFocus", Set.of("Key_LeftShift")));

        assertNotNull(conflict);
        assertEquals("UIFocus", conflict.otherBinding());
    }

    @Test
    void bareModifierCandidateIsRejectedWhenAChordAlreadyHoldsIt() {
        CandidateConflict conflict = BindingConflictScanner.candidateConflict(
                "UIFocus", Set.of("Key_LeftShift"),
                bindings("GalaxyMapOpen", Set.of("Key_LeftShift", "Key_J")));

        assertNotNull(conflict);
        assertEquals("GalaxyMapOpen", conflict.otherBinding());
    }

    @Test
    void surfaceScannerThirdPersonControlsNeverClashWithShipControls() {
        // The Detailed Surface Scanner is a screen of its own: nothing else fires while it is up.
        List<Conflict> conflicts = BindingConflictScanner.scanKeysets(bindings(
                "UIFocus", Set.of("Key_LeftShift"),
                "SAAThirdPersonFovInButton", Set.of("Key_LeftShift", "Key_F3"),
                "SAAThirdPersonYawLeftButton", Set.of("Key_F4"),
                "ToggleCargoScoop", Set.of("Key_F4")));

        assertTrue(conflicts.isEmpty(), conflicts.toString());
    }
}
