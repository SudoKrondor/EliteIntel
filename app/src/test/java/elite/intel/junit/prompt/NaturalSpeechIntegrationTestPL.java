package elite.intel.junit.prompt;

import elite.intel.ai.brain.actions.handlers.commands.builtin.*;
import elite.intel.ai.brain.actions.handlers.queries.*;
import elite.intel.ai.brain.vega.input.VegaRoutingHarness;
import elite.intel.ai.brain.vega.tools.RequestInputFunction;
import elite.intel.i18n.Language;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;


/**
 * Integration test class for verifying the interaction between the application
 * and the NaturalSpeech system.
 * This class contains a series of parameterized tests designed to validate the
 * proper routing of input commands
 * to corresponding actions in the system. It covers various scenarios such as
 * navigation, speed control,
 * operational modes, and other gameplay-related actions.
 * <p>
 * REQUIREMENTS
 * 1) Have local LLM installed and configured with the supported model.
 * 2) Start the app at least once and have the game running for some basic data
 * 3) Ensure that the LLM is responsive and capable of handling the test
 * scenarios within the allocated time.
 */
@Tag("local-integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NaturalSpeechIntegrationTestPL {

    private final VegaRoutingHarness harness = new VegaRoutingHarness(Language.PL);

    @BeforeAll
    void bootstrap() throws Exception {
        harness.boot();
    }

    @AfterAll
    void teardown() {
        harness.shutdown();
    }

    // -------------------------------------------------------------------------
    // Core tester
    // -------------------------------------------------------------------------

    private void assertRouted(String input, String expectedAction) throws InterruptedException {
        harness.assertRouted(input, expectedAction);
    }

    private void assertRoutedToAnyOf(String input, String expectedAction, String... alsoCorrect)
            throws InterruptedException {
        harness.assertRoutedToAnyOf(input, expectedAction, alsoCorrect);
    }

    // =========================================================================
    // Attention / control
    // =========================================================================


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(12)
    @MethodSource
    void interrupt(String input) throws InterruptedException {
        assertRouted(input, InterruptCommand.ID);
    }

    static Stream<String> interrupt() {
        return Stream.of("przerwij", "przestań już mówić");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(13)
    @MethodSource
    void combatMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToCombatModeCommand.ID);
    }

    static Stream<String> combatMode() {
        return Stream.of(
                "tryb bojowy",
                "zmień na tryb bojowy",
                "walka",
                "przełącz na tryb bojowy",
                "przestaw statek w tryb bojowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(14)
    @MethodSource
    void analysisMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToAnalysisModeCommand.ID);
    }

    static Stream<String> analysisMode() {
        return Stream.of(
                "Tryb analizy",
                "przełącz na tryb analizy",
                "tryb eksploracji",
                "HUD analizy",
                "Zmień na tryb analizy",
                "przestaw na tryb analizy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(15)
    @MethodSource
    void lookAhead(String input) throws InterruptedException {
        assertRouted(input, ResetHeadLookAheadCommand.ID);
    }

    static Stream<String> lookAhead() {
        return Stream.of(
                "patrz przed siebie",
                "resetuj",
                "zresetuj widok",
                "ustaw widok z powrotem na wprost");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(16)
    @MethodSource
    void honkTheSystem(String input) throws InterruptedException {
        assertRouted(input, RunSystemScanCommand.ID);
    }

    static Stream<String> honkTheSystem() {
        return Stream.of("honk", "zrób honk", "honknij ten system");
    }
    // =========================================================================
    // Speed / throttle - highest collision risk group
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(20)
    @MethodSource
    void speedZero(String input) throws InterruptedException {
        assertRouted(input, SetSpeedZeroCommand.ID);
    }

    static Stream<String> speedZero() {
        return Stream.of(
                "wyłącz silniki",
                "pełne zatrzymanie",
                "cała stop",
                "zgaś silniki",
                "odetnij ciąg",
                "zerowy ciąg",
                "zatrzymaj statek");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(21)
    @MethodSource
    void speed25(String input) throws InterruptedException {
        assertRouted(input, SetSpeed25Command.ID);
    }

    static Stream<String> speed25() {
        return Stream.of("ćwierć ciągu", "25 procent", "mała prędkość", "daj jedną czwartą mocy silników");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(22)
    @MethodSource
    void speed50(String input) throws InterruptedException {
        assertRouted(input, SetSpeed50Command.ID);
    }

    static Stream<String> speed50() {
        return Stream.of("połowa ciągu", "50 procent", "pół prędkości");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(23)
    @MethodSource
    void speed75(String input) throws InterruptedException {
        assertRouted(input, SetSpeed75Command.ID);
    }

    static Stream<String> speed75() {
        return Stream.of(
                "trzy czwarte ciągu",
                "75 procent",
                "trzy czwarte prędkości",
                "daj trzy czwarte mocy silników");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(24)
    @MethodSource
    void speed100(String input) throws InterruptedException {
        assertRouted(input, SetSpeed100Command.ID);
    }

    static Stream<String> speed100() {
        return Stream.of("pełny ciąg", "100 procent", "cała naprzód", "ciąg na maksa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(25)
    @MethodSource
    void speedPlus(String input) throws InterruptedException {
        assertRouted(input, IncreaseSpeedCommand.ID);
    }

    static Stream<String> speedPlus() {
        return Stream.of("zwiększ prędkość o 10", "przyspiesz o 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(26)
    @MethodSource
    void speedMinus(String input) throws InterruptedException {
        assertRouted(input, DecreaseSpeedCommand.ID);
    }

    static Stream<String> speedMinus() {
        return Stream.of("zmniejsz prędkość o 10", "zwolnij o 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(27)
    @MethodSource
    void optimalSpeed(String input) throws InterruptedException {
        assertRouted(input, SetOptimalSpeedCommand.ID);
    }

    static Stream<String> optimalSpeed() {
        return Stream.of(
                "ustaw optymalną prędkość",
                "optymalna prędkość podejścia",
                "leć z optymalną prędkością");
    }

    // =========================================================================
    // Missing-parameter clarification / continuation
    // =========================================================================

    @Test
    @Order(28)
    void missingSpeedAmountIsAppliedFromNextTurn() throws Exception {
        harness.restart();
        List<String> firstTurn = harness.routeWithActionVisible("zwiększ prędkość", IncreaseSpeedCommand.ID);

        assertAll(
                () -> assertFalse(firstTurn.contains(IncreaseSpeedCommand.ID),
                        () -> "Incomplete command was dispatched: " + firstTurn),
                () -> assertTrue(firstTurn.contains(RequestInputFunction.ID),
                        () -> "Missing request_input dispatch: " + firstTurn),
                () -> assertTrue(harness.lastTurnRequestedInput(IncreaseSpeedCommand.ID, "key"),
                        () -> "Expected request_input for increase_speed.key; speech: "
                                + harness.lastTurnSpeech()),
                () -> assertFalse(harness.lastTurnSpeech().isEmpty(),
                        "The commander was not asked for the missing amount")
        );

        List<String> secondTurn = harness.routeWithActionVisible("o 10", IncreaseSpeedCommand.ID);

        assertAll(
                () -> assertTrue(secondTurn.contains(IncreaseSpeedCommand.ID),
                        () -> "Clarification reply dispatched " + secondTurn
                                + " instead of " + IncreaseSpeedCommand.ID),
                () -> assertEquals("10", harness.lastArgument(IncreaseSpeedCommand.ID, "key").orElse("<missing>"),
                        "The clarification value was not applied to increase_speed.key")
        );
    }

    @Test
    @Order(29)
    void newCommandSupersedesPendingClarification() throws Exception {
        harness.restart();
        try {
            List<String> firstTurn = harness.routeWithActionVisible("zwiększ prędkość", IncreaseSpeedCommand.ID);

            assertAll(
                    () -> assertFalse(firstTurn.contains(IncreaseSpeedCommand.ID),
                            () -> "Incomplete command was dispatched: " + firstTurn),
                    () -> assertTrue(firstTurn.contains(RequestInputFunction.ID),
                            () -> "Missing request_input dispatch: " + firstTurn),
                    () -> assertTrue(harness.lastTurnRequestedInput(IncreaseSpeedCommand.ID, "key"),
                            () -> "Expected request_input for increase_speed.key; speech: "
                                    + harness.lastTurnSpeech())
            );

            List<String> secondTurn = harness.routeWithActionVisible("pełne zatrzymanie", SetSpeedZeroCommand.ID);

            assertAll(
                    () -> assertTrue(secondTurn.contains(SetSpeedZeroCommand.ID),
                            () -> "New command dispatched " + secondTurn + " instead of " + SetSpeedZeroCommand.ID),
                    () -> assertFalse(secondTurn.contains(IncreaseSpeedCommand.ID),
                            () -> "Pending command was resumed instead of superseded: " + secondTurn)
            );
        } finally {
            harness.restart();
        }
    }

    // =========================================================================
    // Navigation - second highest collision risk
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(30)
    @MethodSource
    void jumpToHyperspace(String input) throws InterruptedException {
        assertRouted(input, JumpToHyperspaceCommand.ID);
    }

    static Stream<String> jumpToHyperspace() {
        return Stream.of(
                "skok w hiperprzestrzeń",
                "skacz",
                "wynośmy się stąd",
                "lecimy",
                "skocz do następnego punktu trasy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(31)
    @MethodSource
    void enterSupercruise(String input) throws InterruptedException {
        assertRouted(input, EnterSuperCruiseCommand.ID);
    }

    static Stream<String> enterSupercruise() {
        return Stream.of("wejdź w supercruise", "uruchom supercruise", "supercruise", "prędkość światła");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(32)
    @MethodSource
    void dropFromSupercruise(String input) throws InterruptedException {

        assertRouted(input, DropFromSuperCruiseCommand.ID);
    }

    static Stream<String> dropFromSupercruise() {
        return Stream.of("wyskocz tutaj", "wyjdź z supercruise", "wychodzimy z supercruise");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(33)
    @MethodSource
    void navigateToMission(String input) throws InterruptedException {
        assertRouted(input, NavigateToMissionTargetCommand.ID);
    }

    static Stream<String> navigateToMission() {
        return Stream.of(
                "nawiguj do aktywnej misji",
                "wyznacz trasę do aktywnej misji",
                "leć do aktywnej misji",
                "nawiguj do misji",
                "lecimy na misję");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(34)
    @MethodSource
    void navigateToCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> navigateToCarrier() {
        return Stream.of(
                "nawiguj do lotniskowca",
                "wracaj na lotniskowiec",
                "zabierz nas na lotniskowiec",
                "lecimy z powrotem na nasz lotniskowiec");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(35)
    @MethodSource
    void cancelNavigation(String input) throws InterruptedException {
        assertRouted(input, CancelNavigationCommand.ID);
    }

    static Stream<String> cancelNavigation() {
        return Stream.of("anuluj nawigację", "przerwij nawigację", "skończ nawigować");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(36)
    @MethodSource
    void navigateToLandingZone(String input) throws InterruptedException {
        assertRouted(input, NavigateToLandingZoneCommand.ID);
    }

    static Stream<String> navigateToLandingZone() {
        return Stream.of(
                "nawiguj do strefy lądowania",
                "namiar na strefę lądowania",
                "zabierz mnie z powrotem do strefy lądowania");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(37)
    @MethodSource
    void targetDestination(String input) throws InterruptedException {
        assertRouted(input, TargetDestinationCommand.ID);
    }

    static Stream<String> targetDestination() {
        return Stream.of(
                "namierz cel podróży",
                "zaznacz cel podróży",
                "weź na cel system, do którego lecimy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(38)
    @MethodSource
    void clearActiveMissions(String input) throws InterruptedException {
        assertRouted(input, ClearActiveMissionsCommand.ID);
    }

    static Stream<String> clearActiveMissions() {
        return Stream.of("wyczyść aktywne misje", "wyczyść wszystkie aktywne misje", "skasuj aktywne misje");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(39)
    @MethodSource
    void nextTradeStop(String input) throws InterruptedException {
        assertRouted(input, NavigateToTradeStopCommand.ID);
    }

    static Stream<String> nextTradeStop() {
        return Stream.of(
                "nawiguj do następnego przystanku handlowego",
                "lecimy na następny przystanek handlowy");
    }

    // =========================================================================
    // Flight / ship systems
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(40)
    @MethodSource
    void deployLandingGear(String input) throws InterruptedException {
        assertRouted(input, DeployLandingGearCommand.ID);
    }

    static Stream<String> deployLandingGear() {
        return Stream.of("podwozie", "podwozie w dół", "opuść podwozie", "wystaw podwozie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(41)
    @MethodSource
    void retractLandingGear(String input) throws InterruptedException {
        assertRouted(input, RetractLandingGearCommand.ID);
    }

    static Stream<String> retractLandingGear() {
        return Stream.of("schowaj podwozie", "podwozie w górę", "podnieś podwozie", "wsuń podwozie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(42)
    @MethodSource
    void requestDocking(String input) throws InterruptedException {
        assertRouted(input, RequestDockingCommand.ID);
    }

    static Stream<String> requestDocking() {
        return Stream.of(
                "poproś o dokowanie",
                "zadokuj na stacji",
                "prośba o dokowanie",
                "poproś o lądowanie",
                "skontaktuj się z wieżą i załatw nam lądowisko",
                "poproś o pozwolenie na lądowanie",
                "poproś o lądowisko",
                "poproś o zezwolenie na lądowanie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(43)
    @MethodSource
    void cargoScoop(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopCommand.ID);
    }

    static Stream<String> cargoScoop() {
        return Stream.of(
                "otwórz czerpak ładunku",
                "wysuń czerpak ładunku",
                "otwórz luk ładunkowy",
                "otwórz drzwi ładowni");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(44)
    @MethodSource
    void nightVision(String input) throws InterruptedException {
        assertRouted(input, ToggleNightVisionOnOffCommand.ID);
    }

    static Stream<String> nightVision() {
        return Stream.of(
                "noktowizor",
                "noktowizja",
                "włącz noktowizor",
                "wyłącz noktowizor",
                "włącz tryb nocny, nic nie widzę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(45)
    @MethodSource
    void lights(String input) throws InterruptedException {
        assertRouted(input, ToggleLightsOnOffCommand.ID);
    }

    static Stream<String> lights() {
        return Stream.of("reflektory", "zapal światła", "wyłącz światła", "światła", "włącz światła statku");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(46)
    @MethodSource
    void dismissShip(String input) throws InterruptedException {
        assertRouted(input, DismissShipToOrbitCommand.ID);
    }

    static Stream<String> dismissShip() {
        return Stream.of(
                "odeślij statek",
                "odpraw statek",
                "statek na orbitę",
                "idź się pobawić",
                "niech statek wraca na orbitę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(47)
    @MethodSource
    void taxi(String input) throws InterruptedException {
        assertRouted(input, TaxiToLandingPadCommand.ID);
    }

    static Stream<String> taxi() {
        return Stream.of(
                "kołuj na lądowisko",
                "automatyczne dokowanie",
                "autopilot do lądowania",
                "taxi",
                "wyląduj automatycznie");
    }

    // =========================================================================
    // Combat / hardpoints
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(50)
    @MethodSource
    void deployHardpoints(String input) throws InterruptedException {
        assertRouted(input, DeployHardpointsCommand.ID);
    }

    static Stream<String> deployHardpoints() {
        return Stream.of(
                "wysuń uzbrojenie",
                "wysuń hardpointy",
                "gotowość bojowa",
                "przygotuj broń",
                "uzbrój broń",
                "wyciągaj broń");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(51)
    @MethodSource
    void retractHardpoints(String input) throws InterruptedException {
        assertRouted(input, RetractHardpointsCommand.ID);
    }

    static Stream<String> retractHardpoints() {
        return Stream.of(
                "schowaj uzbrojenie",
                "schowaj hardpointy",
                "schowaj broń",
                "spocznij",
                "chowamy broń");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(52)
    @MethodSource
    void deployHeatSink(String input) throws InterruptedException {
        assertRouted(input, DeployHeatSinkCommand.ID);
    }

    static Stream<String> deployHeatSink() {
        return Stream.of("wyrzuć radiator", "odpal radiator", "pozbądź się ciepła");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(53)
    @MethodSource
    void selectHighestThreat(String input) throws InterruptedException {
        assertRouted(input, TargetHostileHighestThreatCommand.ID);
    }

    static Stream<String> selectHighestThreat() {
        return Stream.of(
                "cel priorytetowy",
                "namierz największe zagrożenie",
                "następny wróg",
                "namierz najgroźniejszego wroga");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(54)
    @MethodSource
    void deployShieldPowerCell(String input) throws InterruptedException {
        assertRouted(input, DeployShieldCellCommand.ID);
    }

    static Stream<String> deployShieldPowerCell() {
        return Stream.of(
                "użyj ogniwa tarcz",
                "odpal ogniwo tarcz",
                "aktywuj ogniwo tarcz",
                "bateria ogniw tarcz",
                "użyj ogniwa energii",
                "wystrzel ogniwo tarcz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(55)
    @MethodSource
    void deployChaff(String input) throws InterruptedException {
        assertRouted(input, DeployChaffCommand.ID);
    }

    static Stream<String> deployChaff() {
        return Stream.of(
                "wypuść chaff",
                "wyrzuć chaff",
                "użyj chaffu",
                "odpal chaff",
                "wystrzel flary",
                "wypuść flary");
    }

    // =========================================================================
    // Power management
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(60)
    @MethodSource
    void powerToShields(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShieldsCommand.ID);
    }

    static Stream<String> powerToShields() {
        return Stream.of("moc na tarcze", "maksymalne tarcze", "cała moc na tarcze");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(61)
    @MethodSource
    void powerToEngines(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToEnginesCommand.ID);
    }

    static Stream<String> powerToEngines() {
        return Stream.of("moc na silniki", "cała moc na silniki", "wzmocnij silniki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(62)
    @MethodSource
    void powerToWeapons(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToWeaponsCommand.ID);
    }

    static Stream<String> powerToWeapons() {
        return Stream.of("moc na broń", "cała moc na broń", "wzmocnij broń");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(63)
    @MethodSource
    void resetPower(String input) throws InterruptedException {
        assertRouted(input, EqualizePowerCommand.ID);
    }

    static Stream<String> resetPower() {
        return Stream.of("wyrównaj moc", "zrównoważ zasilanie", "zresetuj moc", "rozdziel moc równo");
    }

    // =========================================================================
    // Science / exploration / mining
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(70)
    @MethodSource
    void openFss(String input) throws InterruptedException {
        assertRouted(input, OpenFssScanSystemCommand.ID);
    }

    static Stream<String> openFss() {
        return Stream.of("Otwórz FSS.", "uruchom skaner FSS", "skan pełnego spektrum");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(71)
    @MethodSource
    void navigateToNextBioSample(String input) throws InterruptedException {
        assertRouted(input, NavigateToBioSampleCodexEntryCommand.ID);
    }

    static Stream<String> navigateToNextBioSample() {
        return Stream.of(
                "Nawiguj do następnej próbki biologicznej",
                "Nawiguj do następnego organizmu",
                "nawiguj do wpisu w kodeksie",
                "zaprowadź mnie do kolejnej próbki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(72)
    @MethodSource
    void findMiningSite(String input) throws InterruptedException {
        assertRouted(input, FindMiningSiteCommand.ID);
    }

    static Stream<String> findMiningSite() {
        return Stream.of(
                "znajdź miejsce wydobycia aleksandrytu w promieniu 300 lat świetlnych",
                "znajdź miejsce do kopania bromellitu w promieniu 1200 lat świetlnych",
                "znajdź pole asteroid ze złotem");
    }

    // =========================================================================
    // Fleet carrier
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(80)
    @MethodSource
    void enterCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, EnterFleetCarrierDestinationCommand.ID);
    }

    static Stream<String> enterCarrierDestination() {
        return Stream.of(
                "wpisz cel lotniskowca",
                "ustaw cel lotniskowca",
                "wprowadź kolejny cel podróży lotniskowca");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(82)
    @MethodSource
    void findNearestCarrier(String input) throws InterruptedException {
        assertRouted(input, FindNearestFleetCarrierCommand.ID);
    }

    static Stream<String> findNearestCarrier() {
        return Stream.of(
                "znajdź najbliższy lotniskowiec",
                "najbliższy lotniskowiec",
                "gdzie tu jest jakiś lotniskowiec w pobliżu");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(83)
    @MethodSource
    void openFleetCarrierPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayFleetCarrierManagementPanelCommand.ID);
    }

    static Stream<String> openFleetCarrierPanel() {
        return Stream.of(
                "wyświetl panel lotniskowca",
                "otwórz panel lotniskowca",
                "panel lotniskowca",
                "otwórz panel do zarządzania lotniskowcem");
    }
    // =========================================================================
    // Squadron carrier
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(85)
    @MethodSource
    void navigateToSquadronCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToSquadronCarrierCommand.ID);
    }

    static Stream<String> navigateToSquadronCarrier() {
        return Stream.of(
                "nawiguj do lotniskowca eskadry",
                "leć do lotniskowca eskadry",
                "kieruj się na lotniskowiec eskadry");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(86)
    @MethodSource
    void calculateNeutronRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateNeutronStarRouteCommand.ID);
    }

    static Stream<String> calculateNeutronRoute() {
        return Stream.of(
                "oblicz trasę neutronową z wydajnością 20",
                "wyznacz trasę po gwiazdach neutronowych przy wydajności 60");
    }

    /**
     * A bare "oblicz trasę neutronową" is a complete order, not an incomplete one: efficiency is optional and the
     * command plots at its default rather than asking the commander a question. Acting always outranks conversing,
     * so the only acceptable outcome is a dispatch. The cross-turn clarification mechanism itself is exercised
     * where a parameter genuinely has no default - see {@link #missingSpeedAmountIsAppliedFromNextTurn()}.
     */
    @Test
    @Order(86)
    void bareNeutronRouteDispatchesAtDefaultEfficiencyInsteadOfAsking() throws Exception {
        harness.restart();
        try {
            List<String> firstTurn = harness.routeWithActionVisible(
                    "oblicz trasę neutronową", CalculateNeutronStarRouteCommand.ID);

            assertAll(
                    () -> assertTrue(firstTurn.contains(CalculateNeutronStarRouteCommand.ID),
                            () -> "A bare neutron-route order must plot the route, but dispatched " + firstTurn
                                    + "; speech: " + harness.lastTurnSpeech()),
                    () -> assertFalse(firstTurn.contains(RequestInputFunction.ID),
                            () -> "The commander was asked for an efficiency that has a default; speech: "
                                    + harness.lastTurnSpeech())
            );
        } finally {
            harness.restart();
        }
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(87)
    @MethodSource
    void plotNextNeutronLeg(String input) throws InterruptedException {
        assertRouted(input, PlotRouteNextNeutronStarWaypointCommand.ID);
    }

    static Stream<String> plotNextNeutronLeg() {
        return Stream.of(
                "zabierz mnie do następnej gwiazdy neutronowej",
                "wyznacz trasę do następnej gwiazdy neutronowej",
                "następna gwiazda neutronowa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(88)
    @MethodSource
    void clearNeutronStarRoute(String input) throws InterruptedException {
        assertRouted(input, ClearNeutronRouteCommand.ID);
    }

    static Stream<String> clearNeutronStarRoute() {
        return Stream.of("wyczyść trasę neutronową", "skasuj trasę neutronową");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(240)
    @MethodSource
    void querySquadronCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> querySquadronCarrierStatus() {
        return Stream.of(
                "status lotniskowca eskadry",
                "finanse lotniskowca eskadry",
                "saldo lotniskowca eskadry",
                "jak długo możemy utrzymać lotniskowiec eskadry",
                "tryt lotniskowca eskadry",
                "paliwo lotniskowca eskadry",
                "poziom paliwa lotniskowca eskadry");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(242)
    @MethodSource
    void querySquadronCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierRoute() {
        return Stream.of(
                "trasa lotniskowca eskadry",
                "ile skoków ma trasa lotniskowca eskadry",
                "jaka jest trasa lotniskowca eskadry");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(243)
    @MethodSource
    void querySquadronCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierDestination() {
        return Stream.of(
                "dokąd leci lotniskowiec eskadry",
                "ostateczny cel lotniskowca eskadry",
                "w którą stronę leci lotniskowiec eskadry");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(244)
    @MethodSource
    void querySquadronCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> querySquadronCarrierEta() {
        return Stream.of(
                "ETA lotniskowca eskadry",
                "kiedy przyleci lotniskowiec eskadry",
                "ile czasu do przylotu lotniskowca eskadry");
    }

    // =========================================================================
    // Disambiguation: bare "lotniskowiec" phrases must reach the fleet-carrier COMMAND, not the squadron one.
    // Carrier QUERIES no longer split by owner - one tool each, owner resolved from the utterance
    // (see CarrierOwnershipTest), so a bare phrase and an "eskadra" phrase share a tool by design.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(250)
    @MethodSource
    void bareCarrierDefaultsToFleet(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> bareCarrierDefaultsToFleet() {
        return Stream.of(
                "nawiguj do lotniskowca",
                "wracaj na lotniskowiec",
                "zabierz nas na lotniskowiec",
                "kieruj się na lotniskowiec");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(251)
    @MethodSource
    void bareCarrierStatusRoutesToStatusQuery(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> bareCarrierStatusRoutesToStatusQuery() {
        return Stream.of("status lotniskowca", "saldo lotniskowca", "ile pieniędzy ma lotniskowiec");
    }

    // =========================================================================
    // App settings / announcements
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(90)
    @MethodSource
    void disableAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleAllAnnouncementsCommand.ID);
    }

    static Stream<String> disableAnnouncements() {
        return Stream.of("wyłącz wszystkie komunikaty", "nie chcę już żadnych komunikatów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(92)
    @MethodSource
    void setReminder(String input) throws InterruptedException {
        assertRouted(input, SetReminderCommand.ID);
    }

    static Stream<String> setReminder() {
        return Stream.of("ustaw przypomnienie zatankować na następnym przystanku");
    }

    // =========================================================================
    // UI panels - test a representative sample (they share similar vocabulary)
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(100)
    @MethodSource
    void galaxyMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenGalaxyMapCommand.ID);
    }

    static Stream<String> galaxyMap() {
        return Stream.of("otwórz mapę galaktyki", "pokaż mapę galaktyki", "wyświetl mi mapę galaktyki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(101)
    @MethodSource
    void systemMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenSystemMapCommand.ID);
    }

    static Stream<String> systemMap() {
        return Stream.of("otwórz mapę lokalną", "pokaż mapę systemu", "wyświetl mapę układu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(102)
    @MethodSource
    void navigationPanel(String input) throws InterruptedException {
        assertRouted(input, ShowNavigationPanelCommand.ID);
    }

    static Stream<String> navigationPanel() {
        return Stream.of("pokaż panel nawigacji", "otwórz panel nawigacyjny");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(103)
    @MethodSource
    void modulesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowModulesPanelCommand.ID);
    }

    static Stream<String> modulesPanel() {
        return Stream.of("pokaż panel modułów", "otwórz panel modułów", "wyświetl panel modułów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(104)
    @MethodSource
    void statusPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStatusPanelCommand.ID);
    }

    static Stream<String> statusPanel() {
        return Stream.of("pokaż panel statusu", "wyświetl panel statusu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(105)
    @MethodSource
    void inventoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInventoryPanelCommand.ID);
    }

    static Stream<String> inventoryPanel() {
        return Stream.of("pokaż panel ekwipunku", "wyświetl panel ekwipunku");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(106)
    @MethodSource
    void closePanel(String input) throws InterruptedException {
        assertRouted(input, ExitCloseCommand.ID);
    }

    static Stream<String> closePanel() {
        return Stream.of("wyjdź i zamknij panel", "zamknij panel");
    }

    // =========================================================================
    // Queries - use primary phrase from each entry
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(200)
    @MethodSource
    void queryCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCurrentLocationQuery.ID);
    }

    static Stream<String> queryCurrentLocation() {
        return Stream.of(
                "Gdzie teraz jesteśmy?",
                "jaka jest nasza lokalizacja",
                "gdzie jesteśmy",
                "jak długo trwa dzień w tym miejscu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(202)
    @MethodSource
    void queryShipLoadout(String input) throws InterruptedException {
        assertRouted(input, AnalyzeShipLoadoutQuery.ID);
    }

    static Stream<String> queryShipLoadout() {
        return Stream.of(
                "konfiguracja statku",
                "czym lecę",
                "wyposażenie statku",
                "czy mamy zamontowany czerpak paliwa",
                "czy mamy zamontowaną broń",
                "jaką broń mamy zamontowaną",
                "czy mamy zamontowaną rafinerię");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(203)
    @MethodSource
    void queryCargoHold(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCargoHoldQuery.ID);
    }

    static Stream<String> queryCargoHold() {
        return Stream.of("ładownia", "co przewozimy", "co tam mamy w ładowni");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(204)
    @MethodSource
    void queryPlottedRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeRouterQuery.ID);
    }

    static Stream<String> queryPlottedRoute() {
        return Stream.of(
                "wyznaczona trasa",
                "ile skoków zostało",
                "ile skoków zostało do celu",
                "daleko jeszcze");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(205)
    @MethodSource
    void queryStationsInSystem(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStationsQuery.ID);
    }

    static Stream<String> queryStationsInSystem() {
        return Stream.of(
                "stacje w systemie",
                "jakie są stacje",
                "pobliskie stacje",
                "czy są tu jakieś stacje albo porty",
                "czy w tym układzie są jakieś porty");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(206)
    @MethodSource
    void queryStellarObjects(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarObjectsQuery.ID);
    }

    static Stream<String> queryStellarObjects() {
        return Stream.of(
                "Na których planetach albo księżycach w tym systemie można lądować?",
                "Czy w tym układzie są pierścienie lodowe?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(207)
    @MethodSource
    void queryStellarSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarSignalsQuery.ID);
    }

    static Stream<String> queryStellarSignals() {
        return Stream.of(
                "Jakie sygnały są w tym systemie?",
                "Jakie sygnały widzisz?",
                "Czy w tym systemie są strefy wydobycia?",
                "Sygnały w systemie?",
                "Co jest w tym układzie?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(208)
    @MethodSource
    void queryBioScanProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioScansStarSystemQuery.ID);
    }

    static Stream<String> queryBioScanProgress() {
        return Stream.of(
                "Które planety wymagają jeszcze skanów biologicznych?",
                "na których planetach zostały nam skany biologiczne");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(209)
    @MethodSource
    void queryExobiologySamples(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioSamplesPlanetSurfaceQuery.ID);
    }

    static Stream<String> queryExobiologySamples() {
        return Stream.of(
                "Jakie skany biologiczne już ukończyliśmy?",
                "Jakie organizmy zostały nam jeszcze do przeskanowania?",
                "Co biologicznego musimy jeszcze przeskanować na tej planecie?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(210)
    @MethodSource
    void queryPlayerProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzePlayerProfileQuery.ID);
    }

    static Stream<String> queryPlayerProfile() {
        return Stream.of(
                "profil gracza",
                "profil komandora, podsumuj rangi",
                "profil gracza, podsumuj postępy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(211)
    @MethodSource
    void queryCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> queryCarrierStatus() {
        return Stream.of(
                "Jaki zasięg ma nasz lotniskowiec?",
                "Jaki jest stan paliwa mojego lotniskowca?",
                "Jak długo utrzymamy lotniskowiec z obecnych środków?",
                "Jak daleko może skoczyć lotniskowiec przy obecnym zapasie trytu?",
                "ile trytu ma lotniskowiec",
                "jaki jest stan paliwa lotniskowca",
                "poziom trytu");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(213)
    @MethodSource
    void queryDistanceToCarrier(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromFleetCarrierQuery.ID);
    }

    static Stream<String> queryDistanceToCarrier() {
        return Stream.of(
                "Jak daleko jesteśmy od lotniskowca?",
                "Odległość do lotniskowca?",
                "Jak daleko jest lotniskowiec?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(214)
    @MethodSource
    void queryFsdTarget(String input) throws InterruptedException {
        assertRouted(input, AnalyzeFsdTargetQuery.ID);
    }

    static Stream<String> queryFsdTarget() {
        return Stream.of("cel FSD", "jaką gwiazdę mamy na celu", "informacje o następnym skoku");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(215)
    @MethodSource
    void queryExplorationProfits(String input) throws InterruptedException {
        assertRouted(input, AnalyzeExplorationProfitsQuery.ID);
    }

    static Stream<String> queryExplorationProfits() {
        return Stream.of(
                "Ile można zarobić na eksploracji w tym systemie?",
                "Jaki jest potencjalny zysk z eksploracji w tym układzie?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(216)
    @MethodSource
    void queryTime(String input) throws InterruptedException {
        assertRouted(input, TimeQuery.ID);
    }

    static Stream<String> queryTime() {
        return Stream.of("aktualny czas", "która godzina", "możesz mi powiedzieć, która jest godzina");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(217)
    @MethodSource
    void querySystemSecurity(String input) throws InterruptedException {
        assertRouted(input, AnalyzeSystemSecurityQuery.ID);
    }

    static Stream<String> querySystemSecurity() {
        return Stream.of("bezpieczeństwo systemu", "kto kontroluje ten system", "jaka frakcja tu dominuje");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(218)
    @MethodSource
    void queryStationDetails(String input) throws InterruptedException {
        assertRouted(input, StationDataQuery.ID);
    }

    static Stream<String> queryStationDetails() {
        return Stream.of(
                "szczegóły stacji",
                "jakie usługi są na tej stacji",
                "jakie są tu usługi",
                "informacje o stacji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(219)
    @MethodSource
    void queryMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyseMaterialsQuery.ID);
    }

    static Stream<String> queryMaterials() {
        return Stream.of("stan materiałów żelazo", "ile mamy żelaza", "ile mamy wanadu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(220)
    @MethodSource
    void queryPlanetMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMaterialsOnPlanetQuery.ID);
    }

    static Stream<String> queryPlanetMaterials() {
        return Stream.of("Jakie materiały są dostępne na tej planecie?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(221)
    @MethodSource
    void queryDistanceToBubble(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromTheBubbleQuery.ID);
    }

    static Stream<String> queryDistanceToBubble() {
        return Stream.of(
                "Jak daleko jesteśmy od bańki?",
                "Odległość do Ziemi",
                "Jak daleko jest Ziemia",
                "jak daleko do cywilizacji",
                "jak daleko do ziemi");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(224)
    @MethodSource
    void queryLastScan(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLastScanQuery.ID);
    }

    static Stream<String> queryLastScan() {
        return Stream.of("Przeanalizuj najnowszy skan");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(225)
    @MethodSource
    void queryReminder(String input) throws InterruptedException {
        assertRouted(input, RemindTargetDestinationQuery.ID);
    }

    static Stream<String> queryReminder() {
        return Stream.of("przypomnienie", "jakie było przypomnienie", "czy mamy jakieś przypomnienia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(226)
    @MethodSource
    void queryCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> queryCarrierEta() {
        return Stream.of("Kiedy nasz lotniskowiec dotrze na miejsce?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(227)
    @MethodSource
    void queryGeoSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeGeologyInStarSystemQuery.ID);
    }

    static Stream<String> queryGeoSignals() {
        return Stream.of("sygnały geo", "sygnały geologiczne", "czy jest tu aktywność wulkaniczna");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(228)
    @MethodSource
    void queryLocalStations(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMarketsQuery.ID);
    }

    static Stream<String> queryLocalStations() {
        return Stream.of(
                "lokalne rynki",
                "rynki na stacjach i w osadach",
                "jakie rynki są na placówkach w tym systemie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(229)
    @MethodSource
    void queryTotalBounties(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBountiesCollectedQuery.ID);
    }

    static Stream<String> queryTotalBounties() {
        return Stream.of("nagrody za głowy", "suma nagród za głowy", "ile zebraliśmy z nagród za głowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(231)
    @MethodSource
    void queryBiomeAnalysis(String input) throws InterruptedException {
        assertRouted(input, BiomeAnalyzerQuery.ID);
    }

    static Stream<String> queryBiomeAnalysis() {
        return Stream.of("Przeanalizuj biom w tym układzie", "Analiza biomu planety A 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(232)
    @MethodSource
    void queryLastBioSample(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromLastBioSampleQuery.ID);
    }

    static Stream<String> queryLastBioSample() {
        return Stream.of(
                "Jaka jest odległość do ostatniej próbki biologicznej?",
                "Jak daleko jesteśmy od ostatniej próbki?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierRoute() {
        return Stream.of(
                "Przeanalizuj trasę lotniskowca",
                "Jaka jest trasa naszego lotniskowca?",
                "Ile skoków ma trasa lotniskowca?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierDestination() {
        return Stream.of("Dokąd zmierza lotniskowiec?", "Jaki jest ostateczny cel lotniskowca?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void querySetCarrierFuelReserve(String input) throws InterruptedException {
        assertRouted(input, SetCarrierFuelReserveCommand.ID);
    }

    static Stream<String> querySetCarrierFuelReserve() {
        return Stream.of(
                "Ustaw poziom rezerwy paliwa na 5000",
                "Ustaw rezerwę paliwa na 10000",
                "Rezerwa paliwa 15000",
                "Ustaw rezerwę paliwa na piętnaście tysięcy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(234)
    @MethodSource
    void disembark(String input) throws InterruptedException {
        assertRouted(input, DisembarkCommand.ID);
    }

    static Stream<String> disembark() {
        return Stream.of("wysiądź", "chcę wysiąść");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openCentralPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCentralPanelCommand.ID);
    }

    static Stream<String> openCentralPanel() {
        return Stream.of("Otwórz panel komandora", "otwórz panel centralny", "wyświetl panel dowódcy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openFighterPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFighterPanelCommand.ID);
    }

    static Stream<String> openFighterPanel() {
        return Stream.of("pokaż panel myśliwca", "wyświetl panel myśliwca");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(236)
    @MethodSource
    void fighterOpenOrders(String input) throws InterruptedException {
        assertRouted(input, FighterFireAtWillCommand.ID);
    }

    static Stream<String> fighterOpenOrders() {
        return Stream.of(
                "myśliwiec wolna ręka",
                "strzelaj do woli",
                "niech myśliwiec strzela, do czego chce");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(237)
    @MethodSource
    void fighterAttackTarget(String input) throws InterruptedException {
        assertRouted(input, FighterAttackTargetCommand.ID);
    }

    static Stream<String> fighterAttackTarget() {
        return Stream.of("myśliwiec atakuj mój cel", "myśliwiec, atakuj", "myśliwiec, skup się na moim celu");
    }

    // =========================================================================
    // Trade route
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(300)
    @MethodSource
    void cancelTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CancelTradeRouteCommand.ID);
    }

    static Stream<String> cancelTradeRoute() {
        return Stream.of(
                "anuluj trasę handlową",
                "przerwij nasz kurs handlowy",
                "wyczyść trasę handlową",
                "zapomnij o trasie handlowej");
    }

    // =========================================================================
    // Navigation - home system, clipboard, surface coordinates
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(305)
    @MethodSource
    void setHomeSystem(String input) throws InterruptedException {
        assertRouted(input, SetHomeSystemCommand.ID);
    }

    static Stream<String> setHomeSystem() {
        return Stream.of(
                "ustaw system domowy",
                "zrób z tego systemu nasz dom",
                "oznacz ten układ jako domowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(306)
    @MethodSource
    void navigateToHomeSystem(String input) throws InterruptedException {
        assertRouted(input, NavigateToHomeSystemCommand.ID);
    }

    static Stream<String> navigateToHomeSystem() {
        return Stream.of(
                "zabierz nas do domu",
                "nawiguj do domu",
                "wyznacz trasę do naszego systemu domowego",
                "lecimy do domu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(307)
    @MethodSource
    void navigateFromMemory(String input) throws InterruptedException {
        assertRouted(input, NavigateFromMemoryCommand.ID);
    }

    static Stream<String> navigateFromMemory() {
        return Stream.of("nawiguj z pamięci", "wklej z pamięci", "wyznacz trasę do systemu ze schowka");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(308)
    @MethodSource
    void navigateToCoordinates(String input) throws InterruptedException {
        assertRouted(input, NavigateToCoordinatesCommand.ID);
    }

    static Stream<String> navigateToCoordinates() {
        return Stream.of(
                "nawiguj do współrzędnych szerokość 12.5 długość 78.9",
                "zabierz mnie na szerokość 45.2 długość 130.7",
                "wyznacz kurs na powierzchni na szerokość minus 12.3 długość minus 40.5");
    }

    /**
     * The surface waypoint is useless without both halves of the fix, so assert lat and lon actually arrive.
     */
    @Test
    @Order(309)
    void navigateToCoordinatesCarriesLatAndLon() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "nawiguj do współrzędnych szerokość 12.5 długość 78.9", NavigateToCoordinatesCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(NavigateToCoordinatesCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + NavigateToCoordinatesCommand.ID),
                () -> assertEquals("12.5",
                        harness.lastArgument(NavigateToCoordinatesCommand.ID, "lat").orElse("<missing>"),
                        "Latitude was not passed to navigate_to_coordinates.lat"),
                () -> assertEquals("78.9",
                        harness.lastArgument(NavigateToCoordinatesCommand.ID, "lon").orElse("<missing>"),
                        "Longitude was not passed to navigate_to_coordinates.lon")
        );
    }

    // =========================================================================
    // Undock - "startuj" must mean the SHIP here, not a fighter / SRV / Nomad
    // (the command is visible only while docked; see LaunchShipDetachFromStationCommand)
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(310)
    @MethodSource
    void launchShipDetachFromStation(String input) throws InterruptedException {
        assertRouted(input, LaunchShipDetachFromStationCommand.ID);
    }

    static Stream<String> launchShipDetachFromStation() {
        return Stream.of(
                "oddokuj",
                "wystartuj statkiem",
                "startuj",
                "odłącz się od stacji",
                "zwolnij zaciski dokujące",
                "zabierz nas z tego lądowiska");
    }

    // =========================================================================
    // Combat targeting - subsystems and wing
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(315)
    @MethodSource
    void targetSubsystem(String input) throws InterruptedException {
        assertRouted(input, TargetSubsystemCommand.ID);
    }

    static Stream<String> targetSubsystem() {
        return Stream.of(
                "namierz ich elektrownię",
                "namierz FSD",
                "namierz napęd wroga",
                "namierz generator tarcz",
                "namierz podtrzymywanie życia");
    }

    /**
     * The subsystem name is the whole payload of this command, so assert it survives routing.
     */
    @Test
    @Order(316)
    void targetSubsystemCarriesTheSubsystemName() throws Exception {
        List<String> tools = harness.routeWithActionVisible("namierz rozdzielacz mocy",
                TargetSubsystemCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(TargetSubsystemCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + TargetSubsystemCommand.ID),
                () -> assertEquals("power distributor",
                        harness.lastArgument(TargetSubsystemCommand.ID, "key").orElse("<missing>"),
                        "The subsystem name was not passed to target_subsystem.key")
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(317)
    @MethodSource
    void targetWingman1(String input) throws InterruptedException {
        assertRouted(input, TargetWingman1Command.ID);
    }

    static Stream<String> targetWingman1() {
        return Stream.of(
                "namierz skrzydłowego jeden",
                "namierz skrzydłowego alfa",
                "wybierz pierwszego skrzydłowego");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(318)
    @MethodSource
    void targetWingman2(String input) throws InterruptedException {
        assertRouted(input, TargetWingman2Command.ID);
    }

    static Stream<String> targetWingman2() {
        return Stream.of(
                "namierz skrzydłowego dwa",
                "namierz skrzydłowego bravo",
                "wybierz drugiego skrzydłowego");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(319)
    @MethodSource
    void targetWingman3(String input) throws InterruptedException {
        assertRouted(input, TargetWingman3Command.ID);
    }

    static Stream<String> targetWingman3() {
        return Stream.of(
                "namierz skrzydłowego trzy",
                "namierz skrzydłowego charlie",
                "wybierz trzeciego skrzydłowego");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(320)
    @MethodSource
    void wingNavLock(String input) throws InterruptedException {
        assertRouted(input, WingNavLockCommand.ID);
    }

    static Stream<String> wingNavLock() {
        return Stream.of(
                "blokada nawigacji skrzydła",
                "zablokuj nawigację na moim skrzydłowym",
                "leć za moim skrzydłowym w supercruise",
                "uruchom blokadę nawigacji skrzydła");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(321)
    @MethodSource
    void selectFireGroupByNato(String input) throws InterruptedException {
        assertRouted(input, SelectFireGroupByNatoCommand.ID);
    }

    static Stream<String> selectFireGroupByNato() {
        return Stream.of(
                "wybierz grupę ogniową bravo",
                "przełącz na grupę ogniową alfa",
                "grupa ogniowa charlie");
    }

    /**
     * The NATO word must reach the command verbatim and in lower case - it is the group selector.
     */
    @Test
    @Order(322)
    void selectFireGroupCarriesTheNatoWord() throws Exception {
        List<String> tools = harness.routeWithActionVisible("przełącz na grupę ogniową bravo",
                SelectFireGroupByNatoCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(SelectFireGroupByNatoCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + SelectFireGroupByNatoCommand.ID),
                () -> assertEquals("bravo",
                        harness.lastArgument(SelectFireGroupByNatoCommand.ID, "key").orElse("<missing>"),
                        "The NATO word was not passed to select_fire_group_by_nato.key")
        );
    }

    // =========================================================================
    // Ship-launched fighter - deployment and orders
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(325)
    @MethodSource
    void deployFighter(String input) throws InterruptedException {
        assertRouted(input, DeployFighterCommand.ID);
    }

    static Stream<String> deployFighter() {
        return Stream.of(
                "wypuść myśliwiec",
                "wystrzel myśliwiec",
                "wyprowadź myśliwiec z hangaru",
                "wystartuj myśliwiec pokładowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(326)
    @MethodSource
    void fighterDefend(String input) throws InterruptedException {
        assertRouted(input, FighterDefendCommand.ID);
    }

    static Stream<String> fighterDefend() {
        return Stream.of("myśliwiec broń statku", "rozkaż myśliwcowi mnie bronić", "myśliwiec tryb obronny");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(327)
    @MethodSource
    void fighterHoldFire(String input) throws InterruptedException {
        assertRouted(input, FighterHoldFireCommand.ID);
    }

    static Stream<String> fighterHoldFire() {
        return Stream.of(
                "myśliwiec wstrzymaj ogień",
                "powiedz myśliwcowi, żeby przerwał ogień",
                "myśliwiec nie strzelaj");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(328)
    @MethodSource
    void fighterReturnToShip(String input) throws InterruptedException {
        assertRouted(input, FighterReturnToShipCommand.ID);
    }

    static Stream<String> fighterReturnToShip() {
        return Stream.of("odwołaj myśliwiec", "myśliwiec wracaj na statek", "każ myśliwcowi zadokować");
    }

    // =========================================================================
    // SRV / Nomad / on foot
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(330)
    @MethodSource
    void driveAssist(String input) throws InterruptedException {
        assertRouted(input, DriveAssistCommand.ID);
    }

    static Stream<String> driveAssist() {
        return Stream.of(
                "asystent jazdy",
                "przełącz asystenta jazdy",
                "włącz asystenta jazdy",
                "wyłącz wspomaganie jazdy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(331)
    @MethodSource
    void recoverSrv(String input) throws InterruptedException {
        assertRouted(input, RecoverSrvVehicleGetOnBoardShipCommand.ID);
    }

    static Stream<String> recoverSrv() {
        return Stream.of(
                "odzyskaj SRV",
                "wejdź na pokład statku",
                "wstaw łazik z powrotem do hangaru",
                "zadokuj SRV");
    }

    /**
     * Nomad is aerial but reports as an SRV; "launch" here must not reach the fighter or the ship undock.
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(332)
    @MethodSource
    void launchNomad(String input) throws InterruptedException {
        assertRouted(input, LaunchNomadCommand.ID);
    }

    static Stream<String> launchNomad() {
        return Stream.of(
                "wypuść nomada",
                "wystartuj nomada",
                "wyślij zwiadowcę planetarnego",
                "wyślij zwiadowcę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(333)
    @MethodSource
    void returnToSurface(String input) throws InterruptedException {
        assertRouted(input, ReturnToSurfaceCommand.ID);
    }

    static Stream<String> returnToSurface() {
        return Stream.of(
                "wróć na powierzchnię",
                "odbierz mnie",
                "sprowadź statek do mnie",
                "przywołaj statek na moją pozycję");
    }

    // =========================================================================
    // Traders
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(340)
    @MethodSource
    void findRawMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindRawMaterialTraderCommand.ID);
    }

    static Stream<String> findRawMaterialTrader() {
        return Stream.of(
                "znajdź handlarza surowymi materiałami",
                "najbliższy handlarz surowcami",
                "gdzie możemy wymienić surowe materiały",
                "wyznacz trasę do handlarza surowymi materiałami");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(10)
    @MethodSource
    void startListening(String input) throws InterruptedException {
        assertRouted(input, WakeupCommand.ID);
    }

    static Stream<String> startListening() {
        return Stream.of("obudź się", "wstawaj już");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(11)
    @MethodSource
    void ignoreMe(String input) throws InterruptedException {
        assertRouted(input, SleepCommand.ID);
    }

    static Stream<String> ignoreMe() {
        return Stream.of("ignoruj mnie", "nie nasłuchuj", "idź spać", "przestań mnie na razie słuchać");
    }

    // =========================================================================
    // Commands and queries offered in a plain game state, untested until 2026-12-11. Those that need a
    // staged world (a FrameShift link, a list on the overlay, a construction site) follow at @Order(600).
    // =========================================================================

    // ---- Mining targets

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(400)
    @MethodSource
    void addMiningTarget(String input) throws InterruptedException {
        assertRouted(input, AddMiningTargetCommand.ID);
    }

    static Stream<String> addMiningTarget() {
        return Stream.of(
                "dodaj painite do celów wydobycia",
                "dodaj platynę jako cel wydobycia",
                "śledź diamenty niskotemperaturowe podczas prospekcji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(401)
    @MethodSource
    void removeMiningTarget(String input) throws InterruptedException {
        assertRouted(input, RemoveMiningTargetCommand.ID);
    }

    static Stream<String> removeMiningTarget() {
        return Stream.of(
                "usuń painite z celów wydobycia",
                "przestań śledzić platynę w prospektorze",
                "usuń cel wydobycia bromellit");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(402)
    @MethodSource
    void clearMiningTargets(String input) throws InterruptedException {
        assertRouted(input, ClearMiningTargetsCommand.ID);
    }

    static Stream<String> clearMiningTargets() {
        return Stream.of(
                "wyczyść cele wydobycia",
                "usuń wszystkie cele wydobycia",
                "opróżnij listę celów prospektora");
    }

    // ---- Search exclusions

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(403)
    @MethodSource
    void excludeStarSystemFromSearches(String input) throws InterruptedException {
        assertRouted(input, ExcludeStarSystemFromSearchesCommand.ID);
    }

    static Stream<String> excludeStarSystemFromSearches() {
        return Stream.of(
                "wyklucz ten system z wyszukiwania",
                "nie szukaj już w tym układzie",
                "ta stacja nie istnieje, wyklucz ten system z wyszukiwania");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(404)
    @MethodSource
    void allowStarSystemInSearchesAgain(String input) throws InterruptedException {
        assertRouted(input, AllowStarSystemInSearchesAgainCommand.ID);
    }

    static Stream<String> allowStarSystemInSearchesAgain() {
        return Stream.of(
                "dopuść znowu ten system do wyszukiwania",
                "przywróć ten układ do wyszukiwania",
                "odbanuj ten system");
    }

    // ---- Location bookmarks

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(405)
    @MethodSource
    void bookmarkCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, BookmarkCurrentLocationCommand.ID);
    }

    static Stream<String> bookmarkCurrentLocation() {
        return Stream.of(
                "dodaj to miejsce do zakładek",
                "zapisz ten punkt",
                "zapamiętaj to miejsce na później");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(406)
    @MethodSource
    void showLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, ShowLocationBookmarksCommand.ID);
    }

    static Stream<String> showLocationBookmarks() {
        return Stream.of("pokaż moje zakładki", "wymień zapisane lokalizacje", "otwórz moje zakładki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(407)
    @MethodSource
    void navigateToLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, NavigateToLocationBookmarkCommand.ID);
    }

    static Stream<String> navigateToLocationBookmark() {
        return Stream.of(
                "zabierz mnie do zakładki 3",
                "wyznacz trasę do zakładki drugiej",
                "leć do zakładki numer 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(408)
    @MethodSource
    void deleteLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, DeleteLocationBookmarkCommand.ID);
    }

    static Stream<String> deleteLocationBookmark() {
        return Stream.of("usuń zakładkę 4", "skasuj zakładkę numer dwa", "zapomnij zakładkę 1");
    }

    // ---- Fleet carrier route

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(409)
    @MethodSource
    void calculateFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateFleetCarrierRouteCommand.ID);
    }

    static Stream<String> calculateFleetCarrierRoute() {
        return Stream.of(
                "wyznacz trasę lotniskowca",
                "oblicz nową trasę dla lotniskowca",
                "zaplanuj trasę skoków lotniskowca");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(410)
    @MethodSource
    void clearFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, ClearFleetCarrierRouteCommand.ID);
    }

    static Stream<String> clearFleetCarrierRoute() {
        return Stream.of(
                "anuluj trasę lotniskowca",
                "wyczyść trasę lotniskowca",
                "przerwij podróż lotniskowca");
    }

    // ---- Trading

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(411)
    @MethodSource
    void calculateTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateTradeRouteCommand.ID);
    }

    static Stream<String> calculateTradeRoute() {
        return Stream.of(
                "oblicz trasę handlową",
                "znajdź mi zyskowną trasę handlową",
                "zaplanuj jakiś kurs handlowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(412)
    @MethodSource
    void monetizeRoute(String input) throws InterruptedException {
        assertRouted(input, MonetizeRouteCommand.ID);
    }

    static Stream<String> monetizeRoute() {
        return Stream.of("zarób na tej trasie", "znajdź coś do handlu po drodze", "zaróbmy trochę po drodze");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(413)
    @MethodSource
    void queryTradeRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeScheduleQuery.ID);
    }

    static Stream<String> queryTradeRoute() {
        return Stream.of("jaka jest nasza trasa handlowa", "czym handlujemy", "przeczytaj mi plan handlowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(414)
    @MethodSource
    void queryTradeProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeProfileQuery.ID);
    }

    static Stream<String> queryTradeProfile() {
        return Stream.of("jaki mam profil handlowy", "pokaż ustawienia handlu", "jakie są parametry handlu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(415)
    @MethodSource
    void tradeProfileSetBudget(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetBudgetCommand.ID);
    }

    static Stream<String> tradeProfileSetBudget() {
        return Stream.of(
                "ustaw budżet handlowy na 10 milionów",
                "zmień budżet początkowy w profilu handlowym na 5000000",
                "mój budżet handlowy to 2 miliony kredytów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(416)
    @MethodSource
    void tradeProfileSetMaxDistance(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxDistanceCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxDistance() {
        return Stream.of(
                "ustaw maksymalną odległość handlową na 1000 sekund świetlnych",
                "zmień maksymalną odległość w profilu handlowym na 500",
                "ustaw maksymalną odległość stacji w handlu na 2000 sekund świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(417)
    @MethodSource
    void tradeProfileSetMaxStops(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxStopsCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxStops() {
        return Stream.of(
                "ustaw maksymalną liczbę przystanków handlowych na 4",
                "zmień maksymalną liczbę przystanków w profilu handlowym na 3",
                "ogranicz trasę handlową do 5 przystanków");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(418)
    @MethodSource
    void tradeProfileTogglePermitSystems(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePermitSystemsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePermitSystems() {
        return Stream.of(
                "zezwól na systemy z pozwoleniem w trasach handlowych",
                "zablokuj systemy z pozwoleniem",
                "żadnych systemów z pozwoleniem przy szukaniu trasy handlowej");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(419)
    @MethodSource
    void tradeProfileTogglePlanetaryPorts(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePlanetaryPortsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePlanetaryPorts() {
        return Stream.of(
                "zezwól na porty planetarne",
                "zablokuj porty planetarne w trasie handlowej",
                "bez portów planetarnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(420)
    @MethodSource
    void tradeProfileToggleProhibitedCargo(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleProhibitedCargoCommand.ID);
    }

    static Stream<String> tradeProfileToggleProhibitedCargo() {
        return Stream.of(
                "zezwól na zakazany towar",
                "zablokuj nielegalny ładunek w trasach handlowych",
                "bez zakazanego towaru");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(421)
    @MethodSource
    void tradeProfileToggleStrongholds(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleStrongholdsCommand.ID);
    }

    static Stream<String> tradeProfileToggleStrongholds() {
        return Stream.of(
                "zezwól na twierdze",
                "zablokuj systemy z twierdzami",
                "żadnych twierdz na trasie handlowej");
    }

    // ---- Reminders and codex

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(422)
    @MethodSource
    void clearReminders(String input) throws InterruptedException {
        assertRouted(input, ClearRemindersCommand.ID);
    }

    static Stream<String> clearReminders() {
        return Stream.of(
                "wyczyść wszystkie przypomnienia",
                "usuń moje przypomnienia",
                "zapomnij o przypomnieniach");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(423)
    @MethodSource
    void setTimedReminder(String input) throws InterruptedException {
        assertRouted(input, SetTimedReminderCommand.ID);
    }

    static Stream<String> setTimedReminder() {
        return Stream.of(
                "przypomnij mi za 10 minut, żeby sprawdzić lotniskowiec",
                "ustaw minutnik na 5 minut, sprzedać ładunek",
                "za 15 minut przypomnij mi o tankowaniu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(424)
    @MethodSource
    void deleteCodexEntry(String input) throws InterruptedException {
        assertRouted(input, DeleteCodexEntryCommand.ID);
    }

    static Stream<String> deleteCodexEntry() {
        return Stream.of("usuń ten wpis z kodeksu", "przestań śledzić ten organizm", "usuń ten wpis");
    }

    // ---- Game UI - panels and navigation within them

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(425)
    @MethodSource
    void activateUiControl(String input) throws InterruptedException {
        assertRouted(input, ActivateUiControlCommand.ID);
    }

    static Stream<String> activateUiControl() {
        return Stream.of("aktywuj", "naciśnij wybierz", "wybierz tę opcję", "naciśnij ten przycisk");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(426)
    @MethodSource
    void cycleNextPage(String input) throws InterruptedException {
        assertRouted(input, CycleNextPageCommand.ID);
    }

    static Stream<String> cycleNextPage() {
        return Stream.of("strona do przodu", "następna strona karty", "przełącz stronę do przodu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(427)
    @MethodSource
    void cyclePreviousPage(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPageCommand.ID);
    }

    static Stream<String> cyclePreviousPage() {
        return Stream.of("strona do tyłu", "poprzednia strona karty", "przełącz stronę do tyłu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(428)
    @MethodSource
    void cycleNextPanel(String input) throws InterruptedException {
        assertRouted(input, CycleNextPanelCommand.ID);
    }

    static Stream<String> cycleNextPanel() {
        return Stream.of("następny panel", "przełącz na następny panel", "kolejny panel");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(429)
    @MethodSource
    void cyclePreviousPanel(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPanelCommand.ID);
    }

    static Stream<String> cyclePreviousPanel() {
        return Stream.of("poprzedni panel", "cofnij się o jeden panel", "przełącz na poprzedni panel");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(430)
    @MethodSource
    void displayRadarPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayRadarPanelCommand.ID);
    }

    static Stream<String> displayRadarPanel() {
        return Stream.of("otwórz radar", "wyświetl panel sensorów", "panel radaru");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(431)
    @MethodSource
    void showChatCommsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowChatCommsPanelCommand.ID);
    }

    static Stream<String> showChatCommsPanel() {
        return Stream.of("otwórz łączność", "pokaż panel czatu", "panel łączności");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(432)
    @MethodSource
    void showContactsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowContactsPanelCommand.ID);
    }

    static Stream<String> showContactsPanel() {
        return Stream.of("pokaż kontakty", "otwórz panel kontaktów", "kontakty");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(433)
    @MethodSource
    void showCrewPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCrewPanelCommand.ID);
    }

    static Stream<String> showCrewPanel() {
        return Stream.of("panel załogi", "otwórz panel załogi", "pokaż mi załogę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(434)
    @MethodSource
    void showEmailInboxPanel(String input) throws InterruptedException {
        assertRouted(input, ShowEmailInboxPanelCommand.ID);
    }

    static Stream<String> showEmailInboxPanel() {
        return Stream.of("otwórz moją skrzynkę odbiorczą", "pokaż moje wiadomości", "sprawdź pocztę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(435)
    @MethodSource
    void showFireGroupsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFireGroupsPanelCommand.ID);
    }

    static Stream<String> showFireGroupsPanel() {
        return Stream.of("otwórz panel grup ogniowych", "pokaż grupy ogniowe", "konfiguracja grup ogniowych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(436)
    @MethodSource
    void showHistoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowHistoryPanelCommand.ID);
    }

    static Stream<String> showHistoryPanel() {
        return Stream.of("otwórz historię łączności", "pokaż panel historii", "panel historii");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(437)
    @MethodSource
    void showInternalPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInternalPanelCommand.ID);
    }

    static Stream<String> showInternalPanel() {
        return Stream.of("otwórz panel wewnętrzny", "pokaż prawy panel", "panel wewnętrzny");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(438)
    @MethodSource
    void showSocialPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSocialPanelCommand.ID);
    }

    static Stream<String> showSocialPanel() {
        return Stream.of("panel społeczności", "otwórz listę znajomych", "pokaż panel społeczności");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(439)
    @MethodSource
    void showSquadronPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSquadronPanelCommand.ID);
    }

    static Stream<String> showSquadronPanel() {
        return Stream.of("panel eskadry", "otwórz panel eskadry", "pokaż moją eskadrę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(440)
    @MethodSource
    void showStationServicesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStationServicesPanelCommand.ID);
    }

    static Stream<String> showStationServicesPanel() {
        return Stream.of("otwórz usługi stacji", "usługi stacji", "pokaż menu usług stacji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(441)
    @MethodSource
    void showStoragePanel(String input) throws InterruptedException {
        assertRouted(input, ShowStoragePanelCommand.ID);
    }

    static Stream<String> showStoragePanel() {
        return Stream.of("otwórz magazyn", "pokaż zmagazynowane moduły", "panel magazynu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(442)
    @MethodSource
    void showTransactionsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowTransactionsPanelCommand.ID);
    }

    static Stream<String> showTransactionsPanel() {
        return Stream.of("panel transakcji", "otwórz panel transakcji", "pokaż moje transakcje");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(443)
    @MethodSource
    void showHudOverlay(String input) throws InterruptedException {
        assertRouted(input, ShowHudOverlayCommand.ID);
    }

    static Stream<String> showHudOverlay() {
        return Stream.of("pokaż nakładkę", "włącz nakładkę", "wyświetl nakładkę HUD");
    }

    // ---- Ship and SRV

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(444)
    @MethodSource
    void transferPowerToSystems(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShipSystemsCommand.ID);
    }

    static Stream<String> transferPowerToSystems() {
        return Stream.of("moc na systemy", "cztery pipsy na systemy", "cała moc na systemy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(445)
    @MethodSource
    void deployVehicleSrv(String input) throws InterruptedException {
        assertRouted(input, DeployVehicleSrvCommand.ID);
    }

    static Stream<String> deployVehicleSrv() {
        return Stream.of("wypuść SRV", "wyślij SRV", "zrzuć łazik", "wystaw Scaraba");
    }

    // ---- Finders - services, traders, brokers, markets

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(446)
    @MethodSource
    void findFuelStation(String input) throws InterruptedException {
        assertRouted(input, FindFuelStationCommand.ID);
    }

    static Stream<String> findFuelStation() {
        return Stream.of(
                "znajdź stację paliw",
                "gdzie mogę zatankować",
                "kończy nam się paliwo, znajdź stację");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(447)
    @MethodSource
    void findEncodedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindEncodedMaterialTraderCommand.ID);
    }

    static Stream<String> findEncodedMaterialTrader() {
        return Stream.of(
                "znajdź handlarza zakodowanymi materiałami",
                "najbliższy handlarz danymi",
                "gdzie mogę wymienić zakodowane materiały");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(448)
    @MethodSource
    void findManufacturedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindManufacturedMaterialTraderCommand.ID);
    }

    static Stream<String> findManufacturedMaterialTrader() {
        return Stream.of(
                "znajdź handlarza wytworzonymi materiałami",
                "najbliższy handlarz wytworzonymi materiałami",
                "gdzie mogę wymienić wytworzone materiały");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(449)
    @MethodSource
    void findGuardianTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindGuardianTechnologyBrokerCommand.ID);
    }

    static Stream<String> findGuardianTechnologyBroker() {
        return Stream.of(
                "znajdź brokera technologii strażników",
                "najbliższy broker technologii strażników",
                "gdzie mogę odblokować moduły strażników");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(450)
    @MethodSource
    void findHumanTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindHumanTechnologyBrokerCommand.ID);
    }

    static Stream<String> findHumanTechnologyBroker() {
        return Stream.of(
                "znajdź brokera technologii ludzkich",
                "najbliższy broker technologii ludzkich",
                "gdzie jest broker technologii z ludzkimi modułami");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(451)
    @MethodSource
    void findRecordCleaner(String input) throws InterruptedException {
        assertRouted(input, FindRecordCleanerCommand.ID);
    }

    static Stream<String> findRecordCleaner() {
        return Stream.of(
                "znajdź record cleanera",
                "gdzie mogę wyczyścić swoją złą sławę",
                "najbliższy record cleaner");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(452)
    @MethodSource
    void findVistaGenomics(String input) throws InterruptedException {
        assertRouted(input, FindVistaGenomicsCommand.ID);
    }

    static Stream<String> findVistaGenomics() {
        return Stream.of(
                "znajdź Vista Genomics",
                "gdzie mogę sprzedać moje dane egzobiologiczne",
                "najbliższa Vista Genomics");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(453)
    @MethodSource
    void findCommodity(String input) throws InterruptedException {
        assertRouted(input, FindCommodityCommand.ID);
    }

    static Stream<String> findCommodity() {
        return Stream.of(
                "gdzie mogę kupić złoto",
                "znajdź najtańszy tryt",
                "gdzie kupię pallad w promieniu 40 lat świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(454)
    @MethodSource
    void findWhereToSellCommodity(String input) throws InterruptedException {
        assertRouted(input, SellCommodityCommand.ID);
    }

    static Stream<String> findWhereToSellCommodity() {
        return Stream.of(
                "gdzie mogę sprzedać złoto",
                "znajdź najlepsze miejsce, żeby sprzedać mój tryt",
                "znajdź kupca na pallad w promieniu 50 lat świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(455)
    @MethodSource
    void findMissionCommodity(String input) throws InterruptedException {
        assertRouted(input, FindMissionCommodityCommand.ID);
    }

    static Stream<String> findMissionCommodity() {
        return Stream.of(
                "znajdź ładunek do misji",
                "gdzie kupię to, czego potrzebuje moja misja",
                "zdobądź towar do misji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(456)
    @MethodSource
    void findShipyard(String input) throws InterruptedException {
        assertRouted(input, FindShipyardCommand.ID);
    }

    static Stream<String> findShipyard() {
        return Stream.of(
                "znajdź stocznię sprzedającą Pythona",
                "która stocznia sprzedaje Anacondę",
                "znajdź najbliższą stocznię z Kraitem Mark Two");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(457)
    @MethodSource
    void findWhereToCollectRawMaterial(String input) throws InterruptedException {
        assertRouted(input, FindWhereToCollectRawMaterialCommand.ID);
    }

    static Stream<String> findWhereToCollectRawMaterial() {
        return Stream.of(
                "gdzie mogę farmić tellur",
                "znajdź drzewa mózgowe z polonem",
                "gdzie mogę zebrać antymon");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(458)
    @MethodSource
    void navigateToPlaceByName(String input) throws InterruptedException {
        assertRouted(input, NavigateToPlaceByNameCommand.ID);
    }

    static Stream<String> navigateToPlaceByName() {
        return Stream.of(
                "zabierz mnie do Shinrarta Dezhra",
                "wyznacz trasę do Jameson Memorial",
                "ustaw kurs na Colonię");
    }

    // ---- Combat - hunting grounds, wars, massacre missions

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(459)
    @MethodSource
    void findBountyHuntingGround(String input) throws InterruptedException {
        assertRouted(input, FindBountyHuntingGroundCommand.ID);
    }

    static Stream<String> findBountyHuntingGround() {
        return Stream.of(
                "znajdź łowisko piratów",
                "znajdź mi strefę wydobycia surowców w promieniu 50 lat świetlnych",
                "gdzie mogę polować na nagrody");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(460)
    @MethodSource
    void findConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindConflictZoneCommand.ID);
    }

    static Stream<String> findConflictZone() {
        return Stream.of(
                "znajdź strefę konfliktu",
                "znajdź wojnę, w której mogę powalczyć",
                "gdzie jest najbliższa strefa wojny");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(461)
    @MethodSource
    void findPowerConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindPowerConflictZoneCommand.ID);
    }

    static Stream<String> findPowerConflictZone() {
        return Stream.of(
                "znajdź strefę konfliktu powerplay",
                "gdzie walczy moje mocarstwo",
                "znajdź strefę wojny powerplay w promieniu 60 lat świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(462)
    @MethodSource
    void findPirateMassacreMissions(String input) throws InterruptedException {
        assertRouted(input, FindPirateMassacreMissionsCommand.ID);
    }

    static Stream<String> findPirateMassacreMissions() {
        return Stream.of(
                "znajdź misje eliminacji piratów",
                "gdzie mogę zebrać pakiet misji eliminacji",
                "znajdź zleceniodawców misji eliminacji w promieniu 100 lat świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(463)
    @MethodSource
    void navigateToPirateMissionProvider(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionProviderCommand.ID);
    }

    static Stream<String> navigateToPirateMissionProvider() {
        return Stream.of(
                "nawiguj do zleceniodawcy misji na piratów",
                "zabierz mnie do systemu zleceniodawcy misji",
                "wyznacz trasę tam, gdzie dostanę misje eliminacji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(464)
    @MethodSource
    void navigateToPirateMissionTarget(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionTargetCommand.ID);
    }

    static Stream<String> navigateToPirateMissionTarget() {
        return Stream.of(
                "nawiguj do celu misji na piratów",
                "zabierz mnie do systemu docelowego misji eliminacji",
                "leć do celu misji na piratów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(465)
    @MethodSource
    void forgetHuntingGround(String input) throws InterruptedException {
        assertRouted(input, ForgetHuntingGroundCommand.ID);
    }

    static Stream<String> forgetHuntingGround() {
        return Stream.of(
                "zapomnij to łowisko",
                "nie polecaj więcej tego systemu na polowanie",
                "zapomnij o tym łowisku");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(466)
    @MethodSource
    void scanJournalsForHuntingGrounds(String input) throws InterruptedException {
        assertRouted(input, ScanJournalsForHuntingGroundsCommand.ID);
    }

    static Stream<String> scanJournalsForHuntingGrounds() {
        return Stream.of(
                "przeszukaj moje dzienniki w poszukiwaniu łowisk",
                "naucz się łowisk z moich dzienników",
                "przeczytaj moje stare dzienniki i znajdź strefy wydobycia");
    }

    // ---- Music

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(467)
    @MethodSource
    void playMusic(String input) throws InterruptedException {
        assertRouted(input, PlayMusicCommand.ID);
    }

    static Stream<String> playMusic() {
        return Stream.of("puść jakąś muzykę", "wznów muzykę", "włącz muzykę", "zapuść coś z mojej muzyki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(468)
    @MethodSource
    void pauseMusic(String input) throws InterruptedException {
        assertRouted(input, PauseMusicCommand.ID);
    }

    static Stream<String> pauseMusic() {
        return Stream.of("wstrzymaj muzykę", "zatrzymaj muzykę", "ucisz muzykę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(469)
    @MethodSource
    void nextMusicTrack(String input) throws InterruptedException {
        assertRouted(input, NextMusicTrackCommand.ID);
    }

    static Stream<String> nextMusicTrack() {
        return Stream.of("następny utwór", "pomiń tę piosenkę", "poproszę następną piosenkę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(470)
    @MethodSource
    void previousMusicTrack(String input) throws InterruptedException {
        assertRouted(input, PreviousMusicTrackCommand.ID);
    }

    static Stream<String> previousMusicTrack() {
        return Stream.of("poprzedni utwór", "cofnij o jedną piosenkę", "puść poprzednią piosenkę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(471)
    @MethodSource
    void restartMusicPlaylist(String input) throws InterruptedException {
        assertRouted(input, RestartMusicPlaylistCommand.ID);
    }

    static Stream<String> restartMusicPlaylist() {
        return Stream.of(
                "zacznij playlistę od nowa",
                "puść muzykę od początku",
                "wróć na początek playlisty");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(472)
    @MethodSource
    void shuffleMusic(String input) throws InterruptedException {
        assertRouted(input, ShuffleMusicCommand.ID);
    }

    static Stream<String> shuffleMusic() {
        return Stream.of(
                "przetasuj muzykę",
                "graj muzykę losowo",
                "graj muzykę po kolei",
                "puszczaj utwory w losowej kolejności");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(473)
    @MethodSource
    void playMusicTrackByName(String input) throws InterruptedException {
        assertRouted(input, PlayMusicTrackByNameCommand.ID);
    }

    static Stream<String> playMusicTrackByName() {
        return Stream.of("puść piosenkę Rocket Man", "puść Bohemian Rhapsody", "zagraj utwór Starlight");
    }

    // ---- Announcement switches

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(474)
    @MethodSource
    void toggleCargoScoopPickupAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopPickupAnnouncementsCommand.ID);
    }

    static Stream<String> toggleCargoScoopPickupAnnouncements() {
        return Stream.of(
                "wyłącz komunikaty czerpaka ładunku",
                "mów, co zbiera czerpak ładunku",
                "przestań mi mówić, co zebrał czerpak");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(475)
    @MethodSource
    void toggleDiscoveryAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleDiscoveryAnnouncementsCommand.ID);
    }

    static Stream<String> toggleDiscoveryAnnouncements() {
        return Stream.of(
                "wyłącz komunikaty o odkryciach",
                "komunikaty o odkryciach włączone",
                "przestań ogłaszać odkrycia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(476)
    @MethodSource
    void toggleMiningAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleMiningAnnouncementsCommand.ID);
    }

    static Stream<String> toggleMiningAnnouncements() {
        return Stream.of(
                "komunikaty o wydobyciu wyłączone",
                "włącz komunikaty o wydobyciu",
                "dość komunikatów o wydobyciu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(477)
    @MethodSource
    void togglePlanetaryApproachAnnouncements(String input) throws InterruptedException {
        assertRouted(input, TogglePlanetaryApproachAnnouncementsCommand.ID);
    }

    static Stream<String> togglePlanetaryApproachAnnouncements() {
        return Stream.of(
                "wyłącz komunikaty o podejściu do planety",
                "włącz odprawę przed podejściem do planety",
                "przestań robić odprawy przy podejściu do planety");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(479)
    @MethodSource
    void toggleRadio(String input) throws InterruptedException {
        assertRouted(input, ToggleRadioCommand.ID);
    }

    static Stream<String> toggleRadio() {
        return Stream.of("wyłącz radio", "radio włączone", "wycisz komunikację radiową");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(480)
    @MethodSource
    void toggleRouteAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRouteAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRouteAnnouncements() {
        return Stream.of(
                "komunikaty o trasie wyłączone",
                "włącz komunikaty o trasie",
                "przestań zapowiadać skoki",
                "nie mów mi już o każdym skoku na trasie");
    }

    // ---- Queries

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(481)
    @MethodSource
    void queryCarriers(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarriersQuery.ID);
    }

    static Stream<String> queryCarriers() {
        return Stream.of(
                "czy są w tym systemie jakieś lotniskowce",
                "ile jest tu lotniskowców",
                "wymień lotniskowce w systemie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(482)
    @MethodSource
    void queryConstructionSiteProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeConstructionSiteQuery.ID);
    }

    static Stream<String> queryConstructionSiteProgress() {
        return Stream.of("jak idzie budowa", "czego jeszcze potrzebuje budowa", "postęp budowy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(483)
    @MethodSource
    void queryDistanceToBody(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceToStellarObjectQuery.ID);
    }

    static Stream<String> queryDistanceToBody() {
        return Stream.of("jak daleko do planety 3", "odległość do stacji", "jak daleko jest księżyc A 2");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(484)
    @MethodSource
    void queryLocalOutfitting(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLocalOutfittingQuery.ID);
    }

    static Stream<String> queryLocalOutfitting() {
        return Stream.of(
                "jakie moduły sprzedaje ta stacja",
                "pokaż tutejsze wyposażenie",
                "jakie ulepszenia statku są tu dostępne");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(485)
    @MethodSource
    void queryMissionsAndRewards(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMissionQuery.ID);
    }

    static Stream<String> queryMissionsAndRewards() {
        return Stream.of("jakie mamy aktywne misje", "przeczytaj dziennik misji", "jakie mamy misje");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(486)
    @MethodSource
    void queryPirateMission(String input) throws InterruptedException {
        assertRouted(input, AnalyzePirateMissionQuery.ID);
    }

    static Stream<String> queryPirateMission() {
        return Stream.of(
                "ile zabójstw zostało w misjach eliminacji",
                "postęp misji eliminacji",
                "ilu piratów muszę jeszcze zabić");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(487)
    @MethodSource
    void queryPopulation(String input) throws InterruptedException {
        assertRouted(input, AnalyzePopulationQuery.ID);
    }

    static Stream<String> queryPopulation() {
        return Stream.of(
                "jaka jest tu populacja",
                "ilu ludzi mieszka w tym układzie",
                "populacja tej stacji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(488)
    @MethodSource
    void querySelfDiagnostic(String input) throws InterruptedException {
        assertRouted(input, SelfDiagnosticQuery.ID);
    }

    static Stream<String> querySelfDiagnostic() {
        return Stream.of(
                "uruchom diagnostykę",
                "czy wszystko u ciebie działa prawidłowo",
                "sprawdź swoje połączenie");
    }

    // =========================================================================
    // Commands offered only in a world the harness stages (RoutingWorld): FrameShift connected, a list on the
    // overlay, a construction site, a catalogued body, a fuel detour. Untested until 2026-12-11.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(600)
    @MethodSource
    void frameShiftOpenPage(String input) throws InterruptedException {
        assertRouted(input, FrameShiftOpenPageCommand.ID);
    }

    static Stream<String> frameShiftOpenPage() {
        return Stream.of(
                "otwórz stronę z materiałami w FrameShift",
                "pokaż mi dashboard w frameshift",
                "przełącz FrameShift na wyszukiwarkę HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(601)
    @MethodSource
    void frameShiftFindHge(String input) throws InterruptedException {
        assertRouted(input, FrameShiftFindHgeCommand.ID);
    }

    static Stream<String> frameShiftFindHge() {
        return Stream.of(
                "użyj frameshift, żeby znaleźć military grade alloys",
                "zapytaj FrameShift, gdzie znaleźć pharmaceutical isolators",
                "znajdź w frameshift emisje wysokiej klasy z military grade alloys w promieniu 80 lat świetlnych");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(602)
    @MethodSource
    void showFrameShiftShipBuilds(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftShipBuildsCommand.ID);
    }

    static Stream<String> showFrameShiftShipBuilds() {
        return Stream.of(
                "pokaż moje buildy statków",
                "jakie buildy mam zapisane w FrameShift",
                "wymień moje buildy z frameshift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(603)
    @MethodSource
    void getFrameShiftPartsForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftPartsForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftPartsForCurrentShip() {
        return Stream.of(
                "zdobądź części do tego statku",
                "jakich modułów jeszcze brakuje temu statkowi",
                "użyj frameshift, żeby zrobić zakupy do tego statku");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(604)
    @MethodSource
    void getFrameShiftEngineeringForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftEngineeringForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftEngineeringForCurrentShip() {
        return Stream.of(
                "jaka inżynieria została na tym statku",
                "użyj frameshift do inżynierii tego statku",
                "jakiej inżynierii jeszcze potrzebuje ten statek");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(605)
    @MethodSource
    void findFrameShiftEngineer(String input) throws InterruptedException {
        assertRouted(input, FindFrameShiftEngineerCommand.ID);
    }

    static Stream<String> findFrameShiftEngineer() {
        return Stream.of(
                "kto może ulepszyć mój napęd FSD",
                "znajdź inżyniera od silników do stopnia piątego",
                "którzy inżynierowie zajmują się rozdzielaczem mocy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(606)
    @MethodSource
    void showFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftRoutesCommand.ID);
    }

    static Stream<String> showFrameShiftRoutes() {
        return Stream.of(
                "pokaż moje zapisane trasy",
                "jakie mam trasy w frameshift",
                "wymień trasy z frameshift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(607)
    @MethodSource
    void showFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudCommand.ID);
    }

    static Stream<String> showFrameShiftHud() {
        return Stream.of("włącz hud taktyczny", "pokaż hud frameshift", "korzystaj z hudu frameshift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(608)
    @MethodSource
    void hideFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, HideFrameShiftHudCommand.ID);
    }

    static Stream<String> hideFrameShiftHud() {
        return Stream.of(
                "wyłącz hud frameshift",
                "ukryj hud taktyczny",
                "przestań korzystać z hudu frameshift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(643)
    @MethodSource
    void setFrameShiftHudLayout(String input) throws InterruptedException {
        assertRouted(input, SetFrameShiftHudLayoutCommand.ID);
    }

    static Stream<String> setFrameShiftHudLayout() {
        return Stream.of(
                "przełącz na hud górniczy",
                "ustaw hud frameshift z powrotem na automatyczny",
                "ustaw hud frameshift na egzobiologię");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(644)
    @MethodSource
    void showFrameShiftHudLayoutForAMinute(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudLayoutForAMinuteCommand.ID);
    }

    static Stream<String> showFrameShiftHudLayoutForAMinute() {
        return Stream.of(
                "pokaż na minutę hud bojowy",
                "daj mi na minutę układ górniczy frameshift",
                "pokaż szybko na minutę hud powiadomień");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(645)
    @MethodSource
    void controlFrameShiftMirror(String input) throws InterruptedException {
        assertRouted(input, ControlFrameShiftMirrorCommand.ID);
    }

    static Stream<String> controlFrameShiftMirror() {
        return Stream.of(
                "pokaż lusterko",
                "zamknij lusterko",
                "wyświetl lusterko frameshift w kokpicie",
                "zabierz to lusterko, proszę",
                "czy lusterko jest teraz włączone");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(646)
    @MethodSource
    void captureFrameShiftSeatPosition(String input) throws InterruptedException {
        assertRouted(input, CaptureFrameShiftSeatPositionCommand.ID);
    }

    static Stream<String> captureFrameShiftSeatPosition() {
        return Stream.of(
                "zapisz pozycję fotela",
                "skalibruj mój fotel w VR",
                "zapamiętaj dla frameshift, gdzie jest mój fotel");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(647)
    @MethodSource
    void scrollFrameShiftPage(String input) throws InterruptedException {
        assertRouted(input, ScrollFrameShiftPageCommand.ID);
    }

    static Stream<String> scrollFrameShiftPage() {
        return Stream.of(
                "przewiń frameshift w dół",
                "przewiń stronę frameshift z powrotem w górę",
                "przewiń stronę frameshift na sam koniec");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(648)
    @MethodSource
    void scrollListOrFrameShiftPage(String input) throws InterruptedException {
        assertRouted(input, ScrollListOrFrameShiftPageCommand.ID);
    }

    static Stream<String> scrollListOrFrameShiftPage() {
        return Stream.of("przewiń w dół", "przewiń jeszcze trochę w dół", "przewiń z powrotem na samą górę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(609)
    @MethodSource
    void showFrameShiftPowerTargets(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftPowerTargetsCommand.ID);
    }

    static Stream<String> showFrameShiftPowerTargets() {
        return Stream.of(
                "pokaż moje cele powerplay",
                "które systemy mam zapisane jako cele powerplay",
                "wymień moje cele powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(610)
    @MethodSource
    void closeShipBuilds(String input) throws InterruptedException {
        assertRouted(input, CloseShipBuildsCommand.ID);
    }

    static Stream<String> closeShipBuilds() {
        return Stream.of("zamknij listę buildów", "koniec z buildami", "schowaj moje buildy statków");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(611)
    @MethodSource
    void getPartsForFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, GetPartsForFrameShiftBuildCommand.ID);
    }

    static Stream<String> getPartsForFrameShiftBuild() {
        return Stream.of(
                "zdobądź części do buildu drugiego",
                "gdzie kupię moduły do buildu 1",
                "zrób zakupy do buildu numer trzy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(612)
    @MethodSource
    void engineerFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, EngineerFrameShiftBuildCommand.ID);
    }

    static Stream<String> engineerFrameShiftBuild() {
        return Stream.of(
                "ulepsz build drugi u inżynierów",
                "których inżynierów potrzebuję do buildu 1",
                "zaplanuj inżynierię do buildu numer trzy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(613)
    @MethodSource
    void closeBuildPartsList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildPartsListCommand.ID);
    }

    static Stream<String> closeBuildPartsList() {
        return Stream.of("zamknij listę zakupów", "skończyliśmy zakupy", "wyczyść listę zakupów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(614)
    @MethodSource
    void closeBuildEngineeringList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildEngineeringListCommand.ID);
    }

    static Stream<String> closeBuildEngineeringList() {
        return Stream.of("zamknij plan inżynierii", "koniec z inżynierią", "usuń plan inżynierii z nakładki");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(615)
    @MethodSource
    void findTraderForFrameShiftEngineering(String input) throws InterruptedException {
        assertRouted(input, FindTraderForFrameShiftEngineeringCommand.ID);
    }

    static Stream<String> findTraderForFrameShiftEngineering() {
        return Stream.of(
                "znajdź handlarza po materiały do inżynierii",
                "gdzie wymienię się na materiały do inżynierii",
                "zabierz mnie do handlarza materiałami do planu inżynierii");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(616)
    @MethodSource
    void closeEngineersList(String input) throws InterruptedException {
        assertRouted(input, CloseEngineersListCommand.ID);
    }

    static Stream<String> closeEngineersList() {
        return Stream.of("zamknij listę inżynierów", "koniec z inżynierami", "schowaj inżynierów");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(617)
    @MethodSource
    void navigateToEngineer(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToEngineerCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToEngineer() {
        return Stream.of(
                "zabierz mnie do inżyniera numer dwa",
                "wyznacz trasę do inżyniera 1",
                "leć do inżyniera drugiego");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(618)
    @MethodSource
    void nextListPage(String input) throws InterruptedException {
        assertRouted(input, NextListPageCommand.ID);
    }

    static Stream<String> nextListPage() {
        return Stream.of("następna strona", "pokaż mi następną stronę listy", "przewiń listę w dół");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(619)
    @MethodSource
    void previousListPage(String input) throws InterruptedException {
        assertRouted(input, PreviousListPageCommand.ID);
    }

    static Stream<String> previousListPage() {
        return Stream.of("poprzednia strona", "pokaż poprzednią stronę listy", "przewiń listę w górę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(620)
    @MethodSource
    void navigateToListNumber(String input) throws InterruptedException {
        assertRouted(input, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToListNumber() {
        return Stream.of("zabierz mnie do numeru dwa", "leć do numeru 1", "wyznacz trasę do numeru drugiego");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(621)
    @MethodSource
    void closeHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, CloseHgeCandidatesCommand.ID);
    }

    static Stream<String> closeHgeCandidates() {
        return Stream.of("zamknij listę kandydatów", "koniec z kandydatami", "schowaj listę hge");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(622)
    @MethodSource
    void navigateToHgeCandidate(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToHgeCandidateCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToHgeCandidate() {
        return Stream.of(
                "zabierz mnie do drugiego kandydata",
                "wyznacz trasę do kandydata hge 3",
                "leć do kandydata numer jeden");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(623)
    @MethodSource
    void showHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, ShowHgeCandidatesCommand.ID);
    }

    static Stream<String> showHgeCandidates() {
        return Stream.of(
                "pokaż jeszcze raz kandydatów hge",
                "pokaż listę kandydatów",
                "przywróć wyniki z frameshift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(624)
    @MethodSource
    void closePowerTargetsList(String input) throws InterruptedException {
        assertRouted(input, ClosePowerTargetsListCommand.ID);
    }

    static Stream<String> closePowerTargetsList() {
        return Stream.of(
                "zamknij listę celów powerplay",
                "koniec z celami powerplay",
                "schowaj cele powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(625)
    @MethodSource
    void navigateToPowerTarget(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToPowerTargetCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToPowerTarget() {
        return Stream.of(
                "zabierz mnie do drugiego celu powerplay",
                "wyznacz trasę do celu powerplay 1",
                "leć do celu powerplay numer trzy");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(626)
    @MethodSource
    void closeFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, CloseFrameShiftRoutesCommand.ID);
    }

    static Stream<String> closeFrameShiftRoutes() {
        return Stream.of("zamknij listę tras", "koniec z trasami", "schowaj listę tras");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(627)
    @MethodSource
    void useFrameShiftRoute(String input) throws InterruptedException {
        assertRouted(input, UseFrameShiftRouteCommand.ID);
    }

    static Stream<String> useFrameShiftRoute() {
        return Stream.of("użyj trasy drugiej", "leć trasą 1", "wczytaj trasę numer dwa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(628)
    @MethodSource
    void closeLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, CloseLocationBookmarksCommand.ID);
    }

    static Stream<String> closeLocationBookmarks() {
        return Stream.of("zamknij zakładki", "koniec z zakładkami", "schowaj listę zakładek");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(629)
    @MethodSource
    void navigateToFrameShiftDestination(String input) throws InterruptedException {
        assertRouted(input, NavigateToFrameShiftDestinationCommand.ID);
    }

    static Stream<String> navigateToFrameShiftDestination() {
        return Stream.of("zabierz mnie tam", "wyznacz trasę do tamtego rynku", "lecimy tam");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(630)
    @MethodSource
    void dismissConstructionSite(String input) throws InterruptedException {
        assertRouted(input, DismissConstructionSiteCommand.ID);
    }

    static Stream<String> dismissConstructionSite() {
        return Stream.of(
                "skończyliśmy z placem budowy",
                "przestań śledzić plac budowy",
                "zapomnij o tej budowie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(631)
    @MethodSource
    void findConstructionSiteCommodity(String input) throws InterruptedException {
        assertRouted(input, FindConstructionCommodityCommand.ID);
    }

    static Stream<String> findConstructionSiteCommodity() {
        return Stream.of(
                "znajdź ładunek na budowę",
                "gdzie kupię to, czego jeszcze brakuje na budowie",
                "zdobądź ładunek do kolonizacji");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(632)
    @MethodSource
    void navigateToConstructionSite(String input) throws InterruptedException {
        assertRouted(input, NavigateToConstructionSiteCommand.ID);
    }

    static Stream<String> navigateToConstructionSite() {
        return Stream.of(
                "zabierz mnie z powrotem na plac budowy",
                "wyznacz kurs do składu kolonii",
                "wracamy na budowę");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(633)
    @MethodSource
    void flagExoMasterySystemHarvested(String input) throws InterruptedException {
        assertRouted(input, FlagExoMasterySystemHarvestedCommand.ID);
    }

    static Stream<String> flagExoMasterySystemHarvested() {
        return Stream.of(
                "zebraliśmy już próbki w całym tym systemie",
                "oznacz ten system jako już zebrany",
                "ten układ jest już zrobiony pod egzobiologię");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(634)
    @MethodSource
    void setCurrentBodyExobiologySurveyComplete(String input) throws InterruptedException {
        assertRouted(input, SetCurrentBodyExobiologySurveyCompleteCommand.ID);
    }

    static Stream<String> setCurrentBodyExobiologySurveyComplete() {
        return Stream.of(
                "pobraliśmy już próbki z tej planety",
                "oznacz skany biologiczne tutaj jako ukończone",
                "egzobiologia na tym ciele jest już ukończona");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(635)
    @MethodSource
    void navigateToExoMasterySite(String input) throws InterruptedException {
        assertRouted(input, NavigateToExoMasterySiteCommand.ID);
    }

    static Stream<String> navigateToExoMasterySite() {
        return Stream.of(
                "zabierz mnie do następnego miejsca egzobiologii",
                "wyznacz kurs na najbogatszy system egzobiologiczny",
                "następne miejsce exo mastery",
                "lecimy do kolejnego systemu z listy exo mastery");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(636)
    @MethodSource
    void plotRefuelStop(String input) throws InterruptedException {
        assertRouted(input, PlotRefuelStopCommand.ID);
    }

    static Stream<String> plotRefuelStop() {
        return Stream.of(
                "wyznacz postój na tankowanie",
                "zabierz mnie na postój na tankowanie",
                "leć zatankować na tej stacji, którą udało się znaleźć");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(637)
    @MethodSource
    void replotRoute(String input) throws InterruptedException {
        assertRouted(input, ReplotRouteCommand.ID);
    }

    static Stream<String> replotRoute() {
        return Stream.of("wyznacz trasę ponownie", "kontynuuj podróż do celu", "wznów trasę po tankowaniu");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(638)
    @MethodSource
    void moveHudOverlayToScreenSection(String input) throws InterruptedException {
        assertRouted(input, MoveHudOverlayToScreenSectionCommand.ID);
    }

    static Stream<String> moveHudOverlayToScreenSection() {
        return Stream.of(
                "przesuń nakładkę na górę",
                "daj nakładkę w lewy dolny róg",
                "przesuń HUD na wschód");
    }

    @Test
    @Order(639)
    void navigateToListNumberCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("zabierz mnie do numeru trzy", NavigateToListNumberCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(NavigateToListNumberCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + NavigateToListNumberCommand.ID),
                () -> assertEquals("3",
                        harness.lastArgument(NavigateToListNumberCommand.ID, "key").orElse("<missing>"),
                        "The number was not passed to navigate_to_list_number.key")
        );
    }

    @Test
    @Order(640)
    void useFrameShiftRouteCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("użyj trasy numer dwa", UseFrameShiftRouteCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(UseFrameShiftRouteCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + UseFrameShiftRouteCommand.ID),
                () -> assertEquals("2",
                        harness.lastArgument(UseFrameShiftRouteCommand.ID, "key").orElse("<missing>"),
                        "The number was not passed to use_frameshift_route.key")
        );
    }

    @Test
    @Order(641)
    void frameShiftOpenPageCarriesThePage() throws Exception {
        List<String> tools = harness.routeWithActionVisible("otwórz stronę z materiałami w FrameShift", FrameShiftOpenPageCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(FrameShiftOpenPageCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + FrameShiftOpenPageCommand.ID),
                () -> assertEquals("materials",
                        harness.lastArgument(FrameShiftOpenPageCommand.ID, "page").orElse("<missing>"),
                        "The page id was not passed to frameshift_open_page.page")
        );
    }

    @Test
    @Order(642)
    void moveOverlayCarriesTheDirection() throws Exception {
        List<String> tools = harness.routeWithActionVisible("przesuń nakładkę na górę", MoveHudOverlayToScreenSectionCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(MoveHudOverlayToScreenSectionCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + MoveHudOverlayToScreenSectionCommand.ID),
                () -> assertEquals("north",
                        harness.lastArgument(MoveHudOverlayToScreenSectionCommand.ID, "direction").orElse("<missing>"),
                        "The compass direction was not passed to move_hud_overlay_to_screen_section.direction")
        );
    }
}
