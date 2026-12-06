package elite.intel.ai.mouth.subscribers.events;

import elite.intel.i18n.Language;

import javax.annotation.Nullable;

/**
 * Plays one Supertonic voice, clean, while the commander tunes it. Supertonic speaks it whichever role it is in -
 * the main mouth, or the radio engine beside Google - because the voice being tuned is always one of its own.
 * <p>
 * The text is played exactly as written: the commander's pronunciation list is not applied to it.
 */
public class LocalVoiceAuditionEvent extends BaseVoxEvent {

    private final String voiceName;
    private final Language textLanguage;

    /**
     * Text in the commander's language.
     *
     * @param voiceName a {@link elite.intel.ai.mouth.supertonic.SupertonicVoices} constant name
     */
    public LocalVoiceAuditionEvent(String textToVoice, String voiceName) {
        this(textToVoice, voiceName, null);
    }

    /**
     * @param voiceName    a {@link elite.intel.ai.mouth.supertonic.SupertonicVoices} constant name
     * @param textLanguage the language the text is written in, or null for the commander's
     */
    public LocalVoiceAuditionEvent(String textToVoice, String voiceName, @Nullable Language textLanguage) {
        super(textToVoice, false);
        this.voiceName = voiceName;
        this.textLanguage = textLanguage;
    }

    public String getVoiceName() {
        return voiceName;
    }

    public @Nullable Language getTextLanguage() {
        return textLanguage;
    }
}
