package elite.intel.gameapi.fuel;

import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the game does not put in the Loadout about a frame shift drive: its power constant, how much fuel one
 * jump can take when the drive is not engineered, and how far a Guardian FSD Booster adds.
 * <p>
 * Every number here was fitted from real {@code FSDJump}s (Alan's journal archive, 2017-2026, 9,322 jumps)
 * and agrees with the published module data where that exists. See {@code docs/REFUEL_STOPS.md}.
 * <p>
 * Items are matched in either spelling the app meets: the journal's own ({@code int_hyperdrive_size5_class5})
 * and the one {@code LoadoutConverter} stores ({@code Int Hyperdrive Size5 Class5}).
 */
public final class FsdConstants {

    private static final Pattern SIZE_AND_CLASS = Pattern.compile("size(\\d)_class(\\d)");
    private static final Pattern SIZE = Pattern.compile("size(\\d)");

    /**
     * The power constant by drive size, the same for standard and SCO drives.
     */
    private static final Map<Integer, Double> POWER_BY_SIZE = Map.of(
            2, 2.00, 3, 2.15, 4, 2.30, 5, 2.45, 6, 2.60, 7, 2.75);

    /**
     * The size 8 SCO Mk II breaks the pattern of the others (+0.15 a size would make it 2.90). Fitted over 115
     * jumps of a Type-11 Prospector.
     */
    private static final double POWER_SIZE8_MK2 = 2.50;

    /**
     * Stock fuel per jump of a standard drive, by size and class (class 1 = E, 5 = A).
     */
    private static final Map<String, Double> STANDARD_MAX_FUEL = Map.ofEntries(
            Map.entry("2-1", 0.6), Map.entry("2-2", 0.6), Map.entry("2-3", 0.6), Map.entry("2-4", 0.8), Map.entry("2-5", 0.9),
            Map.entry("3-1", 1.2), Map.entry("3-2", 1.2), Map.entry("3-3", 1.2), Map.entry("3-4", 1.5), Map.entry("3-5", 1.8),
            Map.entry("4-1", 2.0), Map.entry("4-2", 2.0), Map.entry("4-3", 2.0), Map.entry("4-4", 2.5), Map.entry("4-5", 3.0),
            Map.entry("5-1", 3.3), Map.entry("5-2", 3.3), Map.entry("5-3", 3.3), Map.entry("5-4", 4.1), Map.entry("5-5", 5.0),
            Map.entry("6-1", 5.3), Map.entry("6-2", 5.3), Map.entry("6-3", 5.3), Map.entry("6-4", 6.6), Map.entry("6-5", 8.0),
            Map.entry("7-1", 8.5), Map.entry("7-2", 8.5), Map.entry("7-3", 8.5), Map.entry("7-4", 10.6), Map.entry("7-5", 12.8));

    /**
     * Stock fuel per jump of an SCO drive. Only the drives seen in the journals: a drive missing here is solved
     * from its first jump instead of guessed.
     */
    private static final Map<String, Double> SCO_MAX_FUEL = Map.of(
            "4-5", 3.2, "5-3", 5.0, "5-4", 5.0, "5-5", 5.2, "6-5", 8.3, "7-1", 8.5, "7-5", 13.1, "8-5", 6.8);

    /**
     * Light years a Guardian FSD Booster adds, by size. Sizes 3 and 5 fit the journals exactly.
     */
    private static final Map<Integer, Double> BOOSTER_BONUS_BY_SIZE = Map.of(
            1, 4.0, 2, 6.0, 3, 7.75, 4, 9.25, 5, 10.5);

    private FsdConstants() {
    }

    /**
     * Whether the module item is a frame shift drive.
     */
    public static boolean isFrameShiftDrive(String item) {
        return normalized(item).contains("hyperdrive");
    }

    /**
     * Whether the module item is a Guardian FSD Booster.
     */
    public static boolean isGuardianBooster(String item) {
        return normalized(item).contains("guardianfsdbooster");
    }

    /**
     * The drive's power constant, or empty for an item that is not a known drive size.
     */
    public static OptionalDouble powerConstant(String driveItem) {
        String item = normalized(driveItem);
        if (!item.contains("hyperdrive")) return OptionalDouble.empty();
        Matcher size = SIZE.matcher(item);
        if (!size.find()) return OptionalDouble.empty();
        int driveSize = Integer.parseInt(size.group(1));
        if (driveSize == 8 && item.contains("mkii")) return OptionalDouble.of(POWER_SIZE8_MK2);
        Double power = POWER_BY_SIZE.get(driveSize);
        return power == null ? OptionalDouble.empty() : OptionalDouble.of(power);
    }

    /**
     * The fuel one jump takes at most from a drive that is not engineered, or empty when the drive is not in
     * the tables.
     */
    public static OptionalDouble stockMaxFuel(String driveItem) {
        String item = normalized(driveItem);
        Matcher sizeAndClass = SIZE_AND_CLASS.matcher(item);
        if (!item.contains("hyperdrive") || !sizeAndClass.find()) return OptionalDouble.empty();
        String key = sizeAndClass.group(1) + "-" + sizeAndClass.group(2);
        Double maxFuel = item.contains("overcharge") ? SCO_MAX_FUEL.get(key) : STANDARD_MAX_FUEL.get(key);
        return maxFuel == null ? OptionalDouble.empty() : OptionalDouble.of(maxFuel);
    }

    /**
     * Light years the booster adds to every jump, or zero for an item that is not a known booster.
     */
    public static double boosterBonusLy(String boosterItem) {
        String item = normalized(boosterItem);
        Matcher size = SIZE.matcher(item);
        if (!item.contains("guardianfsdbooster") || !size.find()) return 0;
        return BOOSTER_BONUS_BY_SIZE.getOrDefault(Integer.parseInt(size.group(1)), 0.0);
    }

    private static String normalized(String item) {
        return item == null ? "" : item.strip().toLowerCase(Locale.ROOT).replace(' ', '_');
    }
}
