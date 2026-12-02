package elite.intel.ui.overlay;

import elite.intel.db.dao.DestinationReminderDao.Reminder;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.managers.ShipRouteManager;
import elite.intel.gameapi.ReminderContact;
import elite.intel.gameapi.StarKind;
import elite.intel.gameapi.fuel.RefuelPlan;
import elite.intel.gameapi.fuel.RefuelPlanState;
import elite.intel.gameapi.gamestate.dtos.NavRouteDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Projects the plotted route into a HUD objective: where the commander is going, what the next hop is, and how
 * many jumps are left.
 * <p>
 * <b>The route is the card.</b> When the app worked the destination out itself (a material trader, a technology
 * broker, interstellar factors, Vista Genomics) it also left a standing reminder naming the port and the
 * contact, and that detail is added here, but <em>only</em> when the route is actually plotted to that same
 * system. A reminder is cleared only on request, so an old one lingers in the database indefinitely; letting it
 * describe the card on its own meant a route set to Groombridge 34 was announced as a Sterope II trade errand
 * from an hour earlier. Tying the detail to the route means a stale reminder can never be shown at all.
 * <p>
 * Ranked {@link HudObjective#PRIORITY_AMBIENT} and registered last, so it fills the card only when nothing else
 * has anything to say. A mission, a trade route or a mining run all describe what the commander is doing; this
 * only knows where they are pointed, which makes it the weakest claim on the one card that fits.
 * <p>
 * The jump count is {@code getOrderedRoute().size()}, the same figure {@code JumpCompletedSubscriber} speaks as
 * "jumps left" on arrival. Taking it from anywhere else would let the card and the voice disagree about one
 * route. Legs are the systems still ahead: each arrival consumes its own leg and every one before it
 * ({@code ShipRouteManager#arrivedAt}), so the system the commander is standing in is not among them.
 * <p>
 * The jumps row also carries the next few stars as a track of dots, so a run of stars with no fuel shows up
 * before the commander is in it.
 * <p>
 * For a ship without a fuel scoop, a row under it says where to refuel, and that stop's dot on the track is amber
 * (see {@code docs/REFUEL_STOPS.md}). The stop is found on the track by its system name rather than by the plan's
 * jump number, because the plan is made again after each jump on a thread of its own and the card must not show
 * the two out of step.
 */
public class ShipRouteObjectiveSource implements HudObjectiveSource {

    private final Supplier<String> destination;
    private final Supplier<List<NavRouteDto>> route;
    private final Supplier<Reminder> reminder;
    private final Supplier<Optional<RefuelPlan>> refuelPlan;

    public ShipRouteObjectiveSource() {
        this(() -> ShipRouteManager.getInstance().getDestination(),
                () -> ShipRouteManager.getInstance().getOrderedRoute(),
                () -> ReminderManager.getInstance().getReminder(),
                () -> RefuelPlanState.getInstance().plan());
    }

    /**
     * Seam for tests.
     */
    ShipRouteObjectiveSource(Supplier<String> destination, Supplier<List<NavRouteDto>> route,
                             Supplier<Reminder> reminder, Supplier<Optional<RefuelPlan>> refuelPlan) {
        this.destination = destination;
        this.route = route;
        this.reminder = reminder;
        this.refuelPlan = refuelPlan;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        String finalSystem = trimToNull(destination.get());
        if (finalSystem == null) return Optional.empty();

        List<NavRouteDto> legs = route.get();
        int jumps = legs == null ? 0 : legs.size();
        Reminder errand = errandAt(finalSystem);
        ReminderContact contact = errand == null ? null : ReminderContact.parseOrNull(errand.getContact());

        List<HudRow> rows = new ArrayList<>();
        rows.add(HudRow.of(HudText.get("overlay.card.row.destination"), finalSystem.toUpperCase(),
                HudRow.State.GOOD));
        station(errand).ifPresent(station ->
                rows.add(HudRow.of(HudText.get("overlay.card.row.station"), station.toUpperCase())));
        specialisation(contact).ifPresent(type ->
                rows.add(HudRow.of(HudText.get("overlay.card.row.type"), type)));
        nextWaypoint(legs, finalSystem).ifPresent(next ->
                rows.add(HudRow.of(HudText.get("overlay.card.row.next"), next.toUpperCase())));
        Optional<RefuelPlan> plan = refuelPlan.get();
        if (jumps > 0) {
            List<HudRow.State> track = plan.map(p -> markRefuelStop(fuelStops(legs), legs, p)).orElse(fuelStops(legs));
            rows.add(HudRow.track(HudText.get("overlay.card.row.jumps"), String.valueOf(jumps), track));
        }
        plan.flatMap(p -> refuelRow(p, legs)).ifPresent(rows::add);

        // No subtitle: the destination is a labelled row, and naming it twice on one card reads as an error.
        return Optional.of(new HudObjective(
                "ship-route",
                title(contact),
                null,
                rows,
                HudObjective.PRIORITY_AMBIENT));
    }

    /**
     * The standing reminder, but only when it describes the system this route ends at. Anything else is an
     * errand from an earlier journey and has nothing to say about where the commander is going now.
     */
    private Reminder errandAt(String finalSystem) {
        Reminder stored = reminder.get();
        if (stored == null) return null;
        String system = trimToNull(stored.getStarSystem());
        return system != null && system.equalsIgnoreCase(finalSystem) ? stored : null;
    }

    private static Optional<String> station(Reminder errand) {
        return errand == null ? Optional.empty() : Optional.ofNullable(trimToNull(errand.getStationName()));
    }

    /**
     * The headline names who the commander is going to see when the app worked the destination out, and
     * otherwise just says a route is plotted.
     */
    static String title(ReminderContact contact) {
        if (contact == null) return HudText.get("overlay.card.title.route");
        return switch (contact) {
            case MATERIAL_TRADER_RAW, MATERIAL_TRADER_MANUFACTURED, MATERIAL_TRADER_ENCODED ->
                    HudText.get("overlay.card.title.materialTrader");
            case TECHNOLOGY_BROKER_HUMAN, TECHNOLOGY_BROKER_GUARDIAN ->
                    HudText.get("overlay.card.title.technologyBroker");
            case INTERSTELLAR_FACTORS -> HudText.get("overlay.card.title.interstellarFactors");
            case VISTA_GENOMICS -> HudText.get("overlay.card.title.vistaGenomics");
            case REFUEL -> HudText.get("overlay.card.title.refuel");
            case OUTFITTING -> HudText.get("overlay.card.title.outfitting");
            case SHIPYARD -> HudText.get("overlay.card.title.shipyard");
        };
    }

    /**
     * Which flavour of the contact, for the families that have several. Kept out of the title so the headline
     * stays a short phrase and the long word lands in a row, drawn right-aligned with room to spare.
     */
    static Optional<String> specialisation(ReminderContact contact) {
        if (contact == null) return Optional.empty();
        return switch (contact) {
            case MATERIAL_TRADER_RAW -> Optional.of(HudText.get("overlay.card.value.materialRaw"));
            case MATERIAL_TRADER_MANUFACTURED -> Optional.of(HudText.get("overlay.card.value.materialManufactured"));
            case MATERIAL_TRADER_ENCODED -> Optional.of(HudText.get("overlay.card.value.materialEncoded"));
            case TECHNOLOGY_BROKER_HUMAN -> Optional.of(HudText.get("overlay.card.value.brokerHuman"));
            case TECHNOLOGY_BROKER_GUARDIAN -> Optional.of(HudText.get("overlay.card.value.brokerGuardian"));
            case INTERSTELLAR_FACTORS, VISTA_GENOMICS, REFUEL, OUTFITTING, SHIPYARD -> Optional.empty();
        };
    }

    /**
     * The next system to jump to, or empty when that is the destination itself: on the last hop the destination
     * row already names it, and a card that says the same thing twice reads as a mistake.
     */
    static Optional<String> nextWaypoint(List<NavRouteDto> legs, String finalSystem) {
        if (legs == null || legs.isEmpty()) return Optional.empty();
        String next = trimToNull(legs.getFirst().getName());
        if (next == null || next.equalsIgnoreCase(finalSystem)) return Optional.empty();
        return Optional.of(next);
    }

    /**
     * The next stars along the route, nearest first, each green where it can be scooped and red where it
     * cannot, except that a neutron star is blue and a white dwarf white: neither has fuel, but both are a
     * jet-cone boost rather than a dead end. The scoopable flag is the one stored when the route was plotted,
     * the same one the voice reads from, so the card never calls a star a fuel star the commander was told is
     * not one.
     */
    static List<HudRow.State> fuelStops(List<NavRouteDto> legs) {
        return legs.stream()
                .limit(HudRow.MAX_TRACK)
                .map(ShipRouteObjectiveSource::stop)
                .toList();
    }

    /**
     * Where a ship without a fuel scoop refuels, or empty when the plan has nothing to say.
     */
    static Optional<HudRow> refuelRow(RefuelPlan plan, List<NavRouteDto> legs) {
        return switch (plan) {
            case RefuelPlan.NoStop ignored -> Optional.empty();
            case RefuelPlan.OnRoute stop when stop.jump() == 0 -> Optional.of(HudRow.of(
                    HudText.get("overlay.card.row.refuelHere"), stop.station().stationName().toUpperCase(), HudRow.State.WARN));
            case RefuelPlan.OnRoute stop -> Optional.of(HudRow.of(
                    HudText.get("overlay.card.row.refuelJump", String.valueOf(jumpTo(legs, stop.station().starSystem(), stop.jump()))),
                    stop.station().starSystem().toUpperCase(), HudRow.State.WARN));
            case RefuelPlan.Detour detour -> {
                int afterJump = jumpTo(legs, detour.fromSystem(), 0);
                String label = afterJump == 0
                        ? HudText.get("overlay.card.row.refuelDetour")
                        : HudText.get("overlay.card.row.refuelDetourJump", String.valueOf(afterJump));
                yield Optional.of(HudRow.of(label, detour.station().starSystem().toUpperCase(), HudRow.State.WARN));
            }
            case RefuelPlan.Unreachable unreachable -> Optional.of(HudRow.of(
                    HudText.get("overlay.card.row.fuelRunsOut"),
                    unreachable.jumpsPossible() == 0
                            ? HudText.get("overlay.card.value.fuelOutNextJump")
                            : HudText.get("overlay.card.value.fuelOutAfterJump", String.valueOf(unreachable.jumpsPossible())),
                    HudRow.State.CRITICAL));
        };
    }

    /**
     * The track with the refuel stop's dot amber: the system to refuel in, or for a detour the system the
     * detour leaves from. A stop past the end of the track, or not on it, leaves it as it was.
     */
    static List<HudRow.State> markRefuelStop(List<HudRow.State> track, List<NavRouteDto> legs, RefuelPlan plan) {
        String system = switch (plan) {
            case RefuelPlan.OnRoute stop -> stop.station().starSystem();
            case RefuelPlan.Detour detour -> detour.fromSystem();
            case RefuelPlan.NoStop ignored -> null;
            case RefuelPlan.Unreachable ignored -> null;
        };
        int index = jumpTo(legs, system, 0) - 1;
        if (index < 0 || index >= track.size()) return track;
        List<HudRow.State> marked = new ArrayList<>(track);
        marked.set(index, HudRow.State.WARN);
        return List.copyOf(marked);
    }

    /**
     * How many jumps ahead the route reaches this system, or the fallback when the route does not name it.
     */
    private static int jumpTo(List<NavRouteDto> legs, String system, int fallback) {
        if (legs == null || system == null) return fallback;
        for (int i = 0; i < legs.size(); i++) {
            if (system.equalsIgnoreCase(trimToNull(legs.get(i).getName()))) return i + 1;
        }
        return fallback;
    }

    private static HudRow.State stop(NavRouteDto leg) {
        return switch (StarKind.of(leg.getStarClass())) {
            case NEUTRON -> HudRow.State.BLUE;
            case WHITE_DWARF -> HudRow.State.WHITE;
            case WOLF_RAYET, RARE, ORDINARY -> leg.isScoopable() ? HudRow.State.GOOD : HudRow.State.CRITICAL;
        };
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
