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
 * French-language integration test for the NaturalSpeech routing system.
 * Mirrors {@link NaturalSpeechIntegrationTestEN} in structure and @Order numbers.
 * <p>
 * Intended as a routing checklist for the French voice localization. The phrases
 * should be natural spoken French, not literal translations of the English tests.
 * Keep this file aligned with {@code i18n/ai_action_aliases_fr.properties}.
 * <p>
 * INTENTION TYPES
 * - INFO: asks for information; should route to a query and speak an answer.
 * - ACTION_JEU: interacts with Elite Dangerous through bindings, panels, navigation, or typing.
 * - ACTION_RECHERCHE: searches data and may then prepare navigation, reminders, or route entry.
 * - ACTION_APP: changes Elite Intel state, settings, announcements, reminders, or voice behavior.
 * - DANGEREUX: clears, deletes, cancels, or otherwise removes state; phrases must be explicit.
 * <p>
 * NOTES FOR THE LOCALIZER:
 * - "honk" in French routes to OPEN_FSS (not HONK_THE_SYSTEM) — see openFss().
 * - Phrases with accent variants (e.g. "écoute"/"ecoute") only need one tested here;
 * the alias file covers both spellings.
 * <p>
 * REQUIREMENTS
 * 1) Local LLM installed and configured with the supported model.
 * 2) App started at least once with game running for basic session data.
 * 3) Language set to FR in app settings before running.
 */
@Tag("local-integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class NaturalSpeechIntegrationTestFR {

    private final VegaRoutingHarness harness = new VegaRoutingHarness(Language.FR);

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
    // BLOC 01 — ÉCOUTE, VEILLE ET INTERRUPTION
    // Type: ACTION_APP
    // Rôle: contrôler l'état d'écoute et interrompre la voix, sans interaction directe avec le jeu.
    // =========================================================================


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(12)
    @MethodSource
    void interrupt(String input) throws InterruptedException {
        assertRouted(input, InterruptCommand.ID);
    }

    static Stream<String> interrupt() {
        return Stream.of(
                "arrête de parler",
                "stop voix",
                "silence"
        );
    }

    // =========================================================================
    // BLOC 03 — PILOTAGE DIRECT DU VAISSEAU: MODES ET VUE
    // Type: ACTION_JEU
    // Rôle: vérifier les bascules de mode cockpit et la remise à zéro de la vue.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(13)
    @MethodSource
    void combatMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToCombatModeCommand.ID);
    }

    static Stream<String> combatMode() {
        return Stream.of("active le mode combat",
                "passe en mode combat"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(14)
    @MethodSource
    void analysisMode(String input) throws InterruptedException {
        assertRouted(input, SwitchToAnalysisModeCommand.ID);
    }

    static Stream<String> analysisMode() {
        return Stream.of(
                "active le mode analyse",
                "passe en mode analyse"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(15)
    @MethodSource
    void lookAhead(String input) throws InterruptedException {
        assertRouted(input, ResetHeadLookAheadCommand.ID);
    }

    static Stream<String> lookAhead() {
        return Stream.of(
                "réinitialise la vue tête",
                "reset head look"
        );
    }

    // NOTE: In French, "honk" routes to OPEN_FSS (not HONK_THE_SYSTEM).
    // There is no honkTheSystem() test for French — see openFss() at Order(70).   ok:')

    // =========================================================================
    // BLOC 03 — PILOTAGE DIRECT DU VAISSEAU: VITESSE
    // Type: ACTION_JEU
    // Rôle: vérifier les ordres de poussée et de vitesse; groupe à fort risque de collision.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(20)
    @MethodSource
    void speedZero(String input) throws InterruptedException {
        assertRouted(input, SetSpeedZeroCommand.ID);
    }

    static Stream<String> speedZero() {
        return Stream.of(
                "arrête le vaisseau",
                "coupe les gaz",
                "stop"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(21)
    @MethodSource
    void speed25(String input) throws InterruptedException {
        assertRouted(input, SetSpeed25Command.ID);
    }

    static Stream<String> speed25() {
        return Stream.of(
                "règle la vitesse à 25 pour cent",
                "propulseurs à 25 pour cent",
                "vitesse lente"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(22)
    @MethodSource
    void speed50(String input) throws InterruptedException {
        assertRouted(input, SetSpeed50Command.ID);
    }

    static Stream<String> speed50() {
        return Stream.of(
                "règle la vitesse à 50 pour cent",
                "propulseurs à 50 pour cent", 
                "vitesse moyenne" 
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(23)
    @MethodSource
    void speed75(String input) throws InterruptedException {
        assertRouted(input, SetSpeed75Command.ID);
    }

    static Stream<String> speed75() {
        return Stream.of("règle la vitesse à 75 pour cent", 
                "propulseurs à 75 pour cent",                       
                "vitesse rapide"                                    
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(24)
    @MethodSource
    void speed100(String input) throws InterruptedException {
        assertRouted(input, SetSpeed100Command.ID);
    }

    static Stream<String> speed100() {
        return Stream.of("règle la vitesse à 100 pour cent", 
                "propulseurs à 100 pour cent",
                "vitesse maximum",                                   
                "plein gaz"                                          
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(25)
    @MethodSource
    void speedPlus(String input) throws InterruptedException {
        assertRouted(input, IncreaseSpeedCommand.ID);
    }

    static Stream<String> speedPlus() {
        return Stream.of(
                "augmente la vitesse de 10",
                "augmente la vitesse de 5"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(26)
    @MethodSource
    void speedMinus(String input) throws InterruptedException {
        assertRouted(input, DecreaseSpeedCommand.ID);
    }

    static Stream<String> speedMinus() {
        return Stream.of(
                "réduis la vitesse de 10",
                "ralentis de 5"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(27)
    @MethodSource
    void optimalSpeed(String input) throws InterruptedException {
        assertRouted(input, SetOptimalSpeedCommand.ID);
    }

    static Stream<String> optimalSpeed() {
        return Stream.of(
                "règle la vitesse optimale",        
                "vitesse d'approche optimale"               
        );
    }

    // =========================================================================
    // BLOC 02 — NAVIGATION ET ITINÉRAIRES IMMÉDIATS
    // Type: ACTION_JEU / DANGEREUX
    // Rôle: tracer, sélectionner ou annuler des destinations et routes.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(30)
    @MethodSource
    void jumpToHyperspace(String input) throws InterruptedException {
        assertRouted(input, JumpToHyperspaceCommand.ID);
    }

    static Stream<String> jumpToHyperspace() {
        return Stream.of(
                "saute en hyperespace",             
                "active le saut FSD",                       
                "lance le saut",
                "active le réacteur FSD"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(31)
    @MethodSource
    void enterSupercruise(String input) throws InterruptedException {
        assertRouted(input, EnterSuperCruiseCommand.ID);
    }

    static Stream<String> enterSupercruise() {
        return Stream.of(
                "entre en super navigation",        
                "active la super navigation"                
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(32)
    @MethodSource
    void dropFromSupercruise(String input) throws InterruptedException {
        assertRouted(input, DropFromSuperCruiseCommand.ID);
    }

    static Stream<String> dropFromSupercruise() {
        return Stream.of(
                "sors de la super navigation",          
                "quitte la super navigation"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(33)
    @MethodSource
    void navigateToMission(String input) throws InterruptedException {
        assertRouted(input, NavigateToMissionTargetCommand.ID);
    }

    static Stream<String> navigateToMission() {
        return Stream.of(
                "navigue vers la mission active",               
                "trace l'itinéraire vers la mission",           
                "va à la mission active"                        
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(34)
    @MethodSource
    void navigateToCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> navigateToCarrier() {
        return Stream.of(
                "navigue vers mon porte-vaisseaux",  
                "trace l'itinéraire vers le porte-vaisseaux"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(35)
    @MethodSource
    void cancelNavigation(String input) throws InterruptedException {
        assertRouted(input, CancelNavigationCommand.ID);
    }

    static Stream<String> cancelNavigation() {
        return Stream.of(
                "annule la navigation",             
                "arrête la navigation",             
                "annule l'itinéraire"               
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(36)
    @MethodSource
    void navigateToLandingZone(String input) throws InterruptedException {
        assertRouted(input, NavigateToLandingZoneCommand.ID);
    }

    static Stream<String> navigateToLandingZone() {
        return Stream.of(
                "navigue vers la zone d'atterrissage", 
                "direction la zone d'atterrissage"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(37)
    @MethodSource
    void targetDestination(String input) throws InterruptedException {
        assertRouted(input, TargetDestinationCommand.ID);
    }

    static Stream<String> targetDestination() {
        return Stream.of(
                "cible la prochaine destination",
                "cible la destination suivante",
                "cible la prochaine étape de l'itinéraire",
                "sélectionne la prochaine destination",
                "sélectionne la prochaine étape d'itinéraire",
                "verrouille la destination suivante"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(39)
    @MethodSource
    void nextTradeStop(String input) throws InterruptedException {
        assertRouted(input, NavigateToTradeStopCommand.ID);
    }

    static Stream<String> nextTradeStop() {
        return Stream.of(
                "navigue vers le prochain arrêt commercial",
                "va au prochain point de commerce"
        );
    }

    // =========================================================================
    // BLOC 03 — PILOTAGE DIRECT DU VAISSEAU: SYSTÈMES
    // Type: ACTION_JEU
    // Rôle: vérifier les commandes immédiates de vol, docking, train, modes et systèmes.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(40)
    @MethodSource
    void deployLandingGear(String input) throws InterruptedException {
        assertRouted(input, DeployLandingGearCommand.ID);
    }

    static Stream<String> deployLandingGear() {
        return Stream.of(
                "déploie le train d'atterrissage",
                "sors le train d'atterrissage"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(41)
    @MethodSource
    void retractLandingGear(String input) throws InterruptedException {
        assertRouted(input, RetractLandingGearCommand.ID);
    }

    static Stream<String> retractLandingGear() {
        return Stream.of(
                "rentre le train d'atterrissage",
                "relève le train d'atterrissage"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(42)
    @MethodSource
    void requestDocking(String input) throws InterruptedException {
        assertRouted(input, RequestDockingCommand.ID);
    }

    static Stream<String> requestDocking() {
        return Stream.of(
                "demande l'autorisation d'appontage",
                "demande d'appontage",
                "demande un quai"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(43)
    @MethodSource
    void cargoScoop(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopCommand.ID);
    }

    static Stream<String> cargoScoop() {
        return Stream.of(
                "trappe",
                "ouvre la trappe",
                "ferme la trappe",
                "déploie le récupérateur de cargaison",
                "rentre le récupérateur de cargaison",
                "ouvre la trappe du cargo",
                "ferme la trappe du cargo",
                "ouvre la trappe de la soute",
                "ferme la trappe de la soute"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(44)
    @MethodSource
    void nightVision(String input) throws InterruptedException {
        assertRouted(input, ToggleNightVisionOnOffCommand.ID);
    }

    static Stream<String> nightVision() {
        return Stream.of(
                "active la vision nocturne",
                "désactive la vision nocturne",
                "vision nocturne"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(45)
    @MethodSource
    void lights(String input) throws InterruptedException {
        assertRouted(input, ToggleLightsOnOffCommand.ID);
    }

    static Stream<String> lights() {
        return Stream.of(
                "allume les lumières",
                "éteins les lumières",
                "allume les phares",
                "éteins les phares",
                "allume les projecteurs",
                "éteins les projecteurs");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(46)
    @MethodSource
    void dismissShip(String input) throws InterruptedException {
        assertRouted(input, DismissShipToOrbitCommand.ID);
    }

    static Stream<String> dismissShip() {
        return Stream.of(
                "renvoie le vaisseau en orbite",
                "envoie le vaisseau se mettre en orbite",
                "envoie le vaisseau en orbite"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(47)
    @MethodSource
    void taxi(String input) throws InterruptedException {
        assertRouted(input, TaxiToLandingPadCommand.ID);
    }

    static Stream<String> taxi() {
        return Stream.of("mode pilote automatique",
                "active le pilotage automatique",
                "mode taxi",
                "prends les commandes");
    }

    // =========================================================================
    // BLOC 04 — COMBAT, ARMES, CIBLES ET CHASSEUR
    // Type: ACTION_JEU
    // Rôle: vérifier armements, ciblage, ordres au chasseur et gestion tactique.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(50)
    @MethodSource
    void deployHardpoints(String input) throws InterruptedException {
        assertRouted(input, DeployHardpointsCommand.ID);
    }

    static Stream<String> deployHardpoints() {
        return Stream.of(
                "déploie les points d'emport",
                "déploie les armes",
                "armes au clair"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(51)
    @MethodSource
    void retractHardpoints(String input) throws InterruptedException {
        assertRouted(input, RetractHardpointsCommand.ID);
    }

    static Stream<String> retractHardpoints() {
        return Stream.of(
                "rentre les points d'emport",
                "range les armes",
                "replie les points d'emport"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(52)
    @MethodSource
    void deployHeatSink(String input) throws InterruptedException {
        assertRouted(input, DeployHeatSinkCommand.ID);
    }

    static Stream<String> deployHeatSink() {
        return Stream.of(
                "lance un dissipateur thermique",
                "déploie un heat sink",
                "évacue la chaleur"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(53)
    @MethodSource
    void selectHighestThreat(String input) throws InterruptedException {
        assertRouted(input, TargetHostileHighestThreatCommand.ID);
    }

    static Stream<String> selectHighestThreat() {
        return Stream.of(
                "cible la menace prioritaire",
                "sélectionne l'ennemi le plus dangereux",
                "verrouille la plus grande menace"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(54)
    @MethodSource
    void deployShieldPowerCell(String input) throws InterruptedException {
        assertRouted(input, DeployShieldCellCommand.ID);
    }

    static Stream<String> deployShieldPowerCell() {
        return Stream.of(
                "utilise une cellule de bouclier",
                "active une cellule de bouclier",
                "déploie une cellule de bouclier"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(55)
    @MethodSource
    void deployChaff(String input) throws InterruptedException {
        assertRouted(input, DeployChaffCommand.ID);
    }

    static Stream<String> deployChaff() {
        return Stream.of(
                "lance les paillettes",
                "déploie les leurres",
                "active le chaff"
        );
    }

    // =========================================================================
    // BLOC 05 — DISTRIBUTION DE PUISSANCE
    // Type: ACTION_JEU
    // Rôle: vérifier la répartition d'énergie du vaisseau.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(60)
    @MethodSource
    void powerToShields(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShieldsCommand.ID);
    }

    static Stream<String> powerToShields() {
        return Stream.of(
                "redirige la puissance vers les boucliers",
                "priorité aux boucliers",
                "puissance dans les boucliers"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(60)
    @MethodSource
    void powerToSystems(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToShipSystemsCommand.ID);
    }

    static Stream<String> powerToSystems() {
        return Stream.of(
                "redirige la puissance vers les systèmes",
                "priorité aux systèmes",
                "puissance dans les systèmes"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(61)
    @MethodSource
    void powerToEngines(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToEnginesCommand.ID);
    }

    static Stream<String> powerToEngines() {
        return Stream.of(
                "redirige la puissance vers les moteurs",
                "priorité aux moteurs",
                "puissance dans les moteurs"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(62)
    @MethodSource
    void powerToWeapons(String input) throws InterruptedException {
        assertRouted(input, TransferPowerToWeaponsCommand.ID);
    }

    static Stream<String> powerToWeapons() {
        return Stream.of(
                "redirige la puissance vers les armes",
                "priorité aux armes",
                "puissance dans les armes"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(63)
    @MethodSource
    void resetPower(String input) throws InterruptedException {
        assertRouted(input, EqualizePowerCommand.ID);
    }

    static Stream<String> resetPower() {
        return Stream.of(
                "réinitialise la puissance",
                "équilibre le distributeur",
                "remet la puissance par défaut"
        );
    }

    // =========================================================================
    // BLOC 12 — MINAGE, EXOBIOLOGIE ET CODEX
    // Type: INFO / ACTION_JEU / ACTION_RECHERCHE / DANGEREUX
    // Rôle: vérifier les scans, l'exobio, le minage et les actions de codex.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(70)
    @MethodSource
    void openFss(String input) throws InterruptedException {
        assertRouted(input, OpenFssScanSystemCommand.ID);
    }

    static Stream<String> openFss() {
        // NOTE: In French, "honk" maps to OPEN_FSS — not HONK_THE_SYSTEM.
        return Stream.of(
                "ouvre l'analyseur de système",
                "lance l'outil d'analyse complet de système",
                "affiche l'analyseur spectral",
                "ouvre le détecteur ACS"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(71)
    @MethodSource
    void navigateToNextBioSample(String input) throws InterruptedException {
        assertRouted(input, NavigateToBioSampleCodexEntryCommand.ID);
    }

    static Stream<String> navigateToNextBioSample() {
        return Stream.of(
                "navigue vers le prochain échantillon biologique",
                "va au prochain organique",
                "trace l'itinéraire vers l'entrée codex suivante"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(72)
    @MethodSource
    void findMiningSite(String input) throws InterruptedException {
        assertRouted(input, FindMiningSiteCommand.ID);
    }

    static Stream<String> findMiningSite() {
        return Stream.of(
                "trouve un site de minage pour alexandrite dans 300 années-lumière",
                "cherche un champ d'astéroïdes avec de l'or",
                "où puis-je miner de la bromélite"
        );
    }

    // =========================================================================
    // BLOC 13 — PORTE-VAISSEAUX: ACTIONS PERSONNELLES
    // Type: ACTION_JEU / ACTION_APP / ACTION_RECHERCHE
    // Rôle: vérifier les actions liées au porte-vaisseau personnel.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(80)
    @MethodSource
    void enterCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, EnterFleetCarrierDestinationCommand.ID);
    }

    static Stream<String> enterCarrierDestination() {
        return Stream.of(
                "entre la destination du porte-vaisseaux",
                "définis la destination du porte-vaisseaux",
                "programme la prochaine destination du porte-vaisseaux"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(82)
    @MethodSource
    void findNearestCarrier(String input) throws InterruptedException {
        assertRouted(input, FindNearestFleetCarrierCommand.ID);
    }

    static Stream<String> findNearestCarrier() {
        return Stream.of(
                "trouve le porte-vaisseaux le plus proche",
                "cherche le porte-vaisseaux le plus proche",
                "où est le porte-vaisseaux le plus proche"
        );
    }

    // =========================================================================
    // BLOC 13 — PORTE-VAISSEAUX: ACTIONS D'ESCADRON
    // Type: ACTION_JEU / ACTION_RECHERCHE
    // Rôle: vérifier les actions où "d'escadron" doit être explicite.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(85)
    @MethodSource
    void navigateToSquadronCarrier(String input) throws InterruptedException {
        assertRouted(input, NavigateToSquadronCarrierCommand.ID);
    }

    static Stream<String> navigateToSquadronCarrier() {
        return Stream.of(
                "navigue vers le porte-vaisseau d'escadron",
                "trace l'itinéraire vers le porte-vaisseau d'escadron"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(86)
    @MethodSource
    void calculateNeutronRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateNeutronStarRouteCommand.ID);
    }

    static Stream<String> calculateNeutronRoute() {
        return Stream.of(
                "calcule la route des étoiles à neutrons avec efficacité 20",
                "calcule l'itinéraire par étoiles à neutrons"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(87)
    @MethodSource
    void plotNextNeutronLeg(String input) throws InterruptedException {
        assertRouted(input, PlotRouteNextNeutronStarWaypointCommand.ID);
    }

    static Stream<String> plotNextNeutronLeg() {
        return Stream.of(
                "trace la route vers la prochaine étoile à neutrons",
                "planifie le prochain saut neutron",
                "va à la prochaine étoile à neutrons"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(88)
    @MethodSource
    void clearNeutronStarRoute(String input) throws InterruptedException {
        assertRouted(input, ClearNeutronRouteCommand.ID);
    }

    static Stream<String> clearNeutronStarRoute() {
        return Stream.of(
                "efface la route des étoiles à neutrons",
                "supprime l'itinéraire neutron",
                "annule le voyage par neutrons"
        );
    }

    // =========================================================================
    // BLOC 10 — ANNONCES, RADIO ET RAPPELS
    // Type: ACTION_APP / DANGEREUX
    // Rôle: vérifier les réglages internes, annonces vocales, radio et rappels.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(90)
    @MethodSource
    void disableAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleAllAnnouncementsCommand.ID);
    }

    static Stream<String> disableAnnouncements() {
        return Stream.of(
                "désactive toutes les annonces",
                "coupe toutes les notifications vocales",
                "plus d'annonces"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(92)
    @MethodSource
    void setReminder(String input) throws InterruptedException {
        assertRouted(input, SetReminderCommand.ID);
    }

    static Stream<String> setReminder() {
        return Stream.of(
                "définis un rappel : acheter des drones avant de partir d'une station",
                "ajoute un rappel : vérifier le carburant"
        );
    }

    // =========================================================================
    // BLOC 06 — PANNEAUX ET INTERFACE DU JEU
    // Type: ACTION_JEU
    // Rôle: vérifier l'ouverture et la fermeture des panneaux et cartes du jeu.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(100)
    @MethodSource
    void galaxyMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenGalaxyMapCommand.ID);
    }

    static Stream<String> galaxyMap() {
        return Stream.of(
                "ouvre la carte galactique",
                "affiche la carte de la galaxie",
                "montre la galaxy map"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(101)
    @MethodSource
    void systemMap(String input) throws InterruptedException {
        assertRouted(input, DisplayOpenSystemMapCommand.ID);
    }

    static Stream<String> systemMap() {
        return Stream.of(
                "ouvre la carte du système",
                "affiche la carte locale",
                "montre la carte du système"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(102)
    @MethodSource
    void navigationPanel(String input) throws InterruptedException {
        assertRouted(input, ShowNavigationPanelCommand.ID);
    }

    static Stream<String> navigationPanel() {
        return Stream.of(
                "montre le panneau de navigation",
                "ouvre la navigation",
                "affiche le panneau nav"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(103)
    @MethodSource
    void modulesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowModulesPanelCommand.ID);
    }

    static Stream<String> modulesPanel() {
        return Stream.of(
                "montre le panneau des modules",
                "ouvre les modules",
                "affiche le panneau d'équipement du vaisseau"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(104)
    @MethodSource
    void statusPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStatusPanelCommand.ID);
    }

    static Stream<String> statusPanel() {
        return Stream.of(
                "montre le panneau de statut",
                "affiche l'interface de statut du vaisseau",
                "ouvre l'état général du vaisseau"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(105)
    @MethodSource
    void inventoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInventoryPanelCommand.ID);
    }

    static Stream<String> inventoryPanel() {
        return Stream.of(
                "montre l'inventaire du vaisseau",
                "ouvre le panneau d'affichage du cargo",
                "ouvre l'inventaire des marchandises du vaisseau",
                "affiche le panneau de cargaison"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(106)
    @MethodSource
    void closePanel(String input) throws InterruptedException {
        assertRouted(input, ExitCloseCommand.ID);
    }

    static Stream<String> closePanel() {
        return Stream.of(
                "ferme le panneau",
                "quitte l'écran actuel",
                "close"
        );
    }

    // =========================================================================
    // BLOC 14/15 — REQUÊTES D'INFORMATION GÉNÉRALES
    // Type: INFO
    // Rôle: vérifier les demandes d'information qui doivent répondre sans déclencher d'action de jeu.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(200)
    @MethodSource
    void queryCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCurrentLocationQuery.ID);
    }

    static Stream<String> queryCurrentLocation() {
        return Stream.of(
                "où sommes-nous",
                "quelle est notre position actuelle",
                "dans quel système sommes-nous"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(202)
    @MethodSource
    void queryShipLoadout(String input) throws InterruptedException {
        assertRouted(input, AnalyzeShipLoadoutQuery.ID);
    }

    static Stream<String> queryShipLoadout() {
        return Stream.of(
                "quelle est la configuration du vaisseau",
                "que pilotons-nous",
                "avons-nous un collecteur de carburant"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(203)
    @MethodSource
    void queryCargoHold(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCargoHoldQuery.ID);
    }

    static Stream<String> queryCargoHold() {
        return Stream.of(
                "que contient la soute",
                "quel est le contenu du cargo",
                "liste la cargaison"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(204)
    @MethodSource
    void queryPlottedRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeRouterQuery.ID);
    }

    static Stream<String> queryPlottedRoute() {
        return Stream.of(
                "combien de sauts reste-t-il",
                "rapport sur notre itinéraire",
                "sommes-nous arrivés à destination",
                "rapport d'itinéraire"
                );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(205)
    @MethodSource
    void queryStationsInSystem(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStationsQuery.ID);
    }

    static Stream<String> queryStationsInSystem() {
        return Stream.of(
                "quelles stations y a-t-il dans ce système",
                "liste les ports spatiaux",
                "où puis-je me poser ici"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(206)
    @MethodSource
    void queryStellarObjects(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarObjectsQuery.ID);
    }

    static Stream<String> queryStellarObjects() {
        return Stream.of(
                "quels sont les corps du système",
                "y a-t-il des planètes ou lunes où l'on peut atterrir",
                "y a-t-il des anneaux autour de certains astres"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(207)
    @MethodSource
    void queryStellarSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeStellarSignalsQuery.ID);
    }

    static Stream<String> queryStellarSignals() {
        return Stream.of(
                "quels signaux sont détectés",
                "y a-t-il des hotspots de minage",
                "analyse les sources inconnues"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(208)
    @MethodSource
    void queryBioScanProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioScansStarSystemQuery.ID);
    }

    static Stream<String> queryBioScanProgress() {
        return Stream.of(
                "quelles planètes ont des signaux biologiques",
                "progression des scans biologiques dans le système",
                "combien d'espèces biologique reste-t-il à analyser dans le système"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(209)
    @MethodSource
    void queryExobiologySamples(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBioSamplesPlanetSurfaceQuery.ID);
    }

    static Stream<String> queryExobiologySamples() {
        return Stream.of(
                "quels organismes reste-t-il à scanner ici",
                "liste les échantillons exobiologiques",
                "que devons-nous encore prélever sur cette planète"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(210)
    @MethodSource
    void queryPlayerProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzePlayerProfileQuery.ID);
    }

    static Stream<String> queryPlayerProfile() {
        return Stream.of(
                "quel est mon profil de commandant",
                "affiche mes statistiques",
                "donne-moi le rapport sur le commandant"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(211)
    @MethodSource
    void queryCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> queryCarrierStatus() {
        return Stream.of(
                "quel est le statut de mon porte-vaisseaux",
                "rapport du porte-vaisseaux",
                "état du porte-vaisseaux"
        );
    }

//    @ParameterizedTest(name = "[{index}] \"{0}\"")
//    @Order(212)
//    @MethodSource
//    void queryCarrierFuel(String input) throws InterruptedException {
//        assertRouted(input, FLEET_CARRIER_TRITIUM_SUPPLY.getAction());
//    }
//
//    static Stream<String> queryCarrierFuel() {
//        return Stream.of(
//               "combien de tritium reste-t-il dans le porte-vaisseaux",
//                       "niveau de carburant du porte-vaisseaux"
//                );
//    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(213)
    @MethodSource
    void queryDistanceToCarrier(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromFleetCarrierQuery.ID);
    }

    static Stream<String> queryDistanceToCarrier() {
        return Stream.of(
                "proximité de mon porte-vaisseaux",
                "à quelle distance se trouve le porte-vaisseaux",
                "sommes-nous loin de notre porte-vaisseaux"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(214)
    @MethodSource
    void queryFsdTarget(String input) throws InterruptedException {
        assertRouted(input, AnalyzeFsdTargetQuery.ID);
    }

    static Stream<String> queryFsdTarget() {
        return Stream.of(
                "quelle est la cible FSD actuelle",
                "quelle est la prochaine destination",
                "informations sur la prochaine destination",
                "quel système est ciblé",
                "rapport sur la prochaine étape de l'itinéraire"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(215)
    @MethodSource
    void queryExplorationProfits(String input) throws InterruptedException {
        assertRouted(input, AnalyzeExplorationProfitsQuery.ID);
    }

    static Stream<String> queryExplorationProfits() {
        return Stream.of(
                "combien rapportent les scans d'exploration",
                "valeur des données exobiologiques",
                "estimation des profits d'exploration"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(216)
    @MethodSource
    void queryTime(String input) throws InterruptedException {
        assertRouted(input, TimeQuery.ID);
    }

    static Stream<String> queryTime() {
        return Stream.of(
                "quelle heure est-il",
                "donne-moi l'heure UTC",
                "heure actuelle"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(217)
    @MethodSource
    void querySystemSecurity(String input) throws InterruptedException {
        assertRouted(input, AnalyzeSystemSecurityQuery.ID);
    }

    static Stream<String> querySystemSecurity() {
        return Stream.of(
                "quel est le niveau de sécurité du système",
                "qui contrôle ce système",
                "faction dominante ici"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(218)
    @MethodSource
    void queryStationDetails(String input) throws InterruptedException {
        assertRouted(input, StationDataQuery.ID);
    }

    static Stream<String> queryStationDetails() {
        return Stream.of(
                "quels services propose cette station",
                "détails de la station",
                "que puis-je faire ici",
                "rapport de cette station"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(219)
    @MethodSource
    void queryMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyseMaterialsQuery.ID);
    }

    static Stream<String> queryMaterials() {
        return Stream.of(
                "combien de fer avons-nous",
                "inventaire des matériaux",
                "avons-nous du manganèse"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(220)
    @MethodSource
    void queryPlanetMaterials(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMaterialsOnPlanetQuery.ID);
    }

    static Stream<String> queryPlanetMaterials() {
        return Stream.of(
                "quels matériaux trouve-t-on sur cette planète",
                "ressources de surface",
                "minéraux disponibles ici"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(221)
    @MethodSource
    void queryDistanceToBubble(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromTheBubbleQuery.ID);
    }

    static Stream<String> queryDistanceToBubble() {
        return Stream.of(
                "à quelle distance de la Bulle sommes-nous",
                "distance depuis Sol",
                "combien d'années-lumière de la civilisation"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(224)
    @MethodSource
    void queryLastScan(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLastScanQuery.ID);
    }

    static Stream<String> queryLastScan() {
        return Stream.of(
                "quel a été le dernier scan",
                "affiche le résultat du dernier analyse",
                "qu'avons-nous scanné récemment"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(225)
    @MethodSource
    void queryReminder(String input) throws InterruptedException {
        assertRouted(input, RemindTargetDestinationQuery.ID);
    }

    static Stream<String> queryReminder() {
        return Stream.of(
                "quel est le rappel actif",
                "rappelle-moi ce que j'ai programmé",
                "liste les rappels"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(226)
    @MethodSource
    void queryCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> queryCarrierEta() {
        return Stream.of(
                "quand arrive mon porte-vaisseaux",
                "ETA du porte-vaisseaux",
                "quelle est l'heure d'arrivée du porte-vaisseaux"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(227)
    @MethodSource
    void queryGeoSignals(String input) throws InterruptedException {
        assertRouted(input, AnalyzeGeologyInStarSystemQuery.ID);
    }

    static Stream<String> queryGeoSignals() {
        return Stream.of(
                "y a-t-il des signaux géologiques",
                "activité volcanique détectée",
                "où sont les sites géologiques"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(228)
    @MethodSource
    void queryLocalStations(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMarketsQuery.ID);
    }

    static Stream<String> queryLocalStations() {
        return Stream.of(
                "quels sont les marchés locaux",
                "liste les stations avec commerce",
                "trouve moi le marché le plus proche",
                "cherche une station avec commerce"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(229)
    @MethodSource
    void queryTotalBounties(String input) throws InterruptedException {
        assertRouted(input, AnalyzeBountiesCollectedQuery.ID);
    }

    static Stream<String> queryTotalBounties() {
        return Stream.of(
                "combien de primes avons-nous accumulées",
                "rapport total des primes",
                "rapport sur le montant des récompenses"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(231)
    @MethodSource
    void queryBiomeAnalysis(String input) throws InterruptedException {
        assertRouted(input, BiomeAnalyzerQuery.ID);
    }

    static Stream<String> queryBiomeAnalysis() {
        return Stream.of(
                "quel est le biome de cette planète",
                "analyse de l'environnement",
                "rapport sur le type de terrain ici"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(232)
    @MethodSource
    void queryLastBioSample(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceFromLastBioSampleQuery.ID);
    }

    static Stream<String> queryLastBioSample() {
        return Stream.of(
                "distance depuis le dernier échantillon biologique",
                "à quelle distance se trouve le dernier organique scanné",
                "combien de mètres jusqu'au prochain échantillon"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierRoute() {
        return Stream.of(
                "quel est l'itinéraire de mon porte-vaisseaux",
                "combien de sauts pour le carrier",
                "rapport de l'itinéraire du porte-vaisseaux"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(233)
    @MethodSource
    void queryCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> queryCarrierDestination() {
        return Stream.of(
                "où va le porte-vaisseau",
                "quelle est la destination finale du porte-vaisseau"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(234)
    @MethodSource
    void querySetCarrierFuelReserve(String input) throws InterruptedException {
        assertRouted(input, SetCarrierFuelReserveCommand.ID);
    }

    static Stream<String> querySetCarrierFuelReserve() {
        return Stream.of(
                "règle la réserve de tritium à 5000",
                "définis la réserve de carburant du porte-vaisseaux à 10000",
                "mets la réserve de tritium à 2000"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(235)
    @MethodSource
    void disembark(String input) throws InterruptedException {
        assertRouted(input, DisembarkCommand.ID);
    }

    static Stream<String> disembark() {
        return Stream.of(
                "je débarquer",
                "je quitter le vaisseau",
                "je sors du vaisseau"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(236)
    @MethodSource
    void openCentralPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCentralPanelCommand.ID);
    }

    static Stream<String> openCentralPanel() {
        return Stream.of(
                "montre le panneau du commandant",
                "ouvre le panneau central",
                "affiche l'interface du commandant"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(237)
    @MethodSource
    void openFighterPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFighterPanelCommand.ID);
    }

    static Stream<String> openFighterPanel() {
        return Stream.of(
                "montre le panneau des chasseur",
                "ouvre les commandes des chasseurs",
                "affiche le panneau des chasseur"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(238)
    @MethodSource
    void fighterOpenOrders(String input) throws InterruptedException {
        assertRouted(input, FighterFireAtWillCommand.ID);
    }

    static Stream<String> fighterOpenOrders() {
        return Stream.of(
                "ordonne feu à volonté",
                "chasseur feu à volonté",
                "active le tire à volonté"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(239)
    @MethodSource
    void fighterAttackTarget(String input) throws InterruptedException {
        assertRouted(input, FighterAttackTargetCommand.ID);
    }

    static Stream<String> fighterAttackTarget() {
        return Stream.of(
                "chasseur attaque ma cible",
                "chasseur, concentre-toi sur ma cible",
                "chasseur, focus sur la cible"
        );
    }

    // =========================================================================
    // BLOC 13 — PORTE-VAISSEAUX: REQUÊTES D'ESCADRON
    // Type: INFO
    // Rôle: vérifier les infos de carrier d'escadron; "d'escadron" doit rester explicite.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(240)
    @MethodSource
    void querySquadronCarrierStatus(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> querySquadronCarrierStatus() {
        return Stream.of(
                "statut du porte-vaisseaux d'escadron",
                "rapport sur le porte-vaisseaux d'escadron",
                "combien de tritium dans le porte-vaisseaux d'escadron",
                "carburant du porte-vaisseaux d'escadron",
                "rapport sur le niveau de carburant du porte-vaisseaux d'escadron"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(242)
    @MethodSource
    void querySquadronCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierRoute() {
        return Stream.of(
                "itinéraire du porte-vaisseaux d'escadron",
                "rapport sur l'itinéraire du porte-vaisseaux d'escadron"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(243)
    @MethodSource
    void querySquadronCarrierDestination(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierVoyageQuery.ID);
    }

    static Stream<String> querySquadronCarrierDestination() {
        return Stream.of(
                "où va le porte-vaisseau d'escadron",
                "destination finale du carrier d'escadron",
                "rapport sur la destination du porte-vaisseaux d'escadron"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(244)
    @MethodSource
    void querySquadronCarrierEta(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierDepartureEtaQuery.ID);
    }

    static Stream<String> querySquadronCarrierEta() {
        return Stream.of(
                "ETA du porte-vaisseau d'escadron",
                "quand arrive le carrier d'escadron"
        );
    }

    // =========================================================================
    // BLOC 13 — DÉSAMBIGUÏSATION CARRIER
    // Type: INFO / ACTION_JEU
    // Rôle: vérifier que "porte-vaisseau" seul route vers le carrier personnel, pas l'escadron.
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(250)
    @MethodSource
    void bareCarrierDefaultsToFleet(String input) throws InterruptedException {
        assertRouted(input, NavigateToFleetCarrierCommand.ID);
    }

    static Stream<String> bareCarrierDefaultsToFleet() {
        return Stream.of("navigue vers le porte-vaisseaux",
                "retourne au porte-vaisseaux",
                "ramène-nous au porte-vaisseaux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(251)
    @MethodSource
    void bareCarrierStatusRoutesToStatusQuery(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarrierStatusQuery.ID);
    }

    static Stream<String> bareCarrierStatusRoutesToStatusQuery() {
        return Stream.of("statut du porte-vaisseaux",
                "rapport du porte-vaisseaux",
                "finances du porte-vaisseaux",
                "combien de temps peut fonctionner le porte-vaisseaux",
                "portée porte-vaisseaux avec tritium actuel");
    }


    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(10)
    @MethodSource
    void startListening(String input) throws InterruptedException {
        assertRouted(input, WakeupCommand.ID);
    }

    static Stream<String> startListening() {
        return Stream.of("réveil",
                "écoute commande vocale",
                "réveille-toi"
        );
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(11)
    @MethodSource
    void ignoreMe(String input) throws InterruptedException {
        assertRouted(input, SleepCommand.ID);
    }

    static Stream<String> ignoreMe() {
        return Stream.of("passe en mode veille",
                "tu peux disposer",
                "désactive les commandes vocales"
        );
    }

    // =========================================================================
    // Commands added after this suite was written - brought level with EN (2026-12-11)
    // =========================================================================

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(16)
    @MethodSource
    void honkTheSystem(String input) throws InterruptedException {
        assertRouted(input, RunSystemScanCommand.ID);
    }

    static Stream<String> honkTheSystem() {
        return Stream.of("scanne le système", "lance le scan de découverte", "fais un honk");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(38)
    @MethodSource
    void clearActiveMissions(String input) throws InterruptedException {
        assertRouted(input, ClearActiveMissionsCommand.ID);
    }

    static Stream<String> clearActiveMissions() {
        return Stream.of("efface les missions actives", "efface toutes les missions actives", "supprime les missions actives");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(83)
    @MethodSource
    void openFleetCarrierPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayFleetCarrierManagementPanelCommand.ID);
    }

    static Stream<String> openFleetCarrierPanel() {
        return Stream.of("affiche le panneau du porte-vaisseaux", "ouvre la gestion du porte-vaisseaux", "panneau de gestion du porte-vaisseaux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(300)
    @MethodSource
    void cancelTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CancelTradeRouteCommand.ID);
    }

    static Stream<String> cancelTradeRoute() {
        return Stream.of("annule la route commerciale", "abandonne notre circuit commercial", "efface la route commerciale", "oublie la route commerciale");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(305)
    @MethodSource
    void setHomeSystem(String input) throws InterruptedException {
        assertRouted(input, SetHomeSystemCommand.ID);
    }

    static Stream<String> setHomeSystem() {
        return Stream.of("définis le système de base", "fais de ce système notre base", "marque ce système comme base");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(306)
    @MethodSource
    void navigateToHomeSystem(String input) throws InterruptedException {
        assertRouted(input, NavigateToHomeSystemCommand.ID);
    }

    static Stream<String> navigateToHomeSystem() {
        return Stream.of("ramène-nous à la base", "navigue vers la base", "trace une route vers notre système de base", "cap sur notre système de base");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(307)
    @MethodSource
    void navigateFromMemory(String input) throws InterruptedException {
        assertRouted(input, NavigateFromMemoryCommand.ID);
    }

    static Stream<String> navigateFromMemory() {
        return Stream.of("navigue depuis la mémoire", "colle depuis la mémoire", "trace une route vers le système du presse-papiers");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(308)
    @MethodSource
    void navigateToCoordinates(String input) throws InterruptedException {
        assertRouted(input, NavigateToCoordinatesCommand.ID);
    }

    static Stream<String> navigateToCoordinates() {
        return Stream.of("navigue vers les coordonnées latitude 12.5 longitude 78.9", "emmène-moi à latitude 45.2 longitude 130.7", "trace un cap au sol vers latitude moins 12.3 longitude moins 40.5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(310)
    @MethodSource
    void launchShipDetachFromStation(String input) throws InterruptedException {
        assertRouted(input, LaunchShipDetachFromStationCommand.ID);
    }

    static Stream<String> launchShipDetachFromStation() {
        return Stream.of("désarrime", "lance le vaisseau", "décolle", "détache-nous de la station", "libère les pinces d'amarrage", "sors-nous de cette plateforme");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(315)
    @MethodSource
    void targetSubsystem(String input) throws InterruptedException {
        assertRouted(input, TargetSubsystemCommand.ID);
    }

    static Stream<String> targetSubsystem() {
        return Stream.of("cible leur centrale électrique", "cible le FSD", "cible les moteurs ennemis", "cible le générateur de boucliers", "cible le système de survie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(317)
    @MethodSource
    void targetWingman1(String input) throws InterruptedException {
        assertRouted(input, TargetWingman1Command.ID);
    }

    static Stream<String> targetWingman1() {
        return Stream.of("cible l'ailier un", "cible l'ailier alpha", "sélectionne l'ailier numéro un");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(318)
    @MethodSource
    void targetWingman2(String input) throws InterruptedException {
        assertRouted(input, TargetWingman2Command.ID);
    }

    static Stream<String> targetWingman2() {
        return Stream.of("cible l'ailier deux", "cible l'ailier bravo", "sélectionne l'ailier numéro deux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(319)
    @MethodSource
    void targetWingman3(String input) throws InterruptedException {
        assertRouted(input, TargetWingman3Command.ID);
    }

    static Stream<String> targetWingman3() {
        return Stream.of("cible l'ailier trois", "cible l'ailier charlie", "sélectionne l'ailier numéro trois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(320)
    @MethodSource
    void wingNavLock(String input) throws InterruptedException {
        assertRouted(input, WingNavLockCommand.ID);
    }

    static Stream<String> wingNavLock() {
        return Stream.of("verrouille la navigation sur mon ailier", "accroche-toi au FSD de mon ailier", "suis mon ailier en supercroisière", "active le wing nav lock");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(321)
    @MethodSource
    void selectFireGroupByNato(String input) throws InterruptedException {
        assertRouted(input, SelectFireGroupByNatoCommand.ID);
    }

    static Stream<String> selectFireGroupByNato() {
        return Stream.of("sélectionne le groupe de tir bravo", "passe au groupe de tir alpha", "groupe de tir charlie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(325)
    @MethodSource
    void deployFighter(String input) throws InterruptedException {
        assertRouted(input, DeployFighterCommand.ID);
    }

    static Stream<String> deployFighter() {
        return Stream.of("déploie le chasseur", "lance le chasseur", "sors le chasseur", "lance le chasseur embarqué");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(326)
    @MethodSource
    void fighterDefend(String input) throws InterruptedException {
        assertRouted(input, FighterDefendCommand.ID);
    }

    static Stream<String> fighterDefend() {
        return Stream.of("chasseur, défends le vaisseau", "ordonne au chasseur de me défendre", "chasseur en mode défensif");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(327)
    @MethodSource
    void fighterHoldFire(String input) throws InterruptedException {
        assertRouted(input, FighterHoldFireCommand.ID);
    }

    static Stream<String> fighterHoldFire() {
        return Stream.of("chasseur, cesse le feu", "dis au chasseur d'arrêter de tirer", "chasseur, ne tire plus");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(328)
    @MethodSource
    void fighterReturnToShip(String input) throws InterruptedException {
        assertRouted(input, FighterReturnToShipCommand.ID);
    }

    static Stream<String> fighterReturnToShip() {
        return Stream.of("rappelle le chasseur", "chasseur, retourne au vaisseau", "ordonne au chasseur de s'arrimer");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(330)
    @MethodSource
    void driveAssist(String input) throws InterruptedException {
        assertRouted(input, DriveAssistCommand.ID);
    }

    static Stream<String> driveAssist() {
        return Stream.of("assistance de conduite", "bascule l'assistance de conduite", "active l'assistance de conduite", "désactive l'assistance à la conduite");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(331)
    @MethodSource
    void recoverSrv(String input) throws InterruptedException {
        assertRouted(input, RecoverSrvVehicleGetOnBoardShipCommand.ID);
    }

    static Stream<String> recoverSrv() {
        return Stream.of("récupère le VRS", "remonte à bord du vaisseau", "range le VRS dans le hangar", "arrime le VRS");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(332)
    @MethodSource
    void launchNomad(String input) throws InterruptedException {
        assertRouted(input, LaunchNomadCommand.ID);
    }

    static Stream<String> launchNomad() {
        return Stream.of("lance le Nomad", "déploie le Nomad", "déploie l'éclaireur planétaire", "lance l'éclaireur");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(333)
    @MethodSource
    void returnToSurface(String input) throws InterruptedException {
        assertRouted(input, ReturnToSurfaceCommand.ID);
    }

    static Stream<String> returnToSurface() {
        return Stream.of("retour à la surface", "viens me chercher", "fais descendre le vaisseau jusqu'à moi", "rappelle le vaisseau à ma position");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(340)
    @MethodSource
    void findRawMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindRawMaterialTraderCommand.ID);
    }

    static Stream<String> findRawMaterialTrader() {
        return Stream.of("trouve un marchand de matériaux bruts", "le marchand de matériaux bruts le plus proche", "où peut-on échanger des matériaux bruts", "trace une route vers un marchand de matériaux bruts");
    }

    @Test
    @Order(309)
    void navigateToCoordinatesCarriesLatAndLon() throws Exception {
        List<String> tools = harness.routeWithActionVisible(
                "navigue vers les coordonnées latitude 12.5 longitude 78.9", NavigateToCoordinatesCommand.ID);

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
                "cible le distributeur d'énergie", TargetSubsystemCommand.ID);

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
                "passe au groupe de tir bravo", SelectFireGroupByNatoCommand.ID);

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
        return Stream.of("ajoute la painite aux cibles de minage",
                "ajoute le platine comme cible de minage",
                "surveille les diamants basse température pendant la prospection");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(401)
    @MethodSource
    void removeMiningTarget(String input) throws InterruptedException {
        assertRouted(input, RemoveMiningTargetCommand.ID);
    }

    static Stream<String> removeMiningTarget() {
        return Stream.of("retire la painite des cibles de minage",
                "arrête de suivre le platine dans le prospecteur",
                "supprime la cible de minage bromellite");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(402)
    @MethodSource
    void clearMiningTargets(String input) throws InterruptedException {
        assertRouted(input, ClearMiningTargetsCommand.ID);
    }

    static Stream<String> clearMiningTargets() {
        return Stream.of("efface les cibles de minage",
                "supprime toutes les cibles de minage",
                "vide la liste des cibles du prospecteur");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(403)
    @MethodSource
    void excludeStarSystemFromSearches(String input) throws InterruptedException {
        assertRouted(input, ExcludeStarSystemFromSearchesCommand.ID);
    }

    static Stream<String> excludeStarSystemFromSearches() {
        return Stream.of("exclus ce système des recherches",
                "ne cherche plus dans ce système",
                "cette station n'existe pas, exclus ce système des recherches");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(404)
    @MethodSource
    void allowStarSystemInSearchesAgain(String input) throws InterruptedException {
        assertRouted(input, AllowStarSystemInSearchesAgainCommand.ID);
    }

    static Stream<String> allowStarSystemInSearchesAgain() {
        return Stream.of("autorise de nouveau ce système dans les recherches",
                "remets ce système dans les recherches",
                "débannis ce système");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(405)
    @MethodSource
    void bookmarkCurrentLocation(String input) throws InterruptedException {
        assertRouted(input, BookmarkCurrentLocationCommand.ID);
    }

    static Stream<String> bookmarkCurrentLocation() {
        return Stream.of("ajoute cet endroit aux favoris",
                "enregistre cet emplacement",
                "garde cet endroit en mémoire pour plus tard");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(406)
    @MethodSource
    void showLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, ShowLocationBookmarksCommand.ID);
    }

    static Stream<String> showLocationBookmarks() {
        return Stream.of("montre mes favoris",
                "liste les emplacements enregistrés",
                "ouvre mes favoris");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(407)
    @MethodSource
    void navigateToLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, NavigateToLocationBookmarkCommand.ID);
    }

    static Stream<String> navigateToLocationBookmark() {
        return Stream.of("emmène-moi au favori 3",
                "trace une route vers le favori deux",
                "va au favori numéro 5");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(408)
    @MethodSource
    void deleteLocationBookmark(String input) throws InterruptedException {
        assertRouted(input, DeleteLocationBookmarkCommand.ID);
    }

    static Stream<String> deleteLocationBookmark() {
        return Stream.of("supprime le favori 4",
                "retire le favori numéro deux",
                "oublie le favori 1");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(409)
    @MethodSource
    void calculateFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateFleetCarrierRouteCommand.ID);
    }

    static Stream<String> calculateFleetCarrierRoute() {
        return Stream.of("trace un itinéraire pour le porte-vaisseaux",
                "calcule un nouvel itinéraire de porte-vaisseaux",
                "planifie les sauts du porte-vaisseaux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(410)
    @MethodSource
    void clearFleetCarrierRoute(String input) throws InterruptedException {
        assertRouted(input, ClearFleetCarrierRouteCommand.ID);
    }

    static Stream<String> clearFleetCarrierRoute() {
        return Stream.of("annule l'itinéraire du porte-vaisseaux",
                "efface la route du porte-vaisseaux",
                "interromps le voyage du porte-vaisseaux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(411)
    @MethodSource
    void calculateTradeRoute(String input) throws InterruptedException {
        assertRouted(input, CalculateTradeRouteCommand.ID);
    }

    static Stream<String> calculateTradeRoute() {
        return Stream.of("calcule une route commerciale",
                "trouve-moi une route commerciale rentable",
                "planifie un circuit de commerce");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(412)
    @MethodSource
    void monetizeRoute(String input) throws InterruptedException {
        assertRouted(input, MonetizeRouteCommand.ID);
    }

    static Stream<String> monetizeRoute() {
        return Stream.of("rentabilise cet itinéraire",
                "trouve quelque chose à vendre le long de la route",
                "gagnons un peu d'argent en chemin");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(413)
    @MethodSource
    void queryTradeRoute(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeScheduleQuery.ID);
    }

    static Stream<String> queryTradeRoute() {
        return Stream.of("quelle est notre route commerciale",
                "qu'est-ce qu'on fait comme commerce en ce moment",
                "lis-moi le plan commercial");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(414)
    @MethodSource
    void queryTradeProfile(String input) throws InterruptedException {
        assertRouted(input, AnalyzeTradeProfileQuery.ID);
    }

    static Stream<String> queryTradeProfile() {
        return Stream.of("quel est mon profil commercial",
                "montre les paramètres de commerce",
                "quels sont les paramètres de la recherche commerciale");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(415)
    @MethodSource
    void tradeProfileSetBudget(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetBudgetCommand.ID);
    }

    static Stream<String> tradeProfileSetBudget() {
        return Stream.of("règle le budget commercial à 10 millions",
                "change le budget de départ du profil commercial à 5000000",
                "mon budget pour le commerce est de 2 millions de crédits");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(416)
    @MethodSource
    void tradeProfileSetMaxDistance(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxDistanceCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxDistance() {
        return Stream.of("règle la distance maximale du commerce à 1000 secondes-lumière",
                "change la distance max du profil commercial à 500",
                "fixe la distance maximale des stations pour le commerce à 2000 secondes-lumière");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(417)
    @MethodSource
    void tradeProfileSetMaxStops(String input) throws InterruptedException {
        assertRouted(input, TradeProfileSetMaxStopsCommand.ID);
    }

    static Stream<String> tradeProfileSetMaxStops() {
        return Stream.of("règle le nombre maximum d'arrêts commerciaux à 4",
                "change le max d'arrêts du profil commercial à 3",
                "limite la route commerciale à cinq arrêts");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(418)
    @MethodSource
    void tradeProfileTogglePermitSystems(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePermitSystemsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePermitSystems() {
        return Stream.of("autorise les systèmes à permis dans les routes commerciales",
                "bloque les systèmes à permis",
                "pas de systèmes à permis dans la recherche commerciale");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(419)
    @MethodSource
    void tradeProfileTogglePlanetaryPorts(String input) throws InterruptedException {
        assertRouted(input, TradeProfileTogglePlanetaryPortsCommand.ID);
    }

    static Stream<String> tradeProfileTogglePlanetaryPorts() {
        return Stream.of("autorise les ports planétaires",
                "bloque les ports planétaires dans la route commerciale",
                "pas de ports planétaires");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(420)
    @MethodSource
    void tradeProfileToggleProhibitedCargo(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleProhibitedCargoCommand.ID);
    }

    static Stream<String> tradeProfileToggleProhibitedCargo() {
        return Stream.of("autorise les marchandises illégales",
                "bloque la cargaison illégale dans les routes commerciales",
                "pas de marchandises interdites");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(421)
    @MethodSource
    void tradeProfileToggleStrongholds(String input) throws InterruptedException {
        assertRouted(input, TradeProfileToggleStrongholdsCommand.ID);
    }

    static Stream<String> tradeProfileToggleStrongholds() {
        return Stream.of("autorise les bastions",
                "bloque les systèmes bastions",
                "pas de bastions dans la route commerciale");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(422)
    @MethodSource
    void clearReminders(String input) throws InterruptedException {
        assertRouted(input, ClearRemindersCommand.ID);
    }

    static Stream<String> clearReminders() {
        return Stream.of("efface tous les rappels",
                "supprime mes rappels",
                "oublie les rappels");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(423)
    @MethodSource
    void setTimedReminder(String input) throws InterruptedException {
        assertRouted(input, SetTimedReminderCommand.ID);
    }

    static Stream<String> setTimedReminder() {
        return Stream.of("rappelle-moi dans 10 minutes de vérifier le porte-vaisseaux",
                "mets un minuteur de cinq minutes pour vendre la cargaison",
                "dans 15 minutes rappelle-moi de faire le plein");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(424)
    @MethodSource
    void deleteCodexEntry(String input) throws InterruptedException {
        assertRouted(input, DeleteCodexEntryCommand.ID);
    }

    static Stream<String> deleteCodexEntry() {
        return Stream.of("supprime cette entrée du Codex",
                "arrête de suivre cet organisme",
                "supprime cette entrée");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(425)
    @MethodSource
    void activateUiControl(String input) throws InterruptedException {
        assertRouted(input, ActivateUiControlCommand.ID);
    }

    static Stream<String> activateUiControl() {
        return Stream.of("active",
                "appuie sur sélectionner",
                "sélectionne cette option");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(426)
    @MethodSource
    void cycleNextPage(String input) throws InterruptedException {
        assertRouted(input, CycleNextPageCommand.ID);
    }

    static Stream<String> cycleNextPage() {
        return Stream.of("page suivante dans le panneau",
                "page d'onglet suivante",
                "passe à la page suivante de l'onglet");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(427)
    @MethodSource
    void cyclePreviousPage(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPageCommand.ID);
    }

    static Stream<String> cyclePreviousPage() {
        return Stream.of("page précédente dans le panneau",
                "page d'onglet précédente",
                "reviens à la page précédente de l'onglet");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(428)
    @MethodSource
    void cycleNextPanel(String input) throws InterruptedException {
        assertRouted(input, CycleNextPanelCommand.ID);
    }

    static Stream<String> cycleNextPanel() {
        return Stream.of("panneau suivant",
                "passe au panneau suivant",
                "groupe d'onglets suivant");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(429)
    @MethodSource
    void cyclePreviousPanel(String input) throws InterruptedException {
        assertRouted(input, CyclePreviousPanelCommand.ID);
    }

    static Stream<String> cyclePreviousPanel() {
        return Stream.of("panneau précédent",
                "reviens d'un panneau en arrière",
                "passe au panneau précédent");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(430)
    @MethodSource
    void displayRadarPanel(String input) throws InterruptedException {
        assertRouted(input, DisplayRadarPanelCommand.ID);
    }

    static Stream<String> displayRadarPanel() {
        return Stream.of("ouvre le radar",
                "affiche le panneau des capteurs",
                "panneau radar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(431)
    @MethodSource
    void showChatCommsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowChatCommsPanelCommand.ID);
    }

    static Stream<String> showChatCommsPanel() {
        return Stream.of("ouvre les comms",
                "affiche le panneau de discussion",
                "panneau des communications");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(432)
    @MethodSource
    void showContactsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowContactsPanelCommand.ID);
    }

    static Stream<String> showContactsPanel() {
        return Stream.of("montre les contacts",
                "ouvre le panneau des contacts",
                "contacts");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(433)
    @MethodSource
    void showCrewPanel(String input) throws InterruptedException {
        assertRouted(input, ShowCrewPanelCommand.ID);
    }

    static Stream<String> showCrewPanel() {
        return Stream.of("panneau de l'équipage",
                "ouvre le panneau d'équipage",
                "montre-moi l'équipage");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(434)
    @MethodSource
    void showEmailInboxPanel(String input) throws InterruptedException {
        assertRouted(input, ShowEmailInboxPanelCommand.ID);
    }

    static Stream<String> showEmailInboxPanel() {
        return Stream.of("ouvre ma boîte de réception",
                "montre mes messages",
                "vérifie le courrier");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(435)
    @MethodSource
    void showFireGroupsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowFireGroupsPanelCommand.ID);
    }

    static Stream<String> showFireGroupsPanel() {
        return Stream.of("ouvre le panneau des groupes de tir",
                "affiche les groupes de tir",
                "configuration des groupes de tir");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(436)
    @MethodSource
    void showHistoryPanel(String input) throws InterruptedException {
        assertRouted(input, ShowHistoryPanelCommand.ID);
    }

    static Stream<String> showHistoryPanel() {
        return Stream.of("ouvre l'historique des comms",
                "affiche le panneau d'historique",
                "panneau historique");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(437)
    @MethodSource
    void showInternalPanel(String input) throws InterruptedException {
        assertRouted(input, ShowInternalPanelCommand.ID);
    }

    static Stream<String> showInternalPanel() {
        return Stream.of("ouvre le panneau interne",
                "affiche le panneau de droite",
                "panneau interne");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(438)
    @MethodSource
    void showSocialPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSocialPanelCommand.ID);
    }

    static Stream<String> showSocialPanel() {
        return Stream.of("panneau social",
                "ouvre la liste d'amis",
                "affiche le panneau social");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(439)
    @MethodSource
    void showSquadronPanel(String input) throws InterruptedException {
        assertRouted(input, ShowSquadronPanelCommand.ID);
    }

    static Stream<String> showSquadronPanel() {
        return Stream.of("panneau d'escadron",
                "ouvre le panneau de l'escadron",
                "montre mon escadron");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(440)
    @MethodSource
    void showStationServicesPanel(String input) throws InterruptedException {
        assertRouted(input, ShowStationServicesPanelCommand.ID);
    }

    static Stream<String> showStationServicesPanel() {
        return Stream.of("ouvre les services de la station",
                "services de la station",
                "affiche le menu des services");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(441)
    @MethodSource
    void showStoragePanel(String input) throws InterruptedException {
        assertRouted(input, ShowStoragePanelCommand.ID);
    }

    static Stream<String> showStoragePanel() {
        return Stream.of("ouvre l'entrepôt",
                "montre les modules entreposés",
                "panneau de stockage");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(442)
    @MethodSource
    void showTransactionsPanel(String input) throws InterruptedException {
        assertRouted(input, ShowTransactionsPanelCommand.ID);
    }

    static Stream<String> showTransactionsPanel() {
        return Stream.of("panneau des transactions",
                "ouvre le panneau des transactions",
                "montre mes transactions");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(443)
    @MethodSource
    void showHudOverlay(String input) throws InterruptedException {
        assertRouted(input, ShowHudOverlayCommand.ID);
    }

    static Stream<String> showHudOverlay() {
        return Stream.of("affiche l'overlay",
                "active l'overlay",
                "fais apparaître l'overlay du HUD");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(445)
    @MethodSource
    void deployVehicleSrv(String input) throws InterruptedException {
        assertRouted(input, DeployVehicleSrvCommand.ID);
    }

    static Stream<String> deployVehicleSrv() {
        return Stream.of("déploie le VRS",
                "lance le buggy",
                "déploie le Scarab");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(446)
    @MethodSource
    void findFuelStation(String input) throws InterruptedException {
        assertRouted(input, FindFuelStationCommand.ID);
    }

    static Stream<String> findFuelStation() {
        return Stream.of("trouve une station pour faire le plein",
                "où est-ce que je peux me ravitailler en carburant",
                "j'ai besoin de carburant");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(447)
    @MethodSource
    void findEncodedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindEncodedMaterialTraderCommand.ID);
    }

    static Stream<String> findEncodedMaterialTrader() {
        return Stream.of("trouve un marchand de matériaux encodés",
                "le marchand de données le plus proche",
                "où puis-je échanger des matériaux encodés");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(448)
    @MethodSource
    void findManufacturedMaterialTrader(String input) throws InterruptedException {
        assertRouted(input, FindManufacturedMaterialTraderCommand.ID);
    }

    static Stream<String> findManufacturedMaterialTrader() {
        return Stream.of("trouve un marchand de matériaux manufacturés",
                "le marchand de manufacturés le plus proche",
                "où puis-je échanger des matériaux manufacturés");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(449)
    @MethodSource
    void findGuardianTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindGuardianTechnologyBrokerCommand.ID);
    }

    static Stream<String> findGuardianTechnologyBroker() {
        return Stream.of("trouve un courtier en technologie guardian",
                "le courtier en technologie guardian le plus proche",
                "où puis-je débloquer des modules guardian");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(450)
    @MethodSource
    void findHumanTechnologyBroker(String input) throws InterruptedException {
        assertRouted(input, FindHumanTechnologyBrokerCommand.ID);
    }

    static Stream<String> findHumanTechnologyBroker() {
        return Stream.of("trouve un courtier en technologie humaine",
                "le courtier en technologie humaine le plus proche",
                "où y a-t-il un courtier pour les modules humains");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(451)
    @MethodSource
    void findInterstellarFactor(String input) throws InterruptedException {
        assertRouted(input, FindInterstellarFactorCommand.ID);
    }

    static Stream<String> findInterstellarFactor() {
        return Stream.of("trouve les facteurs interstellaires",
                "où puis-je payer ma prime",
                "le facteur interstellaire le plus proche");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(452)
    @MethodSource
    void findVistaGenomics(String input) throws InterruptedException {
        assertRouted(input, FindVistaGenomicsCommand.ID);
    }

    static Stream<String> findVistaGenomics() {
        return Stream.of("trouve Vista Genomics",
                "où puis-je vendre mes données d'exobiologie",
                "le Vista Genomics le plus proche");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(453)
    @MethodSource
    void findCommodity(String input) throws InterruptedException {
        assertRouted(input, FindCommodityCommand.ID);
    }

    static Stream<String> findCommodity() {
        return Stream.of("où puis-je acheter de l'or",
                "trouve le tritium le moins cher",
                "où acheter du palladium à moins de 40 années-lumière");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(454)
    @MethodSource
    void findWhereToSellCommodity(String input) throws InterruptedException {
        assertRouted(input, SellCommodityCommand.ID);
    }

    static Stream<String> findWhereToSellCommodity() {
        return Stream.of("où puis-je vendre de l'or",
                "trouve le meilleur endroit pour vendre mon tritium",
                "trouve un acheteur pour le palladium à moins de 50 années-lumière");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(455)
    @MethodSource
    void findMissionCommodity(String input) throws InterruptedException {
        assertRouted(input, FindMissionCommodityCommand.ID);
    }

    static Stream<String> findMissionCommodity() {
        return Stream.of("trouve la cargaison de la mission",
                "où puis-je acheter ce dont ma mission a besoin",
                "trouve la marchandise pour la mission");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(456)
    @MethodSource
    void findShipyard(String input) throws InterruptedException {
        assertRouted(input, FindShipyardCommand.ID);
    }

    static Stream<String> findShipyard() {
        return Stream.of("trouve un chantier naval qui vend un Python",
                "quel chantier naval vend l'Anaconda",
                "trouve le chantier naval le plus proche avec un Krait Mk II");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(457)
    @MethodSource
    void findWhereToCollectRawMaterial(String input) throws InterruptedException {
        assertRouted(input, FindWhereToCollectRawMaterialCommand.ID);
    }

    static Stream<String> findWhereToCollectRawMaterial() {
        return Stream.of("où puis-je farmer du tellure",
                "trouve des arbres cérébraux avec du polonium",
                "où puis-je récolter de l'antimoine");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(458)
    @MethodSource
    void navigateToPlaceByName(String input) throws InterruptedException {
        assertRouted(input, NavigateToPlaceByNameCommand.ID);
    }

    static Stream<String> navigateToPlaceByName() {
        return Stream.of("emmène-moi à Shinrarta Dezhra",
                "trace une route vers la station Jameson Memorial",
                "cap sur Colonia");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(459)
    @MethodSource
    void findBountyHuntingGround(String input) throws InterruptedException {
        assertRouted(input, FindBountyHuntingGroundCommand.ID);
    }

    static Stream<String> findBountyHuntingGround() {
        return Stream.of("trouve un terrain de chasse aux primes",
                "trouve-moi un site d'extraction de ressources à moins de 50 années-lumière",
                "où puis-je chasser des primes");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(460)
    @MethodSource
    void findConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindConflictZoneCommand.ID);
    }

    static Stream<String> findConflictZone() {
        return Stream.of("trouve une zone de conflit",
                "trouve une guerre où combattre",
                "où est la zone de guerre la plus proche");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(461)
    @MethodSource
    void findPowerConflictZone(String input) throws InterruptedException {
        assertRouted(input, FindPowerConflictZoneCommand.ID);
    }

    static Stream<String> findPowerConflictZone() {
        return Stream.of("trouve une zone de conflit Powerplay",
                "où se bat ma puissance",
                "trouve une zone de guerre Powerplay à moins de 60 années-lumière");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(462)
    @MethodSource
    void findPirateMassacreMissions(String input) throws InterruptedException {
        assertRouted(input, FindPirateMassacreMissionsCommand.ID);
    }

    static Stream<String> findPirateMassacreMissions() {
        return Stream.of("trouve des missions de massacre de pirates",
                "où puis-je empiler des missions de massacre",
                "trouve des fournisseurs de missions de massacre à moins de 100 années-lumière");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(463)
    @MethodSource
    void navigateToPirateMissionProvider(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionProviderCommand.ID);
    }

    static Stream<String> navigateToPirateMissionProvider() {
        return Stream.of("navigue vers le fournisseur des missions pirates",
                "emmène-moi au système qui donne les missions",
                "trace une route vers là où je prends les missions de massacre");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(464)
    @MethodSource
    void navigateToPirateMissionTarget(String input) throws InterruptedException {
        assertRouted(input, NavigateToPirateMissionTargetCommand.ID);
    }

    static Stream<String> navigateToPirateMissionTarget() {
        return Stream.of("navigue vers la cible des missions pirates",
                "emmène-moi au système cible du massacre",
                "va à la cible de la mission pirate");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(465)
    @MethodSource
    void forgetHuntingGround(String input) throws InterruptedException {
        assertRouted(input, ForgetHuntingGroundCommand.ID);
    }

    static Stream<String> forgetHuntingGround() {
        return Stream.of("oublie ce terrain de chasse",
                "ne me recommande plus ce système pour la chasse",
                "oublie le terrain de chasse");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(466)
    @MethodSource
    void scanJournalsForHuntingGrounds(String input) throws InterruptedException {
        assertRouted(input, ScanJournalsForHuntingGroundsCommand.ID);
    }

    static Stream<String> scanJournalsForHuntingGrounds() {
        return Stream.of("analyse mes journaux pour trouver des terrains de chasse",
                "apprends les terrains de chasse depuis mes journaux",
                "lis mes anciens journaux pour les sites de ressources");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(467)
    @MethodSource
    void playMusic(String input) throws InterruptedException {
        assertRouted(input, PlayMusicCommand.ID);
    }

    static Stream<String> playMusic() {
        return Stream.of("mets de la musique",
                "reprends la musique",
                "lance un peu de musique");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(468)
    @MethodSource
    void pauseMusic(String input) throws InterruptedException {
        assertRouted(input, PauseMusicCommand.ID);
    }

    static Stream<String> pauseMusic() {
        return Stream.of("mets la musique en pause",
                "arrête la musique",
                "coupe la musique");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(469)
    @MethodSource
    void nextMusicTrack(String input) throws InterruptedException {
        assertRouted(input, NextMusicTrackCommand.ID);
    }

    static Stream<String> nextMusicTrack() {
        return Stream.of("piste suivante",
                "passe cette chanson",
                "chanson suivante s'il te plaît");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(470)
    @MethodSource
    void previousMusicTrack(String input) throws InterruptedException {
        assertRouted(input, PreviousMusicTrackCommand.ID);
    }

    static Stream<String> previousMusicTrack() {
        return Stream.of("piste précédente",
                "reviens à la chanson d'avant",
                "joue la chanson précédente");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(471)
    @MethodSource
    void restartMusicPlaylist(String input) throws InterruptedException {
        assertRouted(input, RestartMusicPlaylistCommand.ID);
    }

    static Stream<String> restartMusicPlaylist() {
        return Stream.of("redémarre la playlist",
                "reprends la musique depuis le début",
                "recommence la playlist");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(472)
    @MethodSource
    void shuffleMusic(String input) throws InterruptedException {
        assertRouted(input, ShuffleMusicCommand.ID);
    }

    static Stream<String> shuffleMusic() {
        return Stream.of("mélange la musique",
                "joue la musique au hasard",
                "joue la musique dans l'ordre");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(473)
    @MethodSource
    void playMusicTrackByName(String input) throws InterruptedException {
        assertRouted(input, PlayMusicTrackByNameCommand.ID);
    }

    static Stream<String> playMusicTrackByName() {
        return Stream.of("joue la chanson Rocket Man",
                "mets Bohemian Rhapsody",
                "joue le morceau Starlight");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(474)
    @MethodSource
    void toggleCargoScoopPickupAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleCargoScoopPickupAnnouncementsCommand.ID);
    }

    static Stream<String> toggleCargoScoopPickupAnnouncements() {
        return Stream.of("désactive les annonces du récupérateur de cargaison",
                "annonce ce que ramasse le récupérateur de cargaison",
                "arrête de me dire ce que le récupérateur ramasse");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(475)
    @MethodSource
    void toggleDiscoveryAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleDiscoveryAnnouncementsCommand.ID);
    }

    static Stream<String> toggleDiscoveryAnnouncements() {
        return Stream.of("désactive les annonces de découverte",
                "annonces de découverte activées",
                "arrête d'annoncer les découvertes");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(476)
    @MethodSource
    void toggleMiningAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleMiningAnnouncementsCommand.ID);
    }

    static Stream<String> toggleMiningAnnouncements() {
        return Stream.of("annonces de minage désactivées",
                "active les annonces de minage",
                "arrête les annonces de minage");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(477)
    @MethodSource
    void togglePlanetaryApproachAnnouncements(String input) throws InterruptedException {
        assertRouted(input, TogglePlanetaryApproachAnnouncementsCommand.ID);
    }

    static Stream<String> togglePlanetaryApproachAnnouncements() {
        return Stream.of("désactive les annonces d'approche planétaire",
                "briefing d'approche planétaire activé",
                "arrête les briefings d'approche des planètes");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(478)
    @MethodSource
    void toggleRadarAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRadarAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRadarAnnouncements() {
        return Stream.of("annonces radar désactivées",
                "active les annonces des contacts radar",
                "arrête d'annoncer les contacts radar");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(479)
    @MethodSource
    void toggleRadio(String input) throws InterruptedException {
        assertRouted(input, ToggleRadioCommand.ID);
    }

    static Stream<String> toggleRadio() {
        return Stream.of("éteins la radio",
                "radio allumée",
                "coupe le trafic radio");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(480)
    @MethodSource
    void toggleRouteAnnouncements(String input) throws InterruptedException {
        assertRouted(input, ToggleRouteAnnouncementsCommand.ID);
    }

    static Stream<String> toggleRouteAnnouncements() {
        return Stream.of("annonces d'itinéraire désactivées",
                "active les annonces d'itinéraire",
                "arrête d'annoncer les sauts");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(481)
    @MethodSource
    void queryCarriers(String input) throws InterruptedException {
        assertRouted(input, AnalyzeCarriersQuery.ID);
    }

    static Stream<String> queryCarriers() {
        return Stream.of("y a-t-il des porte-vaisseaux dans ce système",
                "combien de porte-vaisseaux y a-t-il ici",
                "liste les porte-vaisseaux du système");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(482)
    @MethodSource
    void queryConstructionSiteProgress(String input) throws InterruptedException {
        assertRouted(input, AnalyzeConstructionSiteQuery.ID);
    }

    static Stream<String> queryConstructionSiteProgress() {
        return Stream.of("où en est la construction",
                "de quoi le chantier a-t-il encore besoin",
                "progression du site de construction");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(483)
    @MethodSource
    void queryDistanceToBody(String input) throws InterruptedException {
        assertRouted(input, AnalyzeDistanceToStellarObjectQuery.ID);
    }

    static Stream<String> queryDistanceToBody() {
        return Stream.of("à quelle distance est la planète 3",
                "distance jusqu'à la station",
                "à quelle distance se trouve la lune A 2");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(484)
    @MethodSource
    void queryLocalOutfitting(String input) throws InterruptedException {
        assertRouted(input, AnalyzeLocalOutfittingQuery.ID);
    }

    static Stream<String> queryLocalOutfitting() {
        return Stream.of("quels modules vend cette station",
                "montre l'équipement disponible ici",
                "quelles améliorations de vaisseau sont disponibles");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(485)
    @MethodSource
    void queryMissionsAndRewards(String input) throws InterruptedException {
        assertRouted(input, AnalyzeMissionQuery.ID);
    }

    static Stream<String> queryMissionsAndRewards() {
        return Stream.of("quelles sont nos missions actives",
                "lis le journal des missions",
                "quelles missions avons-nous");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(486)
    @MethodSource
    void queryPirateMission(String input) throws InterruptedException {
        assertRouted(input, AnalyzePirateMissionQuery.ID);
    }

    static Stream<String> queryPirateMission() {
        return Stream.of("combien de victimes reste-t-il sur les missions de massacre",
                "progression des missions de massacre",
                "combien de pirates dois-je encore tuer");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(487)
    @MethodSource
    void queryPopulation(String input) throws InterruptedException {
        assertRouted(input, AnalyzePopulationQuery.ID);
    }

    static Stream<String> queryPopulation() {
        return Stream.of("quelle est la population ici",
                "combien de gens vivent dans ce système",
                "population de cette station");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(488)
    @MethodSource
    void querySelfDiagnostic(String input) throws InterruptedException {
        assertRouted(input, SelfDiagnosticQuery.ID);
    }

    static Stream<String> querySelfDiagnostic() {
        return Stream.of("lance un diagnostic",
                "est-ce que tu fonctionnes correctement",
                "vérifie ta connexion");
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
        return Stream.of("ouvre la page des matériaux dans FrameShift",
                "montre-moi le tableau de bord dans FrameShift",
                "passe FrameShift sur le chercheur de HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(601)
    @MethodSource
    void frameShiftFindHge(String input) throws InterruptedException {
        assertRouted(input, FrameShiftFindHgeCommand.ID);
    }

    static Stream<String> frameShiftFindHge() {
        return Stream.of("utilise FrameShift pour trouver des alliages de qualité militaire",
                "demande à FrameShift où trouver des isolants pharmaceutiques",
                "trouve des émissions de haute qualité pour des alliages de qualité militaire à moins de 80 années-lumière dans FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(602)
    @MethodSource
    void showFrameShiftShipBuilds(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftShipBuildsCommand.ID);
    }

    static Stream<String> showFrameShiftShipBuilds() {
        return Stream.of("montre mes builds de vaisseau",
                "quels builds ai-je enregistrés dans FrameShift",
                "liste mes builds FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(603)
    @MethodSource
    void getFrameShiftPartsForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftPartsForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftPartsForCurrentShip() {
        return Stream.of("trouve les pièces pour ce vaisseau",
                "quels modules manquent encore à ce vaisseau",
                "utilise FrameShift pour acheter les pièces de ce vaisseau");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(604)
    @MethodSource
    void getFrameShiftEngineeringForCurrentShip(String input) throws InterruptedException {
        assertRouted(input, GetFrameShiftEngineeringForCurrentShipCommand.ID);
    }

    static Stream<String> getFrameShiftEngineeringForCurrentShip() {
        return Stream.of("quelles améliorations d'ingénieur reste-t-il sur ce vaisseau",
                "utilise FrameShift pour faire l'ingénierie de ce vaisseau",
                "de quelle ingénierie ce vaisseau a-t-il encore besoin");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(605)
    @MethodSource
    void findFrameShiftEngineer(String input) throws InterruptedException {
        assertRouted(input, FindFrameShiftEngineerCommand.ID);
    }

    static Stream<String> findFrameShiftEngineer() {
        return Stream.of("qui peut améliorer mon réacteur FSD",
                "trouve un ingénieur pour mes propulseurs au grade cinq",
                "quels ingénieurs travaillent sur les distributeurs d'énergie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(606)
    @MethodSource
    void showFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftRoutesCommand.ID);
    }

    static Stream<String> showFrameShiftRoutes() {
        return Stream.of("montre mes itinéraires enregistrés",
                "quels itinéraires ai-je dans FrameShift",
                "liste les itinéraires FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(607)
    @MethodSource
    void showFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftHudCommand.ID);
    }

    static Stream<String> showFrameShiftHud() {
        return Stream.of("active le HUD tactique",
                "affiche le HUD de FrameShift",
                "utilise le HUD FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(608)
    @MethodSource
    void hideFrameShiftHud(String input) throws InterruptedException {
        assertRouted(input, HideFrameShiftHudCommand.ID);
    }

    static Stream<String> hideFrameShiftHud() {
        return Stream.of("désactive le HUD FrameShift",
                "cache le HUD tactique",
                "arrête d'utiliser le HUD de FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(609)
    @MethodSource
    void showFrameShiftPowerTargets(String input) throws InterruptedException {
        assertRouted(input, ShowFrameShiftPowerTargetsCommand.ID);
    }

    static Stream<String> showFrameShiftPowerTargets() {
        return Stream.of("montre mes cibles Powerplay",
                "quels systèmes ai-je enregistrés comme cibles de puissance",
                "liste mes cibles Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(610)
    @MethodSource
    void closeShipBuilds(String input) throws InterruptedException {
        assertRouted(input, CloseShipBuildsCommand.ID);
    }

    static Stream<String> closeShipBuilds() {
        return Stream.of("ferme la liste des builds",
                "j'en ai fini avec les builds",
                "ferme mes builds de vaisseau");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(611)
    @MethodSource
    void getPartsForFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, GetPartsForFrameShiftBuildCommand.ID);
    }

    static Stream<String> getPartsForFrameShiftBuild() {
        return Stream.of("trouve les pièces pour le build deux",
                "où puis-je acheter les modules du build 1",
                "fais les achats pour le build numéro trois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(612)
    @MethodSource
    void engineerFrameShiftBuild(String input) throws InterruptedException {
        assertRouted(input, EngineerFrameShiftBuildCommand.ID);
    }

    static Stream<String> engineerFrameShiftBuild() {
        return Stream.of("fais l'ingénierie du build deux",
                "quels ingénieurs me faut-il pour le build 1",
                "planifie l'ingénierie du build numéro trois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(613)
    @MethodSource
    void closeBuildPartsList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildPartsListCommand.ID);
    }

    static Stream<String> closeBuildPartsList() {
        return Stream.of("ferme la liste d'achats",
                "j'ai fini les achats",
                "efface la liste de courses");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(614)
    @MethodSource
    void closeBuildEngineeringList(String input) throws InterruptedException {
        assertRouted(input, CloseBuildEngineeringListCommand.ID);
    }

    static Stream<String> closeBuildEngineeringList() {
        return Stream.of("ferme le plan d'ingénierie",
                "j'ai fini l'ingénierie",
                "retire le plan d'ingénierie de l'overlay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(615)
    @MethodSource
    void findTraderForFrameShiftEngineering(String input) throws InterruptedException {
        assertRouted(input, FindTraderForFrameShiftEngineeringCommand.ID);
    }

    static Stream<String> findTraderForFrameShiftEngineering() {
        return Stream.of("trouve un marchand pour mes matériaux d'ingénierie",
                "où puis-je échanger les matériaux d'ingénierie",
                "emmène-moi chez un marchand de matériaux pour le plan d'ingénierie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(616)
    @MethodSource
    void closeEngineersList(String input) throws InterruptedException {
        assertRouted(input, CloseEngineersListCommand.ID);
    }

    static Stream<String> closeEngineersList() {
        return Stream.of("ferme la liste des ingénieurs",
                "j'en ai fini avec les ingénieurs",
                "cache les ingénieurs");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(617)
    @MethodSource
    void navigateToEngineer(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToEngineerCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToEngineer() {
        return Stream.of("emmène-moi à l'ingénieur deux",
                "trace une route vers l'ingénieur 1",
                "va à l'ingénieur numéro deux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(618)
    @MethodSource
    void nextListPage(String input) throws InterruptedException {
        assertRouted(input, NextListPageCommand.ID);
    }

    static Stream<String> nextListPage() {
        return Stream.of("page suivante",
                "montre-moi la page suivante de la liste",
                "fais défiler la liste vers le bas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(619)
    @MethodSource
    void previousListPage(String input) throws InterruptedException {
        assertRouted(input, PreviousListPageCommand.ID);
    }

    static Stream<String> previousListPage() {
        return Stream.of("page précédente",
                "page précédente de la liste",
                "fais défiler la liste vers le haut");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(620)
    @MethodSource
    void navigateToListNumber(String input) throws InterruptedException {
        assertRouted(input, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToListNumber() {
        return Stream.of("emmène-moi au numéro deux",
                "va au numéro 1",
                "trace une route vers le numéro deux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(621)
    @MethodSource
    void closeHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, CloseHgeCandidatesCommand.ID);
    }

    static Stream<String> closeHgeCandidates() {
        return Stream.of("ferme la liste des candidats",
                "j'en ai fini avec les candidats",
                "cache la liste des HGE");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(622)
    @MethodSource
    void navigateToHgeCandidate(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToHgeCandidateCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToHgeCandidate() {
        return Stream.of("emmène-moi au candidat deux",
                "trace une route vers le candidat HGE 3",
                "va au candidat numéro un");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(623)
    @MethodSource
    void showHgeCandidates(String input) throws InterruptedException {
        assertRouted(input, ShowHgeCandidatesCommand.ID);
    }

    static Stream<String> showHgeCandidates() {
        return Stream.of("réaffiche les candidats HGE",
                "montre la liste des candidats",
                "ramène les résultats de FrameShift");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(624)
    @MethodSource
    void closePowerTargetsList(String input) throws InterruptedException {
        assertRouted(input, ClosePowerTargetsListCommand.ID);
    }

    static Stream<String> closePowerTargetsList() {
        return Stream.of("ferme la liste des cibles de puissance",
                "j'en ai fini avec les cibles de puissance",
                "cache les cibles Powerplay");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(625)
    @MethodSource
    void navigateToPowerTarget(String input) throws InterruptedException {
        assertRoutedToAnyOf(input, NavigateToPowerTargetCommand.ID, NavigateToListNumberCommand.ID);
    }

    static Stream<String> navigateToPowerTarget() {
        return Stream.of("emmène-moi à la cible de puissance deux",
                "trace une route vers la cible Powerplay 1",
                "va à la cible de puissance numéro trois");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(626)
    @MethodSource
    void closeFrameShiftRoutes(String input) throws InterruptedException {
        assertRouted(input, CloseFrameShiftRoutesCommand.ID);
    }

    static Stream<String> closeFrameShiftRoutes() {
        return Stream.of("ferme la liste des itinéraires",
                "j'en ai fini avec les itinéraires",
                "cache la liste des itinéraires");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(627)
    @MethodSource
    void useFrameShiftRoute(String input) throws InterruptedException {
        assertRouted(input, UseFrameShiftRouteCommand.ID);
    }

    static Stream<String> useFrameShiftRoute() {
        return Stream.of("utilise l'itinéraire deux",
                "suis l'itinéraire 1",
                "charge l'itinéraire numéro deux");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(628)
    @MethodSource
    void closeLocationBookmarks(String input) throws InterruptedException {
        assertRouted(input, CloseLocationBookmarksCommand.ID);
    }

    static Stream<String> closeLocationBookmarks() {
        return Stream.of("ferme les favoris",
                "j'en ai fini avec les favoris",
                "cache la liste des favoris");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(629)
    @MethodSource
    void navigateToFrameShiftDestination(String input) throws InterruptedException {
        assertRouted(input, NavigateToFrameShiftDestinationCommand.ID);
    }

    static Stream<String> navigateToFrameShiftDestination() {
        return Stream.of("emmène-moi là-bas",
                "trace une route vers ce marché",
                "conduis-moi là-bas");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(630)
    @MethodSource
    void dismissConstructionSite(String input) throws InterruptedException {
        assertRouted(input, DismissConstructionSiteCommand.ID);
    }

    static Stream<String> dismissConstructionSite() {
        return Stream.of("on en a fini avec le site de construction",
                "arrête de suivre le site de construction",
                "oublie le chantier");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(631)
    @MethodSource
    void findConstructionSiteCommodity(String input) throws InterruptedException {
        assertRouted(input, FindConstructionCommodityCommand.ID);
    }

    static Stream<String> findConstructionSiteCommodity() {
        return Stream.of("trouve la cargaison pour le site de construction",
                "où puis-je acheter ce dont le site de construction a encore besoin",
                "trouve les marchandises pour la colonisation");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(632)
    @MethodSource
    void navigateToConstructionSite(String input) throws InterruptedException {
        assertRouted(input, NavigateToConstructionSiteCommand.ID);
    }

    static Stream<String> navigateToConstructionSite() {
        return Stream.of("ramène-moi au site de construction",
                "trace un cap vers le dépôt de colonisation",
                "retourne au chantier");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(633)
    @MethodSource
    void flagExoMasterySystemHarvested(String input) throws InterruptedException {
        assertRouted(input, FlagExoMasterySystemHarvestedCommand.ID);
    }

    static Stream<String> flagExoMasterySystemHarvested() {
        return Stream.of("on a déjà échantillonné tout ce système",
                "marque ce système comme déjà récolté",
                "ce système est terminé pour l'exobiologie");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(634)
    @MethodSource
    void setCurrentBodyExobiologySurveyComplete(String input) throws InterruptedException {
        assertRouted(input, SetCurrentBodyExobiologySurveyCompleteCommand.ID);
    }

    static Stream<String> setCurrentBodyExobiologySurveyComplete() {
        return Stream.of("on a déjà échantillonné cette planète",
                "marque les scans biologiques d'ici comme déjà faits",
                "l'exobiologie sur ce corps est déjà terminée");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(635)
    @MethodSource
    void navigateToExoMasterySite(String input) throws InterruptedException {
        assertRouted(input, NavigateToExoMasterySiteCommand.ID);
    }

    static Stream<String> navigateToExoMasterySite() {
        return Stream.of("emmène-moi au prochain site d'exobiologie",
                "trace un cap vers le système d'exobiologie le plus riche",
                "prochain site de maîtrise exo");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(636)
    @MethodSource
    void plotRefuelStop(String input) throws InterruptedException {
        assertRouted(input, PlotRefuelStopCommand.ID);
    }

    static Stream<String> plotRefuelStop() {
        return Stream.of("trace l'arrêt de ravitaillement",
                "emmène-moi à l'arrêt carburant",
                "va faire le plein à la station que tu as trouvée");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(637)
    @MethodSource
    void replotRoute(String input) throws InterruptedException {
        assertRouted(input, ReplotRouteCommand.ID);
    }

    static Stream<String> replotRoute() {
        return Stream.of("recalcule l'itinéraire",
                "continue vers ma destination",
                "reprends l'itinéraire après le ravitaillement");
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @Order(638)
    @MethodSource
    void moveHudOverlayToScreenSection(String input) throws InterruptedException {
        assertRouted(input, MoveHudOverlayToScreenSectionCommand.ID);
    }

    static Stream<String> moveHudOverlayToScreenSection() {
        return Stream.of("déplace l'overlay en haut",
                "mets l'overlay dans le coin inférieur gauche",
                "déplace le HUD à l'est");
    }

    @Test
    @Order(639)
    void navigateToListNumberCarriesTheNumber() throws Exception {
        List<String> tools = harness.routeWithActionVisible("emmène-moi au numéro trois", NavigateToListNumberCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("utilise l'itinéraire deux", UseFrameShiftRouteCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("ouvre la page des matériaux dans FrameShift", FrameShiftOpenPageCommand.ID);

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
        List<String> tools = harness.routeWithActionVisible("déplace l'overlay en haut", MoveHudOverlayToScreenSectionCommand.ID);

        assertAll(
                () -> assertTrue(tools.contains(MoveHudOverlayToScreenSectionCommand.ID),
                        () -> "Dispatched " + tools + " instead of " + MoveHudOverlayToScreenSectionCommand.ID),
                () -> assertEquals("north",
                        harness.lastArgument(MoveHudOverlayToScreenSectionCommand.ID, "direction").orElse("<missing>"),
                        "The compass direction was not passed to move_hud_overlay_to_screen_section.direction")
        );
    }
}
