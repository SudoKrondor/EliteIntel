package elite.intel.ui.dialog;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
import org.junit.jupiter.api.Test;

import java.util.List;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Covers {@link CustomCommandEditorDialog#normalizePhrases}, the guarantee that however a commander
 * separates phrases (newlines, commas, or both) the stored form never contains an empty phrase
 * (no {@code ",,"}, no leading/trailing/stray comma) and preserves commas inside parameter templates;
 * and {@link CustomCommandEditorDialog#duplicateDraft}, what a copied command starts with.
 */
class CustomCommandEditorDialogTest {

    @Test
    void newlineSeparatedPhrasesJoinWithSingleCommas() {
        assertEquals("go to mission, fly to mission",
                CustomCommandEditorDialog.normalizePhrases("go to mission\nfly to mission"));
    }

    @Test
    void trailingCommaPerLineDoesNotProduceDoubleComma() {
        String stored = CustomCommandEditorDialog.normalizePhrases("go to mission,\nfly to mission,");
        assertEquals("go to mission, fly to mission", stored);
        assertFalse(stored.contains(",,"));
    }

    @Test
    void runOfCommasCollapsesToOneSeparator() {
        assertEquals("a, b", CustomCommandEditorDialog.normalizePhrases("a,, b"));
        assertEquals("a, b", CustomCommandEditorDialog.normalizePhrases("a, , b"));
    }

    @Test
    void mixedNewlineAndCommaSeparatorsAreCanonicalised() {
        assertEquals("one, two, three",
                CustomCommandEditorDialog.normalizePhrases("one, two\nthree"));
    }

    @Test
    void commaInsideParameterTemplateIsPreserved() {
        assertEquals("go to {lat:number, lon:number}",
                CustomCommandEditorDialog.normalizePhrases("go to {lat:number, lon:number}"));
    }

    @Test
    void blankAndSeparatorOnlyInputYieldEmptyString() {
        assertEquals("", CustomCommandEditorDialog.normalizePhrases(""));
        assertEquals("", CustomCommandEditorDialog.normalizePhrases("   "));
        assertEquals("", CustomCommandEditorDialog.normalizePhrases(",\n,\n"));
        assertEquals("", CustomCommandEditorDialog.normalizePhrases(null));
    }

    /**
     * A copy keeps what the commander wants to reuse - the steps - but nothing that identifies the original:
     * no id, so it saves as a new command, no phrases, so it cannot become a near-twin the router cannot tell
     * apart, no action key, which is generated from the new phrases, and no description, which the editor
     * cannot show and would go on describing the original.
     */
    @Test
    void duplicateDraftKeepsStepsButNotIdentity() {
        List<CustomCommandStep> steps = List.of(
                new CustomCommandStep(CustomCommandStep.Type.RAW_KEY, null, 0, null, "KEY_ENTER", null),
                new CustomCommandStep(CustomCommandStep.Type.TYPE_TEXT, null, 0, "@VEGA "));
        CustomCommandDefinition source = new CustomCommandDefinition(
                7L, "talk_at_vega", "Talk at Vega", "Opens comms and addresses VEGA", "talk at vega", steps);

        CustomCommandDefinition draft = CustomCommandEditorDialog.duplicateDraft(source);

        assertNull(draft.getId());
        assertNull(draft.getActionKey());
        assertEquals(getText("actions.customCommands.editor.copyName", "Talk at Vega"), draft.getName());
        assertEquals("", draft.getDescription());
        assertEquals("", draft.getPhrases());
        assertEquals(steps, draft.getSteps());
    }
}
