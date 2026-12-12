package elite.intel.ai.brain.inference.lmstudio.install;

import elite.intel.ai.brain.inference.lmstudio.LmStudioDefaults;
import elite.intel.session.SystemSession;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Puts LM Studio on the app's model for the live-LLM suites ({@code local-integration}, run from the IDE, never in
 * CI), the way the app's services would ({@link LmStudioHost}): starts its server if it is not up and loads
 * {@link LmStudioDefaults#MODEL} with VEGA's 8192-token context. Once per test JVM, so a run of several suites loads
 * the model once.
 * <p>
 * An LM Studio this started is stopped when the test JVM exits - model unloaded, server and daemon down - so the
 * graphics card is free again. One that was already running is left running.
 * <p>
 * WHY not leave it to the developer: a model LM Studio loads by itself on the first request gets LM Studio's own
 * context window, not VEGA's, and the results are then about the window rather than the model. And the app cannot
 * be kept open to run it - its Status.json reader overwrites the game state the harness sets.
 * <p>
 * Does nothing for a cloud LLM, an Address on another machine, a saved Model other than the app's, or a PC with no
 * LM Studio of its own: the suite then talks to whatever the settings name, as it always did.
 */
public final class LiveTestLmStudio {

    private static boolean done;

    private LiveTestLmStudio() {
    }

    /**
     * Makes sure LM Studio serves the saved Model. Safe to call from every suite's setup.
     */
    public static synchronized void ensureServingSavedModel() {
        if (done) return;
        done = true;
        SystemSession session = SystemSession.getInstance();
        if (!session.useLocalCommandLlm()) {
            say("cloud LLM configured, nothing to start.");
            return;
        }
        if (!LmStudioSetupOffer.isOnThisPc(session.getLmStudioAddress())) {
            say("LM Studio runs on another machine (" + session.getLmStudioAddress() + "), not managed here.");
            return;
        }
        String model = LmStudioDefaults.MODEL;
        String saved = session.getLmStudioCommandModel();
        if (saved != null && !saved.isBlank() && !saved.strip().equalsIgnoreCase(model)) {
            say("the saved Model is " + saved.strip() + ", not " + model + ". Start LM Studio and load it yourself.");
            return;
        }
        Optional<Path> lms = LmStudioHome.locate().installedLms();
        if (lms.isEmpty()) {
            say("no LM Studio installed on this PC, so it is not started. Start it and load the model yourself.");
            return;
        }
        LocalLmStudioMachine machine = new LocalLmStudioMachine(LiveTestLmStudio::lmsLine);
        boolean alreadyUp = machine.isServerAnswering();
        // WHY a stop that is never registered for one already running: the developer started it, and it is theirs.
        LmStudioExitStop exitStop = alreadyUp
                ? new LmStudioExitStop(hook -> { }, hook -> true)
                : LmStudioExitStop.INSTANCE;
        say((alreadyUp ? "LM Studio already running" : "starting LM Studio") + ", loading " + model + " ...");
        LmStudioHost host = new LmStudioHost(lms.get(), machine, exitStop, event -> { });
        host.start();
        say(machine.isServerAnswering()
                ? model + " is being served" + (alreadyUp ? "." : "; LM Studio stops when the tests end.")
                : "LM Studio did not start - see the log above. The suite will fail to reach it.");
    }

    private static void lmsLine(String line) {
        // WHY: lms load redraws a progress line many times a second, which would bury the test output.
        if (LoadProgressLine.percent(line).isPresent()) return;
        System.out.println("lms: " + line);
    }

    private static void say(String line) {
        System.out.println("Live-test LM Studio: " + line);
    }
}
