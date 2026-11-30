package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.db.dao.LocationDao;
import elite.intel.db.managers.LocationManager;
import elite.intel.db.managers.ReminderManager;
import elite.intel.db.managers.ShipManager;
import elite.intel.db.util.Database;
import elite.intel.gameapi.ReminderContact;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.journal.events.dto.RankAndProgressDto;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.Plan;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.Stop;
import elite.intel.gameapi.search.spansh.station.outfitting.BuildPartsShops.WantedPart;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.BuildPart;
import elite.intel.integration.FrameShiftLink.BuildParts;
import elite.intel.integration.FrameShiftLink.PartKind;
import elite.intel.integration.FrameShiftLink.PartsResult;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.session.PlayerSession;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.util.StringUtls;
import elite.intel.util.TTSFriendlyNumberConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Shopping for a FrameShift ship build, shared by "get parts for build 3" and "get parts for this ship": FrameShift
 * says what is still to buy, {@link BuildPartsShops} says where, and this speaks the plan, leaves the shopping list
 * on the overlay and the first stop as a reminder, and plots the route there.
 * <p>
 * The parts are compared with the ship the build was made from when FrameShift knows it, otherwise with the ship
 * being flown. FrameShift refuses a ship of another hull, and then the build is priced in full - which is what it
 * costs anyway when no ship of that hull is owned.
 */
final class FrameShiftBuildShopping {

    private FrameShiftBuildShopping() {
    }

    /** The current ship's ShipID, or null when no loadout has been read. */
    static Integer currentShipId() {
        ShipLoadOutDto loadout = PlayerSession.getInstance().getShipLoadout();
        return loadout == null || loadout.getShipMake() == null ? null : loadout.getShipId();
    }

    /** The current ship's hull as the journal names it ({@code anaconda}), or null. */
    static String currentHull() {
        ShipLoadOutDto loadout = PlayerSession.getInstance().getShipLoadout();
        return loadout == null || loadout.getShipMake() == null ? null : loadout.getShipMake().toLowerCase(Locale.ROOT);
    }

    /** Whether FrameShift follows another game account than the one the game is running. */
    static boolean otherCommander(String fid) {
        return !fid.equals(Database.currentCommander());
    }

    /** Shops for one build; returns the line to speak. */
    static String shop(FrameShiftLink link, ShipBuild build) {
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.frameshift.builds.askingParts"), false);
        Integer ship = build.shipId() != null ? build.shipId() : currentShipId();
        PartsResult result = link.buildParts(build.id(), ship);
        // A build linked to a ship since sold, or a ship of another hull: price the build on its own.
        if (result instanceof PartsResult.Refused refused && ship != null
                && ("hull_mismatch".equals(refused.code()) || "unknown_ship".equals(refused.code()))) {
            result = link.buildParts(build.id(), null);
        }
        return switch (result) {
            case PartsResult.Found found when otherCommander(found.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case PartsResult.Found found -> plan(found.parts());
            case PartsResult.Refused refused -> refused(refused.code());
            case PartsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case PartsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    /** The refusals the commander can act on get their own line; the rest are logged by the link. */
    static String refused(String code) {
        return switch (code == null ? "" : code) {
            case "build_needs_review", "unknown_build" -> StringUtls.localizedResponse("handler.frameshift.builds.needsReview");
            case "loadout_unknown" -> StringUtls.localizedResponse("handler.frameshift.builds.loadoutUnknown");
            case "simulated" -> StringUtls.localizedResponse("handler.frameshift.builds.simulated");
            case "not_ready", "no_commander" -> StringUtls.localizedResponse("handler.frameshift.builds.notReady");
            default -> StringUtls.localizedResponse("handler.frameshift.builds.refused");
        };
    }

    private static String plan(BuildParts parts) {
        if (parts.toBuy().isEmpty()) {
            BuildPartsCard.getInstance().close();
            return StringUtls.localizedResponse("handler.frameshift.builds.nothingToBuy", parts.buildName())
                    + extras(parts);
        }
        LocationDao.Coordinates here = LocationManager.getInstance().getGalacticCoordinates();
        if (here == null) return StringUtls.localizedResponse("handler.module.noCoords");

        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.frameshift.builds.searchingShops"), false);
        PlayerSession session = PlayerSession.getInstance();
        RankAndProgressDto ranks = session.getRankAndProgressDto();
        ShipLoadOutDto loadout = session.getShipLoadout();
        String pledged = ranks.isPledged() ? ranks.getPledgedToPower() : null;
        BuildPartsShops.Shopper shopper = new BuildPartsShops.Shopper(here.x(), here.y(), here.z(),
                session.currentStarSystem(), ShipManager.getInstance().requireLargePad(),
                loadout == null ? 0 : loadout.getMaxJumpRange(), pledged, ranks.hasEliteRank());
        List<WantedPart> wanted = parts.toBuy().stream()
                .map(p -> new WantedPart(p.symbol(), p.kind() == PartKind.GUARDIAN, p.kind() == PartKind.POWERPLAY))
                .toList();
        Plan plan = BuildPartsShops.plan(wanted, shopper);

        BuildPartsCard.getInstance().show(shoppingList(parts, plan));
        String spoken = spoken(parts, plan, pledged != null, session.getPersonalCredits());
        if (plan.stops().isEmpty()) return spoken;

        Stop first = plan.stops().getFirst();
        ReminderManager.getInstance().setReminder(
                StringUtls.localizedResponse("handler.frameshift.builds.reminder", parts.buildName(), first.stationName(),
                        String.valueOf(first.parts().size())),
                first.starSystem(), first.stationName(), ReminderContact.OUTFITTING);
        if (first.starSystem().equalsIgnoreCase(session.currentStarSystem())) return spoken;
        return new RoutePlotter().plotRouteAnd(spoken, first.starSystem());
    }

    /**
     * What the commander hears: what the build needs and costs, the first stop, how many more there are and what no
     * stop stocks, then what needs doing besides buying. Package-private and pure so it can be tested.
     */
    static String spoken(BuildParts parts, Plan plan, boolean pledged, long credits) {
        List<String> lines = new ArrayList<>();
        lines.add(StringUtls.localizedResponse("handler.frameshift.builds.needs", parts.buildName(),
                String.valueOf(parts.toBuy().size()), TTSFriendlyNumberConverter.formatCreditsForSpeech(parts.cost())));
        if (credits > 0 && parts.cost() > credits) {  // 0 = not read from a game load yet
            lines.add(StringUtls.localizedResponse("handler.frameshift.builds.notEnoughCredits",
                    TTSFriendlyNumberConverter.formatCreditsForSpeech(credits)));
        }
        if (plan.stops().isEmpty()) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.builds.noShops"));
        } else {
            Stop first = plan.stops().getFirst();
            lines.add(StringUtls.localizedResponse(firstStopKey(first), first.stationName(), first.starSystem(),
                    String.valueOf(first.parts().size())));
            if (plan.stops().size() > 1) {
                lines.add(StringUtls.localizedResponse("handler.frameshift.builds.moreStops",
                        String.valueOf(plan.stops().size() - 1)));
            }
            if (!plan.notFound().isEmpty()) {
                lines.add(StringUtls.localizedResponse("handler.frameshift.builds.notFound",
                        String.valueOf(plan.notFound().size())));
            }
        }
        if (parts.toBuy().stream().anyMatch(p -> p.kind() == PartKind.GUARDIAN)) {
            lines.add(StringUtls.localizedResponse("handler.frameshift.builds.guardian"));
        }
        if (parts.toBuy().stream().anyMatch(p -> p.kind() == PartKind.POWERPLAY)) {
            lines.add(StringUtls.localizedResponse(pledged
                    ? "handler.frameshift.builds.powerplay" : "handler.frameshift.builds.powerplayNotPledged"));
        }
        return String.join(" ", lines) + extras(parts);
    }

    /** Stored modules, engineering left to do, and a hull not yet owned, each when it applies. */
    private static String extras(BuildParts parts) {
        StringBuilder more = new StringBuilder();
        if (!parts.inStorage().isEmpty()) {
            more.append(' ').append(StringUtls.localizedResponse("handler.frameshift.builds.inStorage",
                    String.valueOf(parts.inStorage().size())));
        }
        if (parts.engineeringOnly() > 0) {
            more.append(' ').append(StringUtls.localizedResponse("handler.frameshift.builds.engineeringOnly",
                    String.valueOf(parts.engineeringOnly())));
        }
        if (!parts.hullOwned()) {
            more.append(' ').append(StringUtls.localizedResponse("handler.frameshift.builds.hullNotOwned"));
        }
        return more.toString();
    }

    private static String firstStopKey(Stop stop) {
        return switch (stop.kind()) {
            case STRONGHOLD_CARRIER -> "handler.frameshift.builds.strongholdStop";
            case JAMESON_MEMORIAL -> "handler.frameshift.builds.jamesonStop";
            case NEARBY -> "handler.frameshift.builds.nearbyStop";
        };
    }

    /** The overlay's list: each stop with its parts, and the parts no stop stocks. */
    static BuildPartsCard.ShoppingList shoppingList(BuildParts parts, Plan plan) {
        Map<String, BuildPart> bySymbol = parts.toBuy().stream()
                .collect(Collectors.toMap(p -> p.symbol().toLowerCase(Locale.ROOT), p -> p, (a, b) -> a));
        Function<WantedPart, BuildPartsCard.Item> item = wanted -> {
            BuildPart part = bySymbol.get(wanted.symbol().toLowerCase(Locale.ROOT));
            return new BuildPartsCard.Item(wanted.symbol(), part == null ? wanted.symbol() : label(part));
        };
        List<BuildPartsCard.Stop> stops = plan.stops().stream()
                .map(s -> new BuildPartsCard.Stop(s.stationName(), s.starSystem(), s.parts().stream().map(item).toList()))
                .toList();
        return new BuildPartsCard.ShoppingList(parts.buildName(), stops, plan.notFound().stream().map(item).toList());
    }

    /** "Frame shift drive 5A", "Beam laser 3C G": the name, the designation, and the mount for a weapon. */
    static String label(BuildPart part) {
        String name = part.name().isEmpty() ? part.symbol()
                : Character.toUpperCase(part.name().charAt(0)) + part.name().substring(1);
        StringBuilder label = new StringBuilder(name);
        if (part.rating() != null) label.append(' ').append(part.size()).append(part.rating());
        if (part.mount() != null) label.append(' ').append(part.mount());
        return label.toString();
    }
}
