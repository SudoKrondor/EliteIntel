package elite.intel.ui.support;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.AlreadyExists;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.DuplicateInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.ImportCandidate;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Invalid;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInFile;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.PhraseInUse;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.Rejection;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandExportImportService.SimilarKey;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * How an entry of a custom commands import or backup is put into words: its name, its status, and the reason it
 * was rejected. Shared by the import review dialog and the import and restore messages on the commands tab, so
 * both say the same thing about the same entry.
 */
public final class CustomCommandImportText {

    private CustomCommandImportText() {
    }

    /** The entry's command name, or a placeholder when the entry has none. */
    public static String displayName(ImportCandidate candidate) {
        CustomCommandDefinition definition = candidate.definition();
        if (definition == null || definition.getName() == null || definition.getName().isBlank()) {
            return getText("actions.customCommands.import.unnamedEntry");
        }
        return definition.getName();
    }

    /** A short status for the review table: ready, or which kind of rejection. */
    public static String status(ImportCandidate candidate) {
        if (candidate.isAccepted()) {
            return getText("actions.customCommands.import.status.ok");
        }
        return switch (candidate.rejection()) {
            case AlreadyExists r -> getText("actions.customCommands.import.status.exists");
            case PhraseInUse r -> getText("actions.customCommands.import.status.phraseInUse");
            case Invalid r -> getText("actions.customCommands.import.status.invalid");
            case SimilarKey r -> getText("actions.customCommands.import.status.similarKey");
            case DuplicateInFile r -> getText("actions.customCommands.import.status.fileClash");
            case PhraseInFile r -> getText("actions.customCommands.import.status.fileClash");
        };
    }

    /** A sentence saying why {@code rejection} keeps an entry out, naming what it conflicts with. */
    public static String reason(Rejection rejection) {
        return switch (rejection) {
            case AlreadyExists r -> getText("actions.customCommands.import.reason.exists",
                    r.existing().getName(), r.existing().getActionKey());
            case PhraseInUse r -> getText("actions.customCommands.import.reason.phraseInUse",
                    r.phrase(), r.owner().getName(), r.owner().getActionKey());
            case Invalid r -> getText("actions.customCommands.import.invalid.description",
                    String.join("; ", r.errors()));
            case SimilarKey r -> getText("actions.customCommands.import.reason.similarKey",
                    r.other().getName(), r.other().getActionKey());
            case DuplicateInFile r -> getText("actions.customCommands.import.reason.fileDuplicate",
                    r.entryNumber(), r.other().getName());
            case PhraseInFile r -> getText("actions.customCommands.import.reason.filePhrase",
                    r.phrase(), r.entryNumber(), r.other().getName());
        };
    }
}
