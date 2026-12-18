package elite.intel.ai.mouth.subscribers.events;

import elite.intel.ai.mouth.VocalisationHandle;
import elite.intel.crew.Crew;
import elite.intel.crew.CrewStation;
import elite.intel.i18n.Language;

import javax.annotation.Nullable;
import java.util.Objects;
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
    private final CrewStation station;

    public VocalisationRequestEvent(String textToVoice, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted) {
        this(UUID.randomUUID().toString(), textToVoice, null, originType, canBeInterrupted, false, null, null, Set.of(), null, false, null, CrewStation.VEGA);
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted) {
        this(UUID.randomUUID().toString(), textToVoice, voiceName, originType, canBeInterrupted, false, null, null, Set.of(), null, false, null, CrewStation.VEGA);
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, boolean isRadio, @Nullable String speaker) {
        this(textToVoice, voiceName, originType, canBeInterrupted, isRadio, speaker, Set.of());
    }

    public VocalisationRequestEvent(String textToVoice, String voiceName, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, boolean isRadio, @Nullable String speaker, Set<String> reservedVoices) {
        this(UUID.randomUUID().toString(), textToVoice, voiceName, originType, canBeInterrupted, isRadio, speaker, null, reservedVoices, null, false, null, CrewStation.VEGA);
    }

    /**
     * A radio transmission. {@code textLanguage} is the language its text is written in, as the publisher of the
     * transmission stated it (see {@link RadioTransmissionEvent}).
     */
    public static VocalisationRequestEvent transmission(RadioTransmissionEvent event) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), event.getText(), event.getVoiceName(),
                RadioTransmissionEvent.class, true, true, event.getSource(), null, event.getReservedVoices(),
                event.getSpeakerKey(), false, event.getTextLanguage(), CrewStation.VEGA);
    }

    /**
     * A Supertonic voice played from a dialog, not radio, in the language its text is written in (see
     * {@link LocalVoiceAuditionEvent}).
     */
    public static VocalisationRequestEvent localVoiceAudition(LocalVoiceAuditionEvent event) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), event.getText(), event.getVoiceName(),
                LocalVoiceAuditionEvent.class, true, false, null, null, Set.of(), null, false,
                event.getTextLanguage(), CrewStation.VEGA);
    }

    /**
     * Used when a completion signal is required (e.g. when routing a customCommand SPEAK request).
     */
    public VocalisationRequestEvent(String textToVoice, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, @Nullable CompletableFuture<Void> completionFuture) {
        this(textToVoice, Crew.Voice.VEGA, originType, canBeInterrupted, completionFuture);
    }

    /** As above, said by {@code voice}: a crew officer, in its own voice or the ship's, or VEGA. */
    public VocalisationRequestEvent(String textToVoice, Crew.Voice voice, Class<? extends BaseVoxEvent> originType, boolean canBeInterrupted, @Nullable CompletableFuture<Void> completionFuture) {
        this(UUID.randomUUID().toString(), textToVoice, voice.name(), originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, false, null, voice.station());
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
                requestId, textToVoice, null, originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, false, null, CrewStation.VEGA);
    }

    /**
     * Only the VEGA speech gateway sets this marker; other system responses use the ordinary route. Said by
     * {@code voice}: a crew officer, in its own voice or the ship's, or VEGA.
     */
    public static VocalisationRequestEvent trackedVega(
            String requestId, String textToVoice, Crew.Voice voice, Class<? extends BaseVoxEvent> originType,
            boolean canBeInterrupted, CompletableFuture<Void> completionFuture) {
        return new VocalisationRequestEvent(
                requestId, textToVoice, voice.name(), originType, canBeInterrupted, false, null, completionFuture, Set.of(), null, true, null, voice.station());
    }

    /**
     * An interruptible game-event callout ({@code EventNarrator.say}). Like a mission-critical one it is VEGA's or an
     * officer's voice, so it carries the same marker and reaches a commander on foot or in an SRV over the same link
     * - otherwise "welcome back" or a refuel reminder plays dry between lines that do not. It is said by
     * {@code voice}: a crew officer, in its own voice or the ship's, or VEGA.
     */
    public static VocalisationRequestEvent narration(String textToVoice, Crew.Voice voice) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, voice.name(),
                AiVoxResponseEvent.class, true, false, null, null, Set.of(), null, true, null, voice.station());
    }

    /**
     * A mission-critical callout ({@code EventNarrator.critical}). It is VEGA's voice like the gateway's own
     * speech, so it reaches a commander on foot or in an SRV over the same link and carries the same marker -
     * otherwise a bare "touchdown" from the Nomad plays dry between transmissions that do not. It is said by
     * {@code voice}: a crew officer, in its own voice or the ship's, or VEGA.
     */
    public static VocalisationRequestEvent missionCriticalIn(String textToVoice, Crew.Voice voice) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, voice.name(),
                MissionCriticalAnnouncementEvent.class, false, false, null, null, Set.of(), null, true, null, voice.station());
    }

    /**
     * A mission-critical line written in {@code textLanguage}, or in the commander's when null: another program's
     * line (a FrameShift Command announcement) that says which language it wrote.
     */
    public static VocalisationRequestEvent missionCritical(String textToVoice, @Nullable Language textLanguage) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, null,
                MissionCriticalAnnouncementEvent.class, false, false, null, null, Set.of(), null, true, textLanguage, CrewStation.VEGA);
    }

    /**
     * Interruptible system speech, as an {@link AiVoxResponseEvent} without a completion future is routed, written
     * in {@code textLanguage}, or in the commander's when null: another program's line (a FrameShift Command
     * announcement) that says which language it wrote. The caller observes completion through {@link #handle()}.
     * WHY it carries VEGA's marker: the line is said in the ship's voice, so on foot or in an SRV it reaches the
     * commander over the same link as VEGA's own speech - otherwise it plays dry between lines that do not.
     */
    public static VocalisationRequestEvent systemSpeech(String textToVoice, @Nullable Language textLanguage) {
        return new VocalisationRequestEvent(UUID.randomUUID().toString(), textToVoice, null,
                AiVoxResponseEvent.class, true, false, null, null, Set.of(), null, true, textLanguage, CrewStation.VEGA);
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
            @Nullable Language textLanguage,
            CrewStation station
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
        this.station = Objects.requireNonNull(station, "station");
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
     * True for speech in VEGA's voice - the speech gateway's requests, game-event callouts, mission-critical ones
     * and FrameShift Command's announcements - never for system responses (errors, greetings, voice auditions).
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
     * The crew station heard saying this, for the HUD to name: an officer aboard a ship whose crew is on, otherwise
     * VEGA, which the HUD names after the ship. Display only - the voice is {@link #getVoiceName()}.
     */
    public CrewStation getStation() {
        return station;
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
