package elite.intel.db.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

/**
 * Where the first-run setup wizard stands (docs/FIRST_RUN_WIZARD.md). One row, at {@code id = 1}, created by
 * {@code 20001__first_run_wizard.sql}.
 * <p>
 * Callers go through {@link elite.intel.db.managers.FirstRunWizardManager}.
 */
public interface FirstRunWizardDao {

    @SqlQuery("SELECT needed FROM first_run_wizard WHERE id = 1")
    boolean isNeeded();

    /** The screen reached, by its {@code FirstRunStep} name, or {@code null} before the first screen was left. */
    @SqlQuery("SELECT step FROM first_run_wizard WHERE id = 1")
    String step();

    @SqlUpdate("UPDATE first_run_wizard SET needed = 1, step = NULL WHERE id = 1")
    void markNeeded();

    @SqlUpdate("UPDATE first_run_wizard SET step = :step WHERE id = 1")
    void saveStep(@Bind("step") String step);

    @SqlUpdate("UPDATE first_run_wizard SET needed = 0, step = NULL WHERE id = 1")
    void markDone();
}
