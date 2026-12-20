package elite.intel.ai.brain;

import elite.intel.ai.mouth.subscribers.events.MissionCriticalAnnouncementEvent;
import elite.intel.ai.mouth.subscribers.events.VocalisationRequestEvent;
import elite.intel.db.managers.QuietedNoticesManager;
import elite.intel.eventbus.GameEventBus;
import elite.intel.eventbus.UiBus;
import elite.intel.session.SystemSession;
import elite.intel.setup.SetupCheck;
import elite.intel.ui.event.AppLogEvent;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.Locale;

/**
 * Startup guard that warns (via TTS, in the user's language) when the app is configured to run against a
 * local LLM whose served model is not the one this version is built around.
 * <p>
 * V1.0 targeted {@code tulu3.1:8b-supernova}; V1.1 is developed around {@code gemma-4-e4b} because the
 * VEGA pipeline needs tool calling. The served model can be namespaced (e.g. {@code google/gemma-4-e4b}),
 * so the match is a case-insensitive substring on the root name {@code gemma-4-e4b}. Cloud LLMs are not
 * checked - only a configured local model is. Runs on every startup and nags every time it fails, by design.
 * <p>
 * {@code gemma-4-26b-a4b} is accepted too, silently: commanders with the hardware for it report that it runs
 * the pipeline fine, so it gets no nag - but it is not tested here, so the warning still names only
 * {@code gemma-4-e4b} as the model to pick.
 * <p>
 * A model named {@link #BRIDGE_PREFIX}{@code ...} is a bridge: a program posing as LM Studio that relays VEGA's
 * requests to some other model, prefix agreed with its developer (2026-12-20). What VEGA does on it cannot be
 * predicted, so it gets its own notice instead of the Gemma one - said once, the first time it is seen, and never
 * again until the commander presses Reset warnings. A commander who sets up a bridge has chosen it knowingly, and one
 * who runs happily on it is not nagged at every start.
 */
public class LocalLlmModelCheck {

    /**
     * Root name of the supported local model; matched case-insensitively as a substring (see class doc).
     */
    static final String SUPPORTED_LOCAL_MODEL_ROOT = "gemma-4-e4b";

    /**
     * Larger models reported to work by commanders who can run them; accepted without being advertised.
     */
    private static final List<String> ALSO_ACCEPTED_ROOTS = List.of("gemma-4-26b-a4b");

    /**
     * The model-name prefix a bridge always serves under, agreed with its developer. Never change it: bridges in the
     * field send it.
     */
    public static final String BRIDGE_PREFIX = "eibridge/";

    /**
     * The bridge notice's row in {@code quieted_notices} once it has been said, so Reset warnings brings it back with
     * the dialogs' notices. Never change it: an install that heard the notice is stored under it.
     */
    static final String BRIDGE_NOTICE = "llm.bridge.notice";

    /**
     * What the check says at startup.
     */
    enum Warning {
        /** A model this version is built around, a bridge whose notice was said already, or nothing to judge. */
        NONE,
        /** A local model other than Gemma 4 E4B: said at every start. */
        UNSUPPORTED_MODEL,
        /** A bridge seen for the first time: said once. */
        BRIDGE_FIRST_SEEN
    }

    private static volatile LocalLlmModelCheck instance;

    private LocalLlmModelCheck() {
    }

    public static synchronized LocalLlmModelCheck getInstance() {
        if (instance == null) instance = new LocalLlmModelCheck();
        return instance;
    }

    /**
     * Warns if a local LLM is configured with an unsupported model, or names a bridge not seen before. No-op when a
     * cloud LLM is in use.
     * <p>
     * The warning is published as a {@link VocalisationRequestEvent} straight to the TTS engine rather than
     * routed through {@code VocalisationRouter}/VEGA: this warning is <em>about</em> a broken model,
     * so voicing it must not depend on VEGA or the model itself. Going direct to the mouth bypasses
     * both the router's mode logic and any LLM round-trip. The line is spoken uninterruptible and logged.
     */
    public void check() {
        SystemSession session = SystemSession.getInstance();
        if (!session.useLocalCommandLlm()) return; // cloud LLM - nothing to verify
        // A fresh install has no model named at all, which is not a wrong model - SetupCheck owns that case and
        // says something useful about it. Without this guard the first thing a new commander hears is that their
        // model is not Gemma, when they have not chosen one yet.
        if (SetupCheck.isLlmUnconfigured()) return;

        String model = session.getLmStudioCommandModel();
        QuietedNoticesManager notices = QuietedNoticesManager.getInstance();
        switch (warningFor(model, notices.isQuieted(BRIDGE_NOTICE))) {
            case NONE -> {
            }
            case UNSUPPORTED_MODEL -> {
                say("speech.unsupportedLocalModel");
                UiBus.publish(new AppLogEvent("Unsupported local LLM model configured: '" + model + "'. Supported: *"
                        + SUPPORTED_LOCAL_MODEL_ROOT + "*"));
            }
            case BRIDGE_FIRST_SEEN -> {
                say("speech.llmBridgeNotice");
                // WHY stored as soon as it is said: the notice is one sentence the commander cannot answer, so having
                // heard it is the only acknowledgement there is.
                notices.setQuieted(BRIDGE_NOTICE, true);
                UiBus.publish(new AppLogEvent("Local LLM is a bridge: '" + model.strip() + "'. VEGA's behaviour"
                        + " depends on the model behind it. Said once; Reset warnings says it again."));
            }
        }
    }

    /**
     * The decision {@link #check()} acts on, for a configured local model.
     *
     * @param model         the configured LM Studio model name
     * @param bridgeNoticed the bridge notice was said already and not reset since
     */
    static Warning warningFor(String model, boolean bridgeNoticed) {
        if (isBridge(model)) {
            return bridgeNoticed ? Warning.NONE : Warning.BRIDGE_FIRST_SEEN;
        }
        return isSupported(model) ? Warning.NONE : Warning.UNSUPPORTED_MODEL;
    }

    private static void say(String key) {
        GameEventBus.publish(new VocalisationRequestEvent(
                StringUtls.localizedSpeech(key), MissionCriticalAnnouncementEvent.class, false));
    }

    public static boolean isSupported(String model) {
        if (model == null) return false;
        String served = model.trim().toLowerCase(Locale.ROOT);
        return served.contains(SUPPORTED_LOCAL_MODEL_ROOT) || ALSO_ACCEPTED_ROOTS.stream().anyMatch(served::contains);
    }

    /**
     * Whether the model name is a bridge's: it starts with {@link #BRIDGE_PREFIX}, case ignored, and names something
     * after it. Whatever follows is the bridge's own name for the model it relays to.
     */
    public static boolean isBridge(String model) {
        if (model == null) return false;
        String served = model.strip().toLowerCase(Locale.ROOT);
        return served.startsWith(BRIDGE_PREFIX) && served.length() > BRIDGE_PREFIX.length();
    }
}
