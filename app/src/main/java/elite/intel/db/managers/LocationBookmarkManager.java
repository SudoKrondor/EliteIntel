package elite.intel.db.managers;

import elite.intel.db.dao.LocationBookmarkDao;
import elite.intel.db.util.Database;
import elite.intel.gameapi.bookmarks.LocationBookmark;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The commander's bookmarks, numbered the way the card shows them: 1 is the top of the list.
 * <p>
 * The commander arranges the list on the Bookmarks page, so a page of the card holds what they put there. A
 * new bookmark goes to the bottom, where it moves nothing they arranged.
 * <p>
 * The number is a position, not an id. Deleting a bookmark closes the gap, so the commander never meets a
 * missing number - the card is always the reference for what a number means right now.
 */
public final class LocationBookmarkManager {

    private static final LocationBookmarkManager INSTANCE = new LocationBookmarkManager();

    /**
     * What saving did: the bookmark's number on the list, and whether it was already there.
     */
    public record Saved(int number, boolean alreadyBookmarked) {
    }

    private LocationBookmarkManager() {
    }

    public static LocationBookmarkManager getInstance() {
        return INSTANCE;
    }

    /**
     * Saves a place, unless the same place is already on the list - then that bookmark's number is returned and
     * nothing is written.
     */
    public synchronized Saved save(LocationBookmark bookmark) {
        List<LocationBookmark> all = inOrder();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).samePlaceAs(bookmark)) return new Saved(i + 1, true);
        }
        insert(bookmark);
        return new Saved(all.size() + 1, false);
    }

    /**
     * Adds bookmarks from an export file, skipping any place already on the list - or already earlier in the
     * same file. They go to the bottom of the list in the order the file had them. A category that differs only in
     * case from one already in use comes in under that one's spelling.
     *
     * @return how many were added
     */
    public synchronized int importAll(List<LocationBookmark> incoming) {
        List<LocationBookmark> known = new ArrayList<>(inOrder());
        List<LocationBookmark> fresh = new ArrayList<>();
        for (LocationBookmark read : incoming) {
            if (known.stream().anyMatch(read::samePlaceAs)) continue;
            LocationBookmark bookmark =
                    read.withCategory(LocationBookmark.spelledAs(read.category(), categoriesOf(known)));
            known.add(bookmark);
            fresh.add(bookmark);
        }
        fresh.forEach(this::insert);
        return fresh.size();
    }

    /**
     * Puts these bookmarks in a category, by row id, in one transaction; a blank category takes them out of the one
     * they were in. A category already in use that differs only in case keeps its spelling (see
     * {@link LocationBookmark#spelledAs}).
     */
    public synchronized void setCategory(Collection<Long> ids, String category) {
        String stored = LocationBookmark.spelledAs(LocationBookmark.storedCategory(category), categoriesExcept(ids));
        Database.withDao(LocationBookmarkDao.class, dao -> {
            dao.setCategoryOfAll(ids, stored);
            return null;
        });
    }

    /**
     * Saves what the bookmark dialog changed - the name and the category - in one transaction. A blank name takes
     * the rename back, and a blank category takes it out of its category.
     */
    public synchronized void update(long id, String displayName, String category) {
        String stored = LocationBookmark.spelledAs(LocationBookmark.storedCategory(category),
                categoriesExcept(List.of(id)));
        Database.withDao(LocationBookmarkDao.class, dao -> {
            dao.update(id, LocationBookmark.storedName(displayName), stored);
            return null;
        });
    }

    /**
     * The categories the other bookmarks carry.
     * <p>
     * WHY leave out the rows being changed: retyping every bookmark of a category in another case is how the user
     * changes its spelling, and their own old spelling must not win over it.
     */
    private List<String> categoriesExcept(Collection<Long> ids) {
        return categoriesOf(inOrder().stream().filter(b -> !ids.contains(b.id())).toList());
    }

    private static List<String> categoriesOf(List<LocationBookmark> bookmarks) {
        return bookmarks.stream().map(LocationBookmark::category).filter(Objects::nonNull).toList();
    }

    /**
     * Deletes these bookmarks, by row id - the commander picked them on the list, not by number.
     */
    public synchronized void deleteAll(Collection<Long> ids) {
        Database.withDao(LocationBookmarkDao.class, dao -> {
            ids.forEach(dao::delete);
            return null;
        });
    }

    private void insert(LocationBookmark bookmark) {
        Database.withDao(LocationBookmarkDao.class, dao -> {
            dao.insert(bookmark.kind().name(), bookmark.starSystem(), bookmark.stationName(),
                    bookmark.planetName(), bookmark.latitude(), bookmark.longitude(), bookmark.displayName(),
                    bookmark.category(), System.currentTimeMillis());
            return null;
        });
    }

    /**
     * Moves a bookmark one place up the list (toward number 1), or down. Nothing happens at either end.
     *
     * @return whether it moved
     */
    public synchronized boolean move(long id, boolean up) {
        List<LocationBookmark> all = inOrder();
        int from = indexOf(all, id);
        int to = up ? from - 1 : from + 1;
        if (from < 0 || to < 0 || to >= all.size()) return false;
        long neighbour = all.get(to).id();
        Database.withDao(LocationBookmarkDao.class, dao -> {
            dao.swap(id, neighbour);
            return null;
        });
        return true;
    }

    private static int indexOf(List<LocationBookmark> all, long id) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).id() == id) return i;
        }
        return -1;
    }

    public List<LocationBookmark> inOrder() {
        return Database.withDao(LocationBookmarkDao.class, LocationBookmarkDao::inOrder);
    }

    public int count() {
        return Database.withDao(LocationBookmarkDao.class, LocationBookmarkDao::count);
    }

    /**
     * The bookmark at this number on the list, or empty when there is none.
     */
    public Optional<LocationBookmark> byNumber(int number) {
        List<LocationBookmark> all = inOrder();
        if (number < 1 || number > all.size()) return Optional.empty();
        return Optional.of(all.get(number - 1));
    }

    /**
     * Deletes the bookmark at this number, returning what was deleted, or empty when there was none.
     */
    public synchronized Optional<LocationBookmark> delete(int number) {
        Optional<LocationBookmark> doomed = byNumber(number);
        doomed.ifPresent(bookmark -> Database.withDao(LocationBookmarkDao.class, dao -> dao.delete(bookmark.id())));
        return doomed;
    }
}
