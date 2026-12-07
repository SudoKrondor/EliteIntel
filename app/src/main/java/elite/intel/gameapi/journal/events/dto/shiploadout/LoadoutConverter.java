package elite.intel.gameapi.journal.events.dto.shiploadout;

import elite.intel.db.managers.ShipMakeManager;
import elite.intel.gameapi.journal.events.LoadoutEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static elite.intel.util.StringUtls.toReadableModuleName;

public class LoadoutConverter {

    public static ShipLoadOutDto toShipLoadOutDto(LoadoutEvent event) {
        ShipLoadOutDto dto = new ShipLoadOutDto();
        dto.setCargoCapacity(event.getCargoCapacity());
        // Loadouts written before the game added FuelCapacity (2017 journals) have none; every reader allows for that.
        FuelCapacityDto fuelCapacity = null;
        if (event.getFuelCapacity() != null) {
            fuelCapacity = new FuelCapacityDto();
            fuelCapacity.setMainTank(event.getFuelCapacity().getMain());
            fuelCapacity.setReserveTank(event.getFuelCapacity().getReserve());
        }
        dto.setShipId(event.getShipId());
        dto.setFuelCapacity(fuelCapacity);
        dto.setHullHealth(event.getHullHealth() * 100f);
        dto.setMaxJumpRange(Math.round(event.getMaxJumpRange() * 100.0) / 100.0);
        dto.setModules(toModules(event.getModules()));
        dto.setModulesValue(event.getModulesValue());
        dto.setInsurance(event.getRebuy());
        dto.setShipId(event.getShipId());
        dto.setShipIdent(event.getShipIdent());
        dto.setShipMake(event.getShip());
        dto.setShipName(toDisplayShipName(event));
        dto.setUnladenMass(event.getUnladenMass());
        return dto;
    }

    /**
     * Returns the player-defined ship name when present, otherwise resolves the
     * journal ship type to a human-readable display name. Returns null when
     * neither value is usable so existing Unknown fallback text can still apply.
     */
    public static String toDisplayShipName(LoadoutEvent event) {
        return toDisplayShipName(event.getShipName(), event.getShip());
    }

    /**
     * Normalizes a stored or journal ship name into the display name used by the UI.
     * Prefers the player-assigned name when non-blank. Otherwise resolves the internal
     * ship identifier to a display name via {@link ShipMakeManager}; if the make is not
     * known, title-cases the raw value (correct for identifiers the game itself considers
     * self-explanatory, e.g. "vulture" -> "Vulture").
     */
    public static String toDisplayShipName(String shipName, String ship) {
        String normalizedShipName = normalizeBlank(shipName);
        if (normalizedShipName != null) {
            return normalizedShipName;
        }

        String normalizedShip = normalizeBlank(ship);
        if (normalizedShip == null) {
            return null;
        }

        String displayName = ShipMakeManager.getInstance().getDisplayName(normalizedShip);
        if (displayName != null) {
            return displayName;
        }

        return normalizedShip.substring(0, 1).toUpperCase(Locale.ROOT) + normalizedShip.substring(1);
    }

    private static String normalizeBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static List<ModuleDto> toModules(List<LoadoutEvent.Module> modules) {
        ArrayList<ModuleDto> result = new ArrayList<>();
        for (LoadoutEvent.Module module : modules) {
            result.add(toModule(module));
        }
        return result;
    }

    private static ModuleDto toModule(LoadoutEvent.Module module) {
        ModuleDto dto = new ModuleDto();
        dto.setSlot(toReadableModuleName(module.getSlot()));
        dto.setItem(toReadableModuleName(module.getItem()));
        dto.setOn(module.isOn());
        dto.setPriority(module.getPriority());
        dto.setHealthPercentage(module.getHealth() * 100f);
        dto.setValue(module.getValue());
        dto.setAmmoInClip(module.getAmmoInClip());
        dto.setAmmoInHopper(module.getAmmoInHopper());
        dto.setEngineering(toEngineering(module.getEngineering()));
        return dto;
    }

    private static EngineeringDto toEngineering(LoadoutEvent.Engineering engineering) {
        if (engineering == null) {
            return null;
        }
        EngineeringDto dto = new EngineeringDto();
        dto.setEngineer(engineering.getEngineer());
        dto.setBlueprintName(toReadableModuleName(engineering.getBlueprintName()));
        dto.setQuality(engineering.getQuality());
        dto.setLevel(engineering.getLevel());
        dto.setExperimentalEffect(engineering.getExperimentalEffect());
        dto.setExperimentalEffectLocalised(engineering.getExperimentalEffectLocalised());
        dto.setModifiers(toModifiers(engineering.getModifiers()));
        return dto;
    }

    private static List<ModifierDto> toModifiers(List<LoadoutEvent.Modifier> modifiers) {
        if (modifiers == null) {
            return null;
        }
        ArrayList<ModifierDto> result = new ArrayList<>();
        for (LoadoutEvent.Modifier modifier : modifiers) {
            result.add(toModifier(modifier));
        }
        return result;
    }

    private static ModifierDto toModifier(LoadoutEvent.Modifier modifier) {
        return toModifier(modifier.getLabel(), modifier.getValue(), modifier.getOriginalValue(),
                modifier.getValueStrLocalised());
    }

    /** One modifier as stored, whichever event it came from ({@code Loadout} or {@code EngineerCraft}). */
    static ModifierDto toModifier(String label, float value, float originalValue, String valueText) {
        ModifierDto dto = new ModifierDto();
        dto.setLabel(toReadableModuleName(label));
        dto.setValue((float) Math.round(value * 100.0) / 100.0f);
        dto.setOriginalValue((float) Math.round(originalValue * 100.0) / 100.0f);
        dto.setValueText(valueText);
        return dto;
    }
}
