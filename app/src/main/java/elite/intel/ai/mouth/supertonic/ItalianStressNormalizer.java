package elite.intel.ai.mouth.supertonic;

import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import elite.intel.util.AppPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adds Italian syllable boundaries to the private text sent to Supertonic.
 *
 * <p>eSpeak-ng is used only as a pronunciation analyser. It never produces the audio. The
 * normalizer is deliberately best-effort: an unavailable native library, an unknown word or an
 * ambiguous alignment leaves the original word unchanged.</p>
 */
final class ItalianStressNormalizer {

    private static final Logger log = LogManager.getLogger(ItalianStressNormalizer.class);
    private static final Pattern TOKEN = Pattern.compile("[\\p{L}\\p{M}]+|[^\\p{L}\\p{M}]+");
    private static final String VOICE_TAG = "<\\s*/?\\s*\\p{L}+\\s*/?\\s*>";
    private static final Pattern CONTEXT_WORD = Pattern.compile(
            "<\\s*/?\\s*(\\p{L}+)\\s*/?\\s*>|([\\p{L}\\p{M}]+)");
    private static final Pattern VOICE_TAG_PATTERN = Pattern.compile(VOICE_TAG);
    private static final Pattern VOWEL = Pattern.compile("[aeiouàèéìòóù]", Pattern.CASE_INSENSITIVE);
    private static final List<String> CLITIC_SUFFIXES = List.of(
            "glielo", "gliela", "glieli", "gliele", "gliene",
            "melo", "mela", "meli", "mele", "mene",
            "telo", "tela", "teli", "tele", "tene",
            "celo", "cela", "celi", "cele", "cene",
            "velo", "vela", "veli", "vele", "vene",
            "selo", "sela", "seli", "sele", "sene",
            "lo", "la", "li", "le", "ne", "mi", "ti", "si", "ci", "vi");
    private static final Set<String> AUXILIARIES = Set.of(
            "sono", "sei", "è", "siamo", "siete", "era", "eri", "ero", "eravamo", "eravate", "erano",
            "fui", "fu", "fummo", "foste", "furono", "sarò", "sarai", "sarà", "saremo", "sarete", "saranno",
            "sia", "siate", "siano", "fossi", "fosse", "fossimo", "fossero", "essendo",
            "ho", "hai", "ha", "abbiamo", "avete", "hanno", "avevo", "avevi", "aveva", "avevamo",
            "avevate", "avevano", "ebbi", "avesti", "ebbe", "avemmo", "aveste", "ebbero", "avrò",
            "avrai", "avrà", "avremo", "avrete", "avranno", "abbia", "abbiate", "abbiano", "avendo",
            "stato", "stata", "stati", "state");
    private static final Set<String> AUXILIARY_INTERRUPTERS = Set.of(
            "mi", "ti", "si", "ci", "vi", "non", "mai", "già", "ancora", "sempre", "appena", "più");
    private static final Set<String> NON_CLITIC_WORDS = Set.of(
            "totale", "finale", "morale", "mortale", "generale", "speciale", "sociale", "naturale", "musicale",
            "commerciale", "personale", "virtuale", "centrale", "ideale", "reale");
    private static final Set<String> PAST_PARTICIPLE_SUFFIXES = Set.of(
            "ato", "ata", "ati", "ate", "uto", "uta", "uti", "ute", "ito", "ita", "iti", "ite");
    // These discourse particles commonly introduce an imperative ("dai, portati...", "su, portati...").
    private static final Set<String> IMPERATIVE_CUES = Set.of(
            "e", "ma", "però", "poi", "ora", "adesso", "quindi", "allora", "infine", "dunque",
            "dai", "su", "forza", "avanti", "orsù", "presto");
    private static final Set<String> COMMA_REQUIRED_IMPERATIVE_CUES = Set.of(
            "dai", "su", "forza", "avanti", "orsù", "presto");
    private static final Pattern IMPERATIVE_CUE_BEFORE_CLITIC = Pattern.compile(
            "(?<![\\p{L}\\p{M}\\p{N}_])"
                    + "(" + String.join("|", COMMA_REQUIRED_IMPERATIVE_CUES.stream().map(Pattern::quote).toList())
                    + ")(\\s+)([\\p{L}\\p{M}]+)"
                    + "(?![\\p{L}\\p{M}\\p{N}_])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final EspeakLibrary ESPEAK = loadEspeak();

    private ItalianStressNormalizer() {
    }

    static String normalize(String text) {
        if (ESPEAK == null || text.isEmpty()) {
            return text;
        }

        String textWithImperativePauses = addImperativeCuePauses(text);
        Matcher matcher = TOKEN.matcher(textWithImperativePauses);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String token = matcher.group();
            String replacement = token.chars().anyMatch(Character::isLetter)
                    ? splitWord(token, textWithImperativePauses.substring(0, matcher.end()))
                    : token;
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String addImperativeCuePauses(String text) {
        Matcher matcher = IMPERATIVE_CUE_BEFORE_CLITIC.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String followingWord = matcher.group(3).toLowerCase(Locale.ROOT);
            if (splitClitic(followingWord) == null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group()));
                continue;
            }
            matcher.appendReplacement(result,
                    Matcher.quoteReplacement(matcher.group(1) + "," + matcher.group(2) + matcher.group(3)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String splitWord(String word, String context) {
        String key = word.toLowerCase(Locale.ROOT);
        if (word.chars().filter(Character::isLetter).allMatch(Character::isUpperCase)) {
            return word;
        }
        if (key.codePoints().anyMatch(ItalianStressNormalizer::isAccent)) {
            return word;
        }
        String cliticSplit = splitClitic(key);
        if (cliticSplit != null) {
            ContextWords words = ContextWords.scan(context);
            if (!followsAuxiliary(words.all())
                    && (imperativeContext(context, words) || hasInfinitiveCliticEnding(cliticSplit))) {
                return matchInitialCase(word, cliticSplit);
            }
        }
        if (key.equals("elite")) {
            return matchInitialCase(word, "e lit");
        }
        return matchInitialCase(word, splitLowerCaseWord(word, context));
    }

    private static String splitClitic(String word) {
        if (NON_CLITIC_WORDS.contains(word)) {
            return null;
        }
        for (String suffix : CLITIC_SUFFIXES) {
            if (!word.endsWith(suffix)) {
                continue;
            }
            String verb = word.substring(0, word.length() - suffix.length());
            if (verb.length() >= 3 && (endsInImperativeVowel(verb) || verb.endsWith("r"))) {
                return verb + " " + suffix;
            }
        }
        return null;
    }

    private record ContextWords(List<String> all, String previous, String current,
                                int previousEnd, int currentStart, int currentEnd) {
        private static ContextWords scan(String context) {
            Matcher matcher = CONTEXT_WORD.matcher(context);
            List<String> all = new ArrayList<>();
            String previous = null;
            String current = null;
            int previousEnd = -1;
            int currentStart = -1;
            int currentEnd = -1;
            while (matcher.find()) {
                boolean tag = matcher.group(1) != null;
                String word = matcher.group(tag ? 1 : 2).toLowerCase(Locale.ROOT);
                all.add(word);
                if (!tag) {
                    previous = current;
                    previousEnd = currentEnd;
                    current = word;
                    currentStart = matcher.start();
                    currentEnd = matcher.end();
                }
            }
            return new ContextWords(all, previous, current, previousEnd, currentStart, currentEnd);
        }
    }

    private static boolean imperativeContext(String context, ContextWords words) {
        if (words.current() != null && IMPERATIVE_CUES.contains(words.current())
                && VOICE_TAG_PATTERN.matcher(context.substring(words.currentEnd())).replaceAll(" ").isBlank()) {
            return true;
        }
        if (words.previous() == null) {
            return true;
        }
        // Tags are not grammatical words or punctuation, even though followsAuxiliary counts their names.
        String separator = VOICE_TAG_PATTERN.matcher(
                context.substring(words.previousEnd(), words.currentStart())).replaceAll(" ");
        // WHY the apostrophe: "di'" is the imperative "say", but plain "di" is often a preposition and
        // must not make the following clitic look like an imperative.
        if (words.previous().equals("di") && separator.strip().matches("['’]")) {
            return true;
        }
        if (IMPERATIVE_CUES.contains(words.previous())
                && (!COMMA_REQUIRED_IMPERATIVE_CUES.contains(words.previous()) || separator.contains(","))) {
            return true;
        }
        if (separator.matches("(?s).*?[.!?].*")) {
            return true;
        }
        return separator.matches("(?s).*[,:;].*");
    }

    private static boolean hasInfinitiveCliticEnding(String split) {
        int splitAt = split.indexOf(' ');
        return splitAt > 0 && split.charAt(splitAt - 1) == 'r';
    }

    private static boolean endsInImperativeVowel(String word) {
        char last = word.charAt(word.length() - 1);
        return last == 'a' || last == 'i';
    }

    private static boolean followsAuxiliary(List<String> preceding) {
        for (int i = preceding.size() - 2, checked = 0; i >= 0 && checked < 4; i--, checked++) {
            String previous = preceding.get(i);
            if (AUXILIARIES.contains(previous)) {
                return true;
            }
            if (!AUXILIARY_INTERRUPTERS.contains(previous) && !looksLikePastParticiple(previous)) {
                return false;
            }
        }
        return false;
    }

    private static boolean looksLikePastParticiple(String word) {
        return PAST_PARTICIPLE_SUFFIXES.stream().anyMatch(word::endsWith);
    }

    private static String splitLowerCaseWord(String word, String context) {
        PhonemeContext phonemeContext = phonemesFor(word, context);
        if (phonemeContext == null) {
            return word;
        }

        // WHY the marker: without primary stress, adding an accent would invent information eSpeak did not find.
        int stressMarker = phonemeContext.full().lastIndexOf('\u02c8');
        if (stressMarker < 0) {
            return word;
        }

        // WHY the subtraction: eSpeak analyses the whole sentence, so only the word's vowel nuclei map to its
        // orthographic syllables.
        int precedingVowels = countPhonemeVowelNuclei(
                phonemeContext.preceding(), phonemeContext.preceding().length());
        int wordVowels = countPhonemeVowelNuclei(
                phonemeContext.full(), phonemeContext.full().length()) - precedingVowels;
        List<int[]> syllables = syllablesFor(word, wordVowels);
        if (syllables == null || syllables.size() < 3) {
            return word;
        }

        // WHY the offset: the stress index is sentence-wide, while the accent decision is word-local.
        int stressedSyllable = countPhonemeVowelNuclei(phonemeContext.full(), stressMarker) - precedingVowels;
        if (stressedSyllable < 0 || stressedSyllable >= syllables.size()) {
            return word;
        }
        int stressedPhonemeVowel = firstPhonemeVowel(phonemeContext.full(), stressMarker + 1);
        if (stressedPhonemeVowel < 0) {
            return word;
        }

        // WHY the alignment: diphthongs can contain multiple written vowels, so IPA identifies which one is stressed.
        int position = stressedPosition(word, syllables.get(stressedSyllable), stressedPhonemeVowel);
        if (position < 0) {
            return word;
        }

        // WHY these guards: only a, i, and o have a supported Italian accent mapping, and IPA must agree with text.
        char stressedVowel = Character.toLowerCase(word.charAt(position));
        if (stressedVowel != 'a' && stressedVowel != 'i' && stressedVowel != 'o') {
            return word;
        }
        if (orthographicVowel(stressedPhonemeVowel) != stressedVowel) {
            return word;
        }

        // WHY the branch: Italian o has distinct open and closed grave/acute forms; the other supported vowels use grave.
        char accentedVowel = stressedVowel == 'o'
                ? openOrClosedO(word, position, stressedPhonemeVowel)
                : graveAccent(word.charAt(position));
        if (accentedVowel == 0) {
            return word;
        }
        return word.substring(0, position)
                + accentedVowel
                + word.substring(position + 1);
    }

    private record PhonemeContext(String full, String preceding) {
    }

    private static PhonemeContext phonemesFor(String word, String context) {
        try {
            int wordStart = context.length() - word.length();
            String full = ESPEAK.phonemes(context);
            String preceding = wordStart > 0
                    ? ESPEAK.phonemes(context.substring(0, wordStart))
                    : "";
            return new PhonemeContext(full, preceding);
        } catch (RuntimeException e) {
            log.debug("Could not analyse Italian context ending in '{}' with eSpeak-ng", word, e);
            return null;
        }
    }

    private static List<int[]> syllablesFor(String word, int vowelCount) {
        List<int[]> syllables = vowelGroups(word);
        while (syllables.size() < vowelCount) {
            int splitGroupIndex = -1;
            for (int i = syllables.size() - 1; i >= 0; i--) {
                if (syllables.get(i)[1] - syllables.get(i)[0] > 1) {
                    splitGroupIndex = i;
                    break;
                }
            }
            if (splitGroupIndex < 0) {
                return null;
            }
            int[] group = syllables.remove(splitGroupIndex);
            for (int position = group[0]; position < group[1]; position++) {
                syllables.add(splitGroupIndex++, new int[]{position, position + 1});
            }
        }
        return syllables.size() == vowelCount ? syllables : null;
    }

    private static int stressedPosition(String word, int[] stressedGroup, int stressedPhonemeVowel) {
        if (stressedGroup[1] - stressedGroup[0] == 1) {
            return stressedGroup[0];
        }
        char stressedOrthographicVowel = orthographicVowel(stressedPhonemeVowel);
        for (int i = stressedGroup[0]; i < stressedGroup[1]; i++) {
            if (Character.toLowerCase(word.charAt(i)) == stressedOrthographicVowel) {
                return i;
            }
        }
        return -1;
    }

    private static char openOrClosedO(String word, int position, int phonemeVowel) {
        char original = word.charAt(position);
        // WHY: in a falling Italian diphthong, eSpeak's "o" is too coarse for Supertonic. "fuori" uses
        // open o, while other ordinary stressed o values keep the closed acute form.
        if (position > 0 && Character.toLowerCase(word.charAt(position - 1)) == 'u') {
            return Character.isUpperCase(original) ? 'Ò' : 'ò';
        }
        return switch (phonemeVowel) {
            case 'o' -> Character.isUpperCase(original) ? 'Ó' : 'ó';
            case '\u0254' -> Character.isUpperCase(original) ? 'Ò' : 'ò';
            default -> 0;
        };
    }

    private static int firstPhonemeVowel(String phonemes, int start) {
        for (int i = start; i < phonemes.length(); ) {
            int codePoint = phonemes.codePointAt(i);
            if (isPhonemeVowel(codePoint)) {
                return codePoint;
            }
            i += Character.charCount(codePoint);
        }
        return -1;
    }

    private static char orthographicVowel(int phonemeVowel) {
        return switch (phonemeVowel) {
            case 'a', '\u0250', '\u0251' -> 'a';
            case 'i', '\u026A' -> 'i';
            case 'e', '\u025B', '\u0259' -> 'e';
            case 'o', '\u0254' -> 'o';
            case 'u', '\u028A' -> 'u';
            default -> '\0';
        };
    }

    private static char graveAccent(char character) {
        return switch (Character.toLowerCase(character)) {
            case 'a' -> Character.isUpperCase(character) ? 'À' : 'à';
            case 'e' -> Character.isUpperCase(character) ? 'È' : 'è';
            case 'i' -> Character.isUpperCase(character) ? 'Ì' : 'ì';
            case 'o' -> Character.isUpperCase(character) ? 'Ò' : 'ò';
            case 'u' -> Character.isUpperCase(character) ? 'Ù' : 'ù';
            default -> character;
        };
    }

    private static int countPhonemeVowelNuclei(String phonemes, int endExclusive) {
        int count = 0;
        boolean inVowel = false;
        for (int i = 0; i < endExclusive; ) {
            int codePoint = phonemes.codePointAt(i);
            i += Character.charCount(codePoint);
            boolean vowel = isPhonemeVowel(codePoint);
            if (vowel && !inVowel) {
                count++;
            }
            inVowel = vowel;
        }
        return count;
    }

    private static boolean isPhonemeVowel(int codePoint) {
        return switch (codePoint) {
            case 'a', 'e', 'i', 'o', 'u', '\u025B', '\u0254', '\u026A', '\u028A', '\u0259' -> true;
            default -> false;
        };
    }

    private static List<int[]> vowelGroups(String word) {
        List<int[]> groups = new ArrayList<>();
        int start = -1;
        for (int i = 0; i < word.length(); i++) {
            if (isVowel(word.charAt(i))) {
                if (start < 0) {
                    start = i;
                }
            } else if (start >= 0) {
                groups.add(new int[]{start, i});
                start = -1;
            }
        }
        if (start >= 0) {
            groups.add(new int[]{start, word.length()});
        }
        return groups;
    }

    private static boolean isVowel(char character) {
        return VOWEL.matcher(String.valueOf(character)).matches();
    }

    private static boolean isAccent(int codePoint) {
        return "àèéìòóùÀÈÉÌÒÓÙ".indexOf(codePoint) >= 0;
    }

    private static String matchInitialCase(String original, String replacement) {
        if (!original.isEmpty() && Character.isUpperCase(original.charAt(0))) {
            return Character.toUpperCase(replacement.charAt(0)) + replacement.substring(1);
        }
        return replacement;
    }

    private static EspeakLibrary loadEspeak() {
        Path library = espeakLibraryPath();
        if (library == null) {
            log.warn("eSpeak-ng not installed; Italian stress normalization is disabled");
            return null;
        }

        try {
            EspeakLibrary nativeLibrary = Native.load(library.toString(), EspeakLibrary.class);
            Path dataPath = library.getParent().resolve("espeak-ng-data");
            if (!Files.isDirectory(dataPath)) {
                dataPath = library.getParent();
            }
            int sampleRate = nativeLibrary.espeak_Initialize(2, 0, dataPath.toString(), 0);
            int voiceResult = nativeLibrary.espeak_SetVoiceByName("it");
            if (sampleRate < 0 || voiceResult != 0) {
                log.warn("eSpeak-ng initialization failed at {} (sampleRate={}, voiceResult={})",
                        library, sampleRate, voiceResult);
                return null;
            }
            return nativeLibrary;
        } catch (RuntimeException e) {
            log.warn("Could not load eSpeak-ng from {}", library, e);
            return null;
        }
    }

    private static Path espeakLibraryPath() {
        for (String libraryName : libraryNames()) {
            Path packaged = AppPaths.getNativeLibDir().resolve("espeak-ng").resolve(libraryName);
            if (Files.isRegularFile(packaged)) {
                return packaged;
            }
        }
        return null;
    }

    private static List<String> libraryNames() {
        String mappedName = System.mapLibraryName("espeak-ng");
        return List.of(mappedName, "libespeak-ng.dll", "libespeak-ng.so").stream()
                .distinct()
                .toList();
    }

    interface EspeakLibrary extends Library {
        int espeak_Initialize(int output, int bufferLength, String dataPath, int options);

        int espeak_SetVoiceByName(String name);

        Pointer espeak_TextToPhonemes(PointerByReference text, int textMode, int phonemeMode);

        default String phonemes(String text) {
            byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
            Memory input = new Memory(utf8.length + 1L);
            input.write(0, utf8, 0, utf8.length);
            input.setByte(utf8.length, (byte) 0);

            PointerByReference textPointer = new PointerByReference(input);
            StringBuilder result = new StringBuilder();
            while (textPointer.getValue() != null) {
                Pointer phonemes = espeak_TextToPhonemes(textPointer, 1, 2);
                if (phonemes != null) {
                    String value = phonemes.getString(0, StandardCharsets.UTF_8.name());
                    result.append(value);
                }
            }
            return result.toString();
        }
    }
}
