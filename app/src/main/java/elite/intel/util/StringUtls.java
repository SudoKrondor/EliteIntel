package elite.intel.util;

import elite.intel.ai.brain.i18n.AiActionAliasTextProvider;
import elite.intel.ai.brain.i18n.ResponseTextProvider;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSession;
import elite.intel.session.SystemSession;
import elite.intel.ui.i18n.MultiLingualTextProvider;

import javax.annotation.Nullable;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtls {


    /**
     * A list of names for a narration payload: comma-separated, no separator after the last one, and a full stop
     * to close it. A builder that appended ", " after every item left the payload ending in a dangling comma, and
     * the model - told to repeat the list exactly - completed the sentence it saw coming: "Stratum, Tussock, and."
     * Blank entries are skipped so the same dangling shape cannot come back through an empty name.
     */
    public static String spokenList(Collection<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            if (item == null || item.isBlank()) continue;
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(item.trim());
        }
        return sb.isEmpty() ? "" : sb.append('.').toString();
    }

    public static String subtractString(String a, String b) {
        if (a == null || b == null) return "";
        return a.replace(b, "").replace("null", "").trim();
    }


    private static final Pattern DECIMAL_FRACTION = Pattern.compile("(?<=\\d)\\.\\d+");

    /**
     * Reads the whole number out of a model-supplied value, dropping any fraction and any punctuation or words
     * around it: "25", "1,000,000 credits" and "1.0" all read as the number they mean.
     * <p>
     * WHY the fraction is cut before the punctuation is stripped: a model may send a JSON number as {@code 1.0},
     * and stripping the dot read that as ten - "reduce speed by one" fired ten throttle taps (Grok, commander
     * bundle 2026-09-30).
     */
    public static Integer getIntSafely(@Nullable String value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(DECIMAL_FRACTION.matcher(value).replaceAll("").replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }


    /**
     * Converts all characters to lower case and capitalizes the first character of each word in the string
     *
     * @param input String to process
     * @return Processed string with capitalized words or null if input is null or empty
     */
    public static String capitalizeWords(String input) {
        if (input == null || input.isEmpty()) return null;

        String[] words = input.toLowerCase().split("\\s+");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            if (!words[i].isEmpty()) {
                result.append(Character.toUpperCase(words[i].charAt(0)))
                        .append(words[i].substring(1));
            }
            if (i < words.length - 1) {
                result.append(" ");
            }
        }

        return result.toString();
    }

    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static String isFuelStarClause(String starClass) {
        if (starClass == null) return "";
        boolean isFuelStar = "KGBFOAM".contains(starClass);
        return " " + (isFuelStar ? localizedEvent("event.route.fuelAvailable") : localizedEvent("event.route.noFuel")) + " ";
    }

    private static int getHourOfDay() {
        return LocalDateTime.now().getHour();
    }

    public static String greeting() {
        Language language = SystemSession.getInstance().getLanguage();
        String spokenName = spokenNameOrCommander(language);

        int hour = getHourOfDay();
        String greetingKey = hour >= 5 && hour < 12
                ? "speech.greeting.morning"
                : hour >= 12 && hour < 18
                ? "speech.greeting.afternoon"
                : "speech.greeting.evening";

        return MultiLingualTextProvider.getText(language, greetingKey, spokenName);
    }


    public static String shipIntroduction(String shipName) {
        Language language = SystemSession.getInstance().getLanguage();
        String spokenName = spokenNameOrCommander(language);
        String safeShipName = shipName == null || shipName.isBlank()
                ? MultiLingualTextProvider.getText(language, "speech.shipFallback")
                : SpokenName.of(shipName);
        // WHY: the intro no longer carries an honorific. The honorific lookup resolves only for English
        // (its maps are keyed by English rank names while the rank map is localized), so every non-English
        // locale rendered a trailing "null". Dropping the title keeps the greeting clean in all languages.
        return MultiLingualTextProvider.getText(
                language,
                "speech.shipIntroduction",
                spokenName,
                safeShipName);
    }

    /**
     * A crew officer reporting to the commander, used to audition the voice given to it in the ship settings dialog.
     *
     * @param role the officer's role as the commander reads it, in the app's language
     */
    public static String crewIntroduction(String role) {
        Language language = SystemSession.getInstance().getLanguage();
        return MultiLingualTextProvider.getText(language, "speech.crewIntroduction",
                spokenNameOrCommander(language), role);
    }

    /**
     * A carrier's traffic control greeting the commander, used to audition the voice assigned to it. The
     * line the carrier actually says on a docking grant, so what the commander hears in the fleet grid is
     * what they will hear on approach.
     */
    public static String carrierTrafficControl(String carrierName) {
        Language language = SystemSession.getInstance().getLanguage();
        String spokenName = spokenNameOrCommander(language);
        String safeCarrierName = carrierName == null || carrierName.isBlank()
                ? MultiLingualTextProvider.getText(language, "speech.shipFallback")
                : SpokenName.of(carrierName);
        return MultiLingualTextProvider.getText(
                language,
                "speech.carrierTrafficControl",
                spokenName,
                safeCarrierName);
    }

    public static String localizedSpeech(String key, Object... args) {
        return MultiLingualTextProvider.getText(SystemSession.getInstance().getLanguage(), key, args);
    }

    public static String localizedResponse(String key, Object... args) {
        return ResponseTextProvider.getText(SystemSession.getInstance().getLanguage(), key, args);
    }

    public static String localizedAiActionKeys(String action) {
        return AiActionAliasTextProvider.getText(SystemSession.getInstance().getLanguage(), action);
    }

    public static String localizedEvent(String key, Object... args) {
        return EventsTextProvider.getText(SystemSession.getInstance().getLanguage(), key, args);
    }

    public static String localizedEventPlural(int count, String keyBase, Object... extraArgs) {
        Language lang = SystemSession.getInstance().getLanguage();
        String suffix = pluralSuffix(lang, count);
        Object[] args = new Object[1 + extraArgs.length];
        args[0] = count;
        System.arraycopy(extraArgs, 0, args, 1, extraArgs.length);
        return EventsTextProvider.getText(lang, keyBase + suffix, args);
    }

    /**
     * The plural category a count falls into, as a key suffix ({@code .one}, {@code .few}, {@code .many}).
     * <p>
     * Public because the rule is the language's, not the bundle's: the HUD pluralises against the
     * {@code gui} bundle and must not carry a second copy of the Slavic categories.
     */
    public static String pluralSuffix(Language lang, int count) {
        return switch (lang) {
            case RU, UK -> ruPlural(count);
            case PL -> plPlural(count);
            default -> count == 1 ? ".one" : ".many";
        };
    }

    private static String ruPlural(int count) {
        int mod100 = count % 100;
        int mod10 = count % 10;
        if (mod100 >= 11 && mod100 <= 19) return ".many";
        if (mod10 == 1) return ".one";
        if (mod10 >= 2 && mod10 <= 4) return ".few";
        return ".many";
    }

    /**
     * WHY apart from {@link #ruPlural}: in Polish only 1 itself is singular. 21 and 101 take the ".many" form
     * ("21 skoków"), where Russian and Ukrainian say them like 1.
     */
    private static String plPlural(int count) {
        if (count == 1) return ".one";
        int mod100 = count % 100;
        int mod10 = count % 10;
        return mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14) ? ".few" : ".many";
    }

    public static String localizedSpeechLanguageName(Language language) {
        String key = switch (language) {
            case EN -> "language.english";
            case RU -> "language.russian";
            case UK -> "language.ukrainian";
            case PL -> "language.polish";
            case DE -> "language.german";
            case FR -> "language.french";
            case ES -> "language.spanish";
            case PT -> "language.portuguese";
            case PTBZ -> "language.portugueseBrazilian";
            case IT -> "language.italian";
        };
        return MultiLingualTextProvider.getText(SystemSession.getInstance().getLanguage(), key);
    }

    /**
     * The name the commander chose to be called, else the localized "Commander" - never the in-game name
     * ({@link PlayerSession#getSpokenName()}).
     */
    private static String spokenNameOrCommander(Language language) {
        // A greeting is an address like any other. With addressing off the name is simply left out and the
        // comma that carried it is tidied away in sanitizeTts, so "Good morning, Commander!" becomes
        // "Good morning!" rather than "Good morning, !".
        if (Boolean.FALSE.equals(PlayerSession.getInstance().isAddressMeOn())) {
            return "";
        }
        String playerName = PlayerSession.getInstance().getSpokenName();
        if (language == Language.EN) {
            return asciiTtsNameOrCommander(playerName);
        }
        if (playerName != null && !playerName.isBlank()) {
            return playerName;
        }
        return MultiLingualTextProvider.getText(language, "speech.commander");
    }

    private static String asciiTtsNameOrCommander(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return "Commander";
        }
        String normalized = Normalizer.normalize(playerName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String ascii = normalized
                .replaceAll("[^\\x00-\\x7F]", "")
                .replaceAll("[^A-Za-z0-9 .'-]", " ")
                .replaceAll("\\s{2,}", " ")
                .trim();
        return ascii.isBlank() ? "Commander" : ascii;
    }


    /**
     * Converts a version string into a numeric format, preserving up to three version components
     * (e.g., major, minor, patch-build) while padding each component to four digits. The resulting
     * numeric representation is capped at 12 digits.
     *
     * @param version the version string to convert. If null, 0 is returned.
     * @return a long representing the numeric version, or 0 if input is null or cannot be processed.
     */
    public static long getNumericBuild(String version) {
        if (version == null) return 0L;
        // Remove non-digits and non-dots
        String cleaned = version.replaceAll("[^\\d.]", "");
        String[] parts = cleaned.split("\\.");
        // Take last up to 3 parts (major/minor/patch-build), pad to 4 digits each
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, parts.length - 3);
        for (int i = start; i < parts.length; i++) {
            sb.append(String.format("%4s", parts[i]).replace(' ', '0'));
        }
        // If less than 3, prepend zeros (e.g., 0172 -> 00000172)
        while (sb.length() < 12) {
            sb.insert(0, "0000");
        }
        return Long.parseLong(sb.substring(0, 12));
    }

    /**
     * Removes conversational filler/discourse openers the LLM tends to prepend despite the
     * "no filler" instruction in {@link elite.intel.ai.brain.ShipPersonality}. The prompt rule
     * only reduces frequency; this is the deterministic backstop applied to every TTS string.
     * Locale-aware: the filler lists live in {@link TtsFillerRules}, keyed on the current
     * session language.
     */
    public static String stripLeadingFillers(String input) {
        if (input == null) return "";
        return TtsFillerRules.stripLeading(input, SystemSession.getInstance().getLanguage());
    }

    public static String sanitizeTts(String input) {
        return sanitizeTts(input, true);
    }

    /**
     * The extra pass the cloud mouth runs over {@link #sanitizeTts(String, boolean)} output: "present" is spoken
     * as "detected", and any underscore or asterisk that survived sanitization inside a word is dropped.
     * <p>
     * The rule predates the cloud engine and is preserved verbatim for {@code GoogleTTSImpl}. The offline
     * Supertonic path does not apply it.
     */
    public static String sanitizeCloudSpeech(String input) {
        if (input == null) return "";
        return input.replace("present", "detected").replace("_", " ").replace("*", "");
    }

    /**
     * Cleans LLM text for speech synthesis.
     * <p>
     * When {@code localVoice} is true (the no-arg overload, used by the offline Supertonic path), punctuation that
     * crashed or misread in the espeak-ng phonemizer of the engine Supertonic replaced is flattened ("!" → ". ",
     * "..." → space), a colon becomes a comma, and every hyphen is left for {@code SupertonicTextNormalizer}, which
     * says what each one is.
     * When false (the Google path), that punctuation is preserved so the neural voice can use it for intonation
     * and {@code GoogleSsml} can turn it into explicit pauses ({@code GoogleSsml} then normalizes "!" to "."), and
     * a hyphen joining two words or numbers becomes a space ({@link #joiningHyphensAsSpaces}). All other cleanup is
     * identical.
     */
    public static String sanitizeTts(String input, boolean localVoice) {
        if (input == null) return "";
        // NFC first: fold any decomposed accents (e + combining acute) into single precomposed
        // letters so legitimate German/French/Russian/Ukrainian/Spanish characters survive the
        // \p{M} strip below. Precomposed letters (é, ü, ñ, Cyrillic й/ї) are category L, not M.
        String s = Normalizer.normalize(stripLeadingFillers(input), Normalizer.Form.NFC)
                .replaceAll("\\*{1,2}([^*\n]*?)\\*{1,2}", "$1") // **bold** / *italic* → plain
                .replaceAll("_([^_\n]*?)_", "$1")                // _italic_ → plain
                .replaceAll("~~([^~\n]*?)~~", "$1")              // ~~strikethrough~~ → plain
                .replaceAll("`{1,3}[^`\n]*`{1,3}", "")          // `code` / ```block``` → remove
                .replaceAll("(?m)^#{1,6}\\s*", "")              // # headings → remove marker
                .replaceAll("(?m)^>\\s?", "")                   // > blockquotes → remove marker
                .replace("\\n", " ").replace("\\r", " ")        // literal escape sequences from LLM
                .replaceAll("[\\r\\n]+", " ");                   // actual newline characters → space
        // WHY not for the local voice: its normalizer must still see a sector code's dash ("XO-R b19-3") to spell it,
        // and resolves every hyphen itself.
        if (!localVoice) s = joiningHyphensAsSpaces(s);
        if (localVoice) s = s.replace("!", ". ");               // espeak-ng stof crash on exclamatory sentences
        s = s.replace("*", " ")                                 // any stray asterisks
                .replace("`", "")                               // any stray backticks
                .replace("\"", "")
                .replace(". .", ".")
                .replace("[", "").replace("]", "")
                .replace("ETA", ". E.T.A.");
        // WHY a comma: this was a dash, which Supertonic can read as "minus", so "Temperature: 150" could be heard
        // as a negative one.
        if (localVoice) s = s.replaceAll("\\s*:\\s*", ", ");
        // WHY the degree sign is kept: "°C" is "degrees Celsius", which Google reads from it and the local voice's
        // normalizer says in words. Dropped, "-211°C" was read "minus two hundred eleven see".
        s = s.replaceAll("[\\p{C}\\p{So}\\p{Sk}&&[^\\u00B0]]+", " ") // drop controls, emojis, and standalone symbols
                .replaceAll("\\p{M}+", "");                      // drop stray combining marks (e.g. IPA U+0329) NFC couldn't compose; precomposed accents are \p{L} and survive
        if (localVoice) s = s.replaceAll("\\.{2,}", " ");     // "..." → space (espeak-ng stof crash on multi-dot sequences)
        s = tidyAddressPunctuation(personalizeGenericAddress(s.replaceAll("\\s{2,}", " "))) // collapse repeated spaces
                .trim();
        return s;
    }

    /**
     * Every hyphen that joins two words or numbers as a space: "ninety-five" is "ninety five", "5-10" is "5 10". The
     * sign of a number is not one: in "(-211" or ":-5" the hyphen is kept, so the number is still read as negative.
     */
    public static String joiningHyphensAsSpaces(String text) {
        return JOINING_HYPHEN.matcher(text).replaceAll(" ");
    }

    // WHY two cases: after a letter or digit a hyphen always joins. After anything else it joins only when no
    // digit follows, since a hyphen in front of a number is its sign.
    private static final Pattern JOINING_HYPHEN =
            Pattern.compile("(?<=[\\p{L}\\p{N}])-(?=\\S)|(?<=[^\\s\\p{L}\\p{N}])-(?=[^\\s\\d])");

    /**
     * Closes the gap an absent address leaves in a sentence written around one.
     * <p>
     * The templates carry the comma themselves - "Welcome back aboard, {0}." , "{0}, I detected a mission" -
     * so a commander who has turned addressing off would otherwise hear "Welcome back aboard, ." and a
     * sentence opening on a comma. These are no-ops on text that never lost anything, which is why they run
     * unconditionally rather than behind the setting.
     */
    private static String tidyAddressPunctuation(String text) {
        // An address at the head of the sentence takes the capital with it - "Commander, fuel is low"
        // becomes "fuel is low" - so the word behind it is raised into the opening it inherited.
        boolean openedOnItsAddress = text.stripLeading().startsWith(",");
        String tidied = text.replaceAll("^[\\s,]+", "")   // sentence left starting on its address comma
                .replaceAll("\\s+,", ",")                   // space stranded before the comma
                .replaceAll(",\\s*(?=[.!?])", "")           // comma left leaning on the full stop
                .replaceAll(",\\s*,", ",")                  // two commas that used to have an address between them
                .replaceAll("\\s{2,}", " ");
        return openedOnItsAddress ? capitalizeFirstLetter(tidied) : tidied;
    }

    private static String capitalizeFirstLetter(String text) {
        if (text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /**
     * The generic ways the game and the LLM address the pilot: "Commander" on its own or after a comma,
     * and "pilot" only after a comma - a bare "pilot" is a noun ("the pilot ejected"), not an address.
     * Any preceding comma and whitespace is part of the match so the replacement reads as one phrase.
     */
    private static final Pattern GENERIC_ADDRESS = Pattern.compile(",?\\s*\\bCommander\\b|,\\s*\\bpilot\\b");

    /**
     * Replaces the generic address with one of the commander's own forms of address (name, military rank
     * or honorific), drawn afresh for each occurrence.
     */
    private static String personalizeGenericAddress(String text) {
        // WHY: one scan, not a chain of String.replace - the chain re-scanned what it had just inserted,
        // so a form of address that itself contains the word ("Post Commander", "Lieutenant Commander")
        // was substituted a second time and came out as "Post Post Commander".
        Matcher matcher = GENERIC_ADDRESS.matcher(text);
        StringBuilder personalized = new StringBuilder();
        while (matcher.find()) {
            // Empty when the commander has asked not to be addressed: the match swallowed the comma and the
            // space in front of it, so replacing it with nothing removes the whole address cleanly.
            String drawn = PlayerSession.getInstance().getVariablePlayerName();
            String form = drawn.isEmpty() ? "" : " " + drawn;
            matcher.appendReplacement(personalized, Matcher.quoteReplacement(form));
        }
        matcher.appendTail(personalized);
        return personalized.toString();
    }

    public static String normalizeVersion(String v) {
        if (v == null) return "";
        return v.replaceAll("[\\r\\n]+", "").trim();
    }

    /*
    Remove underscores and seperate Camelcase
    */
    public static String humanizeBindingName(String gameBinding) {
        return gameBinding
                .replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ")
                .replace("HUD", "HUD ")
                .replaceAll("(?<=\\D)(?=\\d)", " ")
                .replaceAll("_", " ");
    }


    public static String toReadableModuleName(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        String withSpaces = input.replace('_', ' ');

        String[] words = withSpaces.split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase(word.charAt(0)))
                    .append(word.substring(1).toLowerCase())
                    .append(" ");
        }

        String result = sb.toString().trim();

        if (result.endsWith(" Fdl")) {
            result = result.substring(0, result.length() - 3) + "FDL";
        }

        return result;
    }

    public static String removeNameEnding(String missionName) {
        return missionName
                .replace("_name", "")       // Remove the _name
                .replaceAll("_\\d+$", "");  // Remove the _00x
    }


    public static String affirmative() {
        return localizedSpeech("speech.affirmative");
    }

    /**
     * An exception's message for the user to read, or its kind when it carries none - never the word "null".
     */
    public static String messageOf(Throwable e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
