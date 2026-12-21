package elite.intel.ui.screen;

import elite.intel.ui.screen.settings.SettingsPopup;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The fleet grid's gear reads a row's settings on a worker, never on the EDT, and a second click while one is being read
 * opens nothing more (Krondor, 2026-12-19). Here the read fails, as a bug would, so no dialog opens - which also shows
 * the gear is usable again after a failed read.
 */
class GearButtonEditorTest {

    @Test
    void aSecondClickWhileTheFirstIsReadingReadsNothingMore() throws Exception {
        CountDownLatch reading = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger reads = new AtomicInteger();
        AtomicBoolean readOnTheEdt = new AtomicBoolean();
        CommanderTabPanel.FleetRow row = new FailingRow(() -> {
            if (SwingUtilities.isEventDispatchThread()) readOnTheEdt.set(true);
            reads.incrementAndGet();
            reading.countDown();
            await(release);
        });
        CommanderTabPanel.GearButtonEditor editor = new CommanderTabPanel.GearButtonEditor();
        JTable table = new JTable(1, 1);

        // WHY two flushes: each editor call queues its click with invokeLater, so the second flush runs after both.
        SwingUtilities.invokeAndWait(() -> {
            editor.getTableCellEditorComponent(table, row, false, 0, 0);
            editor.getTableCellEditorComponent(table, row, false, 0, 0);
        });
        SwingUtilities.invokeAndWait(() -> { });
        assertTrue(reading.await(5, TimeUnit.SECONDS), "the first click never read the row");

        assertEquals(1, reads.get(), "the second click read the row again");
        assertEquals(Cursor.WAIT_CURSOR, table.getCursor().getType());

        release.countDown();
        waitOnTheEdt(() -> table.getCursor().getType() == Cursor.DEFAULT_CURSOR);
        SwingUtilities.invokeAndWait(() -> editor.getTableCellEditorComponent(table, row, false, 0, 0));
        waitOnTheEdt(() -> reads.get() == 2);

        assertFalse(readOnTheEdt.get(), "the row was read on the EDT");
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) fail("never released");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail(e);
        }
    }

    /** Polls {@code condition} on the EDT until it holds, for at most five seconds. */
    private static void waitOnTheEdt(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        AtomicBoolean met = new AtomicBoolean();
        while (true) {
            SwingUtilities.invokeAndWait(() -> met.set(condition.getAsBoolean()));
            if (met.get()) return;
            if (System.nanoTime() > deadline) fail("timed out waiting on the EDT");
            Thread.sleep(10);
        }
    }

    /** A row whose read runs {@code onRead}, then fails as a bug would. */
    private record FailingRow(Runnable onRead) implements CommanderTabPanel.FleetRow {

        @Override
        public String name() {
            return "Test ship";
        }

        @Override
        public String kind() {
            return "Test";
        }

        @Override
        public Function<Component, SettingsPopup> readSettings() {
            onRead.run();
            throw new IllegalStateException("settings could not be read");
        }

        @Override
        public String settingsTooltip() {
            return "";
        }
    }
}
