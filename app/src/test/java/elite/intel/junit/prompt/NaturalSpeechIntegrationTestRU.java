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
public class NaturalSpeechIntegrationTestRU {

    private final VegaRoutingHarness harness = new VegaRoutingHarness(Language.RU);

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
        return Stream.of("перебей", "прерви", "останови речь", "прекрати говорить", "прервать", "отставить", "заткнись");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(13)
    @MethodSource
    void combatMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToCombatModeCommand.ID);
    }

    static Stream<String> combatMode() {
        return Stream.of("боевой режим", "переключись в боевой режим", "включи боевой режим", "боевой");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(14)
    @MethodSource
    void analysisMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToAnalysisModeCommand.ID);
    }

    static Stream<String> analysisMode() {
        return Stream.of("режим анализа", "переключись в режим анализа", "режим исследователя", "включи режим анализа");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(15)
    @MethodSource
    void lookAhead(String input) throws InterruptedException {
        assertRouted(input, ResetHeadLookAheadCommand.ID);
    }

    static Stream<String> lookAhead() {
        return Stream.of("смотреть вперёд", "сброс", "смотри вперёд", "обзор по центру");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(16)
    @MethodSource
    void honkTheSystem(String input) throws InterruptedException {
        assertRouted(input, RunSystemScanCommand.ID);
    }

    static Stream<String> honkTheSystem() {
        return Stream.of("исследуй систему", "сканируй систему", "отсканируй систему", "сканируй");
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
        return Stream.of("стоп двигатели", "остановись", "все стоп",
                "заглуши двигатели", "сбрось тягу", "нулевая тяга", "остановить корабль");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(21)
    @MethodSource
    void speed25(String input) throws InterruptedException {
        assertRouted(input, SetSpeed25Command.ID);
    }

    static Stream<String> speed25() {
        return Stream.of("четверть тяги", "25 процентов", "малый ход");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(22)
    @MethodSource
    void speed50(String input) throws InterruptedException {
        assertRouted(input, SetSpeed50Command.ID);
    }

    static Stream<String> speed50() {
        return Stream.of("половина тяги", "50 процентов", "пол скорости");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(23)
    @MethodSource
    void speed75(String input) throws InterruptedException {
        assertRouted(input, SetSpeed75Command.ID);
    }

    static Stream<String> speed75() {
        return Stream.of("три четверти тяги", "75 процентов", "три четверти скорости");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(24)
    @MethodSource
    void speed100(String input) throws InterruptedException {
        assertRouted(input, SetSpeed100Command.ID);
    }

    static Stream<String> speed100() {
        return Stream.of("полная тяга", "100 процентов", "полная скорость", "максимальная тяга");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(25)
    @MethodSource
    void speedPlus(String input) throws InterruptedException {
        assertRouted(input, IncreaseSpeedCommand.ID);
    }

    static Stream<String> speedPlus() {
        return Stream.of("увеличь скорость на 10", "увеличь скорость на 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(26)
    @MethodSource
    void speedMinus(String input) throws InterruptedException {
        assertRouted(input, DecreaseSpeedCommand.ID);
    }

    static Stream<String> speedMinus() {
        return Stream.of("уменьши скорость на 10", "уменьши скорость на 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(27)
    @MethodSource
    void optimalSpeed(String input) throws InterruptedException {
        assertRouted(input, SetOptimalSpeedCommand.ID);
    }

    static Stream<String> optimalSpeed() {
        return Stream.of("установи оптимальную скорость", "оптимальная скорость захода");
    }

    // =========================================================================
    // Missing-parameter clarification / continuation
    // =========================================================================

    @Test
    @Order(28)
    void missingSpeedAmountIsAppliedFromNextTurn() throws Exception {
        harness.restart();
        List<String> firstTurn = harness.routeWithActionVisible("увеличь скорость на", IncreaseSpeedCommand.ID);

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

        List<String> secondTurn = harness.routeWithActionVisible("на 10", IncreaseSpeedCommand.ID);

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
            List<String> firstTurn = harness.routeWithActionVisible("увеличь скорость на", IncreaseSpeedCommand.ID);

            assertAll(
                    () -> assertFalse(firstTurn.contains(IncreaseSpeedCommand.ID),
                            () -> "Incomplete command was dispatched: " + firstTurn),
                    () -> assertTrue(firstTurn.contains(RequestInputFunction.ID),
                            () -> "Missing request_input dispatch: " + firstTurn),
                    () -> assertTrue(harness.lastTurnRequestedInput(IncreaseSpeedCommand.ID, "key"),
                            () -> "Expected request_input for increase_speed.key; speech: "
                                    + harness.lastTurnSpeech())
            );

            List<String> secondTurn = harness.routeWithActionVisible("все стоп", SetSpeedZeroCommand.ID);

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
        return Stream.of("прыжок в гиперпространство", "прыжок", "уходим",
                "поехали", "прыжок к следующей точке маршрута");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(31)
    @MethodSource
    void enterSupercruise(String input) throws InterruptedException {
        assertRouted(input, EnterSuperCruiseCommand.ID);
    }

    static Stream<String> enterSupercruise() {
        return Stream.of("войти в суперкруиз", "включить суперкруиз", "суперкруиз", "световая скорость", "активировать суперкруиз", "на форсаж");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(32)
    @MethodSource
    void dropFromSupercruise(String input) throws InterruptedException {
        assertRouted(input, DropFromSuperCruiseCommand.ID);
    }

    static Stream<String> dropFromSupercruise() {
        return Stream.of("выходи здесь", "выход", "выйти из суперкруиза", "дроп");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(33)
    @MethodSource
    void navigateToMission(String input) throws InterruptedException {
        assertRouted(input, NavigateToMissionTargetCommand.ID);
    }

    static Stream<String> navigateToMission() {
        return Stream.of("лети к активной миссии", "проложи маршрут к активной миссии",
                "к активной миссии", "лети к миссии", "навигация к миссии");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(34)
    @MethodSource
    void navigateToCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> navigateToCarrier() {
        return Stream.of("лети к флотскому авианосцу", "вернуться к авианосцу", "веди нас к авианосцу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(35)
    @MethodSource
    void cancelNavigation(String input) throws InterruptedException {
        assertRouted(input, CancelNavigationCommand.ID);
    }

    static Stream<String> cancelNavigation() {
        return Stream.of("отмени навигацию", "прервать навигацию", "выключи навигацию");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(36)
    @MethodSource
    void navigateToLandingZone(String input) throws InterruptedException {
        assertRouted(input, NavigateToLandingZoneCommand.ID);
    }

    static Stream<String> navigateToLandingZone() {
        return Stream.of("лети к зоне посадки", "курс к зоне посадки", "веди меня обратно в зону посадки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(37)
    @MethodSource
    void targetDestination(String input) throws InterruptedException {
        assertRouted(input, TargetDestinationCommand.ID);
    }

    static Stream<String> targetDestination() {
        return Stream.of("выбрать цель назначения", "выбрать пункт назначения");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(38)
    @MethodSource
    void clearActiveMissions(String input) throws InterruptedException {
        assertRouted(input, ClearActiveMissionsCommand.ID);
    }

    static Stream<String> clearActiveMissions() {
        return Stream.of("удали все задания", "удалить все задания");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(39)
    @MethodSource
    void nextTradeStop(String input) throws InterruptedException {
        assertRouted(input, NavigateToTradeStopCommand.ID);
    }

    static Stream<String> nextTradeStop() {
        return Stream.of("лети к следующей торговой остановке", "к следующей торговой остановке");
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
        return Stream.of("шасси", "выпустить шасси", "опустить шасси", "развернуть шасси", "приготовся к посадке");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(41)
    @MethodSource
    void retractLandingGear(String input) throws InterruptedException {
        assertRouted(input, RetractLandingGearCommand.ID);
    }

    static Stream<String> retractLandingGear() {
        return Stream.of("убрать шасси", "шасси вверх", "поднять шасси", "сложить шасси");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(42)
    @MethodSource
    void requestDocking(String input) throws InterruptedException {
        assertRouted(input, RequestDockingCommand.ID);
    }

    static Stream<String> requestDocking() {
        return Stream.of("запрос на стыковку", "запроси площадку", "запрос на посадку",
                "свяжись с башней и получи посадочную площадку",
                "запрос разрешения на посадку", "запросить посадочную площадку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(43)
    @MethodSource
    void cargoScoop(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopCommand.ID);
    }

    static Stream<String> cargoScoop() {
        return Stream.of("открыть грузовой совок", "развернуть грузовой совок", "открыть грузовой отсек", "открыть дверь грузового отсека", "грузозаборник");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(44)
    @MethodSource
    void nightVision(String input) throws InterruptedException {
        assertRouted(input, ToggleNightVisionOnOffCommand.ID);
    }

    static Stream<String> nightVision() {
        return Stream.of("ночное видение", "ночное зрение", "включить ночное видение", "выключить ночное видение");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(45)
    @MethodSource
    void lights(String input) throws InterruptedException {
        assertRouted(input, ToggleLightsOnOffCommand.ID);
    }

    static Stream<String> lights() {
        return Stream.of("фары", "свет включить", "выключить свет", "огни", "включить свет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(46)
    @MethodSource
    void dismissShip(String input) throws InterruptedException {
        assertRouted(input, DismissShipToOrbitCommand.ID);
    }

    static Stream<String> dismissShip() {
        return Stream.of("отправить корабль", "убери корабль", "корабль на орбиту", "свободен", "вольно");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(47)
    @MethodSource
    void taxi(String input) throws InterruptedException {
        assertRouted(input, TaxiToLandingPadCommand.ID);
    }

    static Stream<String> taxi() {
        return Stream.of("автопилот", "такси", "автоматическая стыковка", "автопосадка", "такси", "авто такси");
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
        return Stream.of("развернуть орудия", "оружие готово", "к бою", "вооружиться");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(51)
    @MethodSource
    void retractHardpoints(String input) throws InterruptedException {
        assertRouted(input, RetractHardpointsCommand.ID);
    }

    static Stream<String> retractHardpoints() {
        return Stream.of("убрать орудия", "оружие убрать", "сверни оружие", "отбой");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(52)
    @MethodSource
    void deployHeatSink(String input) throws InterruptedException {
        assertRouted(input, DeployHeatSinkCommand.ID);
    }

    static Stream<String> deployHeatSink() {
        return Stream.of("выбросить теплоотвод", "запустить теплоотвод", "сброс тепла");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(53)
    @MethodSource
    void selectHighestThreat(String input) throws InterruptedException {
        assertRouted(input, TargetHostileHighestThreatCommand.ID);
    }

    static Stream<String> selectHighestThreat() {
        return Stream.of("приоритетная цель", "цель наибольшая угроза", "следующий враг", "выбрать врага");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(54)
    @MethodSource
    void deployShieldPowerCell(String input) throws InterruptedException {
        assertRouted(input, DeployShieldCellCommand.ID);
    }

    static Stream<String> deployShieldPowerCell() {
        return Stream.of("активировать ячейку щита", "использовать ячейку щита",
                "включить ячейку щита", "банк ячеек щита", "запустить энергоячейку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(55)
    @MethodSource
    void deployChaff(String input) throws InterruptedException {
        assertRouted(input, DeployChaffCommand.ID);
    }

    static Stream<String> deployChaff() {
        return Stream.of("выбросить помехи", "запустить помехи", "применить деполи", "выстрелить помехами", "запустить ракеты-ловушки", "скинь ловушки");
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
        return Stream.of("питание на щиты", "максимум щитов", "усилить щиты");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(61)
    @MethodSource
    void powerToEngines(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToEnginesCommand.ID);
    }

    static Stream<String> powerToEngines() {
        return Stream.of("питание на двигатели", "максимум двигателей", "усилить двигатели");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(62)
    @MethodSource
    void powerToWeapons(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToWeaponsCommand.ID);
    }

    static Stream<String> powerToWeapons() {
        return Stream.of("питание на оружие", "максимум оружия", "усилить оружие");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(63)
    @MethodSource
    void resetPower(String input) throws InterruptedException {
        assertRouted(input, EqualizePowerCommand.ID);
    }

    static Stream<String> resetPower() {
        return Stream.of("уравновесить питание", "баланс питания", "сброс питания", "распределить питание равномерно");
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
        return Stream.of("Открой FSS и сканируй.", "Выполнить фильтрованное спектральное сканирование",
                "полное спектральное сканирование");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(71)
    @MethodSource
    void navigateToNextBioSample(String input) throws InterruptedException {
        assertRouted(input, NavigateToBioSampleCodexEntryCommand.ID);
    }

    static Stream<String> navigateToNextBioSample() {
        return Stream.of("навигация к следующему биообразцу", "навигация к следующему органическому", "навигация к записи кодекса");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(72)
    @MethodSource
    void findMiningSite(String input) throws InterruptedException {
        assertRouted(input, FindMiningSiteCommand.ID);
    }

    static Stream<String> findMiningSite() {
        return Stream.of("найди место добычи александрита в радиусе 300 световых лет",
                "найди место добычи бромелита в радиусе 1200 световых лет",
                "найди астероидное поле с золотом");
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
        return Stream.of("ввести пункт назначения авианосца", "установить пункт назначения авианосца",
                "ввести следующий пункт назначения авианосца");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(82)
    @MethodSource
    void findNearestCarrier(String input) throws InterruptedException {
        assertRouted(input, FindNearestFleetCarrierCommand.ID);
    }

    static Stream<String> findNearestCarrier() {
        return Stream.of("найти ближайший флотский авианосец", "ближайший авианосец");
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
        return Stream.of("лети к авианосцу эскадрильи", "проложи маршрут к авианосцу эскадрильи", "проложи курс на авианосец эскадрильи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(240)
    @MethodSource
    void querySquadronCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> querySquadronCarrierStatus() {
        return Stream.of("статус авианосца эскадрильи", "финансы авианосца эскадрильи",
                "баланс авианосца эскадрильи", "как долго мы можем эксплуатировать авианосец эскадрильи",
                "тритий авианосца эскадрильи", "топливо авианосца эскадрильи",
                "уровень топлива авианосца эскадрильи");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(242)
    @MethodSource
    void querySquadronCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierRoute() {
        return Stream.of("маршрут авианосца эскадрильи", "сколько прыжков на маршруте авианосца эскадрильи",
                "маршрут прыжков авианосца эскадрильи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(243)
    @MethodSource
    void querySquadronCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierDestination() {
        return Stream.of("куда летит авианосец эскадрильи", "конечный пункт назначения авианосца эскадрильи", "курс авианосца эскадрильи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(244)
    @MethodSource
    void querySquadronCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> querySquadronCarrierEta() {
        return Stream.of("время прибытия авианосца эскадрильи", "когда прибудет авианосец эскадрильи",
                "сколько ждать прибытия авианосца эскадрильи");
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
        return Stream.of("лети к флотскому авианосцу", "вернуться к авианосцу", "веди нас к авианосцу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(251)
    @MethodSource
    void bareCarrierStatusRoutesToStatusQuery(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> bareCarrierStatusRoutesToStatusQuery() {
        return Stream.of("статус авианосца", "баланс авианосца", "средства авианосца");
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
        return Stream.of("отключи все объявления");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(92)
    @MethodSource
    void setReminder(String input) throws InterruptedException {
        assertRouted(input, SetReminderCommand.ID);
    }

    static Stream<String> setReminder() {
        return Stream.of("установи напоминание дозаправиться на следующей остановке");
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
        return Stream.of("открыть карту галактики", "показать карту галактики", "отобразить карту галактики");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(101)
    @MethodSource
    void systemMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenSystemMapCommand.ID);
    }

    static Stream<String> systemMap() {
        return Stream.of("открыть локальную карту", "показать карту системы", "отобразить карту системы");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(102)
    @MethodSource
    void navigationPanel(String input) throws InterruptedException {
        assertRouted(input, ShowNavigationPanelCommand.ID);
    }

    static Stream<String> navigationPanel() {
        return Stream.of("показать панель навигации", "открыть панель навигации");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(103)
    @MethodSource
    void modulesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowModulesPanelCommand.ID);
    }

    static Stream<String> modulesPanel() {
        return Stream.of("показать панель модулей", "открыть панель модулей", "отобразить панель модулей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(104)
    @MethodSource
    void statusPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStatusPanelCommand.ID);
    }

    static Stream<String> statusPanel() {
        return Stream.of("показать панель статуса", "открыть панель статуса");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(105)
    @MethodSource
    void inventoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInventoryPanelCommand.ID);
    }

    static Stream<String> inventoryPanel() {
        return Stream.of("показать панель инвентаря", "открыть панель инвентаря");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(106)
    @MethodSource
    void closePanel(String input) throws InterruptedException {
        assertRouted(input, ExitCloseCommand.ID);
    }

    static Stream<String> closePanel() {
        return Stream.of("закрыть панель", "выйти из панели");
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
        return Stream.of("Где мы сейчас?", "каково наше местоположение", "где мы", "как долго длится день здесь");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(202)
    @MethodSource
    void queryShipLoadout(String input) throws InterruptedException {
        assertRouted(input, AnalyzeShipLoadoutQuery.ID);
    }

    static Stream<String> queryShipLoadout() {
        return Stream.of("снаряжение корабля", "что установлено на моём корабле", "оборудование корабля",
                "есть ли на борту топливный захват?", "есть ли на борту оружие?",
                "какое оружие установлено?", "есть ли на борту переработчик?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(203)
    @MethodSource
    void queryCargoHold(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCargoHoldQuery.ID);
    }

    static Stream<String> queryCargoHold() {
        return Stream.of("грузовой отсек", "что мы везём", "содержимое груза");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(204)
    @MethodSource
    void queryPlottedRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeRouterQuery.ID);
    }

    static Stream<String> queryPlottedRoute() {
        return Stream.of("проложенный маршрут", "оставшиеся прыжки", "сколько прыжков до цели");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(205)
    @MethodSource
    void queryStationsInSystem(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStationsQuery.ID);
    }

    static Stream<String> queryStationsInSystem() {
        return Stream.of("станции в системе", "какие станции", "ближайшие станции",
                "есть ли здесь станции или порты", "есть ли порты в этой звёздной системе");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(206)
    @MethodSource
    void queryStellarObjects(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarObjectsQuery.ID);
    }

    static Stream<String> queryStellarObjects() {
        return Stream.of("Какие планеты или луны с возможностью посадки есть в этой системе?",
                "Есть ли ледяные кольца в этой звёздной системе");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(207)
    @MethodSource
    void queryStellarSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarSignalsQuery.ID);
    }

    static Stream<String> queryStellarSignals() {
        return Stream.of("Какие сигналы есть в этой системе?", "Какие сигналы ты видишь?",
                "Есть ли интересные сигналы?", "Сигналы системы?", "Что есть в этой системе?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(208)
    @MethodSource
    void queryBioScanProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioScansStarSystemQuery.ID);
    }

    static Stream<String> queryBioScanProgress() {
        return Stream.of("Какие планеты ещё нуждаются в биологическом или органическом сканировании?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(209)
    @MethodSource
    void queryExobiologySamples(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioSamplesPlanetSurfaceQuery.ID);
    }

    static Stream<String> queryExobiologySamples() {
        return Stream.of("Какие биосканирования мы завершили на этой планете?", "Какие органические объекты ещё нужно сканировать на этой планете?", "Какая органика или биология есть на этой планете");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(210)
    @MethodSource
    void queryPlayerProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzePlayerProfileQuery.ID);
    }

    static Stream<String> queryPlayerProfile() {
        return Stream.of("профиль игрока", "профиль игрока обзор рангов", "профиль игрока обзор прогресса");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(211)
    @MethodSource
    void queryCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> queryCarrierStatus() {
        return Stream.of("Какова дальность действия нашего авианосца?", "Каков статус топлива флотского авианосца",
                "Как долго мы можем работать на текущих средствах?",
                "Как далеко может прыгнуть авианосец с текущим тритием?", "тритий авианосца", "топливо авианосца",
                "сколько трития на авианосце", "уровень трития", "Уровень топлива авианосца"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(213)
    @MethodSource
    void queryDistanceToCarrier(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromFleetCarrierQuery.ID);
    }

    static Stream<String> queryDistanceToCarrier() {
        return Stream.of("Как далеко мы от авианосца?", "Расстояние до флотского авианосца?",
                "Как далеко флотский авианосец?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(214)
    @MethodSource
    void queryFsdTarget(String input) throws InterruptedException {
        assertRouted(input, AnalyzeFsdTargetQuery.ID);
    }

    static Stream<String> queryFsdTarget() {
        return Stream.of("цель фсд", "информация о следующем прыжке");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(215)
    @MethodSource
    void queryExplorationProfits(String input) throws InterruptedException {
        assertRouted(input, AnalyzeExplorationProfitsQuery.ID);
    }

    static Stream<String> queryExplorationProfits() {
        return Stream.of("Потенциал исследовательской прибыли в этой системе.",
                "Каков потенциал исследовательской прибыли в этой системе?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(216)
    @MethodSource
    void queryTime(String input) throws InterruptedException {
        assertRouted(input, TimeQuery.ID);
    }

    static Stream<String> queryTime() {
        return Stream.of("текущее время", "который час", "время UTC");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(217)
    @MethodSource
    void querySystemSecurity(String input) throws InterruptedException {
        assertRouted(input, AnalyzeSystemSecurityQuery.ID);
    }

    static Stream<String> querySystemSecurity() {
        return Stream.of("безопасность системы", "кто контролирует эту систему", "доминирующая фракция");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(218)
    @MethodSource
    void queryStationDetails(String input) throws InterruptedException {
        assertRouted(input, StationDataQuery.ID);
    }

    static Stream<String> queryStationDetails() {
        return Stream.of("детали станции", "какие услуги есть на этой станции",
                "какие услуги здесь", "информация о станции");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(219)
    @MethodSource
    void queryMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyseMaterialsQuery.ID);
    }

    static Stream<String> queryMaterials() {
        return Stream.of("инвентарь материалов железо", "сколько железа у нас", "сколько ванадия у нас");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(220)
    @MethodSource
    void queryPlanetMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMaterialsOnPlanetQuery.ID);
    }

    static Stream<String> queryPlanetMaterials() {
        return Stream.of("Какие материалы доступны на этой планете?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(221)
    @MethodSource
    void queryDistanceToBubble(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromTheBubbleQuery.ID);
    }

    static Stream<String> queryDistanceToBubble() {
        return Stream.of("Как далеко мы от Пузыря?", "Расстояние до Земли", "Как далеко Земля",
                "как далеко до цивилизации", "как далеко до Земли");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(224)
    @MethodSource
    void queryLastScan(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLastScanQuery.ID);
    }

    static Stream<String> queryLastScan() {
        return Stream.of("Проанализируй последнее сканирование");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(225)
    @MethodSource
    void queryReminder(String input) throws InterruptedException {
        assertRouted(input, RemindTargetDestinationQuery.ID);
    }

    static Stream<String> queryReminder() {
        return Stream.of("напоминание", "какое было напоминание", "есть напоминания?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(226)
    @MethodSource
    void queryCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> queryCarrierEta() {
        return Stream.of("Каково время прибытия нашего флотского авианосца?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(227)
    @MethodSource
    void queryGeoSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeGeologyInStarSystemQuery.ID);
    }

    static Stream<String> queryGeoSignals() {
        return Stream.of("геосигналы", "геологические сигналы", "вулканическая активность");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(228)
    @MethodSource
    void queryLocalStations(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMarketsQuery.ID);
    }

    static Stream<String> queryLocalStations() {
        return Stream.of("местные рынки", "рынки на станциях и поселениях", "рынки на аванпостах в системе");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(229)
    @MethodSource
    void queryTotalBounties(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBountiesCollectedQuery.ID);
    }

    static Stream<String> queryTotalBounties() {
        return Stream.of("награды", "общие награды", "сколько наград");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(231)
    @MethodSource
    void queryBiomeAnalysis(String input) throws InterruptedException {
        assertRouted(input, BiomeAnalyzerQuery.ID);
    }

    static Stream<String> queryBiomeAnalysis() {
        return Stream.of("Проанализируй биом этой звёздной системы", "Анализ биома для планеты А 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(232)
    @MethodSource
    void queryLastBioSample(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromLastBioSampleQuery.ID);
    }

    static Stream<String> queryLastBioSample() {
        return Stream.of("расстояние до последнего биообразца", "Как далеко мы от последнего биообразца");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierRoute() {
        return Stream.of("Что на маршруте авианосца?", "Каков маршрут нашего флотского авианосца?",
                "Сколько прыжков на маршруте авианосца?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierDestination() {
        return Stream.of("Куда летит наш авианосец?", "Какой конечный пункт назначения авианосца?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void querySetCarrierFuelReserve(String input) throws InterruptedException {
        assertRouted(input, SetCarrierFuelReserveCommand.ID);
    }

    static Stream<String> querySetCarrierFuelReserve() {
        return Stream.of("Установи уровень резерва топлива на 5000", "Установи резерв топлива на 10000",
                "Резерв топлива 15000", "Установи резерв топлива на пятнадцать тысяч");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(234)
    @MethodSource
    void disembark(String input) throws InterruptedException {
        assertRouted(input, DisembarkCommand.ID);
    }

    static Stream<String> disembark() {
        return Stream.of("высадиться");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openCentralPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCentralPanelCommand.ID);
    }

    static Stream<String> openCentralPanel() {
        return Stream.of("Открыть панель командира", "открыть центральную панель",
                "открыть панель роли", "открыть наколенный планшет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openFighterPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFighterPanelCommand.ID);
    }

    static Stream<String> openFighterPanel() {
        return Stream.of("показать панель истребителя", "открыть панель истребителя");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(236)
    @MethodSource
    void fighterOpenOrders(String input) throws InterruptedException {
        assertRouted(input, FighterFireAtWillCommand.ID);
    }

    static Stream<String> fighterOpenOrders() {
        return Stream.of("свободный огонь", "огонь по своему усмотрению", "огонь", "открыть огонь");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(237)
    @MethodSource
    void fighterAttackTarget(String input) throws InterruptedException {
        assertRouted(input, FighterAttackTargetCommand.ID);
    }

    static Stream<String> fighterAttackTarget() {
        return Stream.of("истребитель атакуй мою цель", "атакуй мою цель", "истребитель, сосредоточься на моей цели");
    }

    // =========================================================================
    // Fleet carrier management and neutron routes
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(83)
    @MethodSource
    void openFleetCarrierPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayFleetCarrierManagementPanelCommand.ID);
    }

    static Stream<String> openFleetCarrierPanel() {
        return Stream.of("открой панель управления авианосцем", "панель управления авианосцем",
                "открой управление авианосцем");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(86)
    @MethodSource
    void calculateNeutronRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateNeutronStarRouteCommand.ID);
    }

    static Stream<String> calculateNeutronRoute() {
        return Stream.of("рассчитай маршрут через нейтронные звезды с эффективностью 20",
                "рассчитай маршрут через нейтронные звезды с эффективностью 60");
    }

    /**
     * A bare "plot a neutron route" is a complete order, not an incomplete one: efficiency is optional and the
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
                    "рассчитай нейтронный маршрут", CalculateNeutronStarRouteCommand.ID);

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
        return Stream.of("отведи меня к следующей нейтронной звезде",
                "проложи маршрут к следующей точке нейтронной звезды", "следующая нейтронная звезда");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(88)
    @MethodSource
    void clearNeutronStarRoute(String input) throws InterruptedException {
        assertRouted(input, ClearNeutronRouteCommand.ID);
    }

    static Stream<String> clearNeutronStarRoute() {
        return Stream.of("очисти маршрут нейтронной звезды");
    }

    // =========================================================================
    // Trade route and navigation targets
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(300)
    @MethodSource
    void cancelTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CancelTradeRouteCommand.ID);
    }

    static Stream<String> cancelTradeRoute() {
        return Stream.of("отмени торговый маршрут", "останови торговый маршрут",
                "очисти торговый маршрут", "прерви торговый маршрут");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(305)
    @MethodSource
    void setHomeSystem(String input) throws InterruptedException {
        assertRouted(input, SetHomeSystemCommand.ID);
    }

    static Stream<String> setHomeSystem() {
        return Stream.of("установи домашнюю систему", "сделай текущую систему домашней",
                "отметь домашнюю систему");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(306)
    @MethodSource
    void navigateToHomeSystem(String input) throws InterruptedException {
        assertRouted(input, NavigateToHomeSystemCommand.ID);
    }

    static Stream<String> navigateToHomeSystem() {
        return Stream.of("веди домой", "навигация домой", "проложи маршрут домой", "курс домой");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(307)
    @MethodSource
    void navigateFromMemory(String input) throws InterruptedException {
        assertRouted(input, NavigateFromMemoryCommand.ID);
    }

    static Stream<String> navigateFromMemory() {
        return Stream.of("навигация из памяти", "вставь из памяти", "используй адрес из памяти");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(308)
    @MethodSource
    void navigateToCoordinates(String input) throws InterruptedException {
        assertRouted(input, NavigateToCoordinatesCommand.ID);
    }

    static Stream<String> navigateToCoordinates() {
        return Stream.of("лети к координатам широта 12.5 долгота 78.9",
                "веди меня к широте 45.2 долготе 130.7",
                "проложи поверхностный курс к широте минус 12.3 долготе минус 40.5");
    }

    @Test
    @Order(309)
    void navigateToCoordinatesCarriesLatAndLon() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "навигация к координатам широта 12.5 долгота 78.9", NavigateToCoordinatesCommand.ID);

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

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(310)
    @MethodSource
    void launchShipDetachFromStation(String input) throws InterruptedException {
        assertRouted(input, LaunchShipDetachFromStationCommand.ID);
    }

    static Stream<String> launchShipDetachFromStation() {
        return Stream.of("отстыкуй корабль", "взлетай", "отстыковка", "покинь станцию", "запусти корабль");
    }

    // =========================================================================
    // Combat targeting and wing
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(315)
    @MethodSource
    void targetSubsystem(String input) throws InterruptedException {
        assertRouted(input, TargetSubsystemCommand.ID);
    }

    static Stream<String> targetSubsystem() {
        return Stream.of("цель силовая установка", "цель FSD", "цель двигатели",
                "цель щит", "цель жизнеобеспечение");
    }

    @Test
    @Order(316)
    void targetSubsystemCarriesTheSubsystemName() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "цель распределитель энергии", TargetSubsystemCommand.ID);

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
        return Stream.of("цель ведомый один", "ведомый альфа");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(318)
    @MethodSource
    void targetWingman2(String input) throws InterruptedException {
        assertRouted(input, TargetWingman2Command.ID);
    }

    static Stream<String> targetWingman2() {
        return Stream.of("цель ведомый два", "ведомый браво");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(319)
    @MethodSource
    void targetWingman3(String input) throws InterruptedException {
        assertRouted(input, TargetWingman3Command.ID);
    }

    static Stream<String> targetWingman3() {
        return Stream.of("цель ведомый три", "ведомый чарли");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(320)
    @MethodSource
    void wingNavLock(String input) throws InterruptedException {
        assertRouted(input, WingNavLockCommand.ID);
    }

    static Stream<String> wingNavLock() {
        return Stream.of("навигационная привязка крыла", "привязка к ведомому", "следовать за ведомым");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(321)
    @MethodSource
    void selectFireGroupByNato(String input) throws InterruptedException {
        assertRouted(input, SelectFireGroupByNatoCommand.ID);
    }

    static Stream<String> selectFireGroupByNato() {
        return Stream.of("выбери огневую группу браво", "переключись на огневую группу альфа",
                "огневая группа чарли");
    }

    @Test
    @Order(322)
    void selectFireGroupCarriesTheNatoWord() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "переключись на огневую группу браво", SelectFireGroupByNatoCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(SelectFireGroupByNatoCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + SelectFireGroupByNatoCommand.ID),
                () -> assertEquals("bravo",
                        harness.lastArgument(SelectFireGroupByNatoCommand.ID, "key").orElse("<missing>"),
                        "The NATO word was not passed to select_fire_group_by_nato.key")
        );
    }

    // =========================================================================
    // Fighter, SRV, Nomad and surface recovery
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(325)
    @MethodSource
    void deployFighter(String input) throws InterruptedException {
        assertRouted(input, DeployFighterCommand.ID);
    }

    static Stream<String> deployFighter() {
        return Stream.of("выпусти истребитель", "запусти истребитель", "отправь истребитель",
                "подними малый корабль");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(326)
    @MethodSource
    void fighterDefend(String input) throws InterruptedException {
        assertRouted(input, FighterDefendCommand.ID);
    }

    static Stream<String> fighterDefend() {
        return Stream.of("истребитель защищай корабль", "прикажи истребителю обороняться", "истребитель оборона");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(327)
    @MethodSource
    void fighterHoldFire(String input) throws InterruptedException {
        assertRouted(input, FighterHoldFireCommand.ID);
    }

    static Stream<String> fighterHoldFire() {
        return Stream.of("истребитель прекратить огонь", "истребитель не стрелять", "не открывать огонь");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(328)
    @MethodSource
    void fighterReturnToShip(String input) throws InterruptedException {
        assertRouted(input, FighterReturnToShipCommand.ID);
    }

    static Stream<String> fighterReturnToShip() {
        return Stream.of("истребитель вернись на корабль", "истребитель стыковка", "отозвать истребитель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(330)
    @MethodSource
    void driveAssist(String input) throws InterruptedException {
        assertRouted(input, DriveAssistCommand.ID);
    }

    static Stream<String> driveAssist() {
        return Stream.of("помощь вождения", "ассистент вождения", "ассистент SRV");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(331)
    @MethodSource
    void recoverSrv(String input) throws InterruptedException {
        assertRouted(input, RecoverSrvVehicleGetOnBoardShipCommand.ID);
    }

    static Stream<String> recoverSrv() {
        return Stream.of("вернуть SRV", "подбери машину", "забери тачку на борт", "стыковка SRV");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(332)
    @MethodSource
    void launchNomad(String input) throws InterruptedException {
        assertRouted(input, LaunchNomadCommand.ID);
    }

    static Stream<String> launchNomad() {
        return Stream.of("запусти номад", "запусти разведчика", "разверни планетарный разведчик", "разверни номад");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(333)
    @MethodSource
    void returnToSurface(String input) throws InterruptedException {
        assertRouted(input, ReturnToSurfaceCommand.ID);
    }

    static Stream<String> returnToSurface() {
        return Stream.of("верни корабль на поверхность", "забери меня", "вызови корабль", "посади корабль рядом");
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
        return Stream.of("найди торговца сырьевыми материалами", "сырьевой торговец",
                "где обменять сырьевые материалы");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(10)
    @MethodSource
    void startListening(String input) throws InterruptedException {
        assertRouted(input, WakeupCommand.ID);
    }

    static Stream<String> startListening() {
        return Stream.of("проснись", "просыпайся");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(11)
    @MethodSource
    void ignoreMe(String input) throws InterruptedException {
        assertRouted(input, SleepCommand.ID);
    }

    static Stream<String> ignoreMe() {
        return Stream.of("игнорируй меня", "не слушай", "спи");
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
        return Stream.of("добавь пейнит в цели добычи",
                "добавь платину как цель для добычи",
                "отслеживай низкотемпературные алмазы при разведке астероидов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(401)
    @MethodSource
    void removeMiningTarget(String input) throws InterruptedException {
        assertRouted(input, RemoveMiningTargetCommand.ID);
    }

    static Stream<String> removeMiningTarget() {
        return Stream.of("убери пейнит из целей добычи",
                "перестань отслеживать платину в разведчике",
                "удали цель добычи бромеллит");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(402)
    @MethodSource
    void clearMiningTargets(String input) throws InterruptedException {
        assertRouted(input, ClearMiningTargetsCommand.ID);
    }

    static Stream<String> clearMiningTargets() {
        return Stream.of("очисти цели добычи",
                "удали все цели добычи",
                "очисти список целей для разведчика");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(403)
    @MethodSource
    void excludeStarSystemFromSearches(String input) throws InterruptedException {
        assertRouted(input, ExcludeStarSystemFromSearchesCommand.ID);
    }

    static Stream<String> excludeStarSystemFromSearches() {
        return Stream.of("исключи эту систему из поиска",
                "больше не ищи в этой системе",
                "этой станции не существует, исключи систему из поиска");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(404)
    @MethodSource
    void allowStarSystemInSearchesAgain(String input) throws InterruptedException {
        assertRouted(input, AllowStarSystemInSearchesAgainCommand.ID);
    }

    static Stream<String> allowStarSystemInSearchesAgain() {
        return Stream.of("снова разреши эту систему в поиске",
                "верни эту систему в поиск",
                "разбань эту систему");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(405)
    @MethodSource
    void bookmarkCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, BookmarkCurrentLocationCommand.ID);
    }

    static Stream<String> bookmarkCurrentLocation() {
        return Stream.of("добавь это место в закладки",
                "сохрани эту точку",
                "запомни это место на потом");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(406)
    @MethodSource
    void showLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, ShowLocationBookmarksCommand.ID);
    }

    static Stream<String> showLocationBookmarks() {
        return Stream.of("покажи мои закладки",
                "выведи список сохранённых мест",
                "открой закладки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(407)
    @MethodSource
    void navigateToLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, NavigateToLocationBookmarkCommand.ID);
    }

    static Stream<String> navigateToLocationBookmark() {
        return Stream.of("веди меня к закладке 3",
                "проложи маршрут к закладке два",
                "лети к закладке номер 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(408)
    @MethodSource
    void deleteLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, DeleteLocationBookmarkCommand.ID);
    }

    static Stream<String> deleteLocationBookmark() {
        return Stream.of("удали закладку 4",
                "убери закладку номер два",
                "забудь закладку 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(409)
    @MethodSource
    void calculateFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateFleetCarrierRouteCommand.ID);
    }

    static Stream<String> calculateFleetCarrierRoute() {
        return Stream.of("проложи маршрут авианосца",
                "рассчитай новый маршрут для флотского авианосца",
                "спланируй прыжки авианосца");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(410)
    @MethodSource
    void clearFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, ClearFleetCarrierRouteCommand.ID);
    }

    static Stream<String> clearFleetCarrierRoute() {
        return Stream.of("отмени маршрут авианосца",
                "сбрось маршрут флотского авианосца",
                "прерви перелёт авианосца");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(411)
    @MethodSource
    void calculateTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateTradeRouteCommand.ID);
    }

    static Stream<String> calculateTradeRoute() {
        return Stream.of("рассчитай торговый маршрут",
                "найди мне выгодный торговый маршрут",
                "спланируй торговый рейс");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(412)
    @MethodSource
    void monetizeRoute(String input) throws InterruptedException {
        assertRouted(input, MonetizeRouteCommand.ID);
    }

    static Stream<String> monetizeRoute() {
        return Stream.of("монетизируй этот маршрут",
                "найди, чем поторговать по пути",
                "давай заработаем по дороге");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(413)
    @MethodSource
    void queryTradeRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeScheduleQuery.ID);
    }

    static Stream<String> queryTradeRoute() {
        return Stream.of("какой у нас торговый маршрут",
                "чем мы торгуем",
                "зачитай торговый план");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(414)
    @MethodSource
    void queryTradeProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeProfileQuery.ID);
    }

    static Stream<String> queryTradeProfile() {
        return Stream.of("какой у меня торговый профиль",
                "покажи настройки торговли",
                "какие параметры торговли");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(415)
    @MethodSource
    void tradeProfileSetBudget(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetBudgetCommand.ID);
    }

    static Stream<String> tradeProfileSetBudget() {
        return Stream.of("установи торговый бюджет 10 миллионов",
                "измени стартовый бюджет торгового профиля на 5000000",
                "мой бюджет на торговлю два миллиона кредитов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(416)
    @MethodSource
    void tradeProfileSetMaxDistance(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxDistanceCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxDistance() {
        return Stream.of("установи максимальную дистанцию торговли 1000 световых секунд",
                "измени максимальное расстояние в торговом профиле на 500",
                "максимальное расстояние до станции для торговли две тысячи световых секунд");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(417)
    @MethodSource
    void tradeProfileSetMaxStops(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxStopsCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxStops() {
        return Stream.of("установи максимум торговых остановок 4",
                "измени максимум остановок в торговом профиле на 3",
                "ограничь торговый маршрут пятью остановками");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(418)
    @MethodSource
    void tradeProfileTogglePermitSystems(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePermitSystemsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePermitSystems() {
        return Stream.of("разреши системы с пропуском в торговых маршрутах",
                "запрети системы с допуском",
                "никаких систем с пропуском в торговом поиске");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(419)
    @MethodSource
    void tradeProfileTogglePlanetaryPorts(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePlanetaryPortsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePlanetaryPorts() {
        return Stream.of("разреши планетарные порты",
                "исключи планетарные порты из торгового маршрута",
                "без планетарных портов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(420)
    @MethodSource
    void tradeProfileToggleProhibitedCargo(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleProhibitedCargoCommand.ID);
    }

    static Stream<String> tradeProfileToggleProhibitedCargo() {
        return Stream.of("разреши запрещённый груз",
                "исключи нелегальный груз из торговых маршрутов",
                "никакого запрещённого груза");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(421)
    @MethodSource
    void tradeProfileToggleStrongholds(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleStrongholdsCommand.ID);
    }

    static Stream<String> tradeProfileToggleStrongholds() {
        return Stream.of("разреши цитадели",
                "исключи системы-цитадели",
                "без цитаделей в торговом маршруте");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(422)
    @MethodSource
    void clearReminders(String input) throws InterruptedException {
        assertRouted(input, ClearRemindersCommand.ID);
    }

    static Stream<String> clearReminders() {
        return Stream.of("удали все напоминания",
                "сотри мои напоминания",
                "забудь напоминания");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(423)
    @MethodSource
    void setTimedReminder(String input) throws InterruptedException {
        assertRouted(input, SetTimedReminderCommand.ID);
    }

    static Stream<String> setTimedReminder() {
        return Stream.of("напомни мне через 10 минут проверить авианосец",
                "поставь таймер на пять минут, чтобы продать груз",
                "через 15 минут напомни мне заправиться");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(424)
    @MethodSource
    void deleteCodexEntry(String input) throws InterruptedException {
        assertRouted(input, DeleteCodexEntryCommand.ID);
    }

    static Stream<String> deleteCodexEntry() {
        return Stream.of("удали эту запись кодекса",
                "перестань отслеживать эту органику",
                "удали эту запись");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(425)
    @MethodSource
    void activateUiControl(String input) throws InterruptedException {
        assertRouted(input, ActivateUiControlCommand.ID);
    }

    static Stream<String> activateUiControl() {
        return Stream.of("активировать",
                "нажми выбор",
                "выбери этот пункт");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(426)
    @MethodSource
    void cycleNextPage(String input) throws InterruptedException {
        assertRouted(input, CycleNextPageCommand.ID);
    }

    static Stream<String> cycleNextPage() {
        return Stream.of("страницу вперёд",
                "следующая страница вкладки",
                "переключись на следующую страницу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(427)
    @MethodSource
    void cyclePreviousPage(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPageCommand.ID);
    }

    static Stream<String> cyclePreviousPage() {
        return Stream.of("страницу назад",
                "предыдущая страница вкладки",
                "переключись на предыдущую страницу");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(428)
    @MethodSource
    void cycleNextPanel(String input) throws InterruptedException {
        assertRouted(input, CycleNextPanelCommand.ID);
    }

    static Stream<String> cycleNextPanel() {
        return Stream.of("следующая панель",
                "переключись на следующую панель",
                "следующая вкладка");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(429)
    @MethodSource
    void cyclePreviousPanel(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPanelCommand.ID);
    }

    static Stream<String> cyclePreviousPanel() {
        return Stream.of("предыдущая панель",
                "вернись на панель назад",
                "переключись на предыдущую панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(430)
    @MethodSource
    void displayRadarPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayRadarPanelCommand.ID);
    }

    static Stream<String> displayRadarPanel() {
        return Stream.of("открой радар",
                "покажи панель сенсоров",
                "панель радара");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(431)
    @MethodSource
    void showChatCommsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowChatCommsPanelCommand.ID);
    }

    static Stream<String> showChatCommsPanel() {
        return Stream.of("открой связь",
                "покажи панель чата",
                "панель связи");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(432)
    @MethodSource
    void showContactsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowContactsPanelCommand.ID);
    }

    static Stream<String> showContactsPanel() {
        return Stream.of("покажи контакты",
                "открой панель контактов",
                "контакты");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(433)
    @MethodSource
    void showCrewPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCrewPanelCommand.ID);
    }

    static Stream<String> showCrewPanel() {
        return Stream.of("панель экипажа",
                "открой панель экипажа",
                "покажи мне экипаж");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(434)
    @MethodSource
    void showEmailInboxPanel(String input) throws InterruptedException {
        assertRouted(input, ShowEmailInboxPanelCommand.ID);
    }

    static Stream<String> showEmailInboxPanel() {
        return Stream.of("открой входящие",
                "покажи мою входящую почту",
                "проверь почту");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(435)
    @MethodSource
    void showFireGroupsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFireGroupsPanelCommand.ID);
    }

    static Stream<String> showFireGroupsPanel() {
        return Stream.of("открой панель огневых групп",
                "покажи огневые группы",
                "настройка огневых групп");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(436)
    @MethodSource
    void showHistoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowHistoryPanelCommand.ID);
    }

    static Stream<String> showHistoryPanel() {
        return Stream.of("открой историю связи",
                "покажи панель истории",
                "панель истории");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(437)
    @MethodSource
    void showInternalPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInternalPanelCommand.ID);
    }

    static Stream<String> showInternalPanel() {
        return Stream.of("открой внутреннюю панель",
                "покажи правую панель",
                "внутренняя панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(438)
    @MethodSource
    void showSocialPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSocialPanelCommand.ID);
    }

    static Stream<String> showSocialPanel() {
        return Stream.of("социальная панель",
                "открой список друзей",
                "покажи социальную панель");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(439)
    @MethodSource
    void showSquadronPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSquadronPanelCommand.ID);
    }

    static Stream<String> showSquadronPanel() {
        return Stream.of("панель эскадрильи",
                "открой панель эскадрильи",
                "покажи мою эскадрилью");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(440)
    @MethodSource
    void showStationServicesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStationServicesPanelCommand.ID);
    }

    static Stream<String> showStationServicesPanel() {
        return Stream.of("открой услуги станции",
                "услуги станции",
                "покажи меню услуг");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(441)
    @MethodSource
    void showStoragePanel(String input) throws InterruptedException {
        assertRouted(input, ShowStoragePanelCommand.ID);
    }

    static Stream<String> showStoragePanel() {
        return Stream.of("открой хранилище",
                "покажи модули на хранении",
                "панель хранилища");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(442)
    @MethodSource
    void showTransactionsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowTransactionsPanelCommand.ID);
    }

    static Stream<String> showTransactionsPanel() {
        return Stream.of("панель транзакций",
                "открой панель транзакций",
                "покажи мои транзакции");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(443)
    @MethodSource
    void showHudOverlay(String input) throws InterruptedException {
        assertRouted(input, ShowHudOverlayCommand.ID);
    }

    static Stream<String> showHudOverlay() {
        return Stream.of("покажи оверлей",
                "включи оверлей",
                "выведи HUD-оверлей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(444)
    @MethodSource
    void transferPowerToSystems(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShipSystemsCommand.ID);
    }

    static Stream<String> transferPowerToSystems() {
        return Stream.of("питание на системы",
                "четыре пипса на системы",
                "максимум на системы");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(445)
    @MethodSource
    void deployVehicleSrv(String input) throws InterruptedException {
        assertRouted(input, DeployVehicleSrvCommand.ID);
    }

    static Stream<String> deployVehicleSrv() {
        return Stream.of("высади SRV",
                "спусти багги",
                "разверни Scarab");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(446)
    @MethodSource
    void findFuelStation(String input) throws InterruptedException {
        assertRouted(input, FindFuelStationCommand.ID);
    }

    static Stream<String> findFuelStation() {
        return Stream.of("найди станцию с топливом",
                "где можно заправиться",
                "мне нужно топливо");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(447)
    @MethodSource
    void findEncodedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindEncodedMaterialTraderCommand.ID);
    }

    static Stream<String> findEncodedMaterialTrader() {
        return Stream.of("найди торговца закодированными материалами",
                "ближайший торговец данными",
                "где обменять закодированные материалы");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(448)
    @MethodSource
    void findManufacturedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindManufacturedMaterialTraderCommand.ID);
    }

    static Stream<String> findManufacturedMaterialTrader() {
        return Stream.of("найди торговца промышленными материалами",
                "ближайший торговец промышленными материалами",
                "где обменять промышленные материалы");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(449)
    @MethodSource
    void findGuardianTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindGuardianTechnologyBrokerCommand.ID);
    }

    static Stream<String> findGuardianTechnologyBroker() {
        return Stream.of("найди технологического брокера Стражей",
                "ближайший брокер технологий Стражей",
                "где разблокировать модули Стражей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(450)
    @MethodSource
    void findHumanTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindHumanTechnologyBrokerCommand.ID);
    }

    static Stream<String> findHumanTechnologyBroker() {
        return Stream.of("найди технологического брокера людей",
                "ближайший человеческий брокер технологий",
                "где брокер для человеческих модулей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(451)
    @MethodSource
    void findInterstellarFactor(String input) throws InterruptedException {
        assertRouted(input, FindInterstellarFactorCommand.ID);
    }

    static Stream<String> findInterstellarFactor() {
        return Stream.of("найди межзвёздных факторов",
                "где погасить мой штраф за голову",
                "ближайший межзвёздный фактор");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(452)
    @MethodSource
    void findVistaGenomics(String input) throws InterruptedException {
        assertRouted(input, FindVistaGenomicsCommand.ID);
    }

    static Stream<String> findVistaGenomics() {
        return Stream.of("найди Vista Genomics",
                "где продать данные экзобиологии",
                "ближайшая Vista Genomics");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(453)
    @MethodSource
    void findCommodity(String input) throws InterruptedException {
        assertRouted(input, FindCommodityCommand.ID);
    }

    static Stream<String> findCommodity() {
        return Stream.of("где купить золото",
                "найди самый дешёвый тритий",
                "где купить палладий в пределах 40 световых лет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(454)
    @MethodSource
    void findWhereToSellCommodity(String input) throws InterruptedException {
        assertRouted(input, SellCommodityCommand.ID);
    }

    static Stream<String> findWhereToSellCommodity() {
        return Stream.of("где продать золото",
                "найди лучшее место, чтобы продать мой тритий",
                "найди покупателя на палладий в радиусе пятидесяти световых лет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(455)
    @MethodSource
    void findMissionCommodity(String input) throws InterruptedException {
        assertRouted(input, FindMissionCommodityCommand.ID);
    }

    static Stream<String> findMissionCommodity() {
        return Stream.of("найди груз для миссии",
                "где купить то, что нужно для миссии",
                "достань товар для задания");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(456)
    @MethodSource
    void findShipyard(String input) throws InterruptedException {
        assertRouted(input, FindShipyardCommand.ID);
    }

    static Stream<String> findShipyard() {
        return Stream.of("найди верфь, где продаётся Python",
                "на какой верфи продаётся Anaconda",
                "найди ближайшую верфь с Krait Mk II");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(457)
    @MethodSource
    void findWhereToCollectRawMaterial(String input) throws InterruptedException {
        assertRouted(input, FindWhereToCollectRawMaterialCommand.ID);
    }

    static Stream<String> findWhereToCollectRawMaterial() {
        return Stream.of("где нафармить теллур",
                "найди мозговые деревья с полонием",
                "где собрать сурьму");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(458)
    @MethodSource
    void navigateToPlaceByName(String input) throws InterruptedException {
        assertRouted(input, NavigateToPlaceByNameCommand.ID);
    }

    static Stream<String> navigateToPlaceByName() {
        return Stream.of("веди меня в Shinrarta Dezhra",
                "проложи маршрут к станции Jameson Memorial",
                "курс на Колонию");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(459)
    @MethodSource
    void findBountyHuntingGround(String input) throws InterruptedException {
        assertRouted(input, FindBountyHuntingGroundCommand.ID);
    }

    static Stream<String> findBountyHuntingGround() {
        return Stream.of("найди место для охоты за головами",
                "найди мне зону добычи ресурсов в пределах 50 световых лет",
                "где поохотиться за наградами");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(460)
    @MethodSource
    void findConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindConflictZoneCommand.ID);
    }

    static Stream<String> findConflictZone() {
        return Stream.of("найди зону конфликта",
                "найди войну, где можно повоевать",
                "где ближайшая зона боевых действий");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(461)
    @MethodSource
    void findPowerConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindPowerConflictZoneCommand.ID);
    }

    static Stream<String> findPowerConflictZone() {
        return Stream.of("найди зону конфликта Powerplay",
                "где воюет моя держава",
                "найди зону войны Powerplay в пределах 60 световых лет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(462)
    @MethodSource
    void findPirateMassacreMissions(String input) throws InterruptedException {
        assertRouted(input, FindPirateMassacreMissionsCommand.ID);
    }

    static Stream<String> findPirateMassacreMissions() {
        return Stream.of("найди миссии на уничтожение пиратов",
                "где набрать стопку миссий на резню",
                "найди источники миссий на уничтожение в радиусе ста световых лет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(463)
    @MethodSource
    void navigateToPirateMissionProvider(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionProviderCommand.ID);
    }

    static Stream<String> navigateToPirateMissionProvider() {
        return Stream.of("лети к выдающему пиратские миссии",
                "веди меня в систему, где выдают миссии",
                "проложи маршрут туда, где я беру миссии на уничтожение");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(464)
    @MethodSource
    void navigateToPirateMissionTarget(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionTargetCommand.ID);
    }

    static Stream<String> navigateToPirateMissionTarget() {
        return Stream.of("лети к цели пиратской миссии",
                "веди меня в целевую систему миссий на уничтожение",
                "курс к цели пиратской миссии");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(465)
    @MethodSource
    void forgetHuntingGround(String input) throws InterruptedException {
        assertRouted(input, ForgetHuntingGroundCommand.ID);
    }

    static Stream<String> forgetHuntingGround() {
        return Stream.of("забудь это место охоты",
                "больше не советуй эту систему для охоты",
                "забудь охотничью зону");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(466)
    @MethodSource
    void scanJournalsForHuntingGrounds(String input) throws InterruptedException {
        assertRouted(input, ScanJournalsForHuntingGroundsCommand.ID);
    }

    static Stream<String> scanJournalsForHuntingGrounds() {
        return Stream.of("просканируй мои журналы на места для охоты",
                "изучи места охоты по моим журналам",
                "прочитай мои старые журналы в поисках зон добычи ресурсов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(467)
    @MethodSource
    void playMusic(String input) throws InterruptedException {
        assertRouted(input, PlayMusicCommand.ID);
    }

    static Stream<String> playMusic() {
        return Stream.of("включи музыку",
                "продолжи музыку",
                "поставь какую-нибудь музыку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(468)
    @MethodSource
    void pauseMusic(String input) throws InterruptedException {
        assertRouted(input, PauseMusicCommand.ID);
    }

    static Stream<String> pauseMusic() {
        return Stream.of("поставь музыку на паузу",
                "останови музыку",
                "выключи музыку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(469)
    @MethodSource
    void nextMusicTrack(String input) throws InterruptedException {
        assertRouted(input, NextMusicTrackCommand.ID);
    }

    static Stream<String> nextMusicTrack() {
        return Stream.of("следующий трек",
                "пропусти эту песню",
                "следующую песню, пожалуйста");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(470)
    @MethodSource
    void previousMusicTrack(String input) throws InterruptedException {
        assertRouted(input, PreviousMusicTrackCommand.ID);
    }

    static Stream<String> previousMusicTrack() {
        return Stream.of("предыдущий трек",
                "верни прошлую песню",
                "включи предыдущую песню");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(471)
    @MethodSource
    void restartMusicPlaylist(String input) throws InterruptedException {
        assertRouted(input, RestartMusicPlaylistCommand.ID);
    }

    static Stream<String> restartMusicPlaylist() {
        return Stream.of("перезапусти плейлист",
                "включи музыку с самого начала",
                "начни плейлист заново");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(472)
    @MethodSource
    void shuffleMusic(String input) throws InterruptedException {
        assertRouted(input, ShuffleMusicCommand.ID);
    }

    static Stream<String> shuffleMusic() {
        return Stream.of("перемешай музыку",
                "играй музыку в случайном порядке",
                "играй музыку по порядку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(473)
    @MethodSource
    void playMusicTrackByName(String input) throws InterruptedException {
        assertRouted(input, PlayMusicTrackByNameCommand.ID);
    }

    static Stream<String> playMusicTrackByName() {
        return Stream.of("поставь песню Rocket Man",
                "поставь Bohemian Rhapsody",
                "включи трек Starlight");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(474)
    @MethodSource
    void toggleCargoScoopPickupAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopPickupAnnouncementsCommand.ID);
    }

    static Stream<String> toggleCargoScoopPickupAnnouncements() {
        return Stream.of("выключи оповещения грузозаборника",
                "сообщай, что подобрал грузозаборник",
                "хватит рассказывать, что подбирает грузозаборник");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(475)
    @MethodSource
    void toggleDiscoveryAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleDiscoveryAnnouncementsCommand.ID);
    }

    static Stream<String> toggleDiscoveryAnnouncements() {
        return Stream.of("выключи оповещения об открытиях",
                "оповещения об открытиях включить",
                "перестань объявлять открытия");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(476)
    @MethodSource
    void toggleMiningAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleMiningAnnouncementsCommand.ID);
    }

    static Stream<String> toggleMiningAnnouncements() {
        return Stream.of("оповещения о добыче выключить",
                "включи оповещения о добыче",
                "хватит докладывать о добыче");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(477)
    @MethodSource
    void togglePlanetaryApproachAnnouncements(String input) throws InterruptedException {
        assertRouted(input, TogglePlanetaryApproachAnnouncementsCommand.ID);
    }

    static Stream<String> togglePlanetaryApproachAnnouncements() {
        return Stream.of("выключи оповещения о сближении с планетой",
                "брифинг при подлёте к планете включить",
                "хватит брифингов при подходе к планете");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(478)
    @MethodSource
    void toggleRadarAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRadarAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRadarAnnouncements() {
        return Stream.of("оповещения радара выключить",
                "включи оповещения о контактах радара",
                "перестань объявлять контакты на радаре");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(479)
    @MethodSource
    void toggleRadio(String input) throws InterruptedException {
        assertRouted(input, ToggleRadioCommand.ID);
    }

    static Stream<String> toggleRadio() {
        return Stream.of("выключи радио",
                "радио включить",
                "заглуши радиопереговоры");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(480)
    @MethodSource
    void toggleRouteAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRouteAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRouteAnnouncements() {
        return Stream.of("оповещения о маршруте выключить",
                "включи оповещения о маршруте",
                "перестань объявлять прыжки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(481)
    @MethodSource
    void queryCarriers(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarriersQuery.ID);
    }

    static Stream<String> queryCarriers() {
        return Stream.of("есть в этой системе флотские авианосцы",
                "сколько здесь авианосцев",
                "перечисли авианосцы в системе");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(482)
    @MethodSource
    void queryConstructionSiteProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeConstructionSiteQuery.ID);
    }

    static Stream<String> queryConstructionSiteProgress() {
        return Stream.of("как идёт строительство",
                "что ещё нужно для стройки",
                "прогресс строительной площадки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(483)
    @MethodSource
    void queryDistanceToBody(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceToStellarObjectQuery.ID);
    }

    static Stream<String> queryDistanceToBody() {
        return Stream.of("как далеко до планеты 3",
                "расстояние до станции",
                "далеко ли до луны A 2");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(484)
    @MethodSource
    void queryLocalOutfitting(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLocalOutfittingQuery.ID);
    }

    static Stream<String> queryLocalOutfitting() {
        return Stream.of("какие модули продаёт эта станция",
                "покажи снаряжение здесь",
                "какие улучшения для корабля тут есть");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(485)
    @MethodSource
    void queryMissionsAndRewards(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMissionQuery.ID);
    }

    static Stream<String> queryMissionsAndRewards() {
        return Stream.of("какие у нас активные миссии",
                "зачитай журнал миссий",
                "какие миссии у нас есть");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(486)
    @MethodSource
    void queryPirateMission(String input) throws InterruptedException {
        assertRouted(input, AnalyzePirateMissionQuery.ID);
    }

    static Stream<String> queryPirateMission() {
        return Stream.of("сколько ещё убийств по миссиям на уничтожение",
                "прогресс миссий на уничтожение",
                "сколько пиратов мне ещё нужно убить");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(487)
    @MethodSource
    void queryPopulation(String input) throws InterruptedException {
        assertRouted(input, AnalyzePopulationQuery.ID);
    }

    static Stream<String> queryPopulation() {
        return Stream.of("какое здесь население",
                "сколько людей живёт в этой системе",
                "население этой станции");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(488)
    @MethodSource
    void querySelfDiagnostic(String input) throws InterruptedException {
        assertRouted(input, SelfDiagnosticQuery.ID);
    }

    static Stream<String> querySelfDiagnostic() {
        return Stream.of("запусти диагностику",
                "ты нормально работаешь",
                "проверь своё соединение");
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
        return Stream.of("открой страницу материалов во FrameShift",
                "покажи мне дашборд во FrameShift",
                "переключи FrameShift на поиск HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(601)
    @MethodSource
    void frameShiftFindHge(String input) throws InterruptedException {
        assertRouted(input, FrameShiftFindHgeCommand.ID);
    }

    static Stream<String> frameShiftFindHge() {
        return Stream.of("найди через FrameShift сплавы военного класса",
                "спроси FrameShift, где найти фармацевтические изоляционные материалы",
                "найди во FrameShift высококачественные выбросы со сплавами военного класса в пределах 80 световых лет");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(602)
    @MethodSource
    void showFrameShiftShipBuilds(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftShipBuildsCommand.ID);
    }

    static Stream<String> showFrameShiftShipBuilds() {
        return Stream.of("покажи мои сборки кораблей",
                "какие сборки у меня сохранены во FrameShift",
                "список моих сборок FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(603)
    @MethodSource
    void getFrameShiftPartsForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftPartsForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftPartsForCurrentShip() {
        return Stream.of("подбери детали для этого корабля",
                "каких модулей ещё не хватает этому кораблю",
                "через FrameShift закупись для этого корабля");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(604)
    @MethodSource
    void getFrameShiftEngineeringForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftEngineeringForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftEngineeringForCurrentShip() {
        return Stream.of("какие модификации остались на этом корабле",
                "через FrameShift модифицируй этот корабль",
                "какие модификации ещё нужны этому кораблю");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(605)
    @MethodSource
    void findFrameShiftEngineer(String input) throws InterruptedException {
        assertRouted(input, FindFrameShiftEngineerCommand.ID);
    }

    static Stream<String> findFrameShiftEngineer() {
        return Stream.of("кто может модифицировать мой FSD",
                "найди инженера для моих двигателей до пятого уровня",
                "какие инженеры работают с распределителями энергии");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(606)
    @MethodSource
    void showFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftRoutesCommand.ID);
    }

    static Stream<String> showFrameShiftRoutes() {
        return Stream.of("покажи мои сохранённые маршруты",
                "какие маршруты у меня есть во FrameShift",
                "список маршрутов FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(607)
    @MethodSource
    void showFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudCommand.ID);
    }

    static Stream<String> showFrameShiftHud() {
        return Stream.of("включи тактический HUD",
                "покажи HUD FrameShift",
                "используй худ FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(608)
    @MethodSource
    void hideFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, HideFrameShiftHudCommand.ID);
    }

    static Stream<String> hideFrameShiftHud() {
        return Stream.of("выключи HUD FrameShift",
                "скрой тактический худ",
                "больше не используй HUD FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(609)
    @MethodSource
    void showFrameShiftPowerTargets(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftPowerTargetsCommand.ID);
    }

    static Stream<String> showFrameShiftPowerTargets() {
        return Stream.of("покажи мои цели Powerplay",
                "какие системы я сохранил как цели державы",
                "список моих целей Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(610)
    @MethodSource
    void closeShipBuilds(String input) throws InterruptedException {
        assertRouted(input, CloseShipBuildsCommand.ID);
    }

    static Stream<String> closeShipBuilds() {
        return Stream.of("закрой список сборок",
                "со сборками закончили",
                "скрой мои сборки кораблей");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(611)
    @MethodSource
    void getPartsForFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, GetPartsForFrameShiftBuildCommand.ID);
    }

    static Stream<String> getPartsForFrameShiftBuild() {
        return Stream.of("подбери детали для сборки два",
                "где купить модули для сборки 1",
                "закупись для сборки номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(612)
    @MethodSource
    void engineerFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, EngineerFrameShiftBuildCommand.ID);
    }

    static Stream<String> engineerFrameShiftBuild() {
        return Stream.of("модифицируй сборку два",
                "какие инженеры нужны для сборки 1",
                "спланируй инженерные модификации для сборки номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(613)
    @MethodSource
    void closeBuildPartsList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildPartsListCommand.ID);
    }

    static Stream<String> closeBuildPartsList() {
        return Stream.of("закрой список покупок",
                "с покупками закончили",
                "очисти список покупок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(614)
    @MethodSource
    void closeBuildEngineeringList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildEngineeringListCommand.ID);
    }

    static Stream<String> closeBuildEngineeringList() {
        return Stream.of("закрой план модификаций",
                "с модификациями закончили",
                "убери план модификаций с оверлея");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(615)
    @MethodSource
    void findTraderForFrameShiftEngineering(String input) throws InterruptedException {
        assertRouted(input, FindTraderForFrameShiftEngineeringCommand.ID);
    }

    static Stream<String> findTraderForFrameShiftEngineering() {
        return Stream.of("найди торговца для моих материалов на модификации",
                "где обменять материалы для модификаций",
                "веди меня к торговцу материалами для плана модификаций");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(616)
    @MethodSource
    void closeEngineersList(String input) throws InterruptedException {
        assertRouted(input, CloseEngineersListCommand.ID);
    }

    static Stream<String> closeEngineersList() {
        return Stream.of("закрой список инженеров",
                "с инженерами закончили",
                "скрой инженеров");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(617)
    @MethodSource
    void navigateToEngineer(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToEngineerCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToEngineer() {
        return Stream.of("веди меня к инженеру два",
                "проложи маршрут к инженеру 1",
                "лети к инженеру номер два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(618)
    @MethodSource
    void nextListPage(String input) throws InterruptedException {
        assertRouted(input, NextListPageCommand.ID);
    }

    static Stream<String> nextListPage() {
        return Stream.of("следующая страница",
                "покажи следующую страницу списка",
                "прокрути список вниз");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(619)
    @MethodSource
    void previousListPage(String input) throws InterruptedException {
        assertRouted(input, PreviousListPageCommand.ID);
    }

    static Stream<String> previousListPage() {
        return Stream.of("предыдущая страница",
                "предыдущая страница списка",
                "прокрути список вверх");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(620)
    @MethodSource
    void navigateToListNumber(String input) throws InterruptedException {
        assertRouted(input, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToListNumber() {
        return Stream.of("веди меня к номеру два",
                "лети к номеру 1",
                "проложи маршрут к номеру два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(621)
    @MethodSource
    void closeHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, CloseHgeCandidatesCommand.ID);
    }

    static Stream<String> closeHgeCandidates() {
        return Stream.of("закрой список кандидатов",
                "с кандидатами закончили",
                "скрой список HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(622)
    @MethodSource
    void navigateToHgeCandidate(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToHgeCandidateCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToHgeCandidate() {
        return Stream.of("веди меня к кандидату два",
                "проложи маршрут к кандидату HGE 3",
                "лети к кандидату номер один");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(623)
    @MethodSource
    void showHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, ShowHgeCandidatesCommand.ID);
    }

    static Stream<String> showHgeCandidates() {
        return Stream.of("снова покажи кандидатов HGE",
                "покажи список кандидатов",
                "верни результаты FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(624)
    @MethodSource
    void closePowerTargetsList(String input) throws InterruptedException {
        assertRouted(input, ClosePowerTargetsListCommand.ID);
    }

    static Stream<String> closePowerTargetsList() {
        return Stream.of("закрой список целей державы",
                "с целями державы закончили",
                "скрой цели Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(625)
    @MethodSource
    void navigateToPowerTarget(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToPowerTargetCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToPowerTarget() {
        return Stream.of("веди меня к цели державы два",
                "проложи маршрут к цели Powerplay 1",
                "лети к цели державы номер три");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(626)
    @MethodSource
    void closeFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, CloseFrameShiftRoutesCommand.ID);
    }

    static Stream<String> closeFrameShiftRoutes() {
        return Stream.of("закрой список маршрутов",
                "с маршрутами закончили",
                "скрой список маршрутов");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(627)
    @MethodSource
    void useFrameShiftRoute(String input) throws InterruptedException {
        assertRouted(input, UseFrameShiftRouteCommand.ID);
    }

    static Stream<String> useFrameShiftRoute() {
        return Stream.of("используй маршрут два",
                "лети по маршруту 1",
                "загрузи маршрут номер два");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(628)
    @MethodSource
    void closeLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, CloseLocationBookmarksCommand.ID);
    }

    static Stream<String> closeLocationBookmarks() {
        return Stream.of("закрой закладки",
                "с закладками закончили",
                "скрой список закладок");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(629)
    @MethodSource
    void navigateToFrameShiftDestination(String input) throws InterruptedException {
        assertRouted(input, NavigateToFrameShiftDestinationCommand.ID);
    }

    static Stream<String> navigateToFrameShiftDestination() {
        return Stream.of("веди меня туда",
                "проложи маршрут к этому рынку",
                "лети туда");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(630)
    @MethodSource
    void dismissConstructionSite(String input) throws InterruptedException {
        assertRouted(input, DismissConstructionSiteCommand.ID);
    }

    static Stream<String> dismissConstructionSite() {
        return Stream.of("со строительной площадкой мы закончили",
                "перестань отслеживать строительную площадку",
                "забудь стройплощадку");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(631)
    @MethodSource
    void findConstructionSiteCommodity(String input) throws InterruptedException {
        assertRouted(input, FindConstructionCommodityCommand.ID);
    }

    static Stream<String> findConstructionSiteCommodity() {
        return Stream.of("найди груз для строительной площадки",
                "где купить то, что ещё нужно стройке",
                "достань груз для колонизации");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(632)
    @MethodSource
    void navigateToConstructionSite(String input) throws InterruptedException {
        assertRouted(input, NavigateToConstructionSiteCommand.ID);
    }

    static Stream<String> navigateToConstructionSite() {
        return Stream.of("веди меня обратно к строительной площадке",
                "проложи курс к колониальному депо",
                "вернись к стройплощадке");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(633)
    @MethodSource
    void flagExoMasterySystemHarvested(String input) throws InterruptedException {
        assertRouted(input, FlagExoMasterySystemHarvestedCommand.ID);
    }

    static Stream<String> flagExoMasterySystemHarvested() {
        return Stream.of("мы уже собрали образцы во всей этой системе",
                "отметь эту систему как уже собранную",
                "с экзобиологией в этой системе покончено");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(634)
    @MethodSource
    void setCurrentBodyExobiologySurveyComplete(String input) throws InterruptedException {
        assertRouted(input, SetCurrentBodyExobiologySurveyCompleteCommand.ID);
    }

    static Stream<String> setCurrentBodyExobiologySurveyComplete() {
        return Stream.of("мы уже взяли образцы на этой планете",
                "отметь биосканирования здесь как уже выполненные",
                "экзобиология на этом теле уже завершена");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(635)
    @MethodSource
    void navigateToExoMasterySite(String input) throws InterruptedException {
        assertRouted(input, NavigateToExoMasterySiteCommand.ID);
    }

    static Stream<String> navigateToExoMasterySite() {
        return Stream.of("веди меня к следующему месту экзобиологии",
                "проложи курс к самой богатой системе для экзобиологии",
                "следующее место экзо-мастерства");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(636)
    @MethodSource
    void plotRefuelStop(String input) throws InterruptedException {
        assertRouted(input, PlotRefuelStopCommand.ID);
    }

    static Stream<String> plotRefuelStop() {
        return Stream.of("проложи маршрут к остановке для заправки",
                "веди меня к точке заправки",
                "лети заправляться на найденную тобой станцию");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(637)
    @MethodSource
    void replotRoute(String input) throws InterruptedException {
        assertRouted(input, ReplotRouteCommand.ID);
    }

    static Stream<String> replotRoute() {
        return Stream.of("перепроложи маршрут",
                "продолжай к месту назначения",
                "возобнови маршрут после заправки");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(638)
    @MethodSource
    void moveHudOverlayToScreenSection(String input) throws InterruptedException {
        assertRouted(input, MoveHudOverlayToScreenSectionCommand.ID);
    }

    static Stream<String> moveHudOverlayToScreenSection() {
        return Stream.of("перемести оверлей наверх",
                "поставь оверлей в левый нижний угол",
                "передвинь HUD на восток");
    }

    @Test
    @Order(639)
    void navigateToListNumberCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("веди меня к номеру три", NavigateToListNumberCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("используй маршрут два", UseFrameShiftRouteCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("открой страницу материалов во FrameShift", FrameShiftOpenPageCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("перемести оверлей наверх", MoveHudOverlayToScreenSectionCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(MoveHudOverlayToScreenSectionCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + MoveHudOverlayToScreenSectionCommand.ID),
                () -> assertEquals("north",
                        harness.lastArgument(MoveHudOverlayToScreenSectionCommand.ID, "direction").orElse("<missing>"),
                        "The compass direction was not passed to move_hud_overlay_to_screen_section.direction")
        );
    }
}
