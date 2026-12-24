package elite.intel.db.managers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The groups folded away (migration 21001): open until folded, each remembered on its own.
 */
class FoldedGroupsManagerTest {

    private static final String COMBAT = "announcements.group.combat";
    private static final String GENERAL = "announcements.group.general";

    private final FoldedGroupsManager groups = FoldedGroupsManager.getInstance();

    @AfterEach
    void unfoldAll() {
        groups.setFolded(COMBAT, false);
        groups.setFolded(GENERAL, false);
    }

    @Test
    void aFoldedGroupIsRememberedUntilItIsUnfolded() {
        assertFalse(groups.isFolded(COMBAT));

        groups.setFolded(COMBAT, true);
        groups.setFolded(COMBAT, true);

        assertTrue(groups.isFolded(COMBAT));
        assertFalse(groups.isFolded(GENERAL));

        groups.setFolded(COMBAT, false);
        assertFalse(groups.isFolded(COMBAT));
    }
}
