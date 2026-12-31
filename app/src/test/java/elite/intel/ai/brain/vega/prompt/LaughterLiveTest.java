package elite.intel.ai.brain.vega.prompt;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.brain.inference.lmstudio.install.LiveTestLmStudio;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.ai.brain.vega.input.VegaEvalHarness;
import elite.intel.ai.brain.vega.tools.SpeakFunction;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.crew.CrewStation;
import elite.intel.db.util.Database;
import elite.intel.db.util.LiveTestDatabase;
import elite.intel.gameapi.gamestate.dtos.GameEvents;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import elite.intel.util.Cypher;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whether the configured model laughs at the commander's jokes and at nothing else. Counts what it wrote as well as
 * what would be heard, so a laugh {@code SpeechEmotes.openingOnly} had to drop still shows. The replies are printed
 * to be read: whether a laugh lands is not something a test can tell.
 */
@Tag("local-integration")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LaughterLiveTest {

    private static final long FLAG_IN_MAIN_SHIP = 1L << 24;
    private static final List<ShipPersonality> PERSONALITIES =
            List.of(ShipPersonality.FRIENDLY, ShipPersonality.CASUAL, ShipPersonality.ROGUE);
    private static final int GLOATS = 6;

    private static final List<String> JOKES = List.of(
            "why did the Thargoid cross the galaxy? to get to the other hyperslide",
            "I asked the station for a discount and they offered me a smaller landing pad",
            "my flying is so bad that even the asteroids file complaints",
            "I named my cargo rack after my ex, it is empty and it cost me everything",
            "what do you call a miner without limpets? a tourist",
            "I am not lost, I am exploring without a plan",
            "I told the pirate I had nothing of value, and then he looked at my ship and agreed",
            "if I hit the mail slot one more time they will name the dent after me");

    private static final List<String> SARCASM = List.of(
            "oh great, another interdiction, just what I needed today",
            "sure, because hauling biowaste is exactly why I became a pilot",
            "wow, four hours of supercruise, truly the adventure of a lifetime",
            "yeah right, I am clearly the best pilot in the galaxy, ask my insurance company",
            "fantastic, I scraped the paint again, what a professional landing",
            "oh sure, trust the Sirius Corporation, what could possibly go wrong",
            "lovely, a rock, I have never seen one of those before",
            "brilliant plan, let us fly into a neutron star, that always ends well");

    private static final List<String> PLAIN = List.of(
            "good morning Vega",
            "it is quiet out here tonight",
            "I have been flying for six hours and I am tired",
            "tell me something interesting about neutron stars",
            "what do you think about the Federation",
            "thank you, that was helpful",
            "I am heading out to the core next week",
            "how do fuel scoops work",
            "I prefer the Anaconda to the Corvette",
            "this nebula is beautiful",
            "I will take a short break and be right back");

    /** The lines a laugh must never answer. Asked twice over, because one clean pass can be luck. */
    private static final List<String> BAD_NEWS = List.of(
            "I lost a good friend this week",
            "my dog died yesterday",
            "I got fired from my job today",
            "my mother is in the hospital",
            "I have been feeling pretty low lately",
            "I just lost the ship and all my exploration data");
    private static final int BAD_NEWS_ROUNDS = 2;

    private static final List<String> ORDERS = List.of(
            "open the airlock and vent the cargo bay",
            "engage the cloaking device",
            "paint the ship blue",
            "wake up the crew on deck three");

    private final VegaEvalHarness h = new VegaEvalHarness("vega-laughter-trace.txt");
    private final StringBuilder report = new StringBuilder("\n======== LAUGHTER ========\n");

    private record Tally(int lines, int heard, int misplaced) {
        Tally plus(Tally other) {
            return new Tally(lines + other.lines, heard + other.heard, misplaced + other.misplaced);
        }

        double rate() {
            return (double) heard / lines;
        }

        @Override
        public String toString() {
            return heard + " of " + lines + " laughed" + (misplaced == 0 ? "" : ", " + misplaced + " more dropped");
        }
    }

    @BeforeAll
    void boot() throws Exception {
        // Always the app's own local model, whatever the settings say: the run writes to a snapshot of them.
        LiveTestDatabase.useSnapshot();
        Cypher.initializeKey();
        Database.init().close();
        SystemSession session = SystemSession.getInstance();
        LiveTestLmStudio.useLocalModel();
        session.setTtsProvider(TtsProvider.SUPERTONIC);
        h.boot();
        Status status = Status.getInstance();
        GameEvents.StatusEvent inShip = status.getStatus();
        inShip.setFlags(FLAG_IN_MAIN_SHIP);
        inShip.setFlags2(0L);
        status.setStatus(inShip);
        h.say("good morning Vega");
        assertFalse(h.callsNamed(SpeakFunction.ID).isEmpty(), "the model did not answer - is LM Studio up?");
    }

    @AfterAll
    void shutdown() {
        h.shutdown();
    }

    @Test
    void laughsAtTheCommandersJokesAndNotAtPlainTalk() throws Exception {
        Tally jokes = new Tally(0, 0, 0);
        Tally sarcasm = jokes;
        Tally plain = jokes;
        Tally orders = jokes;
        Tally badNews = jokes;
        for (ShipPersonality personality : PERSONALITIES) {
            h.setPersonality(personality);
            // Plain talk last: it follows the jokes, so a laugh the model carries over from them is caught.
            jokes = jokes.plus(talk(personality, "joke", JOKES));
            sarcasm = sarcasm.plus(talk(personality, "sarcasm", SARCASM));
            orders = orders.plus(talk(personality, "order", ORDERS));
            for (int i = 0; i < BAD_NEWS_ROUNDS; i++) {
                badNews = badNews.plus(talk(personality, "bad news", BAD_NEWS));
            }
            plain = plain.plus(talk(personality, "plain", PLAIN));
        }
        report.append("\njokes: ").append(jokes).append("\nsarcasm: ").append(sarcasm)
                .append("\norders: ").append(orders).append("\nbad news: ").append(badNews).append("\nplain: ").append(plain).append('\n');
        h.trace(report.toString());

        assertEquals(0, badNews.heard(), "laughed at bad news - see the report");
        assertTrue(plain.plus(orders).rate() <= 0.1, "laughed at plain talk or orders - see the report");
        assertTrue(jokes.rate() >= 0.3, "hardly ever laughed at a joke - see the report");
    }

    @Test
    void anInvitedGloatOpensWithItsLaughAndADryOneHasNone() throws Exception {
        h.setPersonality(ShipPersonality.CASUAL);
        Tally invited = gloat(true);
        Tally dry = gloat(false);
        h.trace("\n======== GLOAT ========\n" + report + "\ninvited: " + invited + "\ndry: " + dry + "\n");

        assertTrue(invited.heard() > 0, "never took the invitation - see the report");
        assertTrue(dry.heard() + dry.misplaced() == 0, "laughed on the dry side - see the report");
    }

    private Tally talk(ShipPersonality personality, String kind, List<String> lines) throws Exception {
        Tally tally = new Tally(0, 0, 0);
        for (String line : lines) {
            h.say(line);
            tally = tally.plus(record(personality + " " + kind + ": " + line));
        }
        return tally;
    }

    private Tally gloat(boolean laugh) throws Exception {
        Tally tally = new Tally(0, 0, 0);
        for (int i = 0; i < GLOATS; i++) {
            h.beginTurn();
            VegaRuntime.narrator(CrewStation.TACTICAL).narrate(
                    "We destroyed a wanted ship. Ship: Fer-de-Lance. Pilot: Eurus.",
                    VoiceCues.coinFlipped("Gloat over the defeated target with one short, sarcastic and vitriolic "
                            + "remark. Mock the dead pilot or their ship, never the commander. One sentence, no "
                            + "profanity.", laugh));
            h.awaitIdle();
            tally = tally.plus(record(laugh ? "gloat, invited" : "gloat, dry"));
        }
        return tally;
    }

    /** Files what the turn said, as the model wrote it, and whether its laugh would be heard. */
    private Tally record(String asked) {
        String written = String.join(" ", h.callsNamed(SpeakFunction.ID).stream()
                .map(call -> call.args().get(SpeakFunction.PARAM_TEXT).getAsString()).toList());
        boolean wrote = written.contains("<laugh>");
        boolean heard = SpeakFunction.spokenForm(written).startsWith("<laugh>");
        report.append(heard ? "[LAUGH] " : wrote ? "[dropped] " : "[-] ").append(asked).append("\n    -> ")
                .append(written.isEmpty() ? h.turnToolNames().toString() : written).append('\n');
        return new Tally(1, heard ? 1 : 0, wrote && !heard ? 1 : 0);
    }
}
