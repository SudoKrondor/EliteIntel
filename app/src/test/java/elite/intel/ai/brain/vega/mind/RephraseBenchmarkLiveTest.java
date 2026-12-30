package elite.intel.ai.brain.vega.mind;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.brain.inference.lmstudio.install.LiveTestLmStudio;
import elite.intel.ai.brain.inference.lmstudio.LmStudioDefaults;
import elite.intel.ai.brain.vega.llm.LlmGateway;
import elite.intel.ai.brain.vega.llm.VegaLlmGatewayFactory;
import elite.intel.ai.brain.vega.model.llm.LlmRequest;
import elite.intel.ai.brain.vega.prompt.ComposedPrompt;
import elite.intel.ai.brain.vega.prompt.PromptComposer;
import elite.intel.ai.brain.vega.tools.SpeakFunction;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.util.Database;
import elite.intel.db.util.LiveTestDatabase;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;
import elite.intel.util.Cypher;
import elite.intel.util.StringUtls;
import elite.intel.util.TTSFriendlyNumberConverter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static elite.intel.util.StringUtls.localizedEvent;
import static elite.intel.util.StringUtls.localizedEventPlural;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * How well the app's own local model rewords announcements: real localized lines, with English names in them where the
 * game client has no translation, in several languages and every personality. Writes each wording to
 * {@value #REPORT} to be read, because whether a sentence still means the same is not something a test can tell.
 * <p>
 * Always on LM Studio, whatever the settings say: a run is hundreds of requests, and a cloud key would pay for them.
 */
@Tag("local-integration")
class RephraseBenchmarkLiveTest {

    private static final String REPORT = "build/reports/rephrase-benchmark.tsv";
    private static final List<Language> LANGUAGES = List.of(Language.EN, Language.IT, Language.DE, Language.UK,
            Language.PL);
    private static final int PERSONALITIES_PER_LINE = 2;
    private static final int REPEATS = 8;
    private static final int PARALLEL = 4;

    /** An announcement and the names in it that must come back letter for letter. */
    private record Line(String text, List<String> names) {
        static Line of(String text, String... names) {
            return new Line(text, List.of(names));
        }
    }

    private record Asked(Language language, ShipPersonality personality, Line line, RewordingCheck check,
                         ComposedPrompt prompt) {
    }

    /** @param problem why the app would say the line as written instead, or empty when it would speak the wording */
    private record Answer(Asked asked, String wording, String problem, long millis) {
        String row() {
            return String.join("\t", asked.language().name(), asked.personality().name(),
                    problem, millis + "",
                    asked.line().text(), wording.replaceAll("\\s+", " "));
        }
    }

    @BeforeAll
    static void serveTheAppsModel() throws Exception {
        LiveTestDatabase.useSnapshot(); // the run's writes go to a copy, never the developer's own database
        Cypher.initializeKey();
        Database.init().close();
        SystemSession session = SystemSession.getInstance();
        session.setUseLocalCommandLlm(true);
        session.setLmStudioSettings(LmStudioDefaults.ADDRESS, LmStudioDefaults.MODEL);
        LiveTestLmStudio.ensureServingSavedModel();
    }

    /** The point of the option: the same announcement, by the same speaker, does not come out the same every time. */
    @Test
    void theSameLineIsWordedDifferentlyEachTime() throws Exception {
        SystemSession session = SystemSession.getInstance();
        session.setLanguage(Language.EN);
        for (Line line : List.of(lines().get(0), lines().get(2), lines().get(6))) {
            RewordingCheck check = new RewordingCheck(line.text(), line.names(), Language.EN);
            List<Asked> asked = new ArrayList<>();
            for (int i = 0; i < REPEATS; i++) {
                asked.add(new Asked(Language.EN, session.getAIPersonality(), line, check,
                        new PromptComposer().composeRephrase(check.lineForModel())));
            }
            List<String> wordings = ask(asked).stream().map(Answer::wording).distinct().toList();
            System.out.println("VARIETY: " + wordings.size() + " of " + REPEATS + " " + wordings);
            assertTrue(wordings.size() > REPEATS / 2, "the same line came back the same: " + wordings);
        }
    }

    @Test
    void mostRewordingsAreGoodEnoughToSpeak() throws Exception {
        List<Answer> answers = ask(prompts(SystemSession.getInstance()));

        Files.createDirectories(Path.of(REPORT).getParent());
        Files.write(Path.of(REPORT), answers.stream().map(Answer::row).toList());
        long[] millis = answers.stream().mapToLong(Answer::millis).sorted().toArray();
        long kept = answers.stream().filter(answer -> answer.problem().isEmpty()).count();
        System.out.printf("REWORDING: %d lines, %d accepted, median %d ms, p95 %d ms (%d at a time)%n",
                answers.size(), kept, millis[millis.length / 2], millis[millis.length * 95 / 100], PARALLEL);
        assertTrue(kept >= answers.size() * 0.9, "accepted " + kept + " of " + answers.size());
    }

    /** Composed up front, one after another: the language and the personality are the session's, not the request's. */
    private static List<Asked> prompts(SystemSession session) {
        ShipManager ships = ShipManager.getInstance();
        ShipDao.Ship ship = ships.getShip();
        ShipPersonality[] personalities = ShipPersonality.values();
        List<Asked> asked = new ArrayList<>();
        int turn = 0;
        for (Language language : LANGUAGES) {
            session.setLanguage(language);
            for (Line line : lines()) {
                for (int i = 0; i < PERSONALITIES_PER_LINE; i++) {
                    ShipPersonality personality = personalities[turn++ % personalities.length];
                    ship.setPersonality(personality.name());
                    ships.saveShip(ship);
                    RewordingCheck check = new RewordingCheck(line.text(), line.names(), language);
                    asked.add(new Asked(language, session.getAIPersonality(), line, check,
                            new PromptComposer().composeRephrase(check.lineForModel())));
                }
            }
        }
        return asked;
    }

    private static List<Line> lines() {
        return List.of(
                Line.of(localizedEvent("event.touchdown")),
                Line.of(localizedEvent("event.route.set")),
                Line.of(localizedEvent("event.pirate.alert")),
                Line.of(localizedEvent("event.carrier.departingThreeMinutes")),
                Line.of(localizedEvent("event.carrier.jumpCooldownComplete")),
                Line.of(localizedEvent("event.target.contact", localizedEvent("event.target.legalTarget")) + " Dangerous, "
                        + localizedEvent("event.target.bounty", TTSFriendlyNumberConverter.formatBountyForSpeech(287450))
                        + ". " + localizedEvent("event.target.shieldsOffline") + " " + localizedEvent("event.target.hull", "42")),
                Line.of(localizedEvent("event.bounty.killConfirmed") + " " + localizedEvent("event.bounty.claimed",
                        TTSFriendlyNumberConverter.formatCreditsForSpeech(1_284_300))),
                Line.of(localizedEvent("event.crime.bountyIssued.noVictim", "Hutton Orbital Truckers",
                        TTSFriendlyNumberConverter.formatCreditsForSpeech(5000), localizedEvent("event.crime.unspecified")),
                        "Hutton Orbital Truckers"),
                Line.of(localizedEvent("event.status.legalStatus", localizedEvent("event.target.legal.wanted"))),
                Line.of(localizedEvent("event.scan.newTerraformable", "Col 285 Sector AB-C d12-3 A 4"),
                        "Col 285 Sector AB-C d12-3 A 4"),
                Line.of(localizedEvent("event.scan.newSystem")),
                Line.of(localizedEventPlural(3, "event.fss.body.bioSignals")),
                Line.of(localizedEvent("event.organic.sampleLogged", "Stratum"), "Stratum"),
                Line.of(localizedEvent("event.mining.prospectorDetected", 32, "Low Temperature Diamonds")),
                Line.of(localizedEvent("event.mining.motherlodeDetected", "Void Opal")),
                Line.of(localizedEvent("event.market.sold.units", TTSFriendlyNumberConverter.formatCountForSpeech(1320),
                        "Agronomic Treatment", TTSFriendlyNumberConverter.formatCreditsForSpeech(45_132_120))),
                Line.of(localizedEvent("event.market.trade.head", "Diaguandri", "Ray Gateway", "Gold", "LHS 3447", "Worlidge Terminal"),
                        "Diaguandri", "Ray Gateway", "LHS 3447", "Worlidge Terminal"),
                Line.of(localizedEvent("event.hge.materials", "Imperial Shielding, Core Dynamics Composites")),
                Line.of(localizedEvent("event.material.collected", 3, "Shield Emitters")),
                Line.of(localizedEvent("event.distance.shipProximity", 1850)),
                Line.of(localizedEvent("event.construction.marketBoughtOut", "Jameson Memorial"), "Jameson Memorial"),
                Line.of(localizedEvent("event.wingInvite", "RayRay"), "RayRay"),
                Line.of(localizedEvent("event.friends.offline.single", "Bishop Alpha"), "Bishop Alpha"),
                Line.of(localizedEvent("event.crew.cargoAtRisk", TTSFriendlyNumberConverter.formatCountForSpeech(14))),
                Line.of(StringUtls.shipIntroduction("Iron Duchess"), "Iron Duchess"));
    }

    private static List<Answer> ask(List<Asked> asked) throws Exception {
        List<LlmGateway> gateways = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(PARALLEL)) {
            for (int i = 0; i < PARALLEL; i++) gateways.add(VegaLlmGatewayFactory.create());
            List<Future<Answer>> pending = new ArrayList<>();
            for (int i = 0; i < asked.size(); i++) {
                Asked one = asked.get(i);
                LlmGateway gateway = gateways.get(i % PARALLEL);
                // One gateway runs one request at a time, so a slot's lock keeps its queue out of the timing.
                pending.add(pool.submit(() -> {
                    synchronized (gateway) {
                        long started = System.nanoTime();
                        String reply = gateway.completePlainText(new LlmRequest(UUID.randomUUID().toString(),
                                one.prompt().messages(), one.prompt().tools(), one.prompt().profile())).join();
                        String wording = SpeakFunction.spokenForm(reply);
                        return new Answer(one, wording, one.check().problemWith(wording).orElse(""), (System.nanoTime() - started) / 1_000_000);
                    }
                }));
            }
            List<Answer> answers = new ArrayList<>();
            for (Future<Answer> future : pending) answers.add(future.get());
            return answers;
        } finally {
            for (LlmGateway gateway : gateways) gateway.close();
        }
    }
}
