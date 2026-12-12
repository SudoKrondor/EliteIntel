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


@Tag("local-integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NaturalSpeechIntegrationTestUK {

    private final VegaRoutingHarness harness = new VegaRoutingHarness(Language.UK);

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
        return Stream.of("перебий", "перерви", "зупини мову", "припини говорити", "перервати", "відставити", "замовкни");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(13)
    @MethodSource
    void combatMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToCombatModeCommand.ID);
    }

    static Stream<String> combatMode() {
        return Stream.of("бойовий режим", "перемкнись у бойовий режим", "увімкни бойовий режим", "бойовий");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(14)
    @MethodSource
    void analysisMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToAnalysisModeCommand.ID);
    }

    static Stream<String> analysisMode() {
        return Stream.of("режим аналізу", "перемкнись у режим аналізу", "режим дослідника",
                "HUD аналізу", "увімкни режим аналізу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(15)
    @MethodSource
    void lookAhead(String input) throws InterruptedException {
        assertRouted(input, ResetHeadLookAheadCommand.ID);
    }

    static Stream<String> lookAhead() {
        return Stream.of("дивись вперед", "скинь погляд", "дивитись вперед", "огляд по центру");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(16)
    @MethodSource
    void honkTheSystem(String input) throws InterruptedException {
        assertRouted(input, RunSystemScanCommand.ID);
    }

    static Stream<String> honkTheSystem() {
        return Stream.of("досліджуй систему", "скануй систему", "відскануй систему", "обстеж систему");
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
        return Stream.of("стоп двигуни", "зупинись", "повний стоп",
                "заглуши двигуни", "скинь тягу", "нульова тяга", "зупини корабель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(21)
    @MethodSource
    void speed25(String input) throws InterruptedException {
        assertRouted(input, SetSpeed25Command.ID);
    }

    static Stream<String> speed25() {
        return Stream.of("чверть тяги", "25 відсотків", "малий хід");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(22)
    @MethodSource
    void speed50(String input) throws InterruptedException {
        assertRouted(input, SetSpeed50Command.ID);
    }

    static Stream<String> speed50() {
        return Stream.of("половина тяги", "50 відсотків", "пів швидкості");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(23)
    @MethodSource
    void speed75(String input) throws InterruptedException {
        assertRouted(input, SetSpeed75Command.ID);
    }

    static Stream<String> speed75() {
        return Stream.of("три чверті тяги", "75 відсотків", "три чверті швидкості");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(24)
    @MethodSource
    void speed100(String input) throws InterruptedException {
        assertRouted(input, SetSpeed100Command.ID);
    }

    static Stream<String> speed100() {
        return Stream.of("повна тяга", "100 відсотків", "повна швидкість", "максимальна тяга");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(25)
    @MethodSource
    void speedPlus(String input) throws InterruptedException {
        assertRouted(input, IncreaseSpeedCommand.ID);
    }

    static Stream<String> speedPlus() {
        return Stream.of("збільш швидкість на 10", "збільш швидкість на 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(26)
    @MethodSource
    void speedMinus(String input) throws InterruptedException {
        assertRouted(input, DecreaseSpeedCommand.ID);
    }

    static Stream<String> speedMinus() {
        return Stream.of("зменш швидкість на 10", "зменш швидкість на 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(27)
    @MethodSource
    void optimalSpeed(String input) throws InterruptedException {
        assertRouted(input, SetOptimalSpeedCommand.ID);
    }

    static Stream<String> optimalSpeed() {
        return Stream.of("встанови оптимальну швидкість", "оптимальна швидкість підходу");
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
        return Stream.of("стрибок у гіперпростір", "стрибок", "відходимо",
                "поїхали", "стрибок до наступної точки маршруту");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(31)
    @MethodSource
    void enterSupercruise(String input) throws InterruptedException {
        assertRouted(input, EnterSuperCruiseCommand.ID);
    }

    static Stream<String> enterSupercruise() {
        return Stream.of("увійти в суперкруїз", "увімкнути суперкруїз", "суперкруїз", "світлова швидкість", "активувати суперкруїз", "на форсаж");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(32)
    @MethodSource
    void dropFromSupercruise(String input) throws InterruptedException {
        assertRouted(input, DropFromSuperCruiseCommand.ID);
    }

    static Stream<String> dropFromSupercruise() {
        return Stream.of("виходь тут", "вихід", "вийти із суперкруїзу", "дроп");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(33)
    @MethodSource
    void navigateToMission(String input) throws InterruptedException {
        assertRouted(input, NavigateToMissionTargetCommand.ID);
    }

    static Stream<String> navigateToMission() {
        return Stream.of("лети до активної місії", "проклади маршрут до активної місії",
                "до активної місії", "лети до місії", "навігація до місії");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(34)
    @MethodSource
    void navigateToCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> navigateToCarrier() {
        return Stream.of("лети до флотського авіаносця", "повернутись до авіаносця", "веди нас до авіаносця");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(35)
    @MethodSource
    void cancelNavigation(String input) throws InterruptedException {
        assertRouted(input, CancelNavigationCommand.ID);
    }

    static Stream<String> cancelNavigation() {
        return Stream.of("скасуй навігацію", "перерви навігацію", "вимкни навігацію");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(36)
    @MethodSource
    void navigateToLandingZone(String input) throws InterruptedException {
        assertRouted(input, NavigateToLandingZoneCommand.ID);
    }

    static Stream<String> navigateToLandingZone() {
        return Stream.of("лети до зони посадки", "курс до зони посадки", "веди мене назад до зони посадки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(37)
    @MethodSource
    void targetDestination(String input) throws InterruptedException {
        assertRouted(input, TargetDestinationCommand.ID);
    }

    static Stream<String> targetDestination() {
        return Stream.of("обрати ціль призначення", "обрати пункт призначення");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(38)
    @MethodSource
    void clearActiveMissions(String input) throws InterruptedException {
        assertRouted(input, ClearActiveMissionsCommand.ID);
    }

    static Stream<String> clearActiveMissions() {
        return Stream.of("видали всі завдання", "видалити всі завдання");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(39)
    @MethodSource
    void nextTradeStop(String input) throws InterruptedException {
        assertRouted(input, NavigateToTradeStopCommand.ID);
    }

    static Stream<String> nextTradeStop() {
        return Stream.of("лети до наступної торгової зупинки", "до наступної торгової зупинки");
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
        return Stream.of("шасі", "випустити шасі", "опустити шасі", "розгорнути шасі", "готуйся до посадки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(41)
    @MethodSource
    void retractLandingGear(String input) throws InterruptedException {
        assertRouted(input, RetractLandingGearCommand.ID);
    }

    static Stream<String> retractLandingGear() {
        return Stream.of("прибрати шасі", "шасі вгору", "підняти шасі", "скласти шасі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(42)
    @MethodSource
    void requestDocking(String input) throws InterruptedException {
        assertRouted(input, RequestDockingCommand.ID);
    }

    static Stream<String> requestDocking() {
        return Stream.of("запит на стикування", "запроси майданчик", "запит на посадку",
                "зв'яжись із вежею та отримай посадковий майданчик",
                "запит дозволу на посадку", "запросити посадковий майданчик");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(43)
    @MethodSource
    void cargoScoop(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopCommand.ID);
    }

    static Stream<String> cargoScoop() {
        return Stream.of("відкрити вантажний ківш", "розгорнути вантажний ківш", "відкрити вантажний відсік", "відкрити двері вантажного відсіку", "вантажозабірник");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(44)
    @MethodSource
    void nightVision(String input) throws InterruptedException {
        assertRouted(input, ToggleNightVisionOnOffCommand.ID);
    }

    static Stream<String> nightVision() {
        return Stream.of("нічне бачення", "нічний зір", "увімкнути нічне бачення", "вимкнути нічне бачення");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(45)
    @MethodSource
    void lights(String input) throws InterruptedException {
        assertRouted(input, ToggleLightsOnOffCommand.ID);
    }

    static Stream<String> lights() {
        return Stream.of("фари", "увімкни світло", "вимкнути світло", "вогні", "увімкнути світло");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(46)
    @MethodSource
    void dismissShip(String input) throws InterruptedException {
        assertRouted(input, DismissShipToOrbitCommand.ID);
    }

    static Stream<String> dismissShip() {
        return Stream.of("відправити корабель", "прибери корабель", "корабель на орбіту", "відпусти корабель", "вільно");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(47)
    @MethodSource
    void taxi(String input) throws InterruptedException {
        assertRouted(input, TaxiToLandingPadCommand.ID);
    }

    static Stream<String> taxi() {
        return Stream.of("автопілот", "таксі", "автоматичне стикування", "автопосадка", "таксі", "авто таксі");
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
        return Stream.of("розгорнути зброю", "зброя готова", "до бою", "озброїтись");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(51)
    @MethodSource
    void retractHardpoints(String input) throws InterruptedException {
        assertRouted(input, RetractHardpointsCommand.ID);
    }

    static Stream<String> retractHardpoints() {
        return Stream.of("прибрати зброю", "зброю прибрати", "сховай зброю", "відбій");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(52)
    @MethodSource
    void deployHeatSink(String input) throws InterruptedException {
        assertRouted(input, DeployHeatSinkCommand.ID);
    }

    static Stream<String> deployHeatSink() {
        return Stream.of("випустити тепловідвід", "запустити тепловідвід", "скидання тепла");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(53)
    @MethodSource
    void selectHighestThreat(String input) throws InterruptedException {
        assertRouted(input, TargetHostileHighestThreatCommand.ID);
    }

    static Stream<String> selectHighestThreat() {
        return Stream.of("пріоритетна ціль", "ціль найбільша загроза", "наступний ворог", "вибрати ворога");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(54)
    @MethodSource
    void deployShieldPowerCell(String input) throws InterruptedException {
        assertRouted(input, DeployShieldCellCommand.ID);
    }

    static Stream<String> deployShieldPowerCell() {
        return Stream.of("активувати щитову комірку", "використати щитову комірку",
                "увімкнути щитову комірку", "банк щитових комірок", "запустити енергокомірку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(55)
    @MethodSource
    void deployChaff(String input) throws InterruptedException {
        assertRouted(input, DeployChaffCommand.ID);
    }

    static Stream<String> deployChaff() {
        return Stream.of("випусти пастки", "запусти пастки", "застосувати диполі", "вистрелити пастками", "запустити дипольні відбивачі", "скинь пастки");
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
        return Stream.of("енергію на щити", "максимум щитів", "посилити щити");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(61)
    @MethodSource
    void powerToEngines(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToEnginesCommand.ID);
    }

    static Stream<String> powerToEngines() {
        return Stream.of("енергію на двигуни", "максимум двигунів", "посилити двигуни");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(62)
    @MethodSource
    void powerToWeapons(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToWeaponsCommand.ID);
    }

    static Stream<String> powerToWeapons() {
        return Stream.of("енергію на зброю", "максимум зброї", "посилити зброю");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(63)
    @MethodSource
    void resetPower(String input) throws InterruptedException {
        assertRouted(input, EqualizePowerCommand.ID);
    }

    static Stream<String> resetPower() {
        return Stream.of("зрівноваж живлення", "баланс живлення", "скидання живлення", "розподілити живлення порівну");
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
        return Stream.of("Відкрий FSS і скануй.", "Виконати фільтроване спектральне сканування",
                "повне спектральне сканування", "сканування системи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(71)
    @MethodSource
    void navigateToNextBioSample(String input) throws InterruptedException {
        assertRouted(input, NavigateToBioSampleCodexEntryCommand.ID);
    }

    static Stream<String> navigateToNextBioSample() {
        return Stream.of("навігація до наступного біозразка", "навігація до наступної органіки", "навігація до запису кодексу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(72)
    @MethodSource
    void findMiningSite(String input) throws InterruptedException {
        assertRouted(input, FindMiningSiteCommand.ID);
    }

    static Stream<String> findMiningSite() {
        return Stream.of("знайди місце видобутку александриту в радіусі 300 світлових років",
                "знайди місце видобутку бромеліту в радіусі 1200 світлових років",
                "знайди астероїдне поле із золотом");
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
        return Stream.of("ввести пункт призначення авіаносця", "встановити пункт призначення авіаносця",
                "ввести наступний пункт призначення авіаносця");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(82)
    @MethodSource
    void findNearestCarrier(String input) throws InterruptedException {
        assertRouted(input, FindNearestFleetCarrierCommand.ID);
    }

    static Stream<String> findNearestCarrier() {
        return Stream.of("знайти найближчий флотський авіаносець", "найближчий авіаносець");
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
        return Stream.of("лети до авіаносця ескадрильї", "проклади маршрут до авіаносця ескадрильї", "проклади курс на авіаносець ескадрильї");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(240)
    @MethodSource
    void querySquadronCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> querySquadronCarrierStatus() {
        return Stream.of("статус авіаносця ескадрильї", "фінанси авіаносця ескадрильї",
                "баланс авіаносця ескадрильї", "як довго ми можемо експлуатувати авіаносець ескадрильї",
                "тритій авіаносця ескадрильї", "паливо авіаносця ескадрильї",
                "рівень палива авіаносця ескадрильї");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(242)
    @MethodSource
    void querySquadronCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierRoute() {
        return Stream.of("маршрут авіаносця ескадрильї", "скільки стрибків на маршруті авіаносця ескадрильї",
                "маршрут стрибків авіаносця ескадрильї");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(243)
    @MethodSource
    void querySquadronCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierDestination() {
        return Stream.of("куди летить авіаносець ескадрильї", "кінцевий пункт призначення авіаносця ескадрильї", "курс авіаносця ескадрильї");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(244)
    @MethodSource
    void querySquadronCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> querySquadronCarrierEta() {
        return Stream.of("час прибуття авіаносця ескадрильї", "коли прибуде авіаносець ескадрильї",
                "скільки чекати прибуття авіаносця ескадрильї");
    }

    // =========================================================================
    // Disambiguation: bare "carrier" phrases must reach the fleet-carrier COMMAND, not the squadron one.
    // Carrier QUERIES no longer split by owner - one tool each, owner resolved from the utterance
    // (see CarrierOwnershipTest), so a bare phrase and a "squadron" phrase share a tool by design.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(250)
    @MethodSource
    void bareCarrierDefaultsToFleet(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> bareCarrierDefaultsToFleet() {
        return Stream.of("лети до флотського авіаносця", "повернутись до авіаносця", "веди нас до авіаносця");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(251)
    @MethodSource
    void bareCarrierStatusRoutesToStatusQuery(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> bareCarrierStatusRoutesToStatusQuery() {
        return Stream.of("статус авіаносця", "баланс авіаносця", "кошти авіаносця");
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
        return Stream.of("вимкни всі оголошення");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(92)
    @MethodSource
    void setReminder(String input) throws InterruptedException {
        assertRouted(input, SetReminderCommand.ID);
    }

    static Stream<String> setReminder() {
        return Stream.of("встанови нагадування дозаправитись на наступній зупинці");
    }

    // =========================================================================
    // UI panels
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(100)
    @MethodSource
    void galaxyMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenGalaxyMapCommand.ID);
    }

    static Stream<String> galaxyMap() {
        return Stream.of("відкрити карту галактики", "показати карту галактики", "відобразити карту галактики");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(101)
    @MethodSource
    void systemMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenSystemMapCommand.ID);
    }

    static Stream<String> systemMap() {
        return Stream.of("відкрити локальну карту", "показати карту системи", "відобразити карту системи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(102)
    @MethodSource
    void navigationPanel(String input) throws InterruptedException {
        assertRouted(input, ShowNavigationPanelCommand.ID);
    }

    static Stream<String> navigationPanel() {
        return Stream.of("показати панель навігації", "відкрити панель навігації");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(103)
    @MethodSource
    void modulesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowModulesPanelCommand.ID);
    }

    static Stream<String> modulesPanel() {
        return Stream.of("показати панель модулів", "відкрити панель модулів", "відобразити панель модулів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(104)
    @MethodSource
    void statusPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStatusPanelCommand.ID);
    }

    static Stream<String> statusPanel() {
        return Stream.of("показати панель статусу", "відкрити панель статусу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(105)
    @MethodSource
    void inventoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInventoryPanelCommand.ID);
    }

    static Stream<String> inventoryPanel() {
        return Stream.of("показати панель інвентарю", "відкрити панель інвентарю");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(106)
    @MethodSource
    void closePanel(String input) throws InterruptedException {
        assertRouted(input, ExitCloseCommand.ID);
    }

    static Stream<String> closePanel() {
        return Stream.of("закрити панель", "вийти з панелі");
    }

    // =========================================================================
    // Queries
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(200)
    @MethodSource
    void queryCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCurrentLocationQuery.ID);
    }

    static Stream<String> queryCurrentLocation() {
        return Stream.of("Де ми зараз?", "яке наше місцезнаходження", "де ми", "скільки триває день тут");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(202)
    @MethodSource
    void queryShipLoadout(String input) throws InterruptedException {
        assertRouted(input, AnalyzeShipLoadoutQuery.ID);
    }

    static Stream<String> queryShipLoadout() {
        return Stream.of("чи є переробний модуль",
                "оснащення корабля",
                "обладнання корабля",
                "модулі корабля",
                "комплектація корабля",
                "на чому я лечу",
                "що встановлено на моєму кораблі",
                "що встановлено на кораблі",
                "чи є на борту паливозабірник",
                "чи встановлений паливозабірник",
                "чи є модуль забору палива",
                "чи є на борту зброя",
                "чи є на борту озброєння",
                "яка зброя встановлена",
                "яке озброєння встановлене",
                "чи є на борту переробник",
                "чи встановлений переробник"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(203)
    @MethodSource
    void queryCargoHold(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCargoHoldQuery.ID);
    }

    static Stream<String> queryCargoHold() {
        return Stream.of("вантажний відсік", "що ми веземо", "вміст вантажу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(204)
    @MethodSource
    void queryPlottedRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeRouterQuery.ID);
    }

    static Stream<String> queryPlottedRoute() {
        return Stream.of("прокладений маршрут", "залишок стрибків", "скільки стрибків до цілі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(205)
    @MethodSource
    void queryStationsInSystem(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStationsQuery.ID);
    }

    static Stream<String> queryStationsInSystem() {
        return Stream.of("станції в системі", "які станції", "найближчі станції",
                "чи є тут станції або порти", "чи є порти в цій зоряній системі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(206)
    @MethodSource
    void queryStellarObjects(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarObjectsQuery.ID);
    }

    static Stream<String> queryStellarObjects() {
        return Stream.of("Які планети чи місяці придатні для посадки в цій системі?",
                "Чи є крижані кільця в цій зоряній системі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(207)
    @MethodSource
    void queryStellarSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarSignalsQuery.ID);
    }

    static Stream<String> queryStellarSignals() {
        return Stream.of("Які сигнали є в цій системі?", "Які сигнали ти бачиш?",
                "Чи є цікаві сигнали?", "Сигнали системи?", "Що є в цій системі?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(208)
    @MethodSource
    void queryBioScanProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioScansStarSystemQuery.ID);
    }

    static Stream<String> queryBioScanProgress() {
        return Stream.of("Які планети ще потребують біологічного чи органічного сканування?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(209)
    @MethodSource
    void queryExobiologySamples(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioSamplesPlanetSurfaceQuery.ID);
    }

    static Stream<String> queryExobiologySamples() {
        return Stream.of("Які біосканування ми завершили на цій планеті?", "Які органічні об'єкти ще треба сканувати на цій планеті?", "Яка органіка чи біологія є на цій планеті");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(210)
    @MethodSource
    void queryPlayerProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzePlayerProfileQuery.ID);
    }

    static Stream<String> queryPlayerProfile() {
        return Stream.of("профіль гравця", "профіль гравця огляд рангів", "профіль гравця огляд прогресу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(211)
    @MethodSource
    void queryCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> queryCarrierStatus() {
        return Stream.of("Яка дальність дії нашого авіаносця?", "Який статус палива флотського авіаносця",
                "Як довго ми можемо працювати на поточних коштах?",
                "Як далеко може стрибнути авіаносець із поточним тритієм?", "тритій авіаносця", "паливо авіаносця",
                "скільки тритію на авіаносці", "рівень тритію", "Рівень палива авіаносця"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(213)
    @MethodSource
    void queryDistanceToCarrier(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromFleetCarrierQuery.ID);
    }

    static Stream<String> queryDistanceToCarrier() {
        return Stream.of("Як далеко ми від авіаносця?", "Відстань до флотського авіаносця?",
                "Як далеко флотський авіаносець?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(214)
    @MethodSource
    void queryFsdTarget(String input) throws InterruptedException {
        assertRouted(input, AnalyzeFsdTargetQuery.ID);
    }

    static Stream<String> queryFsdTarget() {
        return Stream.of("ціль фсд", "інформація про наступний стрибок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(215)
    @MethodSource
    void queryExplorationProfits(String input) throws InterruptedException {
        assertRouted(input, AnalyzeExplorationProfitsQuery.ID);
    }

    static Stream<String> queryExplorationProfits() {
        return Stream.of("Потенціал дослідницького прибутку в цій системі.",
                "Який потенціал дослідницького прибутку в цій системі?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(216)
    @MethodSource
    void queryTime(String input) throws InterruptedException {
        assertRouted(input, TimeQuery.ID);
    }

    static Stream<String> queryTime() {
        return Stream.of("поточний час", "котра година", "час UTC");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(217)
    @MethodSource
    void querySystemSecurity(String input) throws InterruptedException {
        assertRouted(input, AnalyzeSystemSecurityQuery.ID);
    }

    static Stream<String> querySystemSecurity() {
        return Stream.of("безпека системи", "хто контролює цю систему", "домінуюча фракція");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(218)
    @MethodSource
    void queryStationDetails(String input) throws InterruptedException {
        assertRouted(input, StationDataQuery.ID);
    }

    static Stream<String> queryStationDetails() {
        return Stream.of("деталі станції", "які послуги є на цій станції",
                "які послуги тут", "інформація про станцію");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(219)
    @MethodSource
    void queryMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyseMaterialsQuery.ID);
    }

    static Stream<String> queryMaterials() {
        return Stream.of("інвентар матеріалів залізо", "скільки заліза в нас", "скільки ванадію в нас");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(220)
    @MethodSource
    void queryPlanetMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMaterialsOnPlanetQuery.ID);
    }

    static Stream<String> queryPlanetMaterials() {
        return Stream.of("Які матеріали доступні на цій планеті?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(221)
    @MethodSource
    void queryDistanceToBubble(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromTheBubbleQuery.ID);
    }

    static Stream<String> queryDistanceToBubble() {
        return Stream.of("Як далеко ми від Бульбашки?", "Відстань до Землі", "Як далеко Земля",
                "як далеко до цивілізації", "як далеко до Землі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(224)
    @MethodSource
    void queryLastScan(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLastScanQuery.ID);
    }

    static Stream<String> queryLastScan() {
        return Stream.of("Проаналізуй останнє сканування");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(225)
    @MethodSource
    void queryReminder(String input) throws InterruptedException {
        assertRouted(input, RemindTargetDestinationQuery.ID);
    }

    static Stream<String> queryReminder() {
        return Stream.of("нагадування", "яке було нагадування", "чи є нагадування");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(226)
    @MethodSource
    void queryCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> queryCarrierEta() {
        return Stream.of("Який час прибуття нашого флотського авіаносця?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(227)
    @MethodSource
    void queryGeoSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeGeologyInStarSystemQuery.ID);
    }

    static Stream<String> queryGeoSignals() {
        return Stream.of("геосигнали", "геологічні сигнали", "вулканічна активність");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(228)
    @MethodSource
    void queryLocalStations(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMarketsQuery.ID);
    }

    static Stream<String> queryLocalStations() {
        return Stream.of("локальні ринки", "ринки на станціях і поселеннях", "ринки на аванпостах у системі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(229)
    @MethodSource
    void queryTotalBounties(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBountiesCollectedQuery.ID);
    }

    static Stream<String> queryTotalBounties() {
        return Stream.of("нагороди", "загальні нагороди", "скільки нагород");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(231)
    @MethodSource
    void queryBiomeAnalysis(String input) throws InterruptedException {
        assertRouted(input, BiomeAnalyzerQuery.ID);
    }

    static Stream<String> queryBiomeAnalysis() {
        return Stream.of("Проаналізуй біом цієї зоряної системи", "Аналіз біому для планети А 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(232)
    @MethodSource
    void queryLastBioSample(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromLastBioSampleQuery.ID);
    }

    static Stream<String> queryLastBioSample() {
        return Stream.of("відстань до останнього біозразка", "Як далеко ми від останнього біозразка");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierRoute() {
        return Stream.of("Що на маршруті авіаносця?", "Який маршрут нашого флотського авіаносця?",
                "Скільки стрибків на маршруті авіаносця?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierDestination() {
        return Stream.of("Куди летить наш авіаносець?", "Який кінцевий пункт призначення авіаносця?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void querySetCarrierFuelReserve(String input) throws InterruptedException {
        assertRouted(input, SetCarrierFuelReserveCommand.ID);
    }

    static Stream<String> querySetCarrierFuelReserve() {
        return Stream.of("Встанови рівень резерву палива на 5000", "Встанови резерв палива на 10000",
                "Резерв палива 15000", "Встанови резерв палива на п'ятнадцять тисяч");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(234)
    @MethodSource
    void disembark(String input) throws InterruptedException {
        assertRouted(input, DisembarkCommand.ID);
    }

    static Stream<String> disembark() {
        return Stream.of("висадитися");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openCentralPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCentralPanelCommand.ID);
    }

    static Stream<String> openCentralPanel() {
        return Stream.of("Відкрити панель командира", "відкрити центральну панель",
                "відкрити панель ролі", "відкрити наколінний планшет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openFighterPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFighterPanelCommand.ID);
    }

    static Stream<String> openFighterPanel() {
        return Stream.of("показати панель винищувача", "відкрити панель винищувача");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(236)
    @MethodSource
    void fighterOpenOrders(String input) throws InterruptedException {
        assertRouted(input, FighterFireAtWillCommand.ID);
    }

    static Stream<String> fighterOpenOrders() {
        return Stream.of("вільний вогонь", "вогонь на власний розсуд", "вогонь", "відкрити вогонь");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(237)
    @MethodSource
    void fighterAttackTarget(String input) throws InterruptedException {
        assertRouted(input, FighterAttackTargetCommand.ID);
    }

    static Stream<String> fighterAttackTarget() {
        return Stream.of("винищувач атакуй мою ціль", "атакуй мою ціль", "винищувач, зосередься на моїй цілі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(10)
    @MethodSource
    void startListening(String input) throws InterruptedException {
        assertRouted(input, WakeupCommand.ID);
    }

    static Stream<String> startListening() {
        return Stream.of("прокинься", "прокидайся");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(11)
    @MethodSource
    void ignoreMe(String input) throws InterruptedException {
        assertRouted(input, SleepCommand.ID);
    }

    static Stream<String> ignoreMe() {
        return Stream.of("ігноруй мене", "не слухай", "спи");
    }

    // =========================================================================
    // Commands added after this suite was written - brought level with EN (2026-12-11)
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(83)
    @MethodSource
    void openFleetCarrierPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayFleetCarrierManagementPanelCommand.ID);
    }

    static Stream<String> openFleetCarrierPanel() {
        return Stream.of("покажи панель авіаносця", "відкрий керування авіаносцем", "панель керування авіаносцем");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(86)
    @MethodSource
    void calculateNeutronRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateNeutronStarRouteCommand.ID);
    }

    static Stream<String> calculateNeutronRoute() {
        return Stream.of("розрахуй нейтронний маршрут з ефективністю 20", "розрахуй маршрут нейтронними зірками з ефективністю 60");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(87)
    @MethodSource
    void plotNextNeutronLeg(String input) throws InterruptedException {
        assertRouted(input, PlotRouteNextNeutronStarWaypointCommand.ID);
    }

    static Stream<String> plotNextNeutronLeg() {
        return Stream.of("веди мене до наступної нейтронної зірки", "проклади маршрут до наступної точки нейтронної зірки", "наступна нейтронна зірка");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(88)
    @MethodSource
    void clearNeutronStarRoute(String input) throws InterruptedException {
        assertRouted(input, ClearNeutronRouteCommand.ID);
    }

    static Stream<String> clearNeutronStarRoute() {
        return Stream.of("очисти нейтронний маршрут");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(300)
    @MethodSource
    void cancelTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CancelTradeRouteCommand.ID);
    }

    static Stream<String> cancelTradeRoute() {
        return Stream.of("скасуй торговий маршрут", "перерви наш торговий рейс", "очисти торговий маршрут", "забудь торговий маршрут");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(305)
    @MethodSource
    void setHomeSystem(String input) throws InterruptedException {
        assertRouted(input, SetHomeSystemCommand.ID);
    }

    static Stream<String> setHomeSystem() {
        return Stream.of("встанови домашню систему", "зроби цю систему нашим домом", "познач цю систему як домашню");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(306)
    @MethodSource
    void navigateToHomeSystem(String input) throws InterruptedException {
        assertRouted(input, NavigateToHomeSystemCommand.ID);
    }

    static Stream<String> navigateToHomeSystem() {
        return Stream.of("веди нас додому", "навігація додому", "проклади маршрут до нашої домашньої системи", "курс додому");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(307)
    @MethodSource
    void navigateFromMemory(String input) throws InterruptedException {
        assertRouted(input, NavigateFromMemoryCommand.ID);
    }

    static Stream<String> navigateFromMemory() {
        return Stream.of("навігація з пам'яті", "встав із пам'яті", "проклади маршрут до системи з буфера обміну");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(308)
    @MethodSource
    void navigateToCoordinates(String input) throws InterruptedException {
        assertRouted(input, NavigateToCoordinatesCommand.ID);
    }

    static Stream<String> navigateToCoordinates() {
        return Stream.of("лети до координат широта 12.5 довгота 78.9", "веди мене на широту 45.2 довготу 130.7", "проклади курс на поверхні до широти мінус 12.3 довготи мінус 40.5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(310)
    @MethodSource
    void launchShipDetachFromStation(String input) throws InterruptedException {
        assertRouted(input, LaunchShipDetachFromStationCommand.ID);
    }

    static Stream<String> launchShipDetachFromStation() {
        return Stream.of("відстикуйся", "запусти корабель", "злітай", "від'єднайся від станції", "відпусти стикувальні затискачі", "забери нас з цього майданчика");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(315)
    @MethodSource
    void targetSubsystem(String input) throws InterruptedException {
        assertRouted(input, TargetSubsystemCommand.ID);
    }

    static Stream<String> targetSubsystem() {
        return Stream.of("візьми на приціл їхню силову установку", "ціль FSD", "ціль ворожі двигуни", "наведись на генератор щитів", "ціль життєзабезпечення");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(317)
    @MethodSource
    void targetWingman1(String input) throws InterruptedException {
        assertRouted(input, TargetWingman1Command.ID);
    }

    static Stream<String> targetWingman1() {
        return Stream.of("ціль напарник один", "ціль напарник альфа", "вибери напарника номер один");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(318)
    @MethodSource
    void targetWingman2(String input) throws InterruptedException {
        assertRouted(input, TargetWingman2Command.ID);
    }

    static Stream<String> targetWingman2() {
        return Stream.of("ціль напарник два", "ціль напарник браво", "вибери напарника номер два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(319)
    @MethodSource
    void targetWingman3(String input) throws InterruptedException {
        assertRouted(input, TargetWingman3Command.ID);
    }

    static Stream<String> targetWingman3() {
        return Stream.of("ціль напарник три", "ціль напарник чарлі", "вибери напарника номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(320)
    @MethodSource
    void wingNavLock(String input) throws InterruptedException {
        assertRouted(input, WingNavLockCommand.ID);
    }

    static Stream<String> wingNavLock() {
        return Stream.of("навігаційна прив'язка до напарника", "зачепись за FSD мого напарника", "слідуй за напарником у суперкруїз", "увімкни прив'язку крила");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(321)
    @MethodSource
    void selectFireGroupByNato(String input) throws InterruptedException {
        assertRouted(input, SelectFireGroupByNatoCommand.ID);
    }

    static Stream<String> selectFireGroupByNato() {
        return Stream.of("вибери вогневу групу браво", "перемкнись на вогневу групу альфа", "вогнева група чарлі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(325)
    @MethodSource
    void deployFighter(String input) throws InterruptedException {
        assertRouted(input, DeployFighterCommand.ID);
    }

    static Stream<String> deployFighter() {
        return Stream.of("випусти винищувач", "запусти винищувач", "виведи винищувач", "запусти корабельний винищувач");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(326)
    @MethodSource
    void fighterDefend(String input) throws InterruptedException {
        assertRouted(input, FighterDefendCommand.ID);
    }

    static Stream<String> fighterDefend() {
        return Stream.of("винищувач, захищай корабель", "накажи винищувачу захищати мене", "винищувач, оборона");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(327)
    @MethodSource
    void fighterHoldFire(String input) throws InterruptedException {
        assertRouted(input, FighterHoldFireCommand.ID);
    }

    static Stream<String> fighterHoldFire() {
        return Stream.of("винищувач, припинити вогонь", "скажи винищувачу не стріляти", "винищувач, не стріляй");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(328)
    @MethodSource
    void fighterReturnToShip(String input) throws InterruptedException {
        assertRouted(input, FighterReturnToShipCommand.ID);
    }

    static Stream<String> fighterReturnToShip() {
        return Stream.of("відклич винищувач", "винищувач, повертайся на корабель", "накажи винищувачу пристикуватися");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(330)
    @MethodSource
    void driveAssist(String input) throws InterruptedException {
        assertRouted(input, DriveAssistCommand.ID);
    }

    static Stream<String> driveAssist() {
        return Stream.of("допомога керування", "перемкни асистент керування", "увімкни асистент керування", "вимкни допомогу керування");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(331)
    @MethodSource
    void recoverSrv(String input) throws InterruptedException {
        assertRouted(input, RecoverSrvVehicleGetOnBoardShipCommand.ID);
    }

    static Stream<String> recoverSrv() {
        return Stream.of("забери СРВ", "на борт корабля", "поверни баггі в ангар", "стикування СРВ");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(332)
    @MethodSource
    void launchNomad(String input) throws InterruptedException {
        assertRouted(input, LaunchNomadCommand.ID);
    }

    static Stream<String> launchNomad() {
        return Stream.of("випусти номад", "розгорни номад", "розгорни планетарний розвідник", "запусти розвідника");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(333)
    @MethodSource
    void returnToSurface(String input) throws InterruptedException {
        assertRouted(input, ReturnToSurfaceCommand.ID);
    }

    static Stream<String> returnToSurface() {
        return Stream.of("поверни корабель на поверхню", "забери мене", "спусти корабель до мене", "виклич корабель до моєї позиції");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(340)
    @MethodSource
    void findRawMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindRawMaterialTraderCommand.ID);
    }

    static Stream<String> findRawMaterialTrader() {
        return Stream.of("знайди торговця сировиною", "найближчий торговець сировиною", "де можна обміняти сировинні матеріали", "проклади маршрут до торговця сировиною");
    }

    @Test
    @Order(309)
    void navigateToCoordinatesCarriesLatAndLon() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "лети до координат широта 12.5 довгота 78.9", NavigateToCoordinatesCommand.ID);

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

    @Test
    @Order(316)
    void targetSubsystemCarriesTheSubsystemName() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "ціль розподільник живлення", TargetSubsystemCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(TargetSubsystemCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + TargetSubsystemCommand.ID),
                () -> assertEquals("power distributor",
                        harness.lastArgument(TargetSubsystemCommand.ID, "key").orElse("<missing>"),
                        "The subsystem name was not passed to target_subsystem.key")
        );
    }

    @Test
    @Order(322)
    void selectFireGroupCarriesTheNatoWord() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "перемкнись на вогневу групу браво", SelectFireGroupByNatoCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(SelectFireGroupByNatoCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + SelectFireGroupByNatoCommand.ID),
                () -> assertEquals("bravo",
                        harness.lastArgument(SelectFireGroupByNatoCommand.ID, "key").orElse("<missing>"),
                        "The NATO word was not passed to select_fire_group_by_nato.key")
        );
    }

    @Test
    @Order(86)
    void bareNeutronRouteDispatchesAtDefaultEfficiencyInsteadOfAsking() throws Exception {
        harness.restart();
        try {
            List<String> firstTurn = harness.routeWithActionVisible(
                    "розрахуй нейтронний маршрут", CalculateNeutronStarRouteCommand.ID);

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

    // =========================================================================
    // Commands and queries brought level with EN on 2026-12-11 (second pass): those offered in a plain game state.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(400)
    @MethodSource
    void addMiningTarget(String input) throws InterruptedException {
        assertRouted(input, AddMiningTargetCommand.ID);
    }

    static Stream<String> addMiningTarget() {
        return Stream.of("додай пейніт до цілей видобутку",
                "зроби платину ціллю видобутку",
                "відстежуй низькотемпературні алмази під час розвідки астероїдів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(401)
    @MethodSource
    void removeMiningTarget(String input) throws InterruptedException {
        assertRouted(input, RemoveMiningTargetCommand.ID);
    }

    static Stream<String> removeMiningTarget() {
        return Stream.of("прибери пейніт із цілей видобутку",
                "більше не відстежуй платину під час розвідки",
                "видали ціль видобутку бромеліт");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(402)
    @MethodSource
    void clearMiningTargets(String input) throws InterruptedException {
        assertRouted(input, ClearMiningTargetsCommand.ID);
    }

    static Stream<String> clearMiningTargets() {
        return Stream.of("очисти цілі видобутку",
                "прибери всі цілі видобутку",
                "спорожни список цілей розвідника");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(403)
    @MethodSource
    void excludeStarSystemFromSearches(String input) throws InterruptedException {
        assertRouted(input, ExcludeStarSystemFromSearchesCommand.ID);
    }

    static Stream<String> excludeStarSystemFromSearches() {
        return Stream.of("виключи цю систему з пошуку",
                "більше не шукай у цій системі",
                "цієї станції не існує, виключи цю систему з пошуку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(404)
    @MethodSource
    void allowStarSystemInSearchesAgain(String input) throws InterruptedException {
        assertRouted(input, AllowStarSystemInSearchesAgainCommand.ID);
    }

    static Stream<String> allowStarSystemInSearchesAgain() {
        return Stream.of("знову дозволь цю систему в пошуку",
                "включи цю систему назад у пошук",
                "поверни цю систему в результати пошуку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(405)
    @MethodSource
    void bookmarkCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, BookmarkCurrentLocationCommand.ID);
    }

    static Stream<String> bookmarkCurrentLocation() {
        return Stream.of("додай це місце в закладки",
                "збережи цю точку",
                "запиши це місце на потім");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(406)
    @MethodSource
    void showLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, ShowLocationBookmarksCommand.ID);
    }

    static Stream<String> showLocationBookmarks() {
        return Stream.of("покажи збережені закладки",
                "перелічи збережені локації",
                "відкрий мої закладки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(407)
    @MethodSource
    void navigateToLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, NavigateToLocationBookmarkCommand.ID);
    }

    static Stream<String> navigateToLocationBookmark() {
        return Stream.of("лети до закладки 3",
                "проклади маршрут до закладки два",
                "веди мене до закладки номер 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(408)
    @MethodSource
    void deleteLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, DeleteLocationBookmarkCommand.ID);
    }

    static Stream<String> deleteLocationBookmark() {
        return Stream.of("видали закладку 4",
                "прибери закладку номер два",
                "забудь закладку 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(409)
    @MethodSource
    void calculateFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateFleetCarrierRouteCommand.ID);
    }

    static Stream<String> calculateFleetCarrierRoute() {
        return Stream.of("проклади маршрут авіаносця",
                "розрахуй новий маршрут флотського авіаносця",
                "сплануй маршрут стрибків авіаносця");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(410)
    @MethodSource
    void clearFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, ClearFleetCarrierRouteCommand.ID);
    }

    static Stream<String> clearFleetCarrierRoute() {
        return Stream.of("скасуй маршрут авіаносця",
                "очисти маршрут флотського авіаносця",
                "перерви рейс авіаносця");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(411)
    @MethodSource
    void calculateTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateTradeRouteCommand.ID);
    }

    static Stream<String> calculateTradeRoute() {
        return Stream.of("розрахуй торговий маршрут",
                "знайди мені вигідний торговий маршрут",
                "сплануй торговий рейс");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(412)
    @MethodSource
    void monetizeRoute(String input) throws InterruptedException {
        assertRouted(input, MonetizeRouteCommand.ID);
    }

    static Stream<String> monetizeRoute() {
        return Stream.of("монетизуй цей маршрут",
                "знайди, чим поторгувати вздовж маршруту",
                "давай заробимо трохи грошей дорогою");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(413)
    @MethodSource
    void queryTradeRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeScheduleQuery.ID);
    }

    static Stream<String> queryTradeRoute() {
        return Stream.of("який у нас торговий маршрут",
                "чим ми торгуємо",
                "зачитай торговий план");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(414)
    @MethodSource
    void queryTradeProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeProfileQuery.ID);
    }

    static Stream<String> queryTradeProfile() {
        return Stream.of("який мій торговий профіль",
                "покажи налаштування торгівлі",
                "які параметри торгівлі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(415)
    @MethodSource
    void tradeProfileSetBudget(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetBudgetCommand.ID);
    }

    static Stream<String> tradeProfileSetBudget() {
        return Stream.of("встанови торговий бюджет 10 мільйонів",
                "зміни стартовий бюджет у торговому профілі на 5000000",
                "мій бюджет на торгівлю 2 мільйони кредитів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(416)
    @MethodSource
    void tradeProfileSetMaxDistance(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxDistanceCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxDistance() {
        return Stream.of("встанови максимальну відстань для торгівлі 1000 світлових секунд",
                "зміни максимальну відстань у торговому профілі на 500",
                "встанови максимальну відстань до станції для торгівлі 2000 світлових секунд");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(417)
    @MethodSource
    void tradeProfileSetMaxStops(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxStopsCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxStops() {
        return Stream.of("встанови максимум торгових зупинок 4",
                "зміни максимум зупинок у торговому профілі на 3",
                "обмеж торговий маршрут до 5 зупинок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(418)
    @MethodSource
    void tradeProfileTogglePermitSystems(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePermitSystemsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePermitSystems() {
        return Stream.of("дозволь системи з перепусткою в торгових маршрутах",
                "заблокуй системи, куди потрібна перепустка",
                "без систем з перепусткою в торговому пошуку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(419)
    @MethodSource
    void tradeProfileTogglePlanetaryPorts(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePlanetaryPortsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePlanetaryPorts() {
        return Stream.of("дозволь планетарні порти",
                "заблокуй планетарні порти в торговому маршруті",
                "без планетарних портів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(420)
    @MethodSource
    void tradeProfileToggleProhibitedCargo(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleProhibitedCargoCommand.ID);
    }

    static Stream<String> tradeProfileToggleProhibitedCargo() {
        return Stream.of("дозволь заборонений вантаж",
                "заблокуй нелегальний вантаж у торгових маршрутах",
                "без забороненого вантажу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(421)
    @MethodSource
    void tradeProfileToggleStrongholds(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleStrongholdsCommand.ID);
    }

    static Stream<String> tradeProfileToggleStrongholds() {
        return Stream.of("дозволь системи-твердині",
                "заблокуй системи-твердині",
                "без твердинь у торговому маршруті");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(422)
    @MethodSource
    void clearReminders(String input) throws InterruptedException {
        assertRouted(input, ClearRemindersCommand.ID);
    }

    static Stream<String> clearReminders() {
        return Stream.of("очисти всі нагадування",
                "видали мої нагадування",
                "забудь нагадування");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(423)
    @MethodSource
    void setTimedReminder(String input) throws InterruptedException {
        assertRouted(input, SetTimedReminderCommand.ID);
    }

    static Stream<String> setTimedReminder() {
        return Stream.of("нагадай мені через 10 хвилин перевірити авіаносець",
                "постав таймер на 5 хвилин, щоб продати вантаж",
                "через п'ятнадцять хвилин нагадай мені дозаправитися");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(424)
    @MethodSource
    void deleteCodexEntry(String input) throws InterruptedException {
        assertRouted(input, DeleteCodexEntryCommand.ID);
    }

    static Stream<String> deleteCodexEntry() {
        return Stream.of("видали цей запис кодексу",
                "перестань відстежувати цю органіку",
                "видали цей запис");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(425)
    @MethodSource
    void activateUiControl(String input) throws InterruptedException {
        assertRouted(input, ActivateUiControlCommand.ID);
    }

    static Stream<String> activateUiControl() {
        return Stream.of("активуй",
                "натисни вибір",
                "вибери цей пункт");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(426)
    @MethodSource
    void cycleNextPage(String input) throws InterruptedException {
        assertRouted(input, CycleNextPageCommand.ID);
    }

    static Stream<String> cycleNextPage() {
        return Stream.of("на сторінку вперед",
                "наступна сторінка вкладки",
                "перегорни вкладку на наступну сторінку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(427)
    @MethodSource
    void cyclePreviousPage(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPageCommand.ID);
    }

    static Stream<String> cyclePreviousPage() {
        return Stream.of("на сторінку назад",
                "попередня сторінка вкладки",
                "перегорни вкладку на попередню сторінку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(428)
    @MethodSource
    void cycleNextPanel(String input) throws InterruptedException {
        assertRouted(input, CycleNextPanelCommand.ID);
    }

    static Stream<String> cycleNextPanel() {
        return Stream.of("наступна панель",
                "перейди на наступну панель",
                "наступна вкладка");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(429)
    @MethodSource
    void cyclePreviousPanel(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPanelCommand.ID);
    }

    static Stream<String> cyclePreviousPanel() {
        return Stream.of("попередня панель",
                "повернись на панель назад",
                "перемкнись на попередню панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(430)
    @MethodSource
    void displayRadarPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayRadarPanelCommand.ID);
    }

    static Stream<String> displayRadarPanel() {
        return Stream.of("відкрий радар",
                "покажи панель сенсорів",
                "панель радара");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(431)
    @MethodSource
    void showChatCommsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowChatCommsPanelCommand.ID);
    }

    static Stream<String> showChatCommsPanel() {
        return Stream.of("відкрий зв'язок",
                "покажи панель чату",
                "панель зв'язку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(432)
    @MethodSource
    void showContactsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowContactsPanelCommand.ID);
    }

    static Stream<String> showContactsPanel() {
        return Stream.of("покажи контакти",
                "відкрий панель контактів",
                "контакти");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(433)
    @MethodSource
    void showCrewPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCrewPanelCommand.ID);
    }

    static Stream<String> showCrewPanel() {
        return Stream.of("панель екіпажу",
                "відкрий панель екіпажу",
                "покажи мені екіпаж");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(434)
    @MethodSource
    void showEmailInboxPanel(String input) throws InterruptedException {
        assertRouted(input, ShowEmailInboxPanelCommand.ID);
    }

    static Stream<String> showEmailInboxPanel() {
        return Stream.of("відкрий мої вхідні",
                "покажи мою вхідну пошту",
                "перевір пошту");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(435)
    @MethodSource
    void showFireGroupsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFireGroupsPanelCommand.ID);
    }

    static Stream<String> showFireGroupsPanel() {
        return Stream.of("відкрий панель вогневих груп",
                "покажи вогневі групи",
                "налаштування вогневих груп");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(436)
    @MethodSource
    void showHistoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowHistoryPanelCommand.ID);
    }

    static Stream<String> showHistoryPanel() {
        return Stream.of("відкрий історію зв'язку",
                "покажи панель історії",
                "панель історії");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(437)
    @MethodSource
    void showInternalPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInternalPanelCommand.ID);
    }

    static Stream<String> showInternalPanel() {
        return Stream.of("відкрий внутрішню панель",
                "покажи праву панель",
                "внутрішня панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(438)
    @MethodSource
    void showSocialPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSocialPanelCommand.ID);
    }

    static Stream<String> showSocialPanel() {
        return Stream.of("соціальна панель",
                "відкрий список друзів",
                "покажи соціальну панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(439)
    @MethodSource
    void showSquadronPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSquadronPanelCommand.ID);
    }

    static Stream<String> showSquadronPanel() {
        return Stream.of("панель ескадрильї",
                "відкрий панель ескадрильї",
                "покажи мою ескадрилью");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(440)
    @MethodSource
    void showStationServicesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStationServicesPanelCommand.ID);
    }

    static Stream<String> showStationServicesPanel() {
        return Stream.of("відкрий послуги станції",
                "послуги станції",
                "покажи меню послуг");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(441)
    @MethodSource
    void showStoragePanel(String input) throws InterruptedException {
        assertRouted(input, ShowStoragePanelCommand.ID);
    }

    static Stream<String> showStoragePanel() {
        return Stream.of("відкрий сховище",
                "покажи модулі на зберіганні",
                "панель сховища");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(442)
    @MethodSource
    void showTransactionsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowTransactionsPanelCommand.ID);
    }

    static Stream<String> showTransactionsPanel() {
        return Stream.of("панель транзакцій",
                "відкрий панель транзакцій",
                "покажи мої транзакції");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(443)
    @MethodSource
    void showHudOverlay(String input) throws InterruptedException {
        assertRouted(input, ShowHudOverlayCommand.ID);
    }

    static Stream<String> showHudOverlay() {
        return Stream.of("покажи оверлей",
                "увімкни оверлей",
                "виведи HUD-оверлей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(444)
    @MethodSource
    void transferPowerToSystems(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShipSystemsCommand.ID);
    }

    static Stream<String> transferPowerToSystems() {
        return Stream.of("енергію на системи",
                "чотири піпи на системи",
                "максимум систем");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(445)
    @MethodSource
    void deployVehicleSrv(String input) throws InterruptedException {
        assertRouted(input, DeployVehicleSrvCommand.ID);
    }

    static Stream<String> deployVehicleSrv() {
        return Stream.of("розгорни СРВ",
                "запусти баггі",
                "випусти Скараб");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(446)
    @MethodSource
    void findFuelStation(String input) throws InterruptedException {
        assertRouted(input, FindFuelStationCommand.ID);
    }

    static Stream<String> findFuelStation() {
        return Stream.of("знайди станцію для заправки",
                "де можна дозаправитися",
                "мені потрібне паливо");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(447)
    @MethodSource
    void findEncodedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindEncodedMaterialTraderCommand.ID);
    }

    static Stream<String> findEncodedMaterialTrader() {
        return Stream.of("знайди торговця закодованими матеріалами",
                "найближчий торговець даними",
                "де можна обміняти закодовані матеріали");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(448)
    @MethodSource
    void findManufacturedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindManufacturedMaterialTraderCommand.ID);
    }

    static Stream<String> findManufacturedMaterialTrader() {
        return Stream.of("знайди торговця виготовленими матеріалами",
                "найближчий торговець виготовленими",
                "де можна обміняти виготовлені матеріали");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(449)
    @MethodSource
    void findGuardianTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindGuardianTechnologyBrokerCommand.ID);
    }

    static Stream<String> findGuardianTechnologyBroker() {
        return Stream.of("знайди технологічного брокера Стражів",
                "найближчий брокер технологій Стражів",
                "де можна розблокувати модулі Стражів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(450)
    @MethodSource
    void findHumanTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindHumanTechnologyBrokerCommand.ID);
    }

    static Stream<String> findHumanTechnologyBroker() {
        return Stream.of("знайди людського технологічного брокера",
                "найближчий брокер людських технологій",
                "де знайти техноброкера для людських модулів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(451)
    @MethodSource
    void findInterstellarFactor(String input) throws InterruptedException {
        assertRouted(input, FindInterstellarFactorCommand.ID);
    }

    static Stream<String> findInterstellarFactor() {
        return Stream.of("знайди Interstellar Factors",
                "де можна сплатити нагороду за мою голову",
                "найближчі міжзоряні фактори");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(452)
    @MethodSource
    void findVistaGenomics(String input) throws InterruptedException {
        assertRouted(input, FindVistaGenomicsCommand.ID);
    }

    static Stream<String> findVistaGenomics() {
        return Stream.of("знайди Vista Genomics",
                "де продати мої дані екзобіології",
                "найближча Vista Genomics");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(453)
    @MethodSource
    void findCommodity(String input) throws InterruptedException {
        assertRouted(input, FindCommodityCommand.ID);
    }

    static Stream<String> findCommodity() {
        return Stream.of("де купити золото",
                "знайди найдешевший тритій",
                "де можна купити паладій в радіусі 40 світлових років");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(454)
    @MethodSource
    void findWhereToSellCommodity(String input) throws InterruptedException {
        assertRouted(input, SellCommodityCommand.ID);
    }

    static Stream<String> findWhereToSellCommodity() {
        return Stream.of("де продати золото",
                "знайди найкраще місце, щоб продати мій тритій",
                "знайди покупця на паладій у радіусі 50 світлових років");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(455)
    @MethodSource
    void findMissionCommodity(String input) throws InterruptedException {
        assertRouted(input, FindMissionCommodityCommand.ID);
    }

    static Stream<String> findMissionCommodity() {
        return Stream.of("знайди вантаж для місії",
                "де купити те, що потрібно для моєї місії",
                "дістань товар для місії");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(456)
    @MethodSource
    void findShipyard(String input) throws InterruptedException {
        assertRouted(input, FindShipyardCommand.ID);
    }

    static Stream<String> findShipyard() {
        return Stream.of("знайди верф, де продають Python",
                "яка верф продає Anaconda",
                "знайди найближчу верф з Krait Mk II");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(457)
    @MethodSource
    void findWhereToCollectRawMaterial(String input) throws InterruptedException {
        assertRouted(input, FindWhereToCollectRawMaterialCommand.ID);
    }

    static Stream<String> findWhereToCollectRawMaterial() {
        return Stream.of("де можна добути телур",
                "знайди мозкові дерева з полонієм",
                "де зібрати сурму");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(458)
    @MethodSource
    void navigateToPlaceByName(String input) throws InterruptedException {
        assertRouted(input, NavigateToPlaceByNameCommand.ID);
    }

    static Stream<String> navigateToPlaceByName() {
        return Stream.of("відвези мене до Shinrarta Dezhra",
                "проклади маршрут до Jameson Memorial",
                "встанови курс на Colonia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(459)
    @MethodSource
    void findBountyHuntingGround(String input) throws InterruptedException {
        assertRouted(input, FindBountyHuntingGroundCommand.ID);
    }

    static Stream<String> findBountyHuntingGround() {
        return Stream.of("знайди мисливські угіддя для полювання за головами",
                "знайди мені зону видобутку ресурсів у радіусі 50 світлових років",
                "де можна полювати за нагородами");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(460)
    @MethodSource
    void findConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindConflictZoneCommand.ID);
    }

    static Stream<String> findConflictZone() {
        return Stream.of("знайди зону конфлікту",
                "знайди війну, де можна повоювати",
                "де найближча зона бойових дій");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(461)
    @MethodSource
    void findPowerConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindPowerConflictZoneCommand.ID);
    }

    static Stream<String> findPowerConflictZone() {
        return Stream.of("знайди зону конфлікту Powerplay",
                "де зараз воює мій лідер Powerplay",
                "знайди зону бойових дій Powerplay у радіусі 60 світлових років");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(462)
    @MethodSource
    void findPirateMassacreMissions(String input) throws InterruptedException {
        assertRouted(input, FindPirateMassacreMissionsCommand.ID);
    }

    static Stream<String> findPirateMassacreMissions() {
        return Stream.of("знайди піратські місії на знищення",
                "де можна набрати стек місій на знищення",
                "знайди видавців місій на знищення в радіусі 100 світлових років");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(463)
    @MethodSource
    void navigateToPirateMissionProvider(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionProviderCommand.ID);
    }

    static Stream<String> navigateToPirateMissionProvider() {
        return Stream.of("лети до видавця піратських місій",
                "відвези мене в систему, де видають місії",
                "проклади маршрут туди, де я беру місії на знищення");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(464)
    @MethodSource
    void navigateToPirateMissionTarget(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionTargetCommand.ID);
    }

    static Stream<String> navigateToPirateMissionTarget() {
        return Stream.of("лети до цілі піратської місії",
                "відвези мене в цільову систему місій на знищення",
                "вирушаймо до цілі піратської місії");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(465)
    @MethodSource
    void forgetHuntingGround(String input) throws InterruptedException {
        assertRouted(input, ForgetHuntingGroundCommand.ID);
    }

    static Stream<String> forgetHuntingGround() {
        return Stream.of("забудь ці мисливські угіддя",
                "більше не пропонуй цю систему для полювання",
                "забудь мисливське угіддя");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(466)
    @MethodSource
    void scanJournalsForHuntingGrounds(String input) throws InterruptedException {
        assertRouted(input, ScanJournalsForHuntingGroundsCommand.ID);
    }

    static Stream<String> scanJournalsForHuntingGrounds() {
        return Stream.of("пошукай у моїх журналах мисливські угіддя",
                "вивчи мисливські угіддя з моїх журналів",
                "перечитай мої старі журнали в пошуках ресурсних зон");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(467)
    @MethodSource
    void playMusic(String input) throws InterruptedException {
        assertRouted(input, PlayMusicCommand.ID);
    }

    static Stream<String> playMusic() {
        return Stream.of("увімкни якусь музику",
                "продовж музику",
                "постав музику");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(468)
    @MethodSource
    void pauseMusic(String input) throws InterruptedException {
        assertRouted(input, PauseMusicCommand.ID);
    }

    static Stream<String> pauseMusic() {
        return Stream.of("постав музику на паузу",
                "зупини музику",
                "заглуши музику");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(469)
    @MethodSource
    void nextMusicTrack(String input) throws InterruptedException {
        assertRouted(input, NextMusicTrackCommand.ID);
    }

    static Stream<String> nextMusicTrack() {
        return Stream.of("наступний трек",
                "пропусти цю пісню",
                "наступну пісню, будь ласка");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(470)
    @MethodSource
    void previousMusicTrack(String input) throws InterruptedException {
        assertRouted(input, PreviousMusicTrackCommand.ID);
    }

    static Stream<String> previousMusicTrack() {
        return Stream.of("попередній трек",
                "поверни пісню назад",
                "увімкни попередню пісню");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(471)
    @MethodSource
    void restartMusicPlaylist(String input) throws InterruptedException {
        assertRouted(input, RestartMusicPlaylistCommand.ID);
    }

    static Stream<String> restartMusicPlaylist() {
        return Stream.of("перезапусти плейлист",
                "грай музику з самого початку",
                "почни плейлист заново");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(472)
    @MethodSource
    void shuffleMusic(String input) throws InterruptedException {
        assertRouted(input, ShuffleMusicCommand.ID);
    }

    static Stream<String> shuffleMusic() {
        return Stream.of("перемішай музику",
                "увімкни музику в довільному порядку",
                "грай музику послідовно");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(473)
    @MethodSource
    void playMusicTrackByName(String input) throws InterruptedException {
        assertRouted(input, PlayMusicTrackByNameCommand.ID);
    }

    static Stream<String> playMusicTrackByName() {
        return Stream.of("постав пісню Rocket Man",
                "зіграй Bohemian Rhapsody",
                "зіграй трек Starlight");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(474)
    @MethodSource
    void toggleCargoScoopPickupAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopPickupAnnouncementsCommand.ID);
    }

    static Stream<String> toggleCargoScoopPickupAnnouncements() {
        return Stream.of("вимкни оголошення вантажного ковша",
                "повідомляй, що підбирає вантажний ківш",
                "перестань казати мені, що підбирає вантажозабірник");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(475)
    @MethodSource
    void toggleDiscoveryAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleDiscoveryAnnouncementsCommand.ID);
    }

    static Stream<String> toggleDiscoveryAnnouncements() {
        return Stream.of("вимкни оголошення про відкриття",
                "оголошення про відкриття увімкнути",
                "перестань оголошувати відкриття");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(476)
    @MethodSource
    void toggleMiningAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleMiningAnnouncementsCommand.ID);
    }

    static Stream<String> toggleMiningAnnouncements() {
        return Stream.of("оголошення видобутку вимкнути",
                "увімкни оголошення про видобуток",
                "припини підказки з видобутку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(477)
    @MethodSource
    void togglePlanetaryApproachAnnouncements(String input) throws InterruptedException {
        assertRouted(input, TogglePlanetaryApproachAnnouncementsCommand.ID);
    }

    static Stream<String> togglePlanetaryApproachAnnouncements() {
        return Stream.of("вимкни оголошення про підліт до планети",
                "брифінг підльоту до планети увімкнути",
                "припини брифінги при наближенні до планет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(478)
    @MethodSource
    void toggleRadarAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRadarAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRadarAnnouncements() {
        return Stream.of("оголошення радара вимкнути",
                "увімкни оголошення про контакти на радарі",
                "перестань оголошувати контакти радара");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(479)
    @MethodSource
    void toggleRadio(String input) throws InterruptedException {
        assertRouted(input, ToggleRadioCommand.ID);
    }

    static Stream<String> toggleRadio() {
        return Stream.of("вимкни радіо",
                "радіо увімкни",
                "заглуши радіообмін");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(480)
    @MethodSource
    void toggleRouteAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRouteAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRouteAnnouncements() {
        return Stream.of("оголошення маршруту вимкнути",
                "увімкни оголошення маршруту",
                "перестань оголошувати стрибки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(481)
    @MethodSource
    void queryCarriers(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarriersQuery.ID);
    }

    static Stream<String> queryCarriers() {
        return Stream.of("чи є флотські авіаносці в цій системі",
                "скільки тут авіаносців",
                "перелічи авіаносці в системі");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(482)
    @MethodSource
    void queryConstructionSiteProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeConstructionSiteQuery.ID);
    }

    static Stream<String> queryConstructionSiteProgress() {
        return Stream.of("як там просувається будівництво",
                "що ще потрібно для будови",
                "прогрес будівельного майданчика");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(483)
    @MethodSource
    void queryDistanceToBody(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceToStellarObjectQuery.ID);
    }

    static Stream<String> queryDistanceToBody() {
        return Stream.of("як далеко до планети 3",
                "відстань до станції",
                "як далеко місяць А 2");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(484)
    @MethodSource
    void queryLocalOutfitting(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLocalOutfittingQuery.ID);
    }

    static Stream<String> queryLocalOutfitting() {
        return Stream.of("які модулі продає ця станція",
                "покажи оснащення тут",
                "які покращення для корабля тут доступні");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(485)
    @MethodSource
    void queryMissionsAndRewards(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMissionQuery.ID);
    }

    static Stream<String> queryMissionsAndRewards() {
        return Stream.of("які в нас активні місії",
                "зачитай журнал місій",
                "які місії ми маємо");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(486)
    @MethodSource
    void queryPirateMission(String input) throws InterruptedException {
        assertRouted(input, AnalyzePirateMissionQuery.ID);
    }

    static Stream<String> queryPirateMission() {
        return Stream.of("скільки вбивств лишилось на місіях на знищення",
                "прогрес місій на знищення",
                "скільки піратів мені ще треба вбити");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(487)
    @MethodSource
    void queryPopulation(String input) throws InterruptedException {
        assertRouted(input, AnalyzePopulationQuery.ID);
    }

    static Stream<String> queryPopulation() {
        return Stream.of("яке тут населення",
                "скільки людей живе в цій системі",
                "населення цієї станції");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(488)
    @MethodSource
    void querySelfDiagnostic(String input) throws InterruptedException {
        assertRouted(input, SelfDiagnosticQuery.ID);
    }

    static Stream<String> querySelfDiagnostic() {
        return Stream.of("запусти діагностику",
                "ти нормально працюєш",
                "перевір своє з'єднання");
    }

    // =========================================================================
    // Commands offered only in a world the harness stages (RoutingWorld): FrameShift connected, a list on the
    // overlay, a construction site, a catalogued body, a fuel detour.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(600)
    @MethodSource
    void frameShiftOpenPage(String input) throws InterruptedException {
        assertRouted(input, FrameShiftOpenPageCommand.ID);
    }

    static Stream<String> frameShiftOpenPage() {
        return Stream.of("відкрий сторінку матеріалів у FrameShift",
                "покажи мені дашборд у FrameShift",
                "перемкни FrameShift на пошук HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(601)
    @MethodSource
    void frameShiftFindHge(String input) throws InterruptedException {
        assertRouted(input, FrameShiftFindHgeCommand.ID);
    }

    static Stream<String> frameShiftFindHge() {
        return Stream.of("знайди через FrameShift військові сплави",
                "спитай у FrameShift, де знайти фармацевтичні ізолятори",
                "знайди сигнали HGE для військових сплавів у радіусі 80 світлових років у FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(602)
    @MethodSource
    void showFrameShiftShipBuilds(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftShipBuildsCommand.ID);
    }

    static Stream<String> showFrameShiftShipBuilds() {
        return Stream.of("покажи мої збірки кораблів",
                "які збірки в мене збережені у FrameShift",
                "перелічи мої збірки у FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(603)
    @MethodSource
    void getFrameShiftPartsForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftPartsForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftPartsForCurrentShip() {
        return Stream.of("дістань модулі для цього корабля",
                "яких модулів ще бракує цьому кораблю",
                "підбери через FrameShift покупки для цього корабля");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(604)
    @MethodSource
    void getFrameShiftEngineeringForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftEngineeringForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftEngineeringForCurrentShip() {
        return Stream.of("яка інженерія ще лишилась на цьому кораблі",
                "використай FrameShift, щоб модифікувати цей корабель",
                "які модифікації ще потрібні цьому кораблю");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(605)
    @MethodSource
    void findFrameShiftEngineer(String input) throws InterruptedException {
        assertRouted(input, FindFrameShiftEngineerCommand.ID);
    }

    static Stream<String> findFrameShiftEngineer() {
        return Stream.of("хто може модифікувати мій FSD",
                "знайди інженера для моїх двигунів до п'ятого рівня",
                "які інженери працюють з розподільниками живлення");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(606)
    @MethodSource
    void showFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftRoutesCommand.ID);
    }

    static Stream<String> showFrameShiftRoutes() {
        return Stream.of("покажи мої збережені маршрути",
                "які маршрути в мене є у FrameShift",
                "перелічи маршрути FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(607)
    @MethodSource
    void showFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudCommand.ID);
    }

    static Stream<String> showFrameShiftHud() {
        return Stream.of("увімкни тактичний HUD",
                "покажи HUD FrameShift",
                "використовуй HUD FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(608)
    @MethodSource
    void hideFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, HideFrameShiftHudCommand.ID);
    }

    static Stream<String> hideFrameShiftHud() {
        return Stream.of("вимкни HUD FrameShift",
                "сховай тактичний HUD",
                "перестань використовувати HUD FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(609)
    @MethodSource
    void showFrameShiftPowerTargets(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftPowerTargetsCommand.ID);
    }

    static Stream<String> showFrameShiftPowerTargets() {
        return Stream.of("покажи мої цілі Powerplay",
                "які системи я зберіг як цілі Powerplay",
                "перелічи мої цілі Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(610)
    @MethodSource
    void closeShipBuilds(String input) throws InterruptedException {
        assertRouted(input, CloseShipBuildsCommand.ID);
    }

    static Stream<String> closeShipBuilds() {
        return Stream.of("закрий список збірок",
                "зі збірками все",
                "сховай мої збірки кораблів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(611)
    @MethodSource
    void getPartsForFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, GetPartsForFrameShiftBuildCommand.ID);
    }

    static Stream<String> getPartsForFrameShiftBuild() {
        return Stream.of("знайди деталі для збірки два",
                "де купити модулі для збірки 1",
                "закупи все для збірки номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(612)
    @MethodSource
    void engineerFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, EngineerFrameShiftBuildCommand.ID);
    }

    static Stream<String> engineerFrameShiftBuild() {
        return Stream.of("модифікуй збірку два",
                "які інженери мені потрібні для збірки 1",
                "сплануй інженерію для збірки номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(613)
    @MethodSource
    void closeBuildPartsList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildPartsListCommand.ID);
    }

    static Stream<String> closeBuildPartsList() {
        return Stream.of("закрий список покупок",
                "з покупками все",
                "очисти список покупок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(614)
    @MethodSource
    void closeBuildEngineeringList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildEngineeringListCommand.ID);
    }

    static Stream<String> closeBuildEngineeringList() {
        return Stream.of("закрий план інженерії",
                "з інженерією все",
                "прибери план інженерії з оверлею");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(615)
    @MethodSource
    void findTraderForFrameShiftEngineering(String input) throws InterruptedException {
        assertRouted(input, FindTraderForFrameShiftEngineeringCommand.ID);
    }

    static Stream<String> findTraderForFrameShiftEngineering() {
        return Stream.of("знайди торговця для моїх інженерних матеріалів",
                "де можна обміняти матеріали для інженерії",
                "відвези мене до торговця матеріалами для плану інженерії");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(616)
    @MethodSource
    void closeEngineersList(String input) throws InterruptedException {
        assertRouted(input, CloseEngineersListCommand.ID);
    }

    static Stream<String> closeEngineersList() {
        return Stream.of("закрий список інженерів",
                "з інженерами все",
                "сховай інженерів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(617)
    @MethodSource
    void navigateToEngineer(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToEngineerCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToEngineer() {
        return Stream.of("відвези мене до інженера два",
                "проклади маршрут до інженера 1",
                "лети до інженера номер два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(618)
    @MethodSource
    void nextListPage(String input) throws InterruptedException {
        assertRouted(input, NextListPageCommand.ID);
    }

    static Stream<String> nextListPage() {
        return Stream.of("наступна сторінка",
                "покажи мені наступну сторінку списку",
                "прокрути список вниз");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(619)
    @MethodSource
    void previousListPage(String input) throws InterruptedException {
        assertRouted(input, PreviousListPageCommand.ID);
    }

    static Stream<String> previousListPage() {
        return Stream.of("попередня сторінка",
                "попередня сторінка списку",
                "прокрути список вгору");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(620)
    @MethodSource
    void navigateToListNumber(String input) throws InterruptedException {
        assertRouted(input, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToListNumber() {
        return Stream.of("відвези мене до номера два",
                "лети до номера 1",
                "проклади маршрут до номера два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(621)
    @MethodSource
    void closeHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, CloseHgeCandidatesCommand.ID);
    }

    static Stream<String> closeHgeCandidates() {
        return Stream.of("закрий список кандидатів",
                "з кандидатами все",
                "сховай список HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(622)
    @MethodSource
    void navigateToHgeCandidate(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToHgeCandidateCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToHgeCandidate() {
        return Stream.of("відвези мене до кандидата два",
                "проклади маршрут до кандидата HGE 3",
                "лети до кандидата номер один");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(623)
    @MethodSource
    void showHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, ShowHgeCandidatesCommand.ID);
    }

    static Stream<String> showHgeCandidates() {
        return Stream.of("знову покажи кандидатів HGE",
                "покажи список кандидатів",
                "поверни результати FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(624)
    @MethodSource
    void closePowerTargetsList(String input) throws InterruptedException {
        assertRouted(input, ClosePowerTargetsListCommand.ID);
    }

    static Stream<String> closePowerTargetsList() {
        return Stream.of("закрий список цілей Powerplay",
                "з цілями Powerplay все",
                "сховай цілі Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(625)
    @MethodSource
    void navigateToPowerTarget(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToPowerTargetCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToPowerTarget() {
        return Stream.of("відвези мене до цілі Powerplay два",
                "проклади маршрут до цілі Powerplay 1",
                "лети до цілі Powerplay номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(626)
    @MethodSource
    void closeFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, CloseFrameShiftRoutesCommand.ID);
    }

    static Stream<String> closeFrameShiftRoutes() {
        return Stream.of("закрий список маршрутів",
                "з маршрутами все",
                "сховай список маршрутів");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(627)
    @MethodSource
    void useFrameShiftRoute(String input) throws InterruptedException {
        assertRouted(input, UseFrameShiftRouteCommand.ID);
    }

    static Stream<String> useFrameShiftRoute() {
        return Stream.of("використай маршрут два",
                "лети маршрутом 1",
                "завантаж маршрут номер два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(628)
    @MethodSource
    void closeLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, CloseLocationBookmarksCommand.ID);
    }

    static Stream<String> closeLocationBookmarks() {
        return Stream.of("закрий закладки",
                "із закладками все",
                "сховай список закладок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(629)
    @MethodSource
    void navigateToFrameShiftDestination(String input) throws InterruptedException {
        assertRouted(input, NavigateToFrameShiftDestinationCommand.ID);
    }

    static Stream<String> navigateToFrameShiftDestination() {
        return Stream.of("відвези мене туди",
                "проклади маршрут до того ринку",
                "лети туди");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(630)
    @MethodSource
    void dismissConstructionSite(String input) throws InterruptedException {
        assertRouted(input, DismissConstructionSiteCommand.ID);
    }

    static Stream<String> dismissConstructionSite() {
        return Stream.of("з будмайданчиком ми закінчили",
                "перестань відстежувати будівельний майданчик",
                "забудь будмайданчик");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(631)
    @MethodSource
    void findConstructionSiteCommodity(String input) throws InterruptedException {
        assertRouted(input, FindConstructionCommodityCommand.ID);
    }

    static Stream<String> findConstructionSiteCommodity() {
        return Stream.of("знайди вантаж для будівельного майданчика",
                "де купити те, чого ще бракує будмайданчику",
                "дістань вантаж для колонізації");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(632)
    @MethodSource
    void navigateToConstructionSite(String input) throws InterruptedException {
        assertRouted(input, NavigateToConstructionSiteCommand.ID);
    }

    static Stream<String> navigateToConstructionSite() {
        return Stream.of("відвези мене назад на будмайданчик",
                "проклади курс до депо колонії",
                "повертаймося на будівельний майданчик");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(633)
    @MethodSource
    void flagExoMasterySystemHarvested(String input) throws InterruptedException {
        assertRouted(input, FlagExoMasterySystemHarvestedCommand.ID);
    }

    static Stream<String> flagExoMasterySystemHarvested() {
        return Stream.of("ми вже зібрали зразки з усієї цієї системи",
                "познач цю систему як уже зібрану",
                "з екзобіологією в цій системі покінчено");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(634)
    @MethodSource
    void setCurrentBodyExobiologySurveyComplete(String input) throws InterruptedException {
        assertRouted(input, SetCurrentBodyExobiologySurveyCompleteCommand.ID);
    }

    static Stream<String> setCurrentBodyExobiologySurveyComplete() {
        return Stream.of("ми вже зібрали зразки на цій планеті",
                "познач біосканування тут як уже виконані",
                "екзобіологія на цьому тілі вже завершена");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(635)
    @MethodSource
    void navigateToExoMasterySite(String input) throws InterruptedException {
        assertRouted(input, NavigateToExoMasterySiteCommand.ID);
    }

    static Stream<String> navigateToExoMasterySite() {
        return Stream.of("відвези мене до наступного місця для екзобіології",
                "проклади курс до найбагатшої системи для екзобіології",
                "наступне місце екзомайстерності");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(636)
    @MethodSource
    void plotRefuelStop(String input) throws InterruptedException {
        assertRouted(input, PlotRefuelStopCommand.ID);
    }

    static Stream<String> plotRefuelStop() {
        return Stream.of("проклади маршрут до зупинки для заправки",
                "відвези мене до точки дозаправки",
                "лети заправитися на ту станцію, яку ти знайшов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(637)
    @MethodSource
    void replotRoute(String input) throws InterruptedException {
        assertRouted(input, ReplotRouteCommand.ID);
    }

    static Stream<String> replotRoute() {
        return Stream.of("проклади маршрут заново",
                "продовжуй до мого пункту призначення",
                "відновлюй маршрут після дозаправки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(638)
    @MethodSource
    void moveHudOverlayToScreenSection(String input) throws InterruptedException {
        assertRouted(input, MoveHudOverlayToScreenSectionCommand.ID);
    }

    static Stream<String> moveHudOverlayToScreenSection() {
        return Stream.of("перемісти оверлей угору",
                "постав оверлей у лівий нижній кут",
                "перемісти HUD на схід");
    }

    @Test
    @Order(639)
    void navigateToListNumberCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("відвези мене до номера три", NavigateToListNumberCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("використай маршрут два", UseFrameShiftRouteCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("відкрий сторінку матеріалів у FrameShift", FrameShiftOpenPageCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("перемісти оверлей угору", MoveHudOverlayToScreenSectionCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(MoveHudOverlayToScreenSectionCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + MoveHudOverlayToScreenSectionCommand.ID),
                () -> assertEquals("north",
                        harness.lastArgument(MoveHudOverlayToScreenSectionCommand.ID, "direction").orElse("<missing>"),
                        "The compass direction was not passed to move_hud_overlay_to_screen_section.direction")
        );
    }
}
