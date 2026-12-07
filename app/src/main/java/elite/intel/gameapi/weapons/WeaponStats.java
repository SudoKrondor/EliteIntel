package elite.intel.gameapi.weapons;

import com.google.gson.JsonParseException;
import elite.intel.util.json.GsonFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A stock weapon's figures, by journal code, from the bundled {@code ship-data/weapon-stats.json}.
 * <p>
 * WHY a bundled table: the journal gives a weapon's stats only for what engineering changed, so a stock weapon's
 * damage and rate of fire come from coriolis-data (game data, Frontier's - see
 * {@code META-INF/licenses/coriolis-data.txt}), trimmed to what the DPS formula reads by
 * {@code scripts/build_weapon_stats.py} at the commit FrameShift Command pins, so both apps give a build the same
 * DPS. See docs/SHIP_DPS.md.
 */
public final class WeaponStats {

    private static final Logger log = LogManager.getLogger(WeaponStats.class);
    static final String RESOURCE = "/ship-data/weapon-stats.json";

    /**
     * One weapon. {@code damage} is per shot, or per second for a {@code continuous} weapon (beam and mining
     * lasers), which then has no {@code fireint}. A figure the weapon does not have is null.
     */
    public record Stats(String symbol, double damage, Double fireint, Integer burst, Double burstrof,
                        Integer roundspershot, Double charge, boolean continuous) {
    }

    private WeaponStats() {
    }

    /** The stock figures of the weapon with this journal code, raw ({@code hpt_beamlaser_gimbal_large}) or stored. */
    public static Optional<Stats> of(String journalCode) {
        if (journalCode == null) {
            return Optional.empty();
        }
        String key = String.join("_", journalCode.strip().toLowerCase(Locale.ROOT).split("[_\\s]+"));
        return Optional.ofNullable(Table.WEAPONS.get(key));
    }

    /**
     * Whether this experimental effect (by code, "special_distortion_field") changes a weapon's damage or rate of
     * fire. WHY it matters: the journal lists an engineered weapon's new values only for what its blueprint changes,
     * so such an effect on a blueprint that leaves damage alone changes the DPS without the journal saying so.
     */
    public static boolean changesDps(String experimentalEffect) {
        return experimentalEffect != null && Table.DAMAGE_EFFECTS.contains(experimentalEffect.strip().toLowerCase(Locale.ROOT));
    }

    /** How many weapons the table holds; zero only when the resource could not be read. */
    static int size() {
        return Table.WEAPONS.size();
    }

    /** Read on first use. */
    private static final class Table {
        static final File FILE = read();
        static final Map<String, Stats> WEAPONS = weapons(FILE);
        static final Set<String> DAMAGE_EFFECTS = FILE.damageEffects() == null ? Set.of()
                : FILE.damageEffects().stream().map(e -> e.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());
    }

    private record File(String commit, List<String> damageEffects, List<Row> weapons) {
    }

    private static final File EMPTY = new File(null, List.of(), List.of());

    private record Row(String symbol, double damage, Double fireint, Integer burst, Double burstrof,
                       Integer roundspershot, Double charge, Boolean continuous) {
    }

    /*
     * WHY an empty table rather than an exception when the bundled file is missing or unreadable: a packaging bug,
     * logged as an error, but it must not take down what reads the table - the loadout query also answers every
     * module question, and the fleet grid is built on the event thread. Each weapon is then reported unknown, never
     * given a made-up figure. WeaponStatsTest fails the build if the table cannot be read.
     */
    private static File read() {
        try (InputStream in = WeaponStats.class.getResourceAsStream(RESOURCE)) {
            if (in == null) {
                log.error("Weapon stats table {} is missing; no weapon's DPS can be worked out", RESOURCE);
                return EMPTY;
            }
            File file = GsonFactory.getGson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), File.class);
            if (file == null) {
                log.error("Weapon stats table {} is empty; no weapon's DPS can be worked out", RESOURCE);
                return EMPTY;
            }
            log.debug("Loaded {} weapons' stock figures (coriolis-data {})",
                    file.weapons() == null ? 0 : file.weapons().size(), file.commit());
            return file;
        } catch (IOException | JsonParseException e) {
            log.error("Failed to read weapon stats table {}; no weapon's DPS can be worked out", RESOURCE, e);
            return EMPTY;
        }
    }

    private static Map<String, Stats> weapons(File file) {
        Map<String, Stats> weapons = new HashMap<>();
        if (file.weapons() != null) {
            for (Row row : file.weapons()) {
                weapons.put(row.symbol(), new Stats(row.symbol(), row.damage(), row.fireint(), row.burst(),
                        row.burstrof(), row.roundspershot(), row.charge(), Boolean.TRUE.equals(row.continuous())));
            }
        }
        return weapons;
    }
}
