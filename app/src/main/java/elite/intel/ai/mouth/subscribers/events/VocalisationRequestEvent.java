package elite.intel.ai.mouth.subscribers.events;

import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.i18n.Language;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class VocalisationRequestEvent extends BaseVoxEvent {

    private final Class<? extends BaseVoxEvent> originType;
    private final String voiceName;
    private final boolean canBeInterrupted;
    private final boolean isRadio;
    private final boolean vegaSpeech;
    private final String speaker;
    private final String speakerKey;
    private final Set<String> reservedVoices;
    private final Language textLanguage;
    private final VocalisationHandle handle;

    public VocalisationRequestEvent(String textToVoice, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted) {
        this(UUID.randomUUID().toString(), textToVoice, null, originType, canBeInterrupted, false, null, null, Set.of(), null, false, null);
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted) {
        this(UUID.randomUUID().toString(), textToVoice, voiceName, originType, canBeInterrupted, false, null, null, Set.of(), null, false, null);
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, boolean isRadio, @Nullable String speaker) {
        this(textToVoice, voiceName, originType, canBeInterrupted, isRadio, speaker, Set.of());
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, boolean isRadio, @Nullable String speaker, Set<String> reservedVoices) {
        this(UUID.randomUUID().toString(), textToVoice, voiceName, originType, canBeInterrupted, isRadio, speaker, null, reservedVoices, null, false, null);
    }

    /**
     * A radio transmission. {@code textLanguage} is the language its text is written in, as the publisher of the
     * transmission stated it (see {@link RadioTransmissionEvent}).
     */
    public static VocalisationRequestEvent transmission(RadioTransmissionEvent event) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), event.getText(), event.getVoiceName(),
                RadioTransmissionEvent.class, true, true, event.getSource(), null, event.getReservedVoices(),
                event.getSpeakerKey(), false, event.getTextLanguage());
    }

    /**
     * A Supertonic voice played from a dialog, not radio, in the language its text is written in (see
     * {@link LocalVoiceAuditionEvent}).
     */
    public static VocalisationRequestEvent localVoiceAudition(LocalVoiceAuditionEvent event) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), event.getText(), event.getVoiceName(),
                LocalVoiceAuditionEvent.class, true, false, null, null, Set.of(), null, false,
                event.getTextLanguage());
    }

    /**
     * Used when a completion signal is required (e.g. when routing a customCommand SPEAK request).
     */
    public VocalisationRequestEvent(String textToVoice, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, @Nullable CompletableFuture<Void> completionFuture) {
        this(textToVoice, null, originType, canBeInterrupted, completionFuture);
    }

    /** As above, spoken in {@code voiceName} - a crew officer's own voice - or in the ship's voice when it is null. */
    public VocalisationRequestEvent(String textToVoice, @Nullable String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, @Nullable CompletableFuture<Void> completionFuture) {
        this(UUID.randomUUID().toString(), textToVoice, voiceName, originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, false, null);
    }

    /** Creates a tracked request while preserving its correlation id through the Mouth pipeline. */
    public static VocalisationRequestEvent tracked(
            String requestId,
            String textToVoice,
            Class<? extends BaseVoxEvent> originType,
            boolean canBeInterrupted,
            CompletableFuture<Void> completionFuture
    ) {
        return new VocalisationRequestEvent(
                requestId, textToVoice, null, originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, false, null);
    }

    /**
     * Only the VEGA speech gateway sets this marker; other system responses use the ordinary route. Spoken in
     * {@code voiceName} - a crew officer's own voice - or in the ship's voice when it is null.
     */
    public static VocalisationRequestEvent trackedVega(
            String requestId, String textToVoice, @Nullable String voiceName, Class<? extends BaseVoxEvent> originType,
            boolean canBeInterrupted, CompletableFuture<Void> completionFuture) {
        return new VocalisationRequestEvent(
                requestId, textToVoice, voiceName, originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, true, null);
    }

    /**
     * A mission-critical callout ({@code EventNarrator.critical}). It is VEGA's voice like the gateway's own
     * speech, so it reaches a commander on foot or in an SRV over the same link and carries the same marker -
     * otherwise a bare "touchdown" from the Nomad plays dry between transmissions that do not.
     */
    public static VocalisationRequestEvent missionCritical(String textToVoice) {
        return missionCritical(textToVoice, (Language) null);
    }

    /**
     * A mission-critical callout spoken in {@code voiceName} - a crew officer's own voice - or in the ship's voice
     * when it is null.
     */
    public static VocalisationRequestEvent missionCriticalIn(String textToVoice, @Nullable String voiceName) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, voiceName,
                MissionCriticalAnnouncementEvent.class, false, false, null, null, Set.of(), null, true, null);
    }

    /**
     * A mission-critical line written in {@code textLanguage}, or in the commander's when null: another program's
     * line (a FrameShift Command announcement) that says which language it wrote.
     */
    public static VocalisationRequestEvent missionCritical(String textToVoice, @Nullable Language textLanguage) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, null,
                MissionCriticalAnnouncementEvent.class, false, false, null, null, Set.of(), null, true, textLanguage);
    }

    /**
     * Interruptible system speech, as an {@link AiVoxResponseEvent} without a completion future is routed, written
     * in {@code textLanguage}, or in the commander's when null: another program's line (a FrameShift Command
     * announcement) that says which language it wrote. The caller observes completion through {@link #handle()}.
     */
    public static VocalisationRequestEvent systemSpeech(String textToVoice, @Nullable Language textLanguage) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, null,
                AiVoxResponseEvent.class, true, false, null, null, Set.of(), null, false, textLanguage);
    }

    private VocalisationRequestEvent(
            String requestId,
            String textToVoice,
            String voiceName,
            Class<? extends BaseVoxEvent> originType,
            boolean canBeInterrupted,
            boolean isRadio,
            @Nullable String speaker,
            @Nullable CompletableFuture<Void> completionFuture,
            Set<String> reservedVoices,
            @Nullable String speakerKey,
            boolean vegaSpeech,
            @Nullable Language textLanguage
    ) {
        super(textToVoice, false);
        this.voiceName = voiceName;
        this.reservedVoices = reservedVoices;
        this.originType = originType;
        this.canBeInterrupted = canBeInterrupted;
        this.isRadio = isRadio;
        this.vegaSpeech = vegaSpeech;
        this.speaker = speaker;
        this.speakerKey = speakerKey;
        this.textLanguage = textLanguage;
        this.handle = new VocalisationHandle(requestId, canBeInterrupted, completionFuture);
    }

    public Class<? extends BaseVoxEvent> getOriginType() {
        return originType;
    }

    public boolean canBeInterrupted() {
        return canBeInterrupted;
    }

    /** Voice identifier for the active provider (enum name or provider-native ShortName); null uses the default. */
    public String getVoiceName() {
        return voiceName;
    }

    /**
     * True when this vocalisation should be processed through the radio transmission filter.
     */
    public boolean isRadio() {
        return isRadio;
    }

    /**
     * True for a Supertonic voice played from a dialog (voice tuning, pronunciation, the first-run wizard).
     * Supertonic speaks it in either role, clean (no radio processing, no pronunciation list), and Google leaves it
     * alone.
     */
    public boolean isLocalVoiceAudition() {
        return originType == LocalVoiceAuditionEvent.class;
    }

    /**
     * True for speech in VEGA's voice - the speech gateway's requests and mission-critical callouts - never for
     * system responses (errors, greetings, voice auditions).
     */
    public boolean isVegaSpeech() {
        return vegaSpeech;
    }

    /**
     * The one individual behind this transmission, when there is one: an NPC pilot's name, which keeps them on
     * a single voice for as long as they keep talking. Null for a station, a police wing or anyone else the
     * channel has no individual behind, and the engine then draws a stranger per transmission. Deliberately
     * separate from {@link #getSpeaker()}, which is display text and is localized.
     */
    public @Nullable String getSpeakerKey() {
        return speakerKey;
    }

    /**
     * Who the text is attributed to in the chat log and on the HUD overlay: the localized source of
     * a radio transmission. Null - the normal case - means the AI is speaking, and the UI names it
     * after the commander's ship.
     */
    public @Nullable String getSpeaker() {
        return speaker;
    }

    /**
     * Voices already spoken for by a named speaker, which the random radio draw must skip. Empty for
     * everything that is not a radio transmission, and for a transmission with a voice of its own.
     */
    public Set<String> getReservedVoices() {
        return reservedVoices;
    }

    /**
     * The language the text is written in, when its publisher said: a radio transmission, which may be the game
     * client's words or ours, or a FrameShift Command announcement, which names its own. Null for everything else,
     * which we wrote in the commander's language.
     */
    public @Nullable Language getTextLanguage() {
        return textLanguage;
    }

    /** The request-scoped lifecycle claimed and settled by the active Mouth. */
    public VocalisationHandle handle() {
        return handle;
    }

    public CompletableFuture<Void> getCompletionFuture() {
        return handle.completion();
    }
}
