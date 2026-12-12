package elite.intel.junit.prompt;

import elite.intel.ai.brain.actions.handlers.commands.builtin.*;
import elite.intel.ai.brain.actions.handlers.queries.*;
import elite.intel.ai.brain.vega.input.VegaRoutingHarness;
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
public class NaturalSpeechIntegrationTestPTBZ {

    private final VegaRoutingHarness harness = new VegaRoutingHarness(Language.PTBZ);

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
        return Stream.of("interrompa", "interromper", "cala a boca");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(13)
    @MethodSource
    void combatMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToCombatModeCommand.ID);
    }

    static Stream<String> combatMode() {
        return Stream.of("modo de combate", "mudar para o modo de combate", "combate", "ativar modo de combate",
                "trocar para o modo de combate");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(14)
    @MethodSource
    void analysisMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToAnalysisModeCommand.ID);
    }

    static Stream<String> analysisMode() {
        return Stream.of("modo de análise", "mudar para o modo de análise", "modo de exploração", "hud de análise",
                "ativar modo de análise", "trocar para o modo de análise");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(15)
    @MethodSource
    void lookAhead(String input) throws InterruptedException {
        assertRouted(input, ResetHeadLookAheadCommand.ID);
    }

    static Stream<String> lookAhead() {
        return Stream.of("olhar para frente", "resetar", "resetar visão", "centralizar visão");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(16)
    @MethodSource
    void honkTheSystem(String input) throws InterruptedException {
        assertRouted(input, RunSystemScanCommand.ID);
    }

    static Stream<String> honkTheSystem() {
        return Stream.of("explore o sistema", "escaneie o sistema", "varrer o sistema");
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
        return Stream.of("parar motores", "parada total", "tudo parado", "desligar motores", "cortar aceleração",
                "aceleração zero", "parar a nave");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(21)
    @MethodSource
    void speed25(String input) throws InterruptedException {
        assertRouted(input, SetSpeed25Command.ID);
    }

    static Stream<String> speed25() {
        return Stream.of("um quarto da aceleração", "25 por cento", "velocidade baixa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(22)
    @MethodSource
    void speed50(String input) throws InterruptedException {
        assertRouted(input, SetSpeed50Command.ID);
    }

    static Stream<String> speed50() {
        return Stream.of("metade da aceleração", "50 por cento", "meia velocidade");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(23)
    @MethodSource
    void speed75(String input) throws InterruptedException {
        assertRouted(input, SetSpeed75Command.ID);
    }

    static Stream<String> speed75() {
        return Stream.of("três quartos da aceleração", "75 por cento", "velocidade de três quartos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(24)
    @MethodSource
    void speed100(String input) throws InterruptedException {
        assertRouted(input, SetSpeed100Command.ID);
    }

    static Stream<String> speed100() {
        return Stream.of("aceleração total", "100 por cento", "velocidade máxima", "aceleração máxima");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(25)
    @MethodSource
    void speedPlus(String input) throws InterruptedException {
        assertRouted(input, IncreaseSpeedCommand.ID);
    }

    static Stream<String> speedPlus() {
        return Stream.of("aumentar velocidade em 10", "aumentar velocidade em 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(26)
    @MethodSource
    void speedMinus(String input) throws InterruptedException {
        assertRouted(input, DecreaseSpeedCommand.ID);
    }

    static Stream<String> speedMinus() {
        return Stream.of("diminuir velocidade em 10", "diminuir velocidade em 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(27)
    @MethodSource
    void optimalSpeed(String input) throws InterruptedException {
        assertRouted(input, SetOptimalSpeedCommand.ID);
    }

    static Stream<String> optimalSpeed() {
        return Stream.of("definir velocidade ótima", "velocidade ótima de aproximação");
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
        return Stream.of("salto para o hiperespaço", "salto", "vamos saltar daqui", "vamos lá",
                "saltar para o próximo ponto de rota",
                // "pular" is the everyday synonym of "saltar" (issue #94)
                "pular para hiperespaço", "vamos pular daqui", "iniciar pulo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(31)
    @MethodSource
    void enterSupercruise(String input) throws InterruptedException {
        assertRouted(input, EnterSuperCruiseCommand.ID);
    }

    static Stream<String> enterSupercruise() {
        return Stream.of("entrar em supercruise", "ativar supercruise", "supercruise", "velocidade da luz",
                // STT rarely recognises the English "supercruise"; "cruzeiro" is what commanders actually say
                // (issue #89). Enter and drop must both carry the term or the one that has it becomes a magnet.
                "entrar em cruzeiro", "ativar super cruzeiro", "cruzeiro");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(32)
    @MethodSource
    void dropFromSupercruise(String input) throws InterruptedException {
        assertRouted(input, DropFromSuperCruiseCommand.ID);
    }

    static Stream<String> dropFromSupercruise() {
        return Stream.of("sair aqui", "cair aqui", "sair do supercruise",
                "sair do cruzeiro", "cair do super cruzeiro", "deixar o cruzeiro");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(33)
    @MethodSource
    void navigateToMission(String input) throws InterruptedException {
        assertRouted(input, NavigateToMissionTargetCommand.ID);
    }

    static Stream<String> navigateToMission() {
        return Stream.of("navegar até a missão ativa", "traçar rota até a missão ativa", "ir até a missão ativa",
                "navegar até a missão", "ir até a missão");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(34)
    @MethodSource
    void navigateToCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> navigateToCarrier() {
        return Stream.of("navegar até o fleet carrier", "voltar ao carrier", "nos leve até o carrier",
                // "porta-frotas" is Frontier's own pt-BR term for Fleet Carrier (issue #86)
                "navegar até o porta-frotas", "voltar ao porta-frotas", "nos leve até o porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(35)
    @MethodSource
    void cancelNavigation(String input) throws InterruptedException {
        assertRouted(input, CancelNavigationCommand.ID);
    }

    static Stream<String> cancelNavigation() {
        return Stream.of("cancelar navegação", "abortar navegação", "parar navegação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(36)
    @MethodSource
    void navigateToLandingZone(String input) throws InterruptedException {
        assertRouted(input, NavigateToLandingZoneCommand.ID);
    }

    static Stream<String> navigateToLandingZone() {
        return Stream.of("navegar até a zona de pouso", "rumo à zona de pouso", "me leve de volta à zona de pouso");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(37)
    @MethodSource
    void targetDestination(String input) throws InterruptedException {
        assertRouted(input, TargetDestinationCommand.ID);
    }

    static Stream<String> targetDestination() {
        return Stream.of("mirar destino", "selecionar destino");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(38)
    @MethodSource
    void clearActiveMissions(String input) throws InterruptedException {
        assertRouted(input, ClearActiveMissionsCommand.ID);
    }

    static Stream<String> clearActiveMissions() {
        return Stream.of("limpar missões ativas", "limpar todas as missões ativas", "apagar missões ativas");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(39)
    @MethodSource
    void nextTradeStop(String input) throws InterruptedException {
        assertRouted(input, NavigateToTradeStopCommand.ID);
    }

    static Stream<String> nextTradeStop() {
        return Stream.of("navegar até a próxima parada comercial", "ir até a próxima parada comercial");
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
        return Stream.of("trem de pouso", "baixar trem de pouso", "abaixar o trem de pouso", "estender trem de pouso");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(41)
    @MethodSource
    void retractLandingGear(String input) throws InterruptedException {
        assertRouted(input, RetractLandingGearCommand.ID);
    }

    static Stream<String> retractLandingGear() {
        return Stream.of("recolher trem de pouso", "trem de pouso para cima", "subir trem de pouso", "guardar trem de pouso");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(42)
    @MethodSource
    void requestDocking(String input) throws InterruptedException {
        assertRouted(input, RequestDockingCommand.ID);
    }

    static Stream<String> requestDocking() {
        return Stream.of("solicitar atracagem", "atracar na estação", "pedido de atracagem", "solicitar pouso",
                "contate a torre e nos consiga uma plataforma", "solicitar permissão de pouso", "solicitar plataforma de pouso",
                "solicitar autorização de pouso");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(43)
    @MethodSource
    void cargoScoop(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopCommand.ID);
    }

    static Stream<String> cargoScoop() {
        return Stream.of("abrir coletor de carga", "estender coletor de carga", "abrir compartimento de carga",
                "abrir a porta do compartimento de carga");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(44)
    @MethodSource
    void nightVision(String input) throws InterruptedException {
        assertRouted(input, ToggleNightVisionOnOffCommand.ID);
    }

    static Stream<String> nightVision() {
        return Stream.of("visão noturna", "ligar visão noturna", "desligar visão noturna");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(45)
    @MethodSource
    void lights(String input) throws InterruptedException {
        assertRouted(input, ToggleLightsOnOffCommand.ID);
    }

    static Stream<String> lights() {
        return Stream.of("faróis", "luzes ligadas", "desligar luzes", "luzes", "ligar as luzes");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(46)
    @MethodSource
    void dismissShip(String input) throws InterruptedException {
        assertRouted(input, DismissShipToOrbitCommand.ID);
    }

    static Stream<String> dismissShip() {
        return Stream.of("dispensar nave", "mandar a nave embora", "nave para a órbita");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(47)
    @MethodSource
    void taxi(String input) throws InterruptedException {
        assertRouted(input, TaxiToLandingPadCommand.ID);
    }

    static Stream<String> taxi() {
        return Stream.of("taxiar para o pouso", "atracagem automática", "piloto automático de pouso", "taxiar",
                "taxiar automaticamente");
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
        return Stream.of("preparar armamento", "armas livres", "prontos para o combate", "armar", "armas prontas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(51)
    @MethodSource
    void retractHardpoints(String input) throws InterruptedException {
        assertRouted(input, RetractHardpointsCommand.ID);
    }

    static Stream<String> retractHardpoints() {
        return Stream.of("recolher armamento", "armas frias", "baixar armas", "guardar hardpoints", "guardar armas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(52)
    @MethodSource
    void deployHeatSink(String input) throws InterruptedException {
        assertRouted(input, DeployHeatSinkCommand.ID);
    }

    static Stream<String> deployHeatSink() {
        return Stream.of("lançar dissipador de calor", "dissipador de calor", "dissipar calor");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(53)
    @MethodSource
    void selectHighestThreat(String input) throws InterruptedException {
        assertRouted(input, TargetHostileHighestThreatCommand.ID);
    }

    static Stream<String> selectHighestThreat() {
        return Stream.of("alvo prioritário", "mirar maior ameaça", "próximo inimigo", "selecionar inimigo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(54)
    @MethodSource
    void deployShieldPowerCell(String input) throws InterruptedException {
        assertRouted(input, DeployShieldCellCommand.ID);
    }

    static Stream<String> deployShieldPowerCell() {
        return Stream.of("usar célula de escudo", "ativar célula de escudo", "banco de células de escudo",
                "usar energia de escudo", "disparar célula de escudo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(55)
    @MethodSource
    void deployChaff(String input) throws InterruptedException {
        assertRouted(input, DeployChaffCommand.ID);
    }

    static Stream<String> deployChaff() {
        return Stream.of("lançar chaff", "usar chaff", "disparar chaff", "soltar contramedidas", "lançar contramedidas", "chaff");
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
        return Stream.of("energia para os escudos", "máximo de escudos", "reforçar escudos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(61)
    @MethodSource
    void powerToEngines(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToEnginesCommand.ID);
    }

    static Stream<String> powerToEngines() {
        return Stream.of("energia para os motores", "máximo de motores", "reforçar motores");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(62)
    @MethodSource
    void powerToWeapons(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToWeaponsCommand.ID);
    }

    static Stream<String> powerToWeapons() {
        return Stream.of("energia para as armas", "máximo de armas", "reforçar armas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(63)
    @MethodSource
    void resetPower(String input) throws InterruptedException {
        assertRouted(input, EqualizePowerCommand.ID);
    }

    static Stream<String> resetPower() {
        return Stream.of("equalizar energia", "balancear energia", "redefinir energia", "distribuir energia igualmente");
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
        return Stream.of("Abrir FSS e escanear.", "Fazer varredura espectral filtrada", "varredura espectral completa",
                "abrir fss");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(71)
    @MethodSource
    void navigateToNextBioSample(String input) throws InterruptedException {
        assertRouted(input, NavigateToBioSampleCodexEntryCommand.ID);
    }

    static Stream<String> navigateToNextBioSample() {
        return Stream.of("Navegar até a próxima amostra biológica", "Navegar até o próximo orgânico",
                "navegar até a entrada do códex",
                // "códice" is the correct Portuguese for codex; "códex" is kept for vulgar speech (issue #97)
                "navegar até a entrada do códice", "me leve até a entrada do códice");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(72)
    @MethodSource
    void findMiningSite(String input) throws InterruptedException {
        assertRouted(input, FindMiningSiteCommand.ID);
    }

    static Stream<String> findMiningSite() {
        return Stream.of("encontrar local de mineração de alexandrita em até 300 anos-luz",
                "encontrar local de mineração de bromelita em 1200 anos-luz", "encontrar campo de asteroides com ouro");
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
        return Stream.of("inserir destino do carrier", "definir destino do carrier", "inserir próximo destino do carrier",
                "inserir destino do porta-frotas", "definir destino do porta-frotas");
    }

    /*
     * @ParameterizedTest(name = "[{index}] \"{0}\"")
     *
     * @Order(81)
     *
     * @MethodSource
     * void clearCarrierRoute(String input) throws InterruptedException {
     * assertRouted(input, CLEAR_FLEET_CARRIER_ROUTE.getAction());
     * }
     *
     * static Stream<String> clearCarrierRoute() {
     * return Stream.of("clear fleet carrier route", "cancel carrier route");
     * }
     */

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(82)
    @MethodSource
    void findNearestCarrier(String input) throws InterruptedException {
        assertRouted(input, FindNearestFleetCarrierCommand.ID);
    }

    static Stream<String> findNearestCarrier() {
        return Stream.of("encontrar o fleet carrier mais próximo", "carrier mais próximo",
                "encontre o porta-frotas mais próximo", "porta-frotas mais próximo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(83)
    @MethodSource
    void calculateCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateFleetCarrierRouteCommand.ID);
    }

    /**
     * The plot-a-route COMMAND. Deliberately excludes the bare noun phrase "rota do porta-frotas" that
     * issue #86 proposed: that phrasing is how a commander ASKS where the carrier is going, and it already
     * belongs to {@link AnalyzeCarrierVoyageQuery} as "rota do carrier". See {@link #querySquadronCarrierRoute}.
     */
    static Stream<String> calculateCarrierRoute() {
        return Stream.of("calcular rota do fleet carrier", "planejar rota do carrier",
                "calcular rota do porta-frotas", "planejar rota do porta-frotas", "preparar rota do porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(84)
    @MethodSource
    void displayCarrierManagementPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayFleetCarrierManagementPanelCommand.ID);
    }

    static Stream<String> displayCarrierManagementPanel() {
        return Stream.of("painel de gerenciamento do carrier", "abrir painel de gerenciamento do carrier",
                "gerenciamento do porta-frotas", "abrir gerenciamento do porta-frotas",
                "mostrar painel do porta-frotas");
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
        return Stream.of("navegar até o carrier do esquadrão", "ir até o carrier do esquadrão",
                "seguir até o carrier do esquadrão",
                // "esquadrão" (not "esquadra") is the correct pt-BR term for a squadron - see issue #88
                "navegar para o porta-frotas do esquadrão", "ir ao porta-frotas do esquadrão",
                "seguir para o porta-frotas do esquadrão");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(86)
    @MethodSource
    void calculateNeutronRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateNeutronStarRouteCommand.ID);
    }

    static Stream<String> calculateNeutronRoute() {
        return Stream.of("calcular rota de nêutrons com eficiência 20", "calcular rota de nêutrons");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(87)
    @MethodSource
    void plotNextNeutronLeg(String input) throws InterruptedException {
        assertRouted(input, PlotRouteNextNeutronStarWaypointCommand.ID);
    }

    static Stream<String> plotNextNeutronLeg() {
        return Stream.of("próximo salto de estrela de nêutrons", "traçar rota até o próximo ponto de estrela de nêutrons",
                "próxima estrela de nêutrons");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(88)
    @MethodSource
    void clearNeutronStarRoute(String input) throws InterruptedException {
        assertRouted(input, ClearNeutronRouteCommand.ID);
    }

    static Stream<String> clearNeutronStarRoute() {
        return Stream.of("limpar rota de nêutrons");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(240)
    @MethodSource
    void querySquadronCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> querySquadronCarrierStatus() {
        return Stream.of("status do carrier do esquadrão", "finanças do carrier do esquadrão", "saldo do carrier do esquadrão",
                "quanto tempo podemos operar o carrier do esquadrão", "trítio do carrier do esquadrão",
                "combustível do carrier do esquadrão", "nível de combustível do carrier do esquadrão",
                "status do porta-frotas do esquadrão", "finanças do porta-frotas do esquadrão",
                "trítio do porta-frotas do esquadrão");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(242)
    @MethodSource
    void querySquadronCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    /**
     * Guards the query/command split introduced with "porta-frotas": the bare noun phrase "rota do
     * porta-frotas" must ASK about the voyage, never plot one. See {@link #calculateCarrierRoute}.
     */
    static Stream<String> querySquadronCarrierRoute() {
        return Stream.of("rota do carrier do esquadrão", "quantos saltos na rota do carrier do esquadrão",
                "rota do porta-frotas", "rota do porta-frotas do esquadrão",
                "quantos saltos na rota do porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(243)
    @MethodSource
    void querySquadronCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierDestination() {
        return Stream.of("para onde o carrier do esquadrão está indo", "destino final do carrier do esquadrão",
                "rumo do carrier do esquadrão",
                "para onde o porta-frotas está indo", "destino final do porta-frotas", "rumo do porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(244)
    @MethodSource
    void querySquadronCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> querySquadronCarrierEta() {
        return Stream.of("ETA do carrier do esquadrão", "quando o carrier do esquadrão chega",
                "quanto falta para o carrier do esquadrão chegar",
                "ETA do porta-frotas", "quando o porta-frotas chega", "horário de chegada do porta-frotas");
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
        return Stream.of("navegar até o fleet carrier", "voltar ao carrier", "nos leve até o carrier",
                "navegar até o porta-frotas", "voltar ao porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(251)
    @MethodSource
    void bareCarrierStatusRoutesToStatusQuery(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> bareCarrierStatusRoutesToStatusQuery() {
        return Stream.of("status do fleet carrier", "saldo do fleet carrier", "finanças do fleet carrier",
                "status do porta-frotas", "saldo do porta-frotas", "finanças do porta-frotas");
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
        return Stream.of("desativar todos os anúncios");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(92)
    @MethodSource
    void setReminder(String input) throws InterruptedException {
        assertRouted(input, SetReminderCommand.ID);
    }

    static Stream<String> setReminder() {
        return Stream.of("definir lembrete reabastecer na próxima parada");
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
        return Stream.of("abrir mapa da galáxia", "mostrar mapa da galáxia", "exibir mapa da galáxia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(101)
    @MethodSource
    void systemMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenSystemMapCommand.ID);
    }

    static Stream<String> systemMap() {
        return Stream.of("abrir mapa local", "mostrar mapa do sistema", "exibir mapa do sistema");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(102)
    @MethodSource
    void navigationPanel(String input) throws InterruptedException {
        assertRouted(input, ShowNavigationPanelCommand.ID);
    }

    static Stream<String> navigationPanel() {
        return Stream.of("mostrar painel de navegação", "abrir painel de navegação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(103)
    @MethodSource
    void modulesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowModulesPanelCommand.ID);
    }

    static Stream<String> modulesPanel() {
        return Stream.of("mostrar painel de módulos", "abrir painel de módulos", "exibir painel de módulos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(104)
    @MethodSource
    void statusPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStatusPanelCommand.ID);
    }

    static Stream<String> statusPanel() {
        return Stream.of("mostrar painel de status", "abrir painel de status");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(105)
    @MethodSource
    void inventoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInventoryPanelCommand.ID);
    }

    static Stream<String> inventoryPanel() {
        return Stream.of("mostrar painel de inventário", "abrir painel de inventário");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(106)
    @MethodSource
    void closePanel(String input) throws InterruptedException {
        assertRouted(input, ExitCloseCommand.ID);
    }

    static Stream<String> closePanel() {
        return Stream.of("fechar painel", "fechar o painel");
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
        return Stream.of("Onde estamos agora?", "qual é a nossa localização", "onde estamos",
                "quanto tempo dura o dia na localização atual");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(202)
    @MethodSource
    void queryShipLoadout(String input) throws InterruptedException {
        assertRouted(input, AnalyzeShipLoadoutQuery.ID);
    }

    static Stream<String> queryShipLoadout() {
        return Stream.of("equipamento da nave", "o que estou pilotando", "equipamentos da nave",
                "você tem coletor de combustível instalado", "você tem armas instaladas",
                "quais armas você tem instaladas", "você tem uma refinaria instalada");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(203)
    @MethodSource
    void queryCargoHold(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCargoHoldQuery.ID);
    }

    static Stream<String> queryCargoHold() {
        return Stream.of("porão de carga", "o que estamos carregando", "conteúdo da carga");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(204)
    @MethodSource
    void queryPlottedRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeRouterQuery.ID);
    }

    static Stream<String> queryPlottedRoute() {
        return Stream.of("rota traçada", "saltos restantes", "quantos saltos até o destino", "já chegamos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(205)
    @MethodSource
    void queryStationsInSystem(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStationsQuery.ID);
    }

    static Stream<String> queryStationsInSystem() {
        return Stream.of("estações no sistema", "quais estações", "estações próximas",
                "há alguma estação ou porto aqui", "algum porto neste sistema estelar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(206)
    @MethodSource
    void queryStellarObjects(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarObjectsQuery.ID);
    }

    static Stream<String> queryStellarObjects() {
        return Stream.of("Quais planetas ou luas pousáveis há neste sistema?",
                "Há anéis de gelo neste sistema estelar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(207)
    @MethodSource
    void queryStellarSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarSignalsQuery.ID);
    }

    static Stream<String> queryStellarSignals() {
        return Stream.of("Quais sinais há neste sistema?", "Quais sinais você vê?", "Algum sinal interessante?",
                "Sinais do sistema?", "O que há neste sistema?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(208)
    @MethodSource
    void queryBioScanProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioScansStarSystemQuery.ID);
    }

    static Stream<String> queryBioScanProgress() {
        return Stream.of("Quais planetas ainda precisam de escaneamento biológico ou orgânico?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(209)
    @MethodSource
    void queryExobiologySamples(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioSamplesPlanetSurfaceQuery.ID);
    }

    static Stream<String> queryExobiologySamples() {
        return Stream.of("Quais escaneamentos biológicos concluímos?", "Quais orgânicos ainda temos que escanear?",
                "Quais orgânicos ou biologia há neste planeta");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(210)
    @MethodSource
    void queryPlayerProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzePlayerProfileQuery.ID);
    }

    static Stream<String> queryPlayerProfile() {
        return Stream.of("perfil do jogador", "perfil do jogador resumir patentes", "perfil do jogador resumir progresso");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(211)
    @MethodSource
    void queryCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> queryCarrierStatus() {
        return Stream.of("Qual é o alcance do nosso fleet carrier?", "Qual é o status de combustível do meu fleet carrier",
                "Quanto tempo podemos operar com os fundos atuais?", "Quão longe o carrier pode saltar com o trítio atual?",
                "trítio do carrier", "combustível do carrier", "nível de trítio",
                "Qual é o alcance do nosso porta-frotas?", "Quão longe o porta-frotas pode saltar?",
                "trítio do porta-frotas", "visão geral do porta-frotas");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(213)
    @MethodSource
    void queryDistanceToCarrier(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromFleetCarrierQuery.ID);
    }

    static Stream<String> queryDistanceToCarrier() {
        return Stream.of("Quão longe estamos do carrier?", "Distância do fleet carrier?",
                "Quão longe está o fleet carrier?",
                "Quão longe estamos do porta-frotas?", "distância até o porta-frotas",
                "onde está nosso porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(214)
    @MethodSource
    void queryFsdTarget(String input) throws InterruptedException {
        assertRouted(input, AnalyzeFsdTargetQuery.ID);
    }

    static Stream<String> queryFsdTarget() {
        return Stream.of("alvo fsd", "qual estrela estamos mirando", "informação sobre o próximo salto");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(215)
    @MethodSource
    void queryExplorationProfits(String input) throws InterruptedException {
        assertRouted(input, AnalyzeExplorationProfitsQuery.ID);
    }

    static Stream<String> queryExplorationProfits() {
        return Stream.of("Potencial de lucro de exploração neste sistema.",
                "Qual é o potencial de lucro de exploração neste sistema?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(216)
    @MethodSource
    void queryTime(String input) throws InterruptedException {
        assertRouted(input, TimeQuery.ID);
    }

    static Stream<String> queryTime() {
        return Stream.of("hora atual", "que horas são", "hora utc");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(217)
    @MethodSource
    void querySystemSecurity(String input) throws InterruptedException {
        assertRouted(input, AnalyzeSystemSecurityQuery.ID);
    }

    static Stream<String> querySystemSecurity() {
        return Stream.of("segurança do sistema", "quem controla este sistema", "facção dominante");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(218)
    @MethodSource
    void queryStationDetails(String input) throws InterruptedException {
        assertRouted(input, StationDataQuery.ID);
    }

    static Stream<String> queryStationDetails() {
        return Stream.of("detalhes da estação", "quais serviços de estação há nesta estação", "quais serviços aqui",
                "informação da estação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(219)
    @MethodSource
    void queryMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyseMaterialsQuery.ID);
    }

    static Stream<String> queryMaterials() {
        return Stream.of("inventário de materiais ferro", "quanto ferro temos", "quanto vanádio temos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(220)
    @MethodSource
    void queryPlanetMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMaterialsOnPlanetQuery.ID);
    }

    static Stream<String> queryPlanetMaterials() {
        return Stream.of("Quais materiais estão disponíveis neste planeta?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(221)
    @MethodSource
    void queryDistanceToBubble(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromTheBubbleQuery.ID);
    }

    static Stream<String> queryDistanceToBubble() {
        return Stream.of("Quão longe estamos da Bolha?", "Distância até a Terra", "Quão longe está a Terra",
                "quão longe da civilização", "quão longe da Terra");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(224)
    @MethodSource
    void queryLastScan(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLastScanQuery.ID);
    }

    static Stream<String> queryLastScan() {
        return Stream.of("Analisar o escaneamento mais recente?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(225)
    @MethodSource
    void queryReminder(String input) throws InterruptedException {
        assertRouted(input, RemindTargetDestinationQuery.ID);
    }

    static Stream<String> queryReminder() {
        return Stream.of("lembrete", "qual era o lembrete", "algum lembrete");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(226)
    @MethodSource
    void queryCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> queryCarrierEta() {
        return Stream.of("Qual é o ETA do salto do nosso fleet carrier?",
                "Qual é o ETA do salto do nosso porta-frotas?", "quando o porta-frotas parte?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(227)
    @MethodSource
    void queryGeoSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeGeologyInStarSystemQuery.ID);
    }

    static Stream<String> queryGeoSignals() {
        return Stream.of("sinais geo", "sinais geológicos", "atividade vulcânica");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(228)
    @MethodSource
    void queryLocalStations(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMarketsQuery.ID);
    }

    static Stream<String> queryLocalStations() {
        return Stream.of("mercados locais", "mercados em estações e assentamentos", "mercados em postos avançados no sistema");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(229)
    @MethodSource
    void queryTotalBounties(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBountiesCollectedQuery.ID);
    }

    static Stream<String> queryTotalBounties() {
        return Stream.of("recompensas", "total de recompensas", "quanto em recompensas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(231)
    @MethodSource
    void queryBiomeAnalysis(String input) throws InterruptedException {
        assertRouted(input, BiomeAnalyzerQuery.ID);
    }

    static Stream<String> queryBiomeAnalysis() {
        return Stream.of("Analisar o bioma deste sistema estelar", "Análise do bioma para o planeta a 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(232)
    @MethodSource
    void queryLastBioSample(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromLastBioSampleQuery.ID);
    }

    static Stream<String> queryLastBioSample() {
        return Stream.of("Localização e distância da última amostra biológica.",
                "Quão longe estamos da última amostra biológica?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierRoute() {
        return Stream.of("O que há na rota do carrier?", "Qual é a rota do nosso fleet carrier?",
                "Quantos saltos na rota do carrier?",
                "Qual é a rota do nosso porta-frotas?", "Quantos saltos na rota do porta-frotas?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierDestination() {
        return Stream.of("Para onde o fleet carrier está indo?", "Qual é o destino final do carrier?",
                "Para onde o porta-frotas está indo?", "Qual é o destino final do porta-frotas?");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void querySetCarrierFuelReserve(String input) throws InterruptedException {
        assertRouted(input, SetCarrierFuelReserveCommand.ID);
    }

    static Stream<String> querySetCarrierFuelReserve() {
        return Stream.of("Definir nível de reserva de combustível para 5000", "Definir reserva de combustível para 10000",
                "Reserva de combustível 15000", "Definir reserva de combustível para quinze mil");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(234)
    @MethodSource
    void disembark(String input) throws InterruptedException {
        assertRouted(input, DisembarkCommand.ID);
    }

    static Stream<String> disembark() {
        return Stream.of("desembarcar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openCentralPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCentralPanelCommand.ID);
    }

    /**
     * "painel de função" was dropped: "função" reads as what the ship's modules DO, so it pulled this
     * utterance to {@code show_modules_panel} ("installed ship modules and their power priority"). The
     * action is the commander's own kneeboard - EN carries no role/function phrasing at all.
     */
    static Stream<String> openCentralPanel() {
        return Stream.of("Abrir painel do comandante", "abrir painel central", "abrir kneeboard",
                "abrir painel de bordo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void openFighterPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFighterPanelCommand.ID);
    }

    static Stream<String> openFighterPanel() {
        return Stream.of("mostrar painel do caça", "abrir painel do caça");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(236)
    @MethodSource
    void fighterOpenOrders(String input) throws InterruptedException {
        assertRouted(input, FighterFireAtWillCommand.ID);
    }

    static Stream<String> fighterOpenOrders() {
        return Stream.of("caça fogo à vontade", "fogo à vontade");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(237)
    @MethodSource
    void fighterAttackTarget(String input) throws InterruptedException {
        assertRouted(input, FighterAttackTargetCommand.ID);
    }

    static Stream<String> fighterAttackTarget() {
        return Stream.of("caça atacar meu alvo", "caça, ataque meu alvo", "caça, focar meu alvo");
    }

    // =========================================================================
    // pt-BR wording corrections reported by native speakers (issues #90 - #96).
    // These actions had no PTBZ coverage before; the phrasings below are the ones
    // the reporter says commanders actually use.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(260)
    @MethodSource
    void launchShipDetachFromStation(String input) throws InterruptedException {
        assertRouted(input, LaunchShipDetachFromStationCommand.ID);
    }

    /**
     * "decolar" (take off) is correct; the near-homophone "descolar" (to unglue) was removed from the
     * aliases - it never means "detach" in Portuguese. Issue #96.
     */
    static Stream<String> launchShipDetachFromStation() {
        return Stream.of("lançar nave", "desatracar", "decolar", "sair da estação", "desdocar",
                "partir da estação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(261)
    @MethodSource
    void launchNomad(String input) throws InterruptedException {
        assertRouted(input, LaunchNomadCommand.ID);
    }

    /**
     * "implantar" (to implant/graft) was removed everywhere - it is not the Portuguese verb for deploying
     * a vehicle. "lançar" carries all three deploy actions now. Issue #95.
     */
    static Stream<String> launchNomad() {
        return Stream.of("lançar nômade", "lançar explorador", "lançar explorador planetário");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(262)
    @MethodSource
    void deployVehicleSrv(String input) throws InterruptedException {
        assertRouted(input, DeployVehicleSrvCommand.ID);
    }

    static Stream<String> deployVehicleSrv() {
        return Stream.of("lançar SRV", "lançar veículo", "soltar SRV", "mandar SRV");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(263)
    @MethodSource
    void deployFighter(String input) throws InterruptedException {
        assertRouted(input, DeployFighterCommand.ID);
    }

    static Stream<String> deployFighter() {
        return Stream.of("lançar caça", "mandar caça");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(264)
    @MethodSource
    void findGuardianTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindGuardianTechnologyBrokerCommand.ID);
    }

    /**
     * "guardiã" is the correct feminine agreement with "tecnologia"; "guardião" is kept because commanders
     * still say it. "mercador"/"comerciante" are the everyday pt-BR words for a broker. Issue #90.
     */
    static Stream<String> findGuardianTechnologyBroker() {
        return Stream.of("encontrar corretor de tecnologia guardião", "encontrar corretor de tecnologia guardiã",
                "encontrar mercador de tecnologia guardiã", "encontrar comerciante de tecnologia guardiã",
                "mercador de tecnologia guardiã");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(265)
    @MethodSource
    void findInterstellarFactor(String input) throws InterruptedException {
        assertRouted(input, FindInterstellarFactorCommand.ID);
    }

    static Stream<String> findInterstellarFactor() {
        return Stream.of("encontrar o agente interestelar mais próximo", "encontrar onde pagar minha recompensa",
                // how commanders actually refer to using a factor. Issue #91
                "onde posso limpar meu nome");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(266)
    @MethodSource
    void findManufacturedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindManufacturedMaterialTraderCommand.ID);
    }

    /**
     * "fabricado" is the unambiguous pt-BR term; "manufaturado" also reads as handmade/artisanal, so both
     * are kept. Must not collide with the raw/encoded trader siblings. Issue #92.
     */
    static Stream<String> findManufacturedMaterialTrader() {
        return Stream.of("encontrar comerciante de material manufaturado",
                "encontrar comerciante de material fabricado", "comerciante de material fabricado");
    }

    /*
     * @ParameterizedTest(name = "[{index}] \"{0}\"")
     *
     * @Order(236)
     *
     * @MethodSource
     * void nonsense(String input) throws InterruptedException {
     * assertRouted(input, IGNORE_NONSENSE.getAction());
     * }
     *
     * static Stream<String> nonsense() {
     * return Stream.of("youtube stream is at 5 tomorrow",
     * "what time should we meet",
     * "most to the time it should pay no attention to bogus data",
     * "the response time is fast", "what is the meaning of life",
     * "some other crap", "have to navigate though the potholes");
     * }
     */


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(10)
    @MethodSource
    void startListening(String input) throws InterruptedException {
        assertRouted(input, WakeupCommand.ID);
    }

    static Stream<String> startListening() {
        return Stream.of("acorda", "acorde");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(11)
    @MethodSource
    void ignoreMe(String input) throws InterruptedException {
        assertRouted(input, SleepCommand.ID);
    }

    static Stream<String> ignoreMe() {
        return Stream.of("me ignore", "não monitore", "dormir");
    }

    // =========================================================================
    // Commands added after this suite was written - brought level with EN (2026-12-11)
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(300)
    @MethodSource
    void cancelTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CancelTradeRouteCommand.ID);
    }

    static Stream<String> cancelTradeRoute() {
        return Stream.of("cancela a rota comercial", "aborta nossa rota de comércio", "limpa a rota comercial", "esquece a rota comercial");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(305)
    @MethodSource
    void setHomeSystem(String input) throws InterruptedException {
        assertRouted(input, SetHomeSystemCommand.ID);
    }

    static Stream<String> setHomeSystem() {
        return Stream.of("define o sistema de origem", "faz deste sistema a nossa casa", "marca este sistema como origem");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(306)
    @MethodSource
    void navigateToHomeSystem(String input) throws InterruptedException {
        assertRouted(input, NavigateToHomeSystemCommand.ID);
    }

    static Stream<String> navigateToHomeSystem() {
        return Stream.of("nos leve para casa", "navega para casa", "traça uma rota para o nosso sistema de origem", "rumo a casa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(307)
    @MethodSource
    void navigateFromMemory(String input) throws InterruptedException {
        assertRouted(input, NavigateFromMemoryCommand.ID);
    }

    static Stream<String> navigateFromMemory() {
        return Stream.of("navegar a partir da memória", "cola da memória", "traça uma rota para o sistema da área de transferência");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(308)
    @MethodSource
    void navigateToCoordinates(String input) throws InterruptedException {
        assertRouted(input, NavigateToCoordinatesCommand.ID);
    }

    static Stream<String> navigateToCoordinates() {
        return Stream.of("navegar até as coordenadas latitude 12.5 longitude 78.9", "me leve para latitude 45.2 longitude 130.7", "traça um curso na superfície para latitude menos 12.3 longitude menos 40.5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(315)
    @MethodSource
    void targetSubsystem(String input) throws InterruptedException {
        assertRouted(input, TargetSubsystemCommand.ID);
    }

    static Stream<String> targetSubsystem() {
        return Stream.of("mira na usina de energia deles", "mira no FSD", "mira nos motores inimigos", "mira no gerador de escudo", "mira no suporte de vida");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(317)
    @MethodSource
    void targetWingman1(String input) throws InterruptedException {
        assertRouted(input, TargetWingman1Command.ID);
    }

    static Stream<String> targetWingman1() {
        return Stream.of("mira no ala um", "mira no ala alfa", "seleciona o companheiro de ala um");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(318)
    @MethodSource
    void targetWingman2(String input) throws InterruptedException {
        assertRouted(input, TargetWingman2Command.ID);
    }

    static Stream<String> targetWingman2() {
        return Stream.of("mira no ala dois", "mira no ala bravo", "seleciona o companheiro de ala dois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(319)
    @MethodSource
    void targetWingman3(String input) throws InterruptedException {
        assertRouted(input, TargetWingman3Command.ID);
    }

    static Stream<String> targetWingman3() {
        return Stream.of("mira no ala três", "mira no ala charlie", "seleciona o companheiro de ala três");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(320)
    @MethodSource
    void wingNavLock(String input) throws InterruptedException {
        assertRouted(input, WingNavLockCommand.ID);
    }

    static Stream<String> wingNavLock() {
        return Stream.of("trava a navegação da ala", "trava no FSD do meu ala", "segue meu ala para o supercruzeiro", "ativa o wing nav lock");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(321)
    @MethodSource
    void selectFireGroupByNato(String input) throws InterruptedException {
        assertRouted(input, SelectFireGroupByNatoCommand.ID);
    }

    static Stream<String> selectFireGroupByNato() {
        return Stream.of("seleciona o grupo de fogo bravo", "troca para o grupo de fogo alfa", "grupo de fogo charlie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(326)
    @MethodSource
    void fighterDefend(String input) throws InterruptedException {
        assertRouted(input, FighterDefendCommand.ID);
    }

    static Stream<String> fighterDefend() {
        return Stream.of("caça, defende a nave", "manda o caça me defender", "caça em modo defensivo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(327)
    @MethodSource
    void fighterHoldFire(String input) throws InterruptedException {
        assertRouted(input, FighterHoldFireCommand.ID);
    }

    static Stream<String> fighterHoldFire() {
        return Stream.of("caça, cessar fogo", "fala pro caça parar de atirar", "caça, para de atirar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(328)
    @MethodSource
    void fighterReturnToShip(String input) throws InterruptedException {
        assertRouted(input, FighterReturnToShipCommand.ID);
    }

    static Stream<String> fighterReturnToShip() {
        return Stream.of("chama o caça de volta", "caça, volta pra nave", "manda o caça atracar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(330)
    @MethodSource
    void driveAssist(String input) throws InterruptedException {
        assertRouted(input, DriveAssistCommand.ID);
    }

    static Stream<String> driveAssist() {
        return Stream.of("assistência de direção", "alterna a assistência de direção", "liga a assistência de direção", "desliga a assistência de direção");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(331)
    @MethodSource
    void recoverSrv(String input) throws InterruptedException {
        assertRouted(input, RecoverSrvVehicleGetOnBoardShipCommand.ID);
    }

    static Stream<String> recoverSrv() {
        return Stream.of("recupera o SRV", "embarca na nave", "guarda o buggy no hangar", "atraca o SRV");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(333)
    @MethodSource
    void returnToSurface(String input) throws InterruptedException {
        assertRouted(input, ReturnToSurfaceCommand.ID);
    }

    static Stream<String> returnToSurface() {
        return Stream.of("volta para a superfície", "vem me buscar", "traz a nave até mim", "chama a nave para a minha posição");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(340)
    @MethodSource
    void findRawMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindRawMaterialTraderCommand.ID);
    }

    static Stream<String> findRawMaterialTrader() {
        return Stream.of("acha um comerciante de matéria-prima", "o comerciante de matéria-prima mais próximo", "onde a gente troca matéria-prima", "traça uma rota até um comerciante de matéria-prima");
    }

    @Test
    @Order(309)
    void navigateToCoordinatesCarriesLatAndLon() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "navegar até as coordenadas latitude 12.5 longitude 78.9", NavigateToCoordinatesCommand.ID);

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
                "mira no distribuidor de energia", TargetSubsystemCommand.ID);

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
                "troca para o grupo de fogo bravo", SelectFireGroupByNatoCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(SelectFireGroupByNatoCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + SelectFireGroupByNatoCommand.ID),
                () -> assertEquals("bravo",
                        harness.lastArgument(SelectFireGroupByNatoCommand.ID, "key").orElse("<missing>"),
                        "The NATO word was not passed to select_fire_group_by_nato.key")
        );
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
        return Stream.of("adiciona painita aos alvos de mineração",
                "coloca platina como alvo de mineração",
                "rastreia diamantes de baixa temperatura enquanto eu prospecto");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(401)
    @MethodSource
    void removeMiningTarget(String input) throws InterruptedException {
        assertRouted(input, RemoveMiningTargetCommand.ID);
    }

    static Stream<String> removeMiningTarget() {
        return Stream.of("remove painita dos alvos de mineração",
                "para de rastrear platina no prospector",
                "tira a bromelita dos alvos de mineração");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(402)
    @MethodSource
    void clearMiningTargets(String input) throws InterruptedException {
        assertRouted(input, ClearMiningTargetsCommand.ID);
    }

    static Stream<String> clearMiningTargets() {
        return Stream.of("limpa os alvos de mineração",
                "remove todos os alvos de mineração",
                "esvazia a lista de alvos do prospector");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(403)
    @MethodSource
    void excludeStarSystemFromSearches(String input) throws InterruptedException {
        assertRouted(input, ExcludeStarSystemFromSearchesCommand.ID);
    }

    static Stream<String> excludeStarSystemFromSearches() {
        return Stream.of("exclui este sistema das buscas",
                "não procura mais neste sistema",
                "essa estação não existe, tira este sistema das buscas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(404)
    @MethodSource
    void allowStarSystemInSearchesAgain(String input) throws InterruptedException {
        assertRouted(input, AllowStarSystemInSearchesAgainCommand.ID);
    }

    static Stream<String> allowStarSystemInSearchesAgain() {
        return Stream.of("permite este sistema nas buscas de novo",
                "volta a incluir este sistema nas buscas",
                "libera este sistema de novo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(405)
    @MethodSource
    void bookmarkCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, BookmarkCurrentLocationCommand.ID);
    }

    static Stream<String> bookmarkCurrentLocation() {
        return Stream.of("adiciona este local aos marcadores",
                "salva este ponto",
                "guarda este lugar pra depois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(406)
    @MethodSource
    void showLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, ShowLocationBookmarksCommand.ID);
    }

    static Stream<String> showLocationBookmarks() {
        return Stream.of("mostra meus marcadores",
                "lista os locais salvos",
                "abre meus marcadores");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(407)
    @MethodSource
    void navigateToLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, NavigateToLocationBookmarkCommand.ID);
    }

    static Stream<String> navigateToLocationBookmark() {
        return Stream.of("me leva até o marcador 3",
                "traça uma rota até o marcador dois",
                "voa até o marcador número 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(408)
    @MethodSource
    void deleteLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, DeleteLocationBookmarkCommand.ID);
    }

    static Stream<String> deleteLocationBookmark() {
        return Stream.of("apaga o marcador 4",
                "remove o marcador número dois",
                "esquece o marcador 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(410)
    @MethodSource
    void clearFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, ClearFleetCarrierRouteCommand.ID);
    }

    static Stream<String> clearFleetCarrierRoute() {
        return Stream.of("cancela a rota do carrier",
                "limpa a rota do porta-frotas",
                "aborta a viagem do porta-frotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(411)
    @MethodSource
    void calculateTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateTradeRouteCommand.ID);
    }

    static Stream<String> calculateTradeRoute() {
        return Stream.of("calcula uma rota comercial",
                "acha uma rota comercial lucrativa pra mim",
                "planeja uma rodada de comércio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(412)
    @MethodSource
    void monetizeRoute(String input) throws InterruptedException {
        assertRouted(input, MonetizeRouteCommand.ID);
    }

    static Stream<String> monetizeRoute() {
        return Stream.of("monetiza esta rota",
                "acha alguma coisa pra negociar ao longo da rota",
                "vamos ganhar um dinheiro no caminho");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(413)
    @MethodSource
    void queryTradeRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeScheduleQuery.ID);
    }

    static Stream<String> queryTradeRoute() {
        return Stream.of("qual é a nossa rota comercial",
                "o que a gente está negociando",
                "lê pra mim o plano de comércio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(414)
    @MethodSource
    void queryTradeProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeProfileQuery.ID);
    }

    static Stream<String> queryTradeProfile() {
        return Stream.of("qual é o meu perfil de comércio",
                "mostra as configurações de comércio",
                "quais são os parâmetros de comércio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(415)
    @MethodSource
    void tradeProfileSetBudget(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetBudgetCommand.ID);
    }

    static Stream<String> tradeProfileSetBudget() {
        return Stream.of("define o orçamento de comércio em 10 milhões",
                "muda o orçamento inicial do perfil de comércio para 5000000",
                "meu orçamento pra comércio é de 2 milhões de créditos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(416)
    @MethodSource
    void tradeProfileSetMaxDistance(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxDistanceCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxDistance() {
        return Stream.of("define a distância máxima de comércio em 1000 segundos-luz",
                "muda a distância máxima do perfil de comércio para 500",
                "coloca a distância máxima da estação pra comércio em 2000 segundos-luz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(417)
    @MethodSource
    void tradeProfileSetMaxStops(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxStopsCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxStops() {
        return Stream.of("define o máximo de paradas de comércio em 4",
                "muda o máximo de paradas do perfil de comércio para 3",
                "limita a rota comercial a cinco paradas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(418)
    @MethodSource
    void tradeProfileTogglePermitSystems(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePermitSystemsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePermitSystems() {
        return Stream.of("permite sistemas com permissão nas rotas comerciais",
                "bloqueia os sistemas que exigem permissão",
                "nada de sistemas com permissão na busca de comércio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(419)
    @MethodSource
    void tradeProfileTogglePlanetaryPorts(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePlanetaryPortsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePlanetaryPorts() {
        return Stream.of("permite portos planetários",
                "bloqueia portos planetários na rota comercial",
                "sem portos planetários");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(420)
    @MethodSource
    void tradeProfileToggleProhibitedCargo(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleProhibitedCargoCommand.ID);
    }

    static Stream<String> tradeProfileToggleProhibitedCargo() {
        return Stream.of("permite carga proibida",
                "bloqueia carga ilegal nas rotas comerciais",
                "nada de carga proibida");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(421)
    @MethodSource
    void tradeProfileToggleStrongholds(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleStrongholdsCommand.ID);
    }

    static Stream<String> tradeProfileToggleStrongholds() {
        return Stream.of("permite fortalezas",
                "bloqueia os sistemas fortaleza",
                "sem fortalezas na rota comercial");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(422)
    @MethodSource
    void clearReminders(String input) throws InterruptedException {
        assertRouted(input, ClearRemindersCommand.ID);
    }

    static Stream<String> clearReminders() {
        return Stream.of("limpa todos os lembretes",
                "apaga meus lembretes",
                "esquece os lembretes");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(423)
    @MethodSource
    void setTimedReminder(String input) throws InterruptedException {
        assertRouted(input, SetTimedReminderCommand.ID);
    }

    static Stream<String> setTimedReminder() {
        return Stream.of("me lembra daqui a 10 minutos de verificar o porta-frotas",
                "coloca um timer de cinco minutos pra vender a carga",
                "daqui a 15 minutos me lembra de reabastecer");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(424)
    @MethodSource
    void deleteCodexEntry(String input) throws InterruptedException {
        assertRouted(input, DeleteCodexEntryCommand.ID);
    }

    static Stream<String> deleteCodexEntry() {
        return Stream.of("apaga esta entrada do códex",
                "para de rastrear este orgânico",
                "apaga essa entrada");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(425)
    @MethodSource
    void activateUiControl(String input) throws InterruptedException {
        assertRouted(input, ActivateUiControlCommand.ID);
    }

    static Stream<String> activateUiControl() {
        return Stream.of("ativar",
                "aperta selecionar",
                "seleciona essa opção");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(426)
    @MethodSource
    void cycleNextPage(String input) throws InterruptedException {
        assertRouted(input, CycleNextPageCommand.ID);
    }

    static Stream<String> cycleNextPage() {
        return Stream.of("avança a página",
                "próxima página da aba",
                "passa para a próxima página da aba");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(427)
    @MethodSource
    void cyclePreviousPage(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPageCommand.ID);
    }

    static Stream<String> cyclePreviousPage() {
        return Stream.of("volta a página",
                "página anterior da aba",
                "passa para a página anterior da aba");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(428)
    @MethodSource
    void cycleNextPanel(String input) throws InterruptedException {
        assertRouted(input, CycleNextPanelCommand.ID);
    }

    static Stream<String> cycleNextPanel() {
        return Stream.of("próximo painel",
                "muda para o próximo painel",
                "próxima aba");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(429)
    @MethodSource
    void cyclePreviousPanel(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPanelCommand.ID);
    }

    static Stream<String> cyclePreviousPanel() {
        return Stream.of("painel anterior",
                "volta um painel",
                "muda para o painel anterior");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(430)
    @MethodSource
    void displayRadarPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayRadarPanelCommand.ID);
    }

    static Stream<String> displayRadarPanel() {
        return Stream.of("abre o radar",
                "mostra o painel de sensores",
                "painel do radar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(431)
    @MethodSource
    void showChatCommsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowChatCommsPanelCommand.ID);
    }

    static Stream<String> showChatCommsPanel() {
        return Stream.of("abre as comunicações",
                "mostra o painel de chat",
                "painel de comunicações");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(432)
    @MethodSource
    void showContactsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowContactsPanelCommand.ID);
    }

    static Stream<String> showContactsPanel() {
        return Stream.of("mostra os contatos",
                "abre o painel de contatos",
                "contatos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(433)
    @MethodSource
    void showCrewPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCrewPanelCommand.ID);
    }

    static Stream<String> showCrewPanel() {
        return Stream.of("painel da tripulação",
                "abre o painel da tripulação",
                "me mostra a tripulação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(434)
    @MethodSource
    void showEmailInboxPanel(String input) throws InterruptedException {
        assertRouted(input, ShowEmailInboxPanelCommand.ID);
    }

    static Stream<String> showEmailInboxPanel() {
        return Stream.of("abre minha caixa de entrada",
                "mostra minhas mensagens",
                "verifica os e-mails");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(435)
    @MethodSource
    void showFireGroupsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFireGroupsPanelCommand.ID);
    }

    static Stream<String> showFireGroupsPanel() {
        return Stream.of("abre o painel de grupos de fogo",
                "mostra os grupos de fogo",
                "configuração dos grupos de fogo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(436)
    @MethodSource
    void showHistoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowHistoryPanelCommand.ID);
    }

    static Stream<String> showHistoryPanel() {
        return Stream.of("abre o histórico",
                "mostra o painel de histórico",
                "painel de histórico");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(437)
    @MethodSource
    void showInternalPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInternalPanelCommand.ID);
    }

    static Stream<String> showInternalPanel() {
        return Stream.of("abre o painel interno",
                "mostra o painel da direita",
                "painel interno");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(438)
    @MethodSource
    void showSocialPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSocialPanelCommand.ID);
    }

    static Stream<String> showSocialPanel() {
        return Stream.of("painel social",
                "abre a lista de amigos",
                "mostra o painel social");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(439)
    @MethodSource
    void showSquadronPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSquadronPanelCommand.ID);
    }

    static Stream<String> showSquadronPanel() {
        return Stream.of("painel do esquadrão",
                "abre o painel do esquadrão",
                "mostra meu esquadrão");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(440)
    @MethodSource
    void showStationServicesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStationServicesPanelCommand.ID);
    }

    static Stream<String> showStationServicesPanel() {
        return Stream.of("abre os serviços da estação",
                "serviços da estação",
                "mostra o menu de serviços");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(441)
    @MethodSource
    void showStoragePanel(String input) throws InterruptedException {
        assertRouted(input, ShowStoragePanelCommand.ID);
    }

    static Stream<String> showStoragePanel() {
        return Stream.of("abre o armazenamento",
                "mostra os módulos armazenados",
                "painel de armazenamento");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(442)
    @MethodSource
    void showTransactionsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowTransactionsPanelCommand.ID);
    }

    static Stream<String> showTransactionsPanel() {
        return Stream.of("painel de transações",
                "abre o painel de transações",
                "mostra minhas transações");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(443)
    @MethodSource
    void showHudOverlay(String input) throws InterruptedException {
        assertRouted(input, ShowHudOverlayCommand.ID);
    }

    static Stream<String> showHudOverlay() {
        return Stream.of("mostra o overlay",
                "liga a sobreposição",
                "traz de volta o overlay do HUD");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(444)
    @MethodSource
    void transferPowerToSystems(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShipSystemsCommand.ID);
    }

    static Stream<String> transferPowerToSystems() {
        return Stream.of("energia para os sistemas",
                "quatro pips nos sistemas",
                "sistemas no máximo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(446)
    @MethodSource
    void findFuelStation(String input) throws InterruptedException {
        assertRouted(input, FindFuelStationCommand.ID);
    }

    static Stream<String> findFuelStation() {
        return Stream.of("acha um posto de combustível",
                "onde eu posso reabastecer",
                "preciso de combustível");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(447)
    @MethodSource
    void findEncodedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindEncodedMaterialTraderCommand.ID);
    }

    static Stream<String> findEncodedMaterialTrader() {
        return Stream.of("acha um comerciante de materiais codificados",
                "comerciante de dados mais próximo",
                "onde eu troco materiais codificados");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(450)
    @MethodSource
    void findHumanTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindHumanTechnologyBrokerCommand.ID);
    }

    static Stream<String> findHumanTechnologyBroker() {
        return Stream.of("acha um corretor de tecnologia humana",
                "corretor de tecnologia humana mais próximo",
                "onde tem um corretor de tecnologia pra módulos humanos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(452)
    @MethodSource
    void findVistaGenomics(String input) throws InterruptedException {
        assertRouted(input, FindVistaGenomicsCommand.ID);
    }

    static Stream<String> findVistaGenomics() {
        return Stream.of("acha a Vista Genomics",
                "onde eu vendo meus dados de exobiologia",
                "Vista Genomics mais próxima");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(453)
    @MethodSource
    void findCommodity(String input) throws InterruptedException {
        assertRouted(input, FindCommodityCommand.ID);
    }

    static Stream<String> findCommodity() {
        return Stream.of("onde eu compro ouro",
                "acha o trítio mais barato",
                "onde eu compro paládio num raio de 40 anos-luz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(454)
    @MethodSource
    void findWhereToSellCommodity(String input) throws InterruptedException {
        assertRouted(input, SellCommodityCommand.ID);
    }

    static Stream<String> findWhereToSellCommodity() {
        return Stream.of("onde eu vendo ouro",
                "acha o melhor lugar pra vender meu trítio",
                "onde eu vendo paládio num raio de 50 anos-luz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(455)
    @MethodSource
    void findMissionCommodity(String input) throws InterruptedException {
        assertRouted(input, FindMissionCommodityCommand.ID);
    }

    static Stream<String> findMissionCommodity() {
        return Stream.of("acha a carga da missão",
                "onde eu compro o que a missão precisa",
                "consegue a mercadoria da missão");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(456)
    @MethodSource
    void findShipyard(String input) throws InterruptedException {
        assertRouted(input, FindShipyardCommand.ID);
    }

    static Stream<String> findShipyard() {
        return Stream.of("acha um estaleiro que venda uma Python",
                "qual estaleiro vende a Anaconda",
                "acha o estaleiro mais próximo com uma Krait Mk II");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(457)
    @MethodSource
    void findWhereToCollectRawMaterial(String input) throws InterruptedException {
        assertRouted(input, FindWhereToCollectRawMaterialCommand.ID);
    }

    static Stream<String> findWhereToCollectRawMaterial() {
        return Stream.of("onde eu farmo telúrio",
                "acha árvores cerebrais com polônio",
                "onde eu coleto antimônio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(458)
    @MethodSource
    void navigateToPlaceByName(String input) throws InterruptedException {
        assertRouted(input, NavigateToPlaceByNameCommand.ID);
    }

    static Stream<String> navigateToPlaceByName() {
        return Stream.of("me leva até Shinrarta Dezhra",
                "traça uma rota até a Jameson Memorial",
                "define o curso para o sistema Sothis");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(459)
    @MethodSource
    void findBountyHuntingGround(String input) throws InterruptedException {
        assertRouted(input, FindBountyHuntingGroundCommand.ID);
    }

    static Stream<String> findBountyHuntingGround() {
        return Stream.of("acha um lugar pra caçar recompensas",
                "acha um local de extração de recursos num raio de 50 anos-luz",
                "onde eu posso caçar recompensas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(460)
    @MethodSource
    void findConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindConflictZoneCommand.ID);
    }

    static Stream<String> findConflictZone() {
        return Stream.of("acha uma zona de conflito",
                "acha uma guerra pra eu lutar",
                "onde fica a zona de guerra mais próxima");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(461)
    @MethodSource
    void findPowerConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindPowerConflictZoneCommand.ID);
    }

    static Stream<String> findPowerConflictZone() {
        return Stream.of("acha uma zona de conflito do Powerplay",
                "onde a minha potência está lutando",
                "acha uma zona de guerra do Powerplay num raio de 60 anos-luz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(462)
    @MethodSource
    void findPirateMassacreMissions(String input) throws InterruptedException {
        assertRouted(input, FindPirateMassacreMissionsCommand.ID);
    }

    static Stream<String> findPirateMassacreMissions() {
        return Stream.of("acha missões de massacre de piratas",
                "onde eu empilho missões de massacre",
                "acha quem oferece missões de massacre num raio de 100 anos-luz");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(463)
    @MethodSource
    void navigateToPirateMissionProvider(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionProviderCommand.ID);
    }

    static Stream<String> navigateToPirateMissionProvider() {
        return Stream.of("navega até o fornecedor das missões de piratas",
                "me leva até o sistema que dá as missões",
                "traça uma rota até onde eu pego missões de massacre");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(464)
    @MethodSource
    void navigateToPirateMissionTarget(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionTargetCommand.ID);
    }

    static Stream<String> navigateToPirateMissionTarget() {
        return Stream.of("navega até o alvo da missão de piratas",
                "me leva até o sistema alvo do massacre",
                "vai até o alvo da missão de piratas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(465)
    @MethodSource
    void forgetHuntingGround(String input) throws InterruptedException {
        assertRouted(input, ForgetHuntingGroundCommand.ID);
    }

    static Stream<String> forgetHuntingGround() {
        return Stream.of("esquece este campo de caça",
                "não recomenda mais este sistema pra caçar",
                "esquecer campo de caça");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(466)
    @MethodSource
    void scanJournalsForHuntingGrounds(String input) throws InterruptedException {
        assertRouted(input, ScanJournalsForHuntingGroundsCommand.ID);
    }

    static Stream<String> scanJournalsForHuntingGrounds() {
        return Stream.of("varre meus diários atrás de campos de caça",
                "aprende campos de caça com os meus diários",
                "lê meus diários antigos pra achar locais de recursos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(467)
    @MethodSource
    void playMusic(String input) throws InterruptedException {
        assertRouted(input, PlayMusicCommand.ID);
    }

    static Stream<String> playMusic() {
        return Stream.of("toca uma música",
                "continua a música",
                "coloca uma música aí");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(468)
    @MethodSource
    void pauseMusic(String input) throws InterruptedException {
        assertRouted(input, PauseMusicCommand.ID);
    }

    static Stream<String> pauseMusic() {
        return Stream.of("pausa a música",
                "pare a música",
                "silencia a música");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(469)
    @MethodSource
    void nextMusicTrack(String input) throws InterruptedException {
        assertRouted(input, NextMusicTrackCommand.ID);
    }

    static Stream<String> nextMusicTrack() {
        return Stream.of("próxima faixa",
                "pula essa música",
                "próxima música, por favor");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(470)
    @MethodSource
    void previousMusicTrack(String input) throws InterruptedException {
        assertRouted(input, PreviousMusicTrackCommand.ID);
    }

    static Stream<String> previousMusicTrack() {
        return Stream.of("faixa anterior",
                "volta uma música",
                "toca a música anterior");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(471)
    @MethodSource
    void restartMusicPlaylist(String input) throws InterruptedException {
        assertRouted(input, RestartMusicPlaylistCommand.ID);
    }

    static Stream<String> restartMusicPlaylist() {
        return Stream.of("reinicia a playlist",
                "toca as músicas do começo",
                "começa a playlist de novo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(472)
    @MethodSource
    void shuffleMusic(String input) throws InterruptedException {
        assertRouted(input, ShuffleMusicCommand.ID);
    }

    static Stream<String> shuffleMusic() {
        return Stream.of("embaralha as músicas",
                "toca as músicas em ordem aleatória",
                "toca as músicas na ordem");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(473)
    @MethodSource
    void playMusicTrackByName(String input) throws InterruptedException {
        assertRouted(input, PlayMusicTrackByNameCommand.ID);
    }

    static Stream<String> playMusicTrackByName() {
        return Stream.of("toca a música Rocket Man",
                "toca Bohemian Rhapsody",
                "toca a faixa Starlight");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(474)
    @MethodSource
    void toggleCargoScoopPickupAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopPickupAnnouncementsCommand.ID);
    }

    static Stream<String> toggleCargoScoopPickupAnnouncements() {
        return Stream.of("desliga os anúncios do coletor de carga",
                "anuncia o que o coletor de carga pegar",
                "para de me dizer o que o coletor de carga recolhe");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(475)
    @MethodSource
    void toggleDiscoveryAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleDiscoveryAnnouncementsCommand.ID);
    }

    static Stream<String> toggleDiscoveryAnnouncements() {
        return Stream.of("desliga os anúncios de descobertas",
                "anúncios de descobertas ligados",
                "para de anunciar as descobertas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(476)
    @MethodSource
    void toggleMiningAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleMiningAnnouncementsCommand.ID);
    }

    static Stream<String> toggleMiningAnnouncements() {
        return Stream.of("anúncios de mineração desligados",
                "liga os anúncios de mineração",
                "para com os avisos de mineração");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(477)
    @MethodSource
    void togglePlanetaryApproachAnnouncements(String input) throws InterruptedException {
        assertRouted(input, TogglePlanetaryApproachAnnouncementsCommand.ID);
    }

    static Stream<String> togglePlanetaryApproachAnnouncements() {
        return Stream.of("desliga os anúncios de aproximação planetária",
                "briefing de aproximação planetária ligado",
                "para com os briefings de aproximação de planeta");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(478)
    @MethodSource
    void toggleRadarAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRadarAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRadarAnnouncements() {
        return Stream.of("anúncios do radar desligados",
                "liga os anúncios de contatos no radar",
                "para de anunciar os contatos do radar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(479)
    @MethodSource
    void toggleRadio(String input) throws InterruptedException {
        assertRouted(input, ToggleRadioCommand.ID);
    }

    static Stream<String> toggleRadio() {
        return Stream.of("desliga o rádio",
                "rádio ligado",
                "silencia o tráfego de rádio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(480)
    @MethodSource
    void toggleRouteAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRouteAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRouteAnnouncements() {
        return Stream.of("anúncios de rota desligados",
                "liga os anúncios de rota",
                "para de anunciar os saltos");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(481)
    @MethodSource
    void queryCarriers(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarriersQuery.ID);
    }

    static Stream<String> queryCarriers() {
        return Stream.of("tem algum porta-frotas neste sistema",
                "quantos carriers tem aqui",
                "lista os porta-frotas do sistema");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(482)
    @MethodSource
    void queryConstructionSiteProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeConstructionSiteQuery.ID);
    }

    static Stream<String> queryConstructionSiteProgress() {
        return Stream.of("como está indo a construção",
                "o que a obra ainda precisa",
                "progresso do local de construção");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(483)
    @MethodSource
    void queryDistanceToBody(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceToStellarObjectQuery.ID);
    }

    static Stream<String> queryDistanceToBody() {
        return Stream.of("qual a distância até o planeta 3",
                "qual a distância até a estação",
                "quão longe está a lua A 2");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(484)
    @MethodSource
    void queryLocalOutfitting(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLocalOutfittingQuery.ID);
    }

    static Stream<String> queryLocalOutfitting() {
        return Stream.of("quais módulos esta estação vende",
                "mostra o equipamento à venda nesta estação",
                "quais melhorias de nave estão disponíveis");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(485)
    @MethodSource
    void queryMissionsAndRewards(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMissionQuery.ID);
    }

    static Stream<String> queryMissionsAndRewards() {
        return Stream.of("quais são as nossas missões ativas",
                "lê o registro de missões",
                "que missões a gente tem");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(486)
    @MethodSource
    void queryPirateMission(String input) throws InterruptedException {
        assertRouted(input, AnalyzePirateMissionQuery.ID);
    }

    static Stream<String> queryPirateMission() {
        return Stream.of("quantas mortes faltam nas missões de massacre",
                "progresso das missões de massacre",
                "quantos piratas eu ainda preciso matar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(487)
    @MethodSource
    void queryPopulation(String input) throws InterruptedException {
        assertRouted(input, AnalyzePopulationQuery.ID);
    }

    static Stream<String> queryPopulation() {
        return Stream.of("qual é a população aqui",
                "quantas pessoas vivem neste sistema",
                "população desta estação");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(488)
    @MethodSource
    void querySelfDiagnostic(String input) throws InterruptedException {
        assertRouted(input, SelfDiagnosticQuery.ID);
    }

    static Stream<String> querySelfDiagnostic() {
        return Stream.of("faz um diagnóstico",
                "você está funcionando direito",
                "verifica a sua conexão");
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
        return Stream.of("abre a página de materiais no FrameShift",
                "me mostra o painel principal no FrameShift",
                "muda o FrameShift para o buscador de HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(601)
    @MethodSource
    void frameShiftFindHge(String input) throws InterruptedException {
        assertRouted(input, FrameShiftFindHgeCommand.ID);
    }

    static Stream<String> frameShiftFindHge() {
        return Stream.of("usa o FrameShift pra achar ligas de grau militar",
                "pergunta ao FrameShift onde achar isoladores farmacêuticos",
                "acha emissões de alto grau para ligas de grau militar num raio de 80 anos-luz no FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(602)
    @MethodSource
    void showFrameShiftShipBuilds(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftShipBuildsCommand.ID);
    }

    static Stream<String> showFrameShiftShipBuilds() {
        return Stream.of("mostra minhas builds de nave",
                "que builds eu tenho salvas no FrameShift",
                "lista minhas builds do FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(603)
    @MethodSource
    void getFrameShiftPartsForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftPartsForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftPartsForCurrentShip() {
        return Stream.of("pega as peças para esta nave",
                "quais módulos ainda faltam nesta nave",
                "usa o FrameShift pra comprar as peças desta nave");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(604)
    @MethodSource
    void getFrameShiftEngineeringForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftEngineeringForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftEngineeringForCurrentShip() {
        return Stream.of("que engenharia falta nesta nave",
                "usa o FrameShift pra fazer a engenharia desta nave",
                "que engenharia esta nave ainda precisa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(605)
    @MethodSource
    void findFrameShiftEngineer(String input) throws InterruptedException {
        assertRouted(input, FindFrameShiftEngineerCommand.ID);
    }

    static Stream<String> findFrameShiftEngineer() {
        return Stream.of("quem pode fazer engenharia no meu FSD",
                "acha um engenheiro pros meus propulsores até grau cinco",
                "quais engenheiros mexem em distribuidor de energia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(606)
    @MethodSource
    void showFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftRoutesCommand.ID);
    }

    static Stream<String> showFrameShiftRoutes() {
        return Stream.of("mostra minhas rotas salvas",
                "que rotas eu tenho no FrameShift",
                "lista as rotas do FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(607)
    @MethodSource
    void showFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudCommand.ID);
    }

    static Stream<String> showFrameShiftHud() {
        return Stream.of("liga o HUD tático",
                "mostra o HUD do FrameShift",
                "usa o HUD do FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(608)
    @MethodSource
    void hideFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, HideFrameShiftHudCommand.ID);
    }

    static Stream<String> hideFrameShiftHud() {
        return Stream.of("desliga o HUD do FrameShift",
                "esconde o HUD tático",
                "para de usar o HUD do FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(609)
    @MethodSource
    void showFrameShiftPowerTargets(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftPowerTargetsCommand.ID);
    }

    static Stream<String> showFrameShiftPowerTargets() {
        return Stream.of("mostra meus alvos de Powerplay",
                "quais sistemas eu salvei como alvos de poder",
                "lista meus alvos de Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(610)
    @MethodSource
    void closeShipBuilds(String input) throws InterruptedException {
        assertRouted(input, CloseShipBuildsCommand.ID);
    }

    static Stream<String> closeShipBuilds() {
        return Stream.of("fecha a lista de builds",
                "terminei com as builds",
                "esconde minhas builds de nave");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(611)
    @MethodSource
    void getPartsForFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, GetPartsForFrameShiftBuildCommand.ID);
    }

    static Stream<String> getPartsForFrameShiftBuild() {
        return Stream.of("pega as peças da build dois",
                "onde eu compro os módulos da build 1",
                "faz as compras da build número três");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(612)
    @MethodSource
    void engineerFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, EngineerFrameShiftBuildCommand.ID);
    }

    static Stream<String> engineerFrameShiftBuild() {
        return Stream.of("faz a engenharia da build dois",
                "de quais engenheiros eu preciso pra build 1",
                "planeja a engenharia da build número três");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(613)
    @MethodSource
    void closeBuildPartsList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildPartsListCommand.ID);
    }

    static Stream<String> closeBuildPartsList() {
        return Stream.of("fecha a lista de compras",
                "terminei as compras",
                "limpa a lista de compras");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(614)
    @MethodSource
    void closeBuildEngineeringList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildEngineeringListCommand.ID);
    }

    static Stream<String> closeBuildEngineeringList() {
        return Stream.of("fecha o plano de engenharia",
                "terminei a engenharia",
                "tira o plano de engenharia do overlay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(615)
    @MethodSource
    void findTraderForFrameShiftEngineering(String input) throws InterruptedException {
        assertRouted(input, FindTraderForFrameShiftEngineeringCommand.ID);
    }

    static Stream<String> findTraderForFrameShiftEngineering() {
        return Stream.of("acha um comerciante pros meus materiais de engenharia",
                "onde eu troco os materiais da engenharia",
                "me leva até um comerciante de materiais para o plano de engenharia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(616)
    @MethodSource
    void closeEngineersList(String input) throws InterruptedException {
        assertRouted(input, CloseEngineersListCommand.ID);
    }

    static Stream<String> closeEngineersList() {
        return Stream.of("fecha a lista de engenheiros",
                "terminei com os engenheiros",
                "esconde os engenheiros");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(617)
    @MethodSource
    void navigateToEngineer(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToEngineerCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToEngineer() {
        return Stream.of("me leva até o engenheiro dois",
                "traça uma rota até o engenheiro 1",
                "vai até o engenheiro número dois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(618)
    @MethodSource
    void nextListPage(String input) throws InterruptedException {
        assertRouted(input, NextListPageCommand.ID);
    }

    static Stream<String> nextListPage() {
        return Stream.of("próxima página",
                "me mostra a próxima página da lista",
                "rola a lista pra baixo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(619)
    @MethodSource
    void previousListPage(String input) throws InterruptedException {
        assertRouted(input, PreviousListPageCommand.ID);
    }

    static Stream<String> previousListPage() {
        return Stream.of("página anterior",
                "página anterior da lista",
                "rola a lista pra cima");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(620)
    @MethodSource
    void navigateToListNumber(String input) throws InterruptedException {
        assertRouted(input, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToListNumber() {
        return Stream.of("me leva até o número dois",
                "vai para o número 1",
                "traça uma rota até o número dois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(621)
    @MethodSource
    void closeHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, CloseHgeCandidatesCommand.ID);
    }

    static Stream<String> closeHgeCandidates() {
        return Stream.of("fecha a lista de candidatos",
                "terminei com os candidatos",
                "esconde a lista de HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(622)
    @MethodSource
    void navigateToHgeCandidate(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToHgeCandidateCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToHgeCandidate() {
        return Stream.of("me leva até o candidato dois",
                "traça uma rota até o candidato de HGE 3",
                "vai até o candidato número um");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(623)
    @MethodSource
    void showHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, ShowHgeCandidatesCommand.ID);
    }

    static Stream<String> showHgeCandidates() {
        return Stream.of("mostra os candidatos de HGE de novo",
                "mostra a lista de candidatos",
                "traz de volta os resultados do FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(624)
    @MethodSource
    void closePowerTargetsList(String input) throws InterruptedException {
        assertRouted(input, ClosePowerTargetsListCommand.ID);
    }

    static Stream<String> closePowerTargetsList() {
        return Stream.of("fecha a lista de alvos de poder",
                "terminei com os alvos de poder",
                "esconde os alvos de Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(625)
    @MethodSource
    void navigateToPowerTarget(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToPowerTargetCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToPowerTarget() {
        return Stream.of("me leva até o alvo de poder dois",
                "traça uma rota até o alvo de Powerplay 1",
                "vai até o alvo de poder número três");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(626)
    @MethodSource
    void closeFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, CloseFrameShiftRoutesCommand.ID);
    }

    static Stream<String> closeFrameShiftRoutes() {
        return Stream.of("fecha a lista de rotas",
                "terminei com as rotas",
                "esconde a lista de rotas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(627)
    @MethodSource
    void useFrameShiftRoute(String input) throws InterruptedException {
        assertRouted(input, UseFrameShiftRouteCommand.ID);
    }

    static Stream<String> useFrameShiftRoute() {
        return Stream.of("usa a rota dois",
                "voa a rota 1",
                "carrega a rota número dois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(628)
    @MethodSource
    void closeLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, CloseLocationBookmarksCommand.ID);
    }

    static Stream<String> closeLocationBookmarks() {
        return Stream.of("fecha os marcadores",
                "terminei com os marcadores",
                "esconde a lista de marcadores");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(629)
    @MethodSource
    void navigateToFrameShiftDestination(String input) throws InterruptedException {
        assertRouted(input, NavigateToFrameShiftDestinationCommand.ID);
    }

    static Stream<String> navigateToFrameShiftDestination() {
        return Stream.of("me leva lá",
                "traça uma rota até esse mercado",
                "voa pra lá");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(630)
    @MethodSource
    void dismissConstructionSite(String input) throws InterruptedException {
        assertRouted(input, DismissConstructionSiteCommand.ID);
    }

    static Stream<String> dismissConstructionSite() {
        return Stream.of("acabamos com o local de construção",
                "para de rastrear o local de construção",
                "esquece o canteiro de obras");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(631)
    @MethodSource
    void findConstructionSiteCommodity(String input) throws InterruptedException {
        assertRouted(input, FindConstructionCommodityCommand.ID);
    }

    static Stream<String> findConstructionSiteCommodity() {
        return Stream.of("acha carga para o local de construção",
                "onde eu compro o que a construção ainda precisa",
                "consegue a carga da colonização");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(632)
    @MethodSource
    void navigateToConstructionSite(String input) throws InterruptedException {
        assertRouted(input, NavigateToConstructionSiteCommand.ID);
    }

    static Stream<String> navigateToConstructionSite() {
        return Stream.of("me leva de volta ao local de construção",
                "traça um curso até o depósito da colônia",
                "volta para o canteiro de obras");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(633)
    @MethodSource
    void flagExoMasterySystemHarvested(String input) throws InterruptedException {
        assertRouted(input, FlagExoMasterySystemHarvestedCommand.ID);
    }

    static Stream<String> flagExoMasterySystemHarvested() {
        return Stream.of("a gente já coletou amostras do sistema inteiro",
                "marca este sistema como já colhido",
                "este sistema já está concluído pra exobiologia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(634)
    @MethodSource
    void setCurrentBodyExobiologySurveyComplete(String input) throws InterruptedException {
        assertRouted(input, SetCurrentBodyExobiologySurveyCompleteCommand.ID);
    }

    static Stream<String> setCurrentBodyExobiologySurveyComplete() {
        return Stream.of("a gente já coletou amostras deste planeta",
                "marca os escaneamentos biológicos daqui como já feitos",
                "a exobiologia neste corpo já está completa");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(635)
    @MethodSource
    void navigateToExoMasterySite(String input) throws InterruptedException {
        assertRouted(input, NavigateToExoMasterySiteCommand.ID);
    }

    static Stream<String> navigateToExoMasterySite() {
        return Stream.of("me leva até o próximo local de exobiologia",
                "traça um curso até o sistema de exobiologia mais rico",
                "próximo local de maestria em exobiologia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(636)
    @MethodSource
    void plotRefuelStop(String input) throws InterruptedException {
        assertRouted(input, PlotRefuelStopCommand.ID);
    }

    static Stream<String> plotRefuelStop() {
        return Stream.of("traça a parada de reabastecimento",
                "me leva até a parada de combustível",
                "vai reabastecer na estação que você achou");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(637)
    @MethodSource
    void replotRoute(String input) throws InterruptedException {
        assertRouted(input, ReplotRouteCommand.ID);
    }

    static Stream<String> replotRoute() {
        return Stream.of("refaz a rota",
                "continua até o meu destino",
                "retoma a rota depois de reabastecer");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(638)
    @MethodSource
    void moveHudOverlayToScreenSection(String input) throws InterruptedException {
        assertRouted(input, MoveHudOverlayToScreenSectionCommand.ID);
    }

    static Stream<String> moveHudOverlayToScreenSection() {
        return Stream.of("move o overlay para o topo",
                "coloca o overlay no canto inferior esquerdo",
                "move o HUD para o leste");
    }

    @Test
    @Order(639)
    void navigateToListNumberCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("me leva até o número três", NavigateToListNumberCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("usa a rota dois", UseFrameShiftRouteCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("abre a página de materiais no FrameShift", FrameShiftOpenPageCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("move o overlay para o topo", MoveHudOverlayToScreenSectionCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(MoveHudOverlayToScreenSectionCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + MoveHudOverlayToScreenSectionCommand.ID),
                () -> assertEquals("north",
                        harness.lastArgument(MoveHudOverlayToScreenSectionCommand.ID, "direction").orElse("<missing>"),
                        "The compass direction was not passed to move_hud_overlay_to_screen_section.direction")
        );
    }
}
