package elite.intel.mobilehud;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * The networks this PC is on that Windows treats as Public. When the commander allowed Elite Intel through the
 * firewall, Windows offered private networks (ticked) and public ones (not ticked), so on a network marked Public the
 * rule usually does not apply and a phone's connection is silently dropped. The Mobile App section names such a
 * network, so the commander can mark it Private instead of reporting a bug.
 * <p>
 * Asks PowerShell's {@code Get-NetConnectionProfile}. That takes a second or so, so it is asked only now and then,
 * on the server's own thread (see {@link MobileHudServer}).
 */
final class WindowsNetworkProfiles {

    private static final Logger log = LogManager.getLogger(WindowsNetworkProfiles.class);

    private static final long TIMEOUT_SECONDS = 8;

    /** One line per connected network: its name, a tab, its category. UTF-8, so an accented Wi-Fi name survives. */
    private static final String SCRIPT = "[Console]::OutputEncoding = [Text.Encoding]::UTF8; "
            + "Get-NetConnectionProfile | ForEach-Object { $_.Name + [char]9 + $_.NetworkCategory }";

    private WindowsNetworkProfiles() {
    }

    static boolean onWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
    }

    /** The Public networks, by the name Windows Settings shows; empty off Windows or when Windows would not say. */
    static List<String> publicNetworks() {
        if (!onWindows()) return List.of();
        Path output = null;
        try {
            output = Files.createTempFile("elite-intel-netprofile", ".txt");
            // WHY a file and not a pipe: output nobody reads can fill a pipe and hang the process.
            Process process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", SCRIPT)
                    .redirectErrorStream(true)
                    .redirectOutput(output.toFile())
                    .start();
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                return List.of();
            }
            if (process.exitValue() != 0) return List.of();
            return parse(Files.readString(output, StandardCharsets.UTF_8));
        } catch (IOException e) {
            log.warn("Could not read the Windows network profiles: {}", e.toString());
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        } finally {
            if (output != null) {
                try {
                    Files.deleteIfExists(output);
                } catch (IOException e) {
                    log.debug("Could not delete {}", output, e);
                }
            }
        }
    }

    /** The names whose category is Public, from lines of {@code name<TAB>category}. */
    static List<String> parse(String printed) {
        return printed.replace("﻿", "").lines()
                .map(line -> line.split("\t"))
                .filter(parts -> parts.length == 2 && parts[1].strip().equalsIgnoreCase("Public"))
                .map(parts -> parts[0].strip())
                .filter(name -> !name.isEmpty())
                .distinct()
                .toList();
    }
}
