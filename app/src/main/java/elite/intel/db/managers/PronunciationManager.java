package elite.intel.db.managers;

import elite.intel.ai.mouth.Pronunciation;
import elite.intel.ai.mouth.PronunciationList;
import elite.intel.db.dao.PronunciationDao;
import elite.intel.db.util.Database;
import elite.intel.i18n.Language;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The commander's pronunciation list (see {@link Pronunciation}), read and written through
 * {@link PronunciationDao}.
 * <p>
 * WHY a cache: the local voice respells every request it speaks. The table is small and only this manager writes
 * it, so it is read once and kept in memory, one {@link PronunciationList} per language. A write goes to the
 * database first and then swaps in new lists, so a reader never sees a half-made one.
 */
public class PronunciationManager {

    private static final Logger log = LogManager.getLogger(PronunciationManager.class);

    private static volatile PronunciationManager instance;

    /**
     * Each language's list; a language that is not here has none. {@code null} until first read.
     */
    private volatile Map<Language, PronunciationList> cache;

    private PronunciationManager() {
    }

    public static PronunciationManager getInstance() {
        if (instance == null) {
            synchronized (PronunciationManager.class) {
                if (instance == null) {
                    instance = new PronunciationManager();
                }
            }
        }
        return instance;
    }

    /**
     * Reads the table into memory if it is not there yet, so the first {@link #respelling} does not.
     */
    public void load() {
        lists();
    }

    /**
     * {@code text} as the voice should say it in {@code language}, and the words of it that changed.
     */
    public PronunciationList.Respelling respelling(String text, Language language) {
        return listOf(language).respelling(text);
    }

    /**
     * The language's entries, by word.
     */
    public List<Pronunciation> entries(Language language) {
        return listOf(language).entries();
    }

    /**
     * The entry for {@code written} in {@code language}, whatever its capitals or hyphens.
     */
    public Optional<Pronunciation> find(Language language, String written) {
        String key = Pronunciation.keyOf(written);
        return entries(language).stream().filter(entry -> entry.key().equals(key)).findFirst();
    }

    /**
     * Adds the entry, or changes the respelling of its word if the language has it already.
     */
    public synchronized void save(Pronunciation entry) {
        Database.withDao(PronunciationDao.class, dao -> {
            dao.save(entry.language().name(), entry.key(), entry.written(), entry.spoken());
            return null;
        });
        reload();
    }

    /**
     * Puts {@code entry} in the place of {@code old}, whose word it may change.
     *
     * @throws RuntimeException when another entry of the language has the new word: nothing is changed then
     */
    public synchronized void replace(Pronunciation old, Pronunciation entry) {
        if (old.language() != entry.language()) {
            throw new IllegalArgumentException("An entry cannot move from " + old.language() + " to " + entry.language());
        }
        Database.withDao(PronunciationDao.class, dao -> {
            dao.replace(entry.language().name(), old.key(), entry.key(), entry.written(), entry.spoken());
            return null;
        });
        reload();
    }

    public synchronized void delete(Pronunciation entry) {
        Database.withDao(PronunciationDao.class, dao -> {
            dao.delete(entry.language().name(), entry.key());
            return null;
        });
        reload();
    }

    private PronunciationList listOf(Language language) {
        return lists().getOrDefault(language, PronunciationList.EMPTY);
    }

    private Map<Language, PronunciationList> lists() {
        Map<Language, PronunciationList> loaded = cache;
        if (loaded != null) return loaded;
        synchronized (this) {
            if (cache == null) reload();
            return cache;
        }
    }

    private synchronized void reload() {
        Map<Language, Map<String, Pronunciation>> byLanguage = new EnumMap<>(Language.class);
        for (PronunciationDao.Row row : Database.withDao(PronunciationDao.class, PronunciationDao::all)) {
            readable(row).ifPresent(entry -> addUnlessListed(byLanguage, entry));
        }
        Map<Language, PronunciationList> lists = new EnumMap<>(Language.class);
        byLanguage.forEach((language, entries) ->
                lists.put(language, new PronunciationList(List.copyOf(entries.values()))));
        cache = Map.copyOf(lists);
    }

    /**
     * The row as an entry, or nothing when this version cannot read it.
     * <p>
     * WHY skipped, not thrown: the voice loads the list before it starts and respells every line with it. A row a
     * later version can no longer read - a language that was removed (RU and UK once were), a rule for what may be
     * typed made stricter - must cost the commander that one respelling, not the voice.
     */
    private static Optional<Pronunciation> readable(PronunciationDao.Row row) {
        try {
            return Optional.of(new Pronunciation(Language.valueOf(row.language()), row.written(), row.spoken()));
        } catch (IllegalArgumentException unreadable) {
            log.error("Pronunciation list: skipped a row this version cannot read: {} \"{}\" -> \"{}\"",
                    row.language(), row.written(), row.spoken(), unreadable);
            return Optional.empty();
        }
    }

    /**
     * WHY a second row for a word is skipped: the key a word is told apart by may change between versions, so two rows
     * stored apart can become the same word, and one list cannot hold both. The first one read is kept.
     */
    private static void addUnlessListed(Map<Language, Map<String, Pronunciation>> byLanguage, Pronunciation entry) {
        Pronunciation listed = byLanguage.computeIfAbsent(entry.language(), unused -> new LinkedHashMap<>())
                .putIfAbsent(entry.key(), entry);
        if (listed != null) {
            log.error("Pronunciation list: skipped \"{}\", a second row for the word \"{}\" in {}",
                    entry.written(), listed.written(), entry.language());
        }
    }
}
