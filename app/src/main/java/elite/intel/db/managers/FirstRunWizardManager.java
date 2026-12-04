package elite.intel.db.managers;

import elite.intel.db.dao.FirstRunWizardDao;
import elite.intel.db.util.Database;
import elite.intel.setup.FirstRunStep;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

/**
 * Where the first-run setup wizard stands (docs/FIRST_RUN_WIZARD.md, <em>When it runs</em>), read and written
 * through {@link FirstRunWizardDao}: whether it still has to run, and the screen it reached.
 * <p>
 * Only these two are stored. A step the commander skipped is read from the real state (the LLM setting, BindForge's
 * first-time startup flag), which the main window already reminds them of.
 */
public class FirstRunWizardManager {

    private static final Logger log = LogManager.getLogger(FirstRunWizardManager.class);

    private static volatile FirstRunWizardManager instance;

    private FirstRunWizardManager() {
        // Private constructor to prevent instantiation
    }

    public static FirstRunWizardManager getInstance() {
        if (instance == null) {
            synchronized (FirstRunWizardManager.class) {
                if (instance == null) {
                    instance = new FirstRunWizardManager();
                }
            }
        }
        return instance;
    }

    public boolean isNeeded() {
        return Database.withDao(FirstRunWizardDao.class, FirstRunWizardDao::isNeeded);
    }

    /** A fresh install: the wizard runs from its first screen. */
    public void markNeeded() {
        Database.withDao(FirstRunWizardDao.class, dao -> {
            dao.markNeeded();
            return Void.TYPE;
        });
    }

    /**
     * The screen to resume at, or empty when the wizard has not left its first screen yet.
     * <p>
     * WHY empty for a name no {@link FirstRunStep} has: a later version may drop a screen, and an install that stopped
     * on it must still be able to finish setup. Starting again from the first screen costs a few clicks.
     */
    public Optional<FirstRunStep> reachedStep() {
        String stored = Database.withDao(FirstRunWizardDao.class, FirstRunWizardDao::step);
        if (stored == null) return Optional.empty();
        try {
            return Optional.of(FirstRunStep.valueOf(stored));
        } catch (IllegalArgumentException unknown) {
            log.warn("First-run wizard reached a screen this version does not have ({}), starting again", stored);
            return Optional.empty();
        }
    }

    public void saveStep(FirstRunStep step) {
        Database.withDao(FirstRunWizardDao.class, dao -> {
            dao.saveStep(step.name());
            return Void.TYPE;
        });
    }

    /** The commander left the last screen: the wizard never runs again. */
    public void markDone() {
        Database.withDao(FirstRunWizardDao.class, dao -> {
            dao.markDone();
            return Void.TYPE;
        });
    }
}
