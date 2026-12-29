package elite.intel.db;

import elite.intel.db.dao.CommodityDao;
import elite.intel.db.dao.MaterialNameDao;
import elite.intel.gameapi.GameLanguage;
import elite.intel.i18n.Language;

import java.util.Optional;


/**
 * Which column of the material and commodity catalogues holds a display name in a given language.
 * <p>
 * The catalogues are keyed by the journal symbol and carry one name column per language. Two callers
 * need the same mapping and must never disagree: the fuzzy readers, which look a spoken word up in the
 * commander's language, and the learners, which file a name the journal just supplied under the
 * <em>game client's</em> language - the one it was written in. The client language is a de-facto anchor:
 * the app language is a click to change, the game's is a reinstall.
 * <p>
 * Writers take a column ({@link #material}, {@link #commodity}); readers take a spoken-form expression
 * ({@link #materialSpoken}, {@link #commoditySpoken}), which differs for English only: the English column
 * of a learned row may hold the bare symbol as a stand-in (see migration 01054), and the expression hides it.
 */
public final class NameColumns {

    private NameColumns() {
    }

    /**
     * The {@code material_names} column for a language. English is the {@code name} column.
     */
    public static String material(Language lang) {
        return switch (lang) {
            case DE -> "name_de";
            case FR -> "name_fr";
            case ES -> "name_es";
            case RU -> "name_ru";
            case UK -> "name_uk";
            case PL -> "name_pl";
            case IT -> "name_it";
            case PT -> "name_pt";
            case PTBZ -> "name_ptbz";
            default -> "name";
        };
    }

    /**
     * The {@code commodities} column for a language. English is the {@code commodity} column.
     */
    public static String commodity(Language lang) {
        return switch (lang) {
            case DE -> "commodity_de";
            case FR -> "commodity_fr";
            case ES -> "commodity_es";
            case RU -> "commodity_ru";
            case UK -> "commodity_uk";
            case PL -> "commodity_pl";
            case IT -> "commodity_it";
            case PT -> "commodity_pt";
            case PTBZ -> "commodity_ptbz";
            default -> "commodity";
        };
    }

    /**
     * The SQL expression that reads a material's spoken name in a language - the column, or for English
     * {@link MaterialNameDao#ENGLISH_NAME}, so a learned row's symbol stand-in reads as no name at all.
     * Where the column is empty, a language with a game client falls back to EDDI's community name
     * (migration 20005). The learners write the column itself, so the game's own name, once seen, wins.
     */
    public static String materialSpoken(Language lang) {
        if (lang == Language.EN) return MaterialNameDao.ENGLISH_NAME;
        String column = material(lang);
        return hasCommunityName(lang) ? "COALESCE(" + column + ", " + column + "_community)" : column;
    }

    /**
     * The SQL expression that reads a commodity's spoken name in a language - see {@link #materialSpoken}.
     */
    public static String commoditySpoken(Language lang) {
        if (lang == Language.EN) return CommodityDao.ENGLISH_NAME;
        String column = commodity(lang);
        return hasCommunityName(lang) ? "COALESCE(" + column + ", " + column + "_community)" : column;
    }

    /**
     * The {@code ship_modules} column holding a module's name in a language, from EDDI (migration 20005), or
     * empty for English, the catalogue's own {@code name}, and for a language with no game client.
     */
    public static Optional<String> moduleCommunity(Language lang) {
        return lang != Language.EN && hasCommunityName(lang)
                ? Optional.of("name_" + lang.name().toLowerCase() + "_community")
                : Optional.empty();
    }

    /**
     * Whether migration 20005 gave the language a {@code _community} column: every language the game ships
     * a client in, and European Portuguese, which reads the Brazilian client's names. Italian, Ukrainian
     * and Polish have no client, so EDDI has no names for them.
     */
    private static boolean hasCommunityName(Language lang) {
        return switch (lang) {
            case DE, FR, ES, RU, PT, PTBZ -> true;
            default -> false;
        };
    }

    /**
     * The expression that reads the word the game client shows for a material. An unknown client language
     * reads as English: for a reader, a wrong guess costs nothing worse than an English word.
     */
    public static String gameMaterialSpoken() {
        return materialSpoken(GameLanguage.getInstance().language().orElse(Language.EN));
    }

    public static String gameCommoditySpoken() {
        return commoditySpoken(GameLanguage.getInstance().language().orElse(Language.EN));
    }
}
