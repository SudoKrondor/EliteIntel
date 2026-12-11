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
}
