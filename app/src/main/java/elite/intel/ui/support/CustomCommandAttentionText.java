package elite.intel.ui.support;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.KeyLike;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.Parked;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.PhraseIsBuiltIn;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.PhraseTaken;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandAttention.Reason;
import elite.intel.i18n.Language;
import elite.intel.session.SystemSession;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * How a reason a custom command needs attention is put into words: one sentence, in the app language (or in English,
 * for the support bundle). Shared by the commands tab, the editor, the startup announcement's log lines and the
 * support bundle's command list, so all four say the same thing.
 */
public final class CustomCommandAttentionText {

    private CustomCommandAttentionText() {
    }

    /** The reason in the app language. */
    public static String reason(Reason reason) {
        return reason(SystemSession.getInstance().getLanguage(), reason);
    }

    /** The reason in {@code language}: the support bundle asks for English, whatever the app shows. */
    public static String reason(Language language, Reason reason) {
        return switch (reason) {
            case Parked r -> getText(language, "actions.customCommands.attention.parked");
            case PhraseIsBuiltIn r -> getText(language, "actions.customCommands.attention.phraseBuiltIn", r.phrase());
            case PhraseTaken r ->
                    getText(language, "actions.customCommands.attention.phraseTaken", r.phrase(), r.ownerName());
            case KeyLike r -> getText(language, "actions.customCommands.attention.keyLike", r.otherName());
        };
    }
}
