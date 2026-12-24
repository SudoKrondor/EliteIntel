package elite.intel.db.managers;

import elite.intel.db.dao.FoldedGroupsDao;
import elite.intel.db.util.Database;

/**
 * Which groups of checkboxes the user has folded away, so a page opens the way it was left.
 */
public final class FoldedGroupsManager {

    private static volatile FoldedGroupsManager instance;

    private FoldedGroupsManager() {
        // Private constructor to prevent instantiation
    }

    public static FoldedGroupsManager getInstance() {
        if (instance == null) {
            synchronized (FoldedGroupsManager.class) {
                if (instance == null) {
                    instance = new FoldedGroupsManager();
                }
            }
        }
        return instance;
    }

    public boolean isFolded(String groupKey) {
        return Database.withDao(FoldedGroupsDao.class, dao -> dao.count(groupKey) > 0);
    }

    public void setFolded(String groupKey, boolean folded) {
        Database.withDao(FoldedGroupsDao.class, dao -> {
            if (folded) {
                dao.fold(groupKey);
            } else {
                dao.unfold(groupKey);
            }
            return Void.TYPE;
        });
    }
}
