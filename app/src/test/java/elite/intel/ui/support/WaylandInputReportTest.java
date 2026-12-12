package elite.intel.ui.support;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The report answers two questions a commander once had to answer by hand: which versions, and whether
 * Xwayland hands key presses to the compositor. Both are read from text the programs print and the bytes
 * of the binary, so those readings are what is pinned here.
 */
class WaylandInputReportTest {

    @Test
    void readsTheVersionEachProgramPrints() {
        assertEquals(Optional.of("6.5.3"), WaylandInputReport.parseVersion("kwin 6.5.3\n"));
        assertEquals(Optional.of("24.1.10"), WaylandInputReport.parseVersion(
                "The X.Org Foundation Xwayland Version 24.1.10 (12401010)\nX Protocol Version 11, Revision 0\n"));
        assertEquals(Optional.empty(), WaylandInputReport.parseVersion("command not found"));
    }

    @Test
    void findsLibeiAmongTheLibrariesABinaryLoads() {
        byte[] linked = "\0libXau.so.6\0libei.so.1\0libc.so.6\0".getBytes(StandardCharsets.US_ASCII);
        byte[] unlinked = "\0libXau.so.6\0libepoxy.so.0\0libc.so.6\0".getBytes(StandardCharsets.US_ASCII);

        assertTrue(WaylandInputReport.linksLibei(linked));
        assertFalse(WaylandInputReport.linksLibei(unlinked));
    }

    /**
     * Report DQDTGM: Xwayland was updated while the session ran, so its {@code /proc/<pid>/exe} pointed at
     * {@code /usr/bin/Xwayland (deleted)}, and the report called a running Xwayland "not visible".
     */
    @Test
    void readsAnXwaylandReplacedSinceItStartedThroughItsProcLink(@TempDir Path tmp) throws IOException {
        Path exe = Files.write(tmp.resolve("exe"), "\0libei.so.1\0".getBytes(StandardCharsets.US_ASCII));

        WaylandInputReport.Binary binary = WaylandInputReport.running(exe, Path.of("/usr/bin/Xwayland (deleted)"));
        String line = WaylandInputReport.xwaylandLine(binary, path -> path.equals(exe)
                ? Optional.of("24.1.10") : Optional.empty());

        assertEquals("Xwayland: 24.1.10 (/usr/bin/Xwayland, replaced on disk since it started), libei linked"
                + " - key presses pass through the compositor", line.replace('\\', '/'));
    }

    @Test
    void readsAnOrdinaryXwaylandAtItsPath(@TempDir Path tmp) throws IOException {
        Path file = Files.write(tmp.resolve("Xwayland"), "\0libc.so.6\0".getBytes(StandardCharsets.US_ASCII));

        WaylandInputReport.Binary binary = WaylandInputReport.running(tmp.resolve("exe"), file);

        assertEquals(new WaylandInputReport.Binary(file, file.toString()), binary);
        assertEquals("Xwayland: 24.1.10 (" + file + "), no libei - key presses stay inside Xwayland",
                WaylandInputReport.xwaylandLine(binary, path -> Optional.of("24.1.10")));
    }

    @Test
    void saysSoWhenNoXwaylandCanBeRead(@TempDir Path tmp) {
        WaylandInputReport.Binary missing = new WaylandInputReport.Binary(tmp.resolve("none"), "/usr/bin/Xwayland");

        assertEquals("Xwayland: not visible to the app (/usr/bin/Xwayland)",
                WaylandInputReport.xwaylandLine(missing, path -> Optional.empty()));
    }
}
