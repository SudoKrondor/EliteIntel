package elite.intel.ai.brain.vega.memory.facts.sources;

import elite.intel.ai.brain.vega.memory.facts.MemoryFactContext;
import elite.intel.ai.brain.vega.memory.facts.MemoryFactSource;
import elite.intel.ai.brain.vega.memory.facts.RegisterMemoryFactSource;
import elite.intel.ai.brain.vega.model.ThoughtSource;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.ShipLoadoutManager;
import elite.intel.db.managers.ShipMakeManager;
import elite.intel.gameapi.i18n.EventsTextProvider;
import elite.intel.gameapi.journal.events.dto.LocationDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.i18n.Language;
import elite.intel.session.PlayerSituation;
import elite.intel.session.Status;
import elite.intel.util.SpokenName;

import java.util.List;

/**
 * Always-on live fact for the commander's physical situation. It gives every COMMANDER prompt an explicit state
 * such as docked, on foot, landed, normal-space flight, or supercruise instead of making the model infer it from
 * the offered tools.
 * <p>
 * The line also names the ship being flown. WHY: nothing else in the prompt did, and the replayed dialogue history
 * still held the previous ship's answers, so after a ship swap a small local model kept naming the old hull and
 * reading out its loadout (tester report, 2026-12-06). One clause on this ambient line costs no fact slot.
 */
@RegisterMemoryFactSource
public final class CurrentSituationFactSource implements MemoryFactSource {

    private static final String ID = "situation";

    /**
     * What the model hears with no game loaded. WHY: with only "Unknown" the model, offered no ship controls,
     * told the commander the control was "not a function I manage" - or picked the nearest tool left.
     */
    static final String NOT_IN_GAME = "Game situation: Not in the game - Elite Dangerous is closed or at its "
            + "main menu, so no ship, SRV or suit control can be used until the commander loads in.";

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean isRelevant(MemoryFactContext context) {
        return context != null && context.source() == ThoughtSource.COMMANDER;
    }

    @Override
    public boolean isAmbient() {
        return true;
    }

    @Override
    public List<String> factsFor(MemoryFactContext context) {
        if (!Status.getInstance().isInGame()) {
            return List.of(NOT_IN_GAME);
        }
        String situation = format(currentSituation());
        String ship = shipClause(ShipLoadoutManager.getInstance().get());
        return List.of(ship == null ? situation : FactLine.shortened(situation + ". " + ship, FactLine.MAX_CHARS));
    }

    /**
     * "Current ship: Grayfarmer (Krait Phantom)", from the newest Loadout, or null when no ship is known.
     * <p>
     * The hull is the readable make, never the journal code; an unknown make is left out
     * ({@link ShipMakeManager#getDisplayName}).
     */
    static String shipClause(ShipLoadOutDto loadout) {
        if (loadout == null) {
            return null;
        }
        String type = FactLine.value(ShipMakeManager.getInstance().getDisplayName(loadout.getShipMake()));
        String name = FactLine.value(SpokenName.of(loadout.getShipName()));
        if (name == null && type == null) {
            return null;
        }
        String label = "Current ship: ";
        if (name == null || name.equalsIgnoreCase(type)) {
            return label + type;
        }
        return type == null ? label + name : label + name + " (" + type + ")";
    }

    /** Formats the canonical {@link PlayerSituation} in stable English for the model context. */
    static String format(PlayerSituation situation) {
        return EventsTextProvider.getText(Language.EN, "game.situation.label") + ": "
                + EventsTextProvider.getText(Language.EN, situation.i18nKey());
    }

    private static PlayerSituation currentSituation() {
        Status status = Status.getInstance();
        PlayerSituation flagOnly = status.getSituation(null);
        if (flagOnly != PlayerSituation.IN_SHIP_DEEP_SPACE
                && flagOnly != PlayerSituation.IN_SHIP_ORBIT) {
            return flagOnly;
        }

        try {
            LocationDto location = LocationManager.getInstance().currentBody();
            return status.getSituation(location);
        } catch (RuntimeException ignored) {
            // Location only refines normal-space flight into a planetary ring; flags still give a truthful fallback.
            return flagOnly;
        }
    }
}
