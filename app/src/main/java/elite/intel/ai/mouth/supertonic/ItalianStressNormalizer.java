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
import java.util.Map;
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
    private static final Pattern VOWEL = Pattern.compile("[aeiouàèéìòóù]", Pattern.CASE_INSENSITIVE);
    private static final EspeakLibrary ESPEAK = loadEspeak();
    private static volatile boolean unavailableLogged;

    private ItalianStressNormalizer() {
    }

    static String normalize(String text) {
        if (ESPEAK == null || text.isEmpty()) {
            return text;
        }

        Matcher matcher = TOKEN.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String token = matcher.group();
            String replacement = token.chars().anyMatch(Character::isLetter)
                    ? sentenceInitialClitic(token, text, matcher.start(), matcher.end())
                    : token;
            if (replacement.equals(token) && token.chars().anyMatch(Character::isLetter)) {
                replacement = splitWord(token, text.substring(0, matcher.end()));
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String sentenceInitialClitic(String word, String text, int start, int end) {
        String lower = word.toLowerCase(Locale.ROOT);
        if (!lower.endsWith("ti") || word.length() <= 4
                || !isSentenceInitial(text, start) || !hasFollowingWord(text, end)) {
            return word;
        }
        int split = word.length() - 2;
        return word.substring(0, split) + " " + word.substring(split);
    }

    private static boolean isSentenceInitial(String text, int start) {
        int position = start - 1;
        while (position >= 0 && Character.isWhitespace(text.charAt(position))) {
            position--;
        }
        return position < 0 || ".!?".indexOf(text.charAt(position)) >= 0;
    }

    private static boolean hasFollowingWord(String text, int end) {
        int position = end;
        while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
            position++;
        }
        return position < text.length() && Character.isLetter(text.charAt(position));
    }

    private static String splitWord(String word, String context) {
        String key = word.toLowerCase(Locale.ROOT);
        if (key.codePoints().anyMatch(ItalianStressNormalizer::isAccent)) {
            return word;
        }
        return matchInitialCase(word, splitLowerCaseWord(word, context));
    }

    private static String splitLowerCaseWord(String word, String context) {
        String phonemes;
        try {
            phonemes = ESPEAK.phonemes(context);
        } catch (RuntimeException e) {
            log.debug("Could not analyse Italian context ending in '{}' with eSpeak-ng", word, e);
            return word;
        }

        int stressMarker = phonemes.lastIndexOf('\'');
        if (stressMarker < 0) {
            return word;
        }
        List<int[]> syllables = vowelGroups(word);
        if (syllables.size() < 3) {
            return word;
        }

        int contextVowels = countPhonemeVowelNuclei(phonemes, phonemes.length());
        int wordVowels = syllables.size();
        int wordStartVowels = contextVowels - wordVowels;
        int stressedSyllable = countPhonemeVowelNuclei(phonemes, stressMarker) - wordStartVowels;
        int[] finalSyllable = syllables.get(syllables.size() - 1);
        boolean stressedFirstVowelOfFinalGroup = finalSyllable[1] - finalSyllable[0] == 2
                && countPhonemeVowelNuclei(phonemes, phonemes.length())
                - countPhonemeVowelNuclei(phonemes, stressMarker) >= 2;
        if (stressedFirstVowelOfFinalGroup) {
            int position = finalSyllable[0];
            return word.substring(0, position)
                    + graveAccent(word.charAt(position))
                    + word.substring(position + 1);
        }
        if (stressedSyllable == syllables.size() - 2) {
            int[] stressedGroup = syllables.get(stressedSyllable);
            if (stressedGroup[1] - stressedGroup[0] == 1) {
                int position = stressedGroup[0];
                return word.substring(0, position)
                        + graveAccent(word.charAt(position))
                        + word.substring(position + 1);
            }
            return word;
        }
        // Only split an early-stressed word. Penultimate stress is the normal pattern for words such as
        // "sincrona" and "bussola", for which a boundary helps Supertonic place the stress.
        if (stressedSyllable < 0
                || (stressedSyllable >= syllables.size() - 2 && !stressedFirstVowelOfFinalGroup)) {
            return word;
        }

        // Do not split a final written vowel group such as "ie"; eSpeak's phoneme alignment
        // does not expose enough information to choose its orthographic boundary safely.
        if (finalSyllable[1] - finalSyllable[0] != 1
                && !stressedFirstVowelOfFinalGroup) {
            return word;
        }
        int splitPosition = finalSyllable[0];
        while (splitPosition > 0 && !isVowel(word.charAt(splitPosition - 1))) {
            splitPosition--;
        }
        return word.substring(0, splitPosition)
                + " "
                + word.substring(splitPosition);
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
        for (int i = 0; i < endExclusive; i++) {
            char character = phonemes.charAt(i);
            boolean vowel = "aeiouAEIOU".indexOf(character) >= 0;
            if (vowel && !inVowel) {
                count++;
            }
            inVowel = vowel;
        }
        return count;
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
            Path dataPath = library.getParent();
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

            String programFiles = System.getenv("ProgramFiles");
            if (programFiles != null) {
                Path installed = Path.of(programFiles, "eSpeak NG", libraryName);
                if (Files.isRegularFile(installed)) {
                    return installed;
                }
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
                Pointer phonemes = espeak_TextToPhonemes(textPointer, 1, 0);
                if (phonemes != null) {
                    result.append(phonemes.getString(0));
                }
            }
            return result.toString();
        }
    }
}
