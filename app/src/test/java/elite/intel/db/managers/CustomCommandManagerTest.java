package elite.intel.db.managers;

import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandDefinition;
import elite.intel.ai.brain.actions.handlers.commands.custom.CustomCommandStep;
import elite.intel.db.util.Database;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The database gives every command its own id, and every change reaches one command by it: the fix for commands that
 * shared an id in the old file, where deleting one deleted them all.
 */
class CustomCommandManagerTest {

    private final CustomCommandManager manager = CustomCommandManager.getInstance();

    @BeforeEach
    @AfterEach
    void emptyTheTables() {
        try (Handle handle = Database.init()) {
            handle.execute("DELETE FROM custom_command");
            handle.execute("DELETE FROM custom_command_legacy_move");
        }
    }

    @Test
    void anAddedCommandReadsBackWithItsIdAndEveryStepInOrder() {
        List<CustomCommandStep> steps = List.of(
                new CustomCommandStep(CustomCommandStep.Type.BINDING_HOLD, "LandingGearToggle", 250, null),
                new CustomCommandStep(CustomCommandStep.Type.DELAY, null, 100, null),
                new CustomCommandStep(CustomCommandStep.Type.RAW_KEY, null, 50, null, "KEY_ENTER", "LeftShift"),
                new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "Gear down"));
        CustomCommandDefinition command =
                new CustomCommandDefinition(null, "gear_down_custom", "Gear", "Drops the gear", "gear down now", steps);

        CustomCommandDefinition stored = manager.add(command);

        assertNotNull(stored.getId());
        CustomCommandDefinition back = manager.all().getFirst();
        assertEquals(stored.getId(), back.getId());
        assertTrue(back.sameContentAs(command), () -> "read back as " + back.getSteps());
    }

    @Test
    void twoIdenticalCommandsGetTwoIds() {
        CustomCommandDefinition first = manager.add(command("hail_the_station", "Hail"));
        CustomCommandDefinition second = manager.add(command(null, "Hail"));

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void deletingOneCommandLeavesTheOthersAndTakesItsSteps() {
        CustomCommandDefinition first = manager.add(command("hail_the_station", "Hail"));
        CustomCommandDefinition second = manager.add(command("greet_the_tower", "Greet"));

        manager.delete(first.getId());

        assertEquals(List.of(second.getId()), manager.all().stream().map(CustomCommandDefinition::getId).toList());
        try (Handle handle = Database.init()) {
            assertEquals(0, handle.createQuery("SELECT COUNT(*) FROM custom_command_step WHERE custom_command_id = :id")
                    .bind("id", first.getId()).mapTo(Integer.class).one());
        }
    }

    @Test
    void anUpdateChangesThatCommandOnlyAndReplacesItsSteps() {
        CustomCommandDefinition first = manager.add(command("hail_the_station", "Hail"));
        CustomCommandDefinition second = manager.add(command("greet_the_tower", "Greet"));
        CustomCommandDefinition edited = new CustomCommandDefinition(first.getId(), "hail_the_tower", "Hail Tower", "",
                "hail the tower", List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "hi tower")));

        manager.update(edited);

        List<CustomCommandDefinition> all = manager.all();
        assertTrue(all.get(0).sameContentAs(edited));
        assertTrue(all.get(1).sameContentAs(second));
        assertEquals(first.getId(), all.get(0).getId());
    }

    @Test
    void giveAParkedCommandAKeyByUpdatingIt() {
        CustomCommandDefinition parked = manager.add(command(null, "Hail"));

        manager.update(new CustomCommandDefinition(parked.getId(), "hail_the_station", "Hail", "", "hail me",
                parked.getSteps()));

        assertEquals("hail_the_station", manager.all().getFirst().getActionKey());
    }

    @Test
    void anyNumberOfCommandsMayBeParkedButAKeyIsHeldOnce() {
        manager.add(command(null, "One"));
        manager.add(command(null, "Two"));
        manager.add(command("hail_the_station", "Hail"));

        assertEquals(3, manager.all().size());
        assertThrows(RuntimeException.class, () -> manager.add(command("hail_the_station", "Again")));
    }

    @Test
    void aStoredCommandCannotBeAddedAgain() {
        CustomCommandDefinition stored = manager.add(command("hail_the_station", "Hail"));

        assertThrows(IllegalArgumentException.class, () -> manager.add(stored));
        assertThrows(IllegalArgumentException.class, () -> manager.addAll(List.of(stored)));
    }

    @Test
    void updatingACommandThatIsGoneFails() {
        CustomCommandDefinition stored = manager.add(command("hail_the_station", "Hail"));
        manager.delete(stored.getId());

        assertThrows(IllegalArgumentException.class, () -> manager.update(stored));
        assertThrows(IllegalArgumentException.class, () -> manager.update(command("never_saved", "New")));
    }

    @Test
    void addAllIsAllOrNone() {
        manager.add(command("hail_the_station", "Hail"));

        assertThrows(RuntimeException.class, () -> manager.addAll(List.of(
                command("greet_the_tower", "Greet"),
                command("hail_the_station", "Clash"))));

        assertEquals(List.of("Hail"), manager.all().stream().map(CustomCommandDefinition::getName).toList());
    }

    @Test
    void replaceAllSwapsTheWholeSet() {
        manager.add(command("hail_the_station", "Hail"));

        manager.replaceAll(List.of(command("hail_the_station", "Hail From Backup"), command("greet_the_tower", "Greet")));

        assertEquals(List.of("Hail From Backup", "Greet"),
                manager.all().stream().map(CustomCommandDefinition::getName).toList());
    }

    @Test
    void aMovedFileIsRecordedWithItsCommands() {
        manager.addMovedFromLegacyFile(List.of(command("hail_the_station", "Hail")), "abc123");

        assertTrue(manager.isLegacyFileMoved("abc123"));
        assertFalse(manager.isLegacyFileMoved("def456"));
        assertEquals(1, manager.all().size());
    }

    @Test
    void aRowWithAStepTypeThisVersionDoesNotKnowIsSkippedNotFatal() {
        CustomCommandDefinition known = manager.add(command("hail_the_station", "Hail"));
        CustomCommandDefinition later = manager.add(command("greet_the_tower", "Greet"));
        try (Handle handle = Database.init()) {
            handle.execute("UPDATE custom_command_step SET type = 'TELEPORT' WHERE custom_command_id = ?",
                    later.getId());
        }

        assertEquals(List.of(known.getId()), manager.all().stream().map(CustomCommandDefinition::getId).toList());
    }

    @Test
    void actionKeysCountsEveryRowThatHoldsOneEvenAnUnreadableOne() {
        manager.add(command("hail_the_station", "Hail"));
        CustomCommandDefinition later = manager.add(command("greet_the_tower", "Greet"));
        manager.add(command("hail_the_station", "Parked").parked());
        try (Handle handle = Database.init()) {
            handle.execute("UPDATE custom_command_step SET type = 'TELEPORT' WHERE custom_command_id = ?",
                    later.getId());
        }

        assertEquals(Set.of("hail_the_station", "greet_the_tower"), Set.copyOf(manager.actionKeys()));
    }

    private static CustomCommandDefinition command(String actionKey, String name) {
        return new CustomCommandDefinition(null, actionKey, name, "", name.toLowerCase() + " phrase",
                List.of(new CustomCommandStep(CustomCommandStep.Type.SPEAK, null, 0, "ok")));
    }
}
