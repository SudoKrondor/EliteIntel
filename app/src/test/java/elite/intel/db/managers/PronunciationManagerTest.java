package elite.intel.db.managers;

import elite.intel.ai.mouth.Pronunciation;
import elite.intel.db.dao.PronunciationDao;
import elite.intel.db.util.Database;
import elite.intel.i18n.Language;
import org.jdbi.v3.core.Handle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PronunciationManagerTest {

    private final PronunciationManager pronunciations = PronunciationManager.getInstance();

    /**
     * WHY the table first: a row the manager skipped is in no list, so only SQL removes it. The deletes after it then
     * reload the emptied table, so the next test starts from an empty list.
     */
    @AfterEach
    void forgetTheEntriesMade() {
        try (Handle handle = Database.init()) {
            handle.execute("DELETE FROM pronunciation");
        }
        for (Language language : Language.values()) {
            pronunciations.entries(language).forEach(pronunciations::delete);
        }
    }

    @Test
    void aSavedEntryRespellsInItsOwnLanguageOnly() {
        pronunciations.save(Pronunciation.of(Language.EN, "Gray", "Grey"));

        assertEquals("Landing at Grey.", pronunciations.respelling("Landing at GRAY.", Language.EN).text());
        assertEquals("Landing at GRAY.", pronunciations.respelling("Landing at GRAY.", Language.DE).text());
    }

    @Test
    void savingAWordAgainChangesItsRespelling() {
        pronunciations.save(Pronunciation.of(Language.EN, "Gray", "Grey"));

        pronunciations.save(Pronunciation.of(Language.EN, "GRAY", "Gree"));

        assertEquals(List.of(Pronunciation.of(Language.EN, "GRAY", "Gree")), pronunciations.entries(Language.EN));
    }

    @Test
    void replacingAnEntryCanChangeItsWord() {
        Pronunciation old = Pronunciation.of(Language.EN, "Achenar", "ack en ar");
        pronunciations.save(old);

        pronunciations.replace(old, Pronunciation.of(Language.EN, "Achernar", "ack er nar"));

        assertEquals(List.of(Pronunciation.of(Language.EN, "Achernar", "ack er nar")),
                pronunciations.entries(Language.EN));
    }

    /**
     * The dialog never asks for this: it selects the entry that has the word instead. Should anything else ask, the
     * other entry must not be written over.
     */
    @Test
    void anEntryCannotBeReplacedOntoAnotherEntrysWord() {
        Pronunciation gray = Pronunciation.of(Language.EN, "Gray", "Grey");
        Pronunciation grey = Pronunciation.of(Language.EN, "Grey", "Gray");
        pronunciations.save(gray);
        pronunciations.save(grey);

        assertThrows(RuntimeException.class,
                () -> pronunciations.replace(grey, Pronunciation.of(Language.EN, "GRAY", "Gree")));

        // A save reads the table again, so this sees what the database kept, not the list in memory.
        Pronunciation lave = Pronunciation.of(Language.EN, "Lave", "lah vay");
        pronunciations.save(lave);
        assertEquals(List.of(gray, grey, lave), pronunciations.entries(Language.EN));
    }

    @Test
    void aDeletedEntryNoLongerRespells() {
        Pronunciation entry = Pronunciation.of(Language.EN, "Gray", "Grey");
        pronunciations.save(entry);

        pronunciations.delete(entry);

        assertTrue(pronunciations.entries(Language.EN).isEmpty());
        assertEquals("GRAY", pronunciations.respelling("GRAY", Language.EN).text());
    }

    /**
     * A later version may drop a language or tighten what an entry may hold. The rows it cannot read are skipped, and
     * the rest of the list still speaks: the voice loads the list before it starts.
     */
    @Test
    void aRowThisVersionCannotReadCostsOnlyThatRow() {
        Database.withDao(PronunciationDao.class, dao -> {
            dao.save("KLINGON", "gray", "Gray", "Grey");
            dao.save("EN", "lave", "Lave.", "lah vay");
            return null;
        });

        Pronunciation achenar = Pronunciation.of(Language.EN, "Achenar", "ack en ar");
        pronunciations.save(achenar);

        assertEquals(List.of(achenar), pronunciations.entries(Language.EN));
        assertEquals("Jump to Ack en ar.", pronunciations.respelling("Jump to Achenar.", Language.EN).text());
    }

    /**
     * Two rows stored apart can become the same word when a later version tells words apart differently. One list
     * cannot hold both, so the first one read is kept, and the voice still starts.
     */
    @Test
    void aSecondRowForTheSameWordIsSkipped() {
        Database.withDao(PronunciationDao.class, dao -> {
            dao.save("EN", "grey", "Grey", "gray");
            dao.save("EN", "grey as once keyed", "GREY", "gree");
            return null;
        });

        Pronunciation achenar = Pronunciation.of(Language.EN, "Achenar", "ack en ar");
        pronunciations.save(achenar);

        List<Pronunciation> entries = pronunciations.entries(Language.EN);
        assertEquals(2, entries.size(), entries.toString());
        assertEquals(List.of("achenar", "grey"), entries.stream().map(Pronunciation::key).toList());
    }

    @Test
    void aWordIsFoundWhateverItsCapitalsOrHyphens() {
        pronunciations.save(Pronunciation.of(Language.RU, "Лаве-Два", "лаве два"));

        assertEquals(Optional.of(Pronunciation.of(Language.RU, "Лаве-Два", "лаве два")),
                pronunciations.find(Language.RU, "лаве два"));
        assertEquals(Optional.empty(), pronunciations.find(Language.UK, "лаве два"));
    }
}
