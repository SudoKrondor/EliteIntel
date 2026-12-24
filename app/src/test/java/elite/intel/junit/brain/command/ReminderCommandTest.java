package elite.intel.junit.brain.command;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.builtin.ClearRemindersCommand;
import elite.intel.ai.brain.actions.handlers.commands.builtin.SetReminderCommand;
import elite.intel.ai.brain.actions.handlers.queries.RemindTargetDestinationQuery;
import elite.intel.ai.brain.vega.memory.facts.MemoryFactContext;
import elite.intel.ai.brain.vega.memory.facts.sources.ObjectiveFactSource;
import elite.intel.db.managers.ReminderManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReminderCommandTest {

    private final SetReminderCommand setReminder = new SetReminderCommand();
    private final ClearRemindersCommand clearReminders = new ClearRemindersCommand();
    private final ReminderManager reminderManager = ReminderManager.getInstance();

    @BeforeEach
    void clearState() {
        reminderManager.clearAll();
    }

    // ── SetReminderCommand ─────────────────────────────────────────────────

    @Test
    void setReminderStoresTextInDb() {
        JsonObject params = new JsonObject();
        params.addProperty("key", "check fuel at next station");

        setReminder.execute(params, null);

        assertEquals("check fuel at next station", reminderManager.getNote());
    }

    @Test
    void theCommandersReminderAndTheErrandDoNotOverwriteEachOther() {
        JsonObject params = new JsonObject();
        params.addProperty("key", "buy limpets");
        setReminder.execute(params, null);
        reminderManager.setReminder("Refuel at Bart Station.", "Alioth");

        assertEquals("buy limpets", reminderManager.getNote());
        assertEquals("Refuel at Bart Station.", reminderManager.getReminder().getReminder());

        reminderManager.clear();

        assertNull(reminderManager.getReminder());
        assertEquals("buy limpets", reminderManager.getNote(), "dropping the errand keeps the commander's own");
    }

    @Test
    void setReminderOverwritesPreviousReminder() {
        JsonObject first = new JsonObject();
        first.addProperty("key", "buy limpets");
        setReminder.execute(first, null);

        JsonObject second = new JsonObject();
        second.addProperty("key", "repair hull");
        setReminder.execute(second, null);

        assertEquals("repair hull", reminderManager.getNote());
    }

    @Test
    void missingKeyLeavesDbUnchanged() {
        // no "key" property → command publishes an event but must not write to DB
        setReminder.execute(new JsonObject(), null);

        assertNull(reminderManager.getNote());
    }

    // ── ClearRemindersCommand ──────────────────────────────────────────────

    @Test
    void clearReminderErasesStoredReminder() {
        reminderManager.setReminder("dock at Jameson", "Sol");
        reminderManager.setNote("buy limpets");

        clearReminders.execute(new JsonObject(), null);

        assertNull(reminderManager.getReminder());
        assertNull(reminderManager.getNote());
    }

    @Test
    void clearReminderIsIdempotentWhenAlreadyEmpty() {
        // should not throw when the table is already empty
        assertDoesNotThrow(() -> clearReminders.execute(new JsonObject(), null));
        assertNull(reminderManager.getReminder());
    }

    // ── What reads them back ───────────────────────────────────────────────

    @Test
    void askingForTheReminderReportsBoth() throws Exception {
        reminderManager.setNote("buy limpets");
        assertTrue(reminderAnswer().contains("buy limpets"), "the commander's own alone");

        reminderManager.setReminder("Refuel at Bart Station.", "Alioth");
        String both = reminderAnswer();
        assertTrue(both.contains("buy limpets") && both.contains("Refuel at Bart Station."), both);
    }

    @Test
    void theCommandersReminderIsAFactWithNoErrandSet() {
        reminderManager.setNote("buy limpets");

        assertEquals(List.of("reminder the commander set: buy limpets"),
                new ObjectiveFactSource().factsFor(MemoryFactContext.forCommanderInput("hello")));
    }

    private static String reminderAnswer() throws Exception {
        return new RemindTargetDestinationQuery().handle(RemindTargetDestinationQuery.ID, new JsonObject(), "").toString();
    }
}
