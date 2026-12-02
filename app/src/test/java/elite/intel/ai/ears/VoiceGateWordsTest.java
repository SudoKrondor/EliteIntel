package elite.intel.ai.ears;

import elite.intel.ai.brain.actions.handlers.commands.builtin.SleepCommand;
import elite.intel.ai.brain.i18n.AiActionAliasProvider;
import elite.intel.ai.brain.i18n.de.GermanAiActionAliases;
import elite.intel.ai.brain.i18n.en.EnglishAiActionAliases;
import elite.intel.ai.brain.i18n.es.SpanishAiActionAliases;
import elite.intel.ai.brain.i18n.fr.FrenchAiActionAliases;
import elite.intel.ai.brain.i18n.it.ItalianAiActionAliases;
import elite.intel.ai.brain.i18n.pt.PortugueseAiActionAliases;
import elite.intel.ai.brain.i18n.ptbz.BrazilianPortugueseAiActionAliases;
import elite.intel.ai.brain.i18n.ru.RussianAiActionAliases;
import elite.intel.ai.brain.i18n.uk.UkrainianAiActionAliases;
import elite.intel.i18n.Language;
import elite.intel.session.Status;
import elite.intel.session.SystemSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The commander's own wake, sleep and bypass words: each replaces the built-in phrases of its role, and an empty one
 * leaves them in force, so the sleep gate always has a way open.
 */
class VoiceGateWordsTest {

    private static final VoiceGateWords BUILT_IN = new VoiceGateWords("", "", "");

    @AfterEach
    void restoreBuiltIns() {
        SystemSession.getInstance().setStoredVoiceGateWords(BUILT_IN);
        SystemSession.getInstance().setLanguage(Language.EN);
    }

    @Test
    void wordsAreStoredTidiedAndReadBack() {
        SystemSession.getInstance().setStoredVoiceGateWords(new VoiceGateWords("  Computer! ", "lights   out", ""));

        VoiceGateWords words = VoiceGateWords.current();

        assertEquals("Computer", words.wake());
        assertEquals("lights out", words.sleep());
        assertFalse(words.hasCustomBypass());
    }

    @Test
    void theSpokenWordMatchesWhateverParakeetPunctuatedOrCapitalised() {
        VoiceGateWords words = new VoiceGateWords("computer", "lights out", "");

        assertTrue(words.isCustomWake("Computer."));
        assertTrue(words.isCustomSleep("Lights, out!"));
        assertFalse(words.isCustomWake("computer open the galaxy map"));
        assertFalse(words.isCustomSleep("lights"));
    }

    @Test
    void anEmptyWordMatchesNothing() {
        assertFalse(BUILT_IN.isCustomWake(""));
        assertFalse(BUILT_IN.isCustomWake("wake up"));
        assertFalse(BUILT_IN.isCustomSleep("go to sleep"));
    }

    @Test
    void emptyWordsShowTheBuiltInsOfTheAppLanguage() {
        SystemSession.getInstance().setLanguage(Language.DE);

        assertEquals("wach auf", BUILT_IN.effectiveWake());
        assertEquals("geh schlafen", BUILT_IN.effectiveSleep());
        assertEquals("hör zu", BUILT_IN.effectiveBypass());
    }

    @Test
    void builtInWordsKeepTheBuiltInGate() {
        WakeBypass bypass = WakeBypass.forWords(BUILT_IN);

        assertTrue(bypass.isPureWakePhrase("wake up"));
        assertEquals("open galaxy map", bypass.strippedOrder("listen open galaxy map"));
    }

    @Test
    void aCustomWakeWordReplacesTheBuiltInOnes() {
        WakeBypass bypass = WakeBypass.forWords(new VoiceGateWords("computer", "", ""));

        assertTrue(bypass.isPureWakePhrase("computer"));
        assertFalse(bypass.isPureWakePhrase("wake up"));
        assertEquals("open galaxy map", bypass.strippedOrder("listen open galaxy map"));
    }

    @Test
    void aCustomBypassWordReplacesListenButVegasNameStillWorks() {
        WakeBypass bypass = WakeBypass.forWords(new VoiceGateWords("", "", "attention"));

        assertEquals("open galaxy map", bypass.strippedOrder("attention open galaxy map"));
        assertNull(bypass.strippedOrder("listen open galaxy map"));
        assertEquals("open galaxy map", bypass.strippedOrder("Vega open galaxy map"));
    }

    @Test
    void theModelsSleepToolIsWithheldWhileACustomSleepWordReplacesIt() {
        Status status = Status.getInstance();
        SleepCommand sleep = new SleepCommand();
        assertTrue(sleep.isVisibleForLLM(status));

        SystemSession.getInstance().setStoredVoiceGateWords(new VoiceGateWords("", "lights out", ""));

        assertFalse(sleep.isVisibleForLLM(status));
    }

    static Stream<AiActionAliasProvider> languages() {
        return Stream.of(new EnglishAiActionAliases(), new GermanAiActionAliases(), new SpanishAiActionAliases(),
                new FrenchAiActionAliases(), new ItalianAiActionAliases(), new PortugueseAiActionAliases(),
                new BrazilianPortugueseAiActionAliases(), new RussianAiActionAliases(), new UkrainianAiActionAliases());
    }

    /**
     * The words a field shows must be ones that work: saving a field unchanged keeps the built-in set, and the
     * suggested word has to be in it.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("languages")
    void theSuggestedWordsAreBuiltInPhrases(AiActionAliasProvider language) {
        assertTrue(language.wakeBypassPhrases().contains(language.defaultWakeWord()));
        assertTrue(language.listenBypassPrefixes().contains(language.defaultBypassWord()));
        assertFalse(language.defaultSleepWord().isBlank());
    }
}
