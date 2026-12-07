package elite.intel.gameapi.journal.events.dto.shiploadout;

import elite.intel.gameapi.journal.events.EngineerCraftEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static elite.intel.util.StringUtls.toReadableModuleName;

/**
 * Brings the stored loadout up to date with an engineering craft.
 * <p>
 * WHY: the game seldom writes a {@code Loadout} after engineering. In the 2017-2026 journal archive most visits to an
 * engineer end in undocking or quitting with no {@code Loadout} after the crafts, so until the next ship swap or game
 * load the stored loadout described each crafted module as it was before. {@code EngineerCraft} carries the module's
 * complete new engineering - blueprint, grade, the experimental effect it has, every modifier - in the shape a
 * {@code Loadout} gives it: wherever a later {@code Loadout} in the archive still held the same module in that slot,
 * its engineering matched the craft's exactly.
 * <p>
 * The craft replaces the engineering of the module in its slot only when that slot still holds the crafted module.
 * A different module there (the loadout is of another ship, or the module was swapped) is left alone. The next
 * {@code Loadout} replaces the whole record as before.
 */
public final class CraftedEngineering {

    private CraftedEngineering() {
    }

    /**
     * Puts the craft's engineering on the matching module of {@code loadout}, in place.
     *
     * @return whether the loadout changed, so the caller saves only then
     */
    public static boolean apply(ShipLoadOutDto loadout, EngineerCraftEvent craft) {
        if (loadout == null || loadout.getModules() == null || craft == null
                || craft.getSlot() == null || craft.getModule() == null || craft.getBlueprintName() == null) {
            return false;
        }
        String slot = key(craft.getSlot());
        String item = key(craft.getModule());
        for (ModuleDto module : loadout.getModules()) {
            if (slot.equals(key(module.getSlot())) && item.equals(key(module.getItem()))) {
                module.setEngineering(toEngineering(craft));
                return true;
            }
        }
        return false;
    }

    /** The craft's engineering, stored exactly as {@link LoadoutConverter} stores a {@code Loadout}'s. */
    static EngineeringDto toEngineering(EngineerCraftEvent craft) {
        EngineeringDto dto = new EngineeringDto();
        dto.setEngineer(craft.getEngineer());
        dto.setBlueprintName(toReadableModuleName(craft.getBlueprintName()));
        dto.setLevel(craft.getLevel());
        dto.setQuality(craft.getQuality());
        dto.setExperimentalEffect(craft.getExperimentalEffect());
        dto.setExperimentalEffectLocalised(craft.getExperimentalEffectLocalised());
        if (craft.getModifiers() != null) {
            List<ModifierDto> modifiers = new ArrayList<>();
            for (EngineerCraftEvent.Modifier modifier : craft.getModifiers()) {
                modifiers.add(LoadoutConverter.toModifier(modifier.getLabel(), modifier.getValue(),
                        modifier.getOriginalValue(), modifier.getValueStrLocalised()));
            }
            dto.setModifiers(modifiers);
        }
        return dto;
    }

    /** A slot or item in any of its spellings: raw ("LargeHardpoint1") or stored ("Largehardpoint1"). */
    private static String key(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[\\s_]", "");
    }
}
