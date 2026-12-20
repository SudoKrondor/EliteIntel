package elite.intel.ai.brain.inference.lmstudio.install;

import elite.intel.ai.brain.inference.lmstudio.LmStudioDefaults;
import elite.intel.db.managers.LmStudioInstallManager.Install;
import elite.intel.ui.event.LocalModelLoadEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The app's own LM Studio runs while the services do, against a {@link FakeLmStudioMachine}.
 */
class LmStudioHostTest {

    @TempDir
    Path home;

    private final List<Thread> exitHooks = new ArrayList<>();
    private final LmStudioExitStop exitStop = new LmStudioExitStop(exitHooks::add, exitHooks::remove);

    @Test
    void startingBringsUpTheServerAndLoadsTheModel() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);

        host.start();

        assertEquals(List.of("daemon up", "server start", "load"), machine.calls);
        host.stop();
    }

    @Test
    void aLoadRaisesTheHeaderBarAndTakesItDownAfter() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        List<LocalModelLoadEvent> status = new ArrayList<>();
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop, status::add);

        host.start();

        assertEquals(List.of(LocalModelLoadEvent.progress(0), LocalModelLoadEvent.finished()), status);
        host.stop();
    }

    @Test
    void aFailedLoadStillTakesTheHeaderBarDown() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        machine.loadFails = true;
        List<LocalModelLoadEvent> status = new ArrayList<>();
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop, status::add);

        host.start();

        assertEquals(LocalModelLoadEvent.finished(), status.getLast());
        host.stop();
    }

    @Test
    void noLoadNoHeaderBar() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        machine.serverAnswering = true;
        machine.loaded = true;
        List<LocalModelLoadEvent> status = new ArrayList<>();
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop, status::add);

        host.start();

        assertTrue(status.isEmpty());
        host.stop();
    }

    @Test
    void whatIsAlreadyRunningIsLeftAsItIs() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        machine.serverAnswering = true;
        machine.loaded = true;
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);

        host.start();

        assertTrue(machine.calls.isEmpty(), "a model already loaded with VEGA's window is not loaded twice");
        host.stop();
    }

    @Test
    void aModelLoadedWithASmallerWindowIsReloadedWithVegas() {
        assertReloadedFrom(4096);
    }

    @Test
    void aModelLoadedWithALargerWindowIsReloadedWithVegas() {
        assertReloadedFrom(16384);
    }

    private void assertReloadedFrom(int loadedContext) {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        machine.serverAnswering = true;
        machine.loaded = true;
        machine.loadedContext = loadedContext;
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);

        host.start();

        assertEquals(List.of("unload", "load"), machine.calls);
        assertEquals(LocalLmStudioMachine.CONTEXT_LENGTH, machine.loadedContext);
        host.stop();
    }

    @Test
    void stoppingUnloadsTheModelAndStopsTheServerAndTheDaemon() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);
        host.start();
        machine.calls.clear();

        host.stop();

        assertEquals(List.of("unload all", "server stop", "daemon down"), machine.calls);
    }

    @Test
    void aStartedHostIsStoppedAtExitUntilItIsStoppedItself() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);

        host.start();
        assertTrue(exitStop.isArmed());

        host.stop();
        assertFalse(exitStop.isArmed(), "stopped by the services, so nothing is left for the exit to stop");
        assertTrue(exitHooks.isEmpty());
    }

    @Test
    void aStopWhileTheAppIsExitingLeavesTheStopToTheExitHook() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        LmStudioExitStop exiting = new LmStudioExitStop(exitHooks::add, hook -> {
            throw new IllegalStateException("Shutdown in progress");
        });
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exiting);
        host.start();
        machine.calls.clear();

        host.stop();

        assertTrue(machine.calls.isEmpty(), "the exit hook stops it, once");
    }

    @Test
    void aFailedStartStopsNothingElseAndIsNotStoppedLater() {
        FakeLmStudioMachine machine = new FakeLmStudioMachine(home);
        machine.cancel(); // its daemon commands now fail, as a broken install's would
        LmStudioHost host = new LmStudioHost(home.resolve("bin/lms"), machine, exitStop);

        assertDoesNotThrow(host::start, "the other services carry on without LM Studio");
        host.stop();

        assertFalse(machine.calls.contains("unload all"), "nothing was started, so nothing is stopped");
        assertFalse(exitStop.isArmed());
    }

    @Test
    void onlyAFinishedOwnInstallRunsAndOnlyForALocalBrainOnThisPc() {
        String local = LmStudioDefaults.ADDRESS;

        assertTrue(LmStudioHost.shouldRun(Optional.of(install(true)), true, local));
        assertFalse(LmStudioHost.shouldRun(Optional.empty(), true, local), "an LM Studio the app did not install");
        assertFalse(LmStudioHost.shouldRun(Optional.of(install(false)), true, local), "an unfinished install");
        assertFalse(LmStudioHost.shouldRun(Optional.of(install(true)), false, local), "the brain is in the cloud");
        assertFalse(LmStudioHost.shouldRun(Optional.of(install(true)), true,
                "http://192.168.1.20:1234/v1/chat/completions"), "the brain is on another machine");
    }

    @Test
    void theBrainStaysOnThisPcOnlyWhileLocalAndAddressedHere() {
        assertTrue(LmStudioHost.brainStaysOnThisPc(true, LmStudioDefaults.ADDRESS));
        assertTrue(LmStudioHost.brainStaysOnThisPc(true, ""), "a blank Address is filled with the local default");
        assertFalse(LmStudioHost.brainStaysOnThisPc(false, LmStudioDefaults.ADDRESS), "the brain is in the cloud");
        assertFalse(LmStudioHost.brainStaysOnThisPc(true, "http://10.0.1.103:1234/v1/chat/completions"),
                "the brain is on another machine");
    }

    /**
     * A bridge answers at a local address, but its model is elsewhere: the app's own LM Studio would only hold the
     * graphics card.
     */
    @Test
    void aBridgeIsNotALocalBrain() {
        assertTrue(LmStudioHost.brainIsLocal(true, LmStudioDefaults.MODEL));
        assertFalse(LmStudioHost.brainIsLocal(true, "eibridge/claude-sonnet"), "a bridge relays elsewhere");
        assertFalse(LmStudioHost.brainIsLocal(false, LmStudioDefaults.MODEL), "the brain is in the cloud");
    }

    @Test
    void lmStudioLeftUpByAnInstallStopsWhenTheBrainMovesToTheCloud() throws IOException {
        List<String> stopped = armedByAnInstallRun();

        assertTrue(LmStudioHost.stopIfBrainMovedAway(false, false, LmStudioDefaults.ADDRESS, exitStop));

        assertEquals(List.of("install"), stopped);
        assertFalse(exitStop.isArmed(), "stopped now, so not again at exit");
    }

    @Test
    void lmStudioLeftUpByAnInstallStopsWhenTheBrainMovesToAnotherMachine() throws IOException {
        List<String> stopped = armedByAnInstallRun();

        assertTrue(LmStudioHost.stopIfBrainMovedAway(false, true,
                "http://192.168.1.20:1234/v1/chat/completions", exitStop));

        assertEquals(List.of("install"), stopped);
    }

    @Test
    void nothingIsStoppedWhileTheBrainStaysOnThisPc() throws IOException {
        List<String> stopped = armedByAnInstallRun();

        assertFalse(LmStudioHost.stopIfBrainMovedAway(false, true, LmStudioDefaults.ADDRESS, exitStop),
                "an unfinished install here is resumed with Continue setup");

        assertTrue(stopped.isEmpty());
        assertTrue(exitStop.isArmed(), "still stopped at exit");
    }

    @Test
    void nothingIsStoppedWhileASetupRunsEvenWithTheBrainMovedAway() throws IOException {
        List<String> stopped = armedByAnInstallRun();

        assertFalse(LmStudioHost.stopIfBrainMovedAway(true, false, LmStudioDefaults.ADDRESS, exitStop),
                "an install the commander is watching is not stopped behind their back");

        assertTrue(stopped.isEmpty());
        assertTrue(exitStop.isArmed());
    }

    @Test
    void movingTheBrainAwayWithNothingArmedStopsNothing() {
        assertFalse(LmStudioHost.stopIfBrainMovedAway(false, false, LmStudioDefaults.ADDRESS, exitStop));
    }

    /** An install run's exit stop, as {@code LmStudioInstaller} arms it, recording when it runs. */
    private List<String> armedByAnInstallRun() throws IOException {
        Path lms = Files.createDirectories(home.resolve("bin")).resolve("lms");
        Files.createFile(lms);
        List<String> stopped = new ArrayList<>();
        exitStop.arm(lms, () -> stopped.add("install"));
        return stopped;
    }

    private Install install(boolean setupComplete) {
        return new Install(UUID.randomUUID(), home, false, setupComplete, Instant.now());
    }
}
