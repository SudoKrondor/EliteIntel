package elite.intel.db.dao;

import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.Define;
import org.jdbi.v3.sqlobject.statement.SqlQuery;

import java.util.List;

/**
 * The ship module catalogue: the English names Spansh matches an outfitting search on.
 * <p>
 * Spansh knows module names in English only, so the English {@code name} is what every search sends. Each
 * game-client language has EDDI's name beside it ({@code name_<lang>_community}, migration 20005), only
 * so a commander who says the module in their language is understood (see
 * {@code FuzzySearch#fuzzyShipModuleMatch}). Special variants EDDI does not list have no translation.
 */
public interface ShipModuleDao {

    @SqlQuery("SELECT LOWER(name) FROM ship_modules ORDER BY name")
    List<String> getAllNamesLowerCase();

    @SqlQuery("SELECT name FROM ship_modules ORDER BY name")
    List<String> getAllNames();

    @SqlQuery("SELECT name FROM ship_modules WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    String getOriginalCase(@Bind("name") String name);

    /**
     * Every translated name in one language column, lower-cased, for fuzzy matching.
     */
    @SqlQuery("SELECT DISTINCT LOWER(<col>) FROM ship_modules WHERE <col> IS NOT NULL ORDER BY 1")
    List<String> getAllLocalizedNamesLowerCase(@Define("col") String col);

    /**
     * The English name behind a translated one, spaces and case aside, or null.
     */
    @SqlQuery("SELECT name FROM ship_modules"
            + " WHERE REPLACE(LOWER(<col>), ' ', '') = REPLACE(LOWER(:name), ' ', '')"
            + " ORDER BY name LIMIT 1")
    String getEnglishByLocalizedName(@Define("col") String col, @Bind("name") String name);

    /**
     * Every spelling of a module the catalogue holds, spaces and case aside: the Mk II passenger cabins are
     * filed under both "Mk II" and "MkII", and a search sent with one of them misses every station Spansh
     * filed under the other. The given name always leads.
     */
    @SqlQuery("SELECT name FROM ship_modules"
            + " WHERE REPLACE(LOWER(name), ' ', '') = REPLACE(LOWER(:name), ' ', '')"
            + " ORDER BY CASE WHEN name = :name THEN 0 ELSE 1 END, name")
    List<String> getSpellings(@Bind("name") String name);
}
