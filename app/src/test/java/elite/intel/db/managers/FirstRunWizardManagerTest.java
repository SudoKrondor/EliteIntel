package elite.intel.db.managers;

import elite.intel.db.dao.FirstRunWizardDao;
import elite.intel.db.util.Database;
import elite.intel.setup.FirstRunStep;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Where the first-run setup wizard stands (docs/FIRST_RUN_WIZARD.md, <em>When it runs</em>).
 */
class FirstRunWizardManagerTest {

    private final FirstRunWizardManager wizard = FirstRunWizardManager.getInstance();

    @BeforeEach
    @AfterEach
    void done() {
        wizard.markDone();
    }

    /** What every existing install gets from migration 20001: the wizard never runs on an upgrade. */
    @Test
    void anInstallThatWasNotMarkedNeverSeesTheWizard() {
        assertFalse(wizard.isNeeded());
        assertEquals(Optional.empty(), wizard.reachedStep());
    }

    @Test
    void aFreshInstallStartsAtTheFirstScreen() {
        wizard.markNeeded();

        assertTrue(wizard.isNeeded());
        assertEquals(Optional.empty(), wizard.reachedStep());
    }

    @Test
    void theScreenReachedIsWhereTheNextStartResumes() {
        wizard.markNeeded();

        wizard.saveStep(FirstRunStep.READY);

        assertEquals(Optional.of(FirstRunStep.READY), wizard.reachedStep());
    }

    @Test
    void leavingTheLastScreenEndsTheWizard() {
        wizard.markNeeded();
        wizard.saveStep(FirstRunStep.READY);

        wizard.markDone();

        assertFalse(wizard.isNeeded());
        assertEquals(Optional.empty(), wizard.reachedStep());
    }

    /** A screen a later version dropped: setup must still be finishable, so it starts again. */
    @Test
    void aScreenThisVersionDoesNotHaveStartsAgain() {
        wizard.markNeeded();
        Database.withDao(FirstRunWizardDao.class, dao -> {
            dao.saveStep("A_SCREEN_SINCE_REMOVED");
            return Void.TYPE;
        });

        assertEquals(Optional.empty(), wizard.reachedStep());
        assertTrue(wizard.isNeeded());
    }
}
