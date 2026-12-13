package elite.intel.ui.screen.settings;

import elite.intel.ai.brain.ShipPersonality;
import elite.intel.ai.mouth.RadioVoicing;
import elite.intel.ai.mouth.TtsProvider;
import elite.intel.ai.mouth.google.GoogleVoiceProvider;
import elite.intel.ai.mouth.google.GoogleVoices;
import elite.intel.ai.mouth.supertonic.SupertonicVoices;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;

import javax.swing.SwingUtilities;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * The voices and personalities the ship and carrier settings dialogs offer, and how each is labelled. Values are the
 * raw enum names that are stored; labels are what the commander reads.
 * <p>
 * Ship voices come from the active TTS engine, carrier voices from the engine that speaks radio ({@code RadioVoicing}),
 * which is why the two have separate option lists.
 */
public final class VoiceChoices {

    /**
     * The carrier voice's "no voice picked" entry: traffic control is a different stranger every time, which is what
     * every station on the channel sounds like and what carriers sounded like before a voice could be picked.
     */
    public static final String RANDOM_VOICE = "";

    /** i18n key prefix for {@link ShipPersonality} labels. */
    private static final String PERSONALITY_I18N_PREFIX = "ship.personality.";

    /** Per-voice quality tier label (enum name -> localized "HD"/"Standard") for the current language, filled off-EDT. */
    private final Map<String, String> voiceQualityLabels = new ConcurrentHashMap<>();

    /**
     * Every voice the active engine has, female then male, each alphabetical. Male and female alike: the picked voice
     * also decides how the speaker refers to itself (see {@code SystemSession.getVoiceGender()}).
     */
    public static String[] shipVoiceOptions() {
        TtsProvider provider = SystemSession.getInstance().getTtsProvider();
        return byGenderThenName(provider, provider.voiceRoster()).toArray(String[]::new);
    }

    /** Every personality, in the order the enum declares them. */
    public static String[] personalityOptions() {
        return Arrays.stream(ShipPersonality.values()).map(Enum::name).toArray(String[]::new);
    }

    /** A {@link ShipPersonality} enum name as its localized, HUD-cased label. */
    public static String personalityLabel(String enumName) {
        return getText(PERSONALITY_I18N_PREFIX + enumName.toLowerCase(Locale.ROOT)).toUpperCase(Locale.ROOT);
    }

    /**
     * A stored voice enum name as a readable label, resolved against the active TTS provider's voices.
     * Google shows "DisplayName - accent · quality": the accent disambiguates voices that share a display
     * name (e.g. Spanish vs Portuguese "Dora"), and the quality tier (HD vs Standard) shows what the selected
     * language actually delivers.
     * Falls back to the raw name when the stored voice is not valid for the active provider (for example after
     * a TTS provider switch).
     */
    public String voiceLabel(String enumName) {
        if (enumName == null) return "";
        try {
            TtsProvider provider = SystemSession.getInstance().getTtsProvider();
            if (provider.isLocal()) {
                return localVoiceLabel(enumName);
            }
            GoogleVoices v = GoogleVoices.valueOf(enumName);
            String base = v.getDisplayName() + " - " + googleVoiceDescriptor(v);
            // Quality is filled off the EDT (resolving a voice may query the provider); until then, no tier.
            String quality = voiceQualityLabels.get(enumName);
            return quality == null ? base : base + " · " + quality;
        } catch (IllegalArgumentException e) {
            return enumName;
        }
    }

    /**
     * Recomputes each Google voice's quality tier (HD vs Standard) for the current language off the EDT, since
     * resolving a voice may query the TTS provider (a listVoices round-trip on first use), then runs
     * {@code whenDone} so the labels can be repainted with the tier. Shown only for a non-English cloud voice once
     * the TTS engine has wired its voice lookup: English is uniformly HD (no tier needed), the local engine's labels
     * carry no tier, and before the lookup is wired resolution is optimistic (so no tier is shown).
     *
     * @param whenDone run on the EDT once the tiers are known; not run when there is nothing to show
     */
    public void refreshQualityLabels(Runnable whenDone) {
        voiceQualityLabels.clear();
        if (SystemSession.getInstance().useLocalTTS()
                || SystemSession.getInstance().getLanguage() == Language.EN
                || !GoogleVoiceProvider.getInstance().hasVoiceLookup()) {
            return;
        }
        Thread.ofVirtual().start(() -> {
            GoogleVoiceProvider provider = GoogleVoiceProvider.getInstance();
            for (GoogleVoices v : GoogleVoices.values()) {
                voiceQualityLabels.put(v.name(), qualityLabel(provider.getVoiceParams(v.name()).getName()));
            }
            SwingUtilities.invokeLater(whenDone);
        });
    }

    /**
     * Normalizes a stored ship voice to a voice of the active TTS provider, keeping its gender: a voice
     * belonging to another engine (or no voice at all) resolves to this provider's default. That keeps the
     * displayed/selected voice a valid dropdown option and in step with what the active provider actually speaks.
     */
    public static String normalizeVoice(String voiceName) {
        return SystemSession.getInstance().getTtsProvider().voiceOrDefault(voiceName);
    }

    /**
     * The voices a carrier's traffic control can be given: the radio engine's roster, not the main mouth's.
     * A transmission is voiced by the engine {@code RadioVoicing} names - Supertonic - so a Google voice
     * picked here would name a speaker the engine that has to say the line has never heard of.
     */
    public static String[] radioVoiceOptions() {
        return Stream.concat(Stream.of(RANDOM_VOICE), radioVoiceRoster()).toArray(String[]::new);
    }

    /**
     * A carrier's stored voice as the carrier dialog must show it - the carrier equivalent of
     * {@link #normalizeVoice}, against the radio engine's roster rather than the active provider's.
     * <p>
     * No voice stored means the commander never picked one, which is shown as {@code RANDOM_VOICE} and draws a
     * stranger per transmission. A voice the radio engine no longer carries is a different thing: a cast is
     * curated by hand and a voice that breaks immersion is removed from it, so a carrier can hold a name that
     * is no longer offered. That is shown as the engine's default, because that is what
     * {@code SherpaOnnxTTS.resolveVoiceName} will actually speak it in - the dialog must not promise a voice the
     * channel will not use.
     * <p>
     * Showing the stale name instead would be worse than cosmetic: these combos are not editable, and
     * {@code JComboBox.setSelectedItem} silently <em>rejects</em> a value its model does not hold, leaving
     * whatever was selected before - so opening that dropdown and clicking away would reassign the carrier to a
     * voice the commander never picked.
     */
    public static String carrierVoiceCell(String stored) {
        if (stored == null || stored.isBlank()) return RANDOM_VOICE;
        if (isRadioVoice(stored)) return stored;
        return RadioVoicing.engine().defaultVoiceName();
    }

    /** A carrier voice as a label, resolved against the radio engine rather than the active TTS provider. */
    public static String radioVoiceLabel(String enumName) {
        if (enumName == null || enumName.isEmpty()) return getText("player.fleet.voice.random");
        try {
            return localVoiceLabel(enumName);
        } catch (IllegalArgumentException e) {
            return enumName;
        }
    }

    /**
     * Fleet-label descriptor for a Google voice. In English the accent (American/British/Australian) tells the
     * voices apart; in any other language every Google voice is synthesized in that language (its Chirp3-HD
     * character), so only the localized gender is shown instead of a misleading English accent.
     */
    private static String googleVoiceDescriptor(GoogleVoices v) {
        if (SystemSession.getInstance().getLanguage() == Language.EN) {
            return v.getDescription();
        }
        return getText(v.isMale() ? "player.fleet.voice.male" : "player.fleet.voice.female");
    }

    /** HD when the resolved Google voice is a Chirp voice (Chirp3-HD / Chirp-HD); Standard otherwise. */
    private static String qualityLabel(String googleVoiceName) {
        boolean hd = googleVoiceName != null && googleVoiceName.contains("Chirp");
        return getText(hd ? "player.fleet.voice.hd" : "player.fleet.voice.standard");
    }

    /**
     * A Supertonic voice as a label: "DisplayName - gender", with the gender in the app language. Every voice
     * speaks every language, so an accent would mislead.
     */
    private static String localVoiceLabel(String enumName) {
        SupertonicVoices v = SupertonicVoices.valueOf(enumName);
        return v.getDisplayName() + " - " + getText(v.isMale() ? "player.fleet.voice.male" : "player.fleet.voice.female");
    }

    /** Every voice the engine that speaks radio may transmit in, by enum name. */
    private static Stream<String> radioVoiceRoster() {
        TtsProvider engine = RadioVoicing.engine();
        return byGenderThenName(engine, engine.radioVoiceRoster());
    }

    private static boolean isRadioVoice(String voiceName) {
        return voiceName != null && radioVoiceRoster().anyMatch(voiceName::equals);
    }

    /**
     * A roster in the order a voice dropdown lists it: female voices, then male, each alphabetical by the name
     * the commander reads. The engines declare their voices in no order a person can scan.
     */
    private static Stream<String> byGenderThenName(TtsProvider engine, Stream<String> roster) {
        return roster.sorted(Comparator.comparing(engine::voiceGender)
                .thenComparing(voice -> voiceDisplayName(engine, voice), String.CASE_INSENSITIVE_ORDER));
    }

    private static String voiceDisplayName(TtsProvider engine, String voice) {
        return switch (engine) {
            case SUPERTONIC -> SupertonicVoices.valueOf(voice).getDisplayName();
            case GOOGLE -> GoogleVoices.valueOf(voice).getDisplayName();
        };
    }
}
