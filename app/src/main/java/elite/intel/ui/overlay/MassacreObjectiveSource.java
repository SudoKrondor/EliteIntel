package elite.intel.ui.overlay;

import elite.intel.db.managers.CombatBondManager;
import elite.intel.db.managers.MissionManager;
import elite.intel.db.managers.ShipRouteManager;
import elite.intel.gameapi.MissionType;
import elite.intel.gameapi.journal.events.dto.MissionDto;
import elite.intel.gameapi.missions.MassacreKill;
import elite.intel.gameapi.missions.MassacreProgress;
import elite.intel.gameapi.missions.MassacreStacks;
import elite.intel.session.PlayerSession;

import java.util.*;
import java.util.function.Supplier;

/**
 * Projects the massacre mission stack - pirate or war - into a HUD objective with a real
 * progress bar.
 * <p>
 * Shares {@link MassacreProgress} with the voice query, so the bar and the
 * spoken answer can never disagree. Progress moves on its own as bounties
 * arrive: the source recomputes on each poll, so a kill advances the bar without
 * any event plumbing of its own.
 * <p>
 * Outranks the generic mission card - a stack of massacre missions is better
 * described by one shared kill count than by whichever single mission happens to
 * expire soonest.
 * <p>
 * Under the shared bar the card names each mission PROVIDER and what it still
 * wants, because the total on its own does not answer the question a commander
 * asks at the board: whose missions am I already holding? A stack is only a stack
 * while every contract names the same target faction, and the way to grow one
 * without overshooting a self-imposed kill count is to take the next mission from
 * a provider NOT already in the pile - a second contract from one that is queues
 * behind its first and adds its full count, while one from a fresh provider runs
 * alongside and may cost nothing extra at all.
 * <p>
 * Contracts against different targets are different stacks ({@link MassacreStacks}), and the card shows one:
 * the one still owing kills whose target was hit most recently. The others are counted on an
 * "other targets" row, so a held stack never vanishes from the card without a trace.
 * <p>
 * These are counts, not bars. The stack has one bar and it is the one that
 * matters; a column of near-identical bars underneath it would say the same thing
 * five times over and leave no room for the name, which is the whole point of the
 * rows.
 * <p>
 * It stands down for a plotted route that is not its own, though. A commander who
 * takes massacre work rarely takes only massacre work, and a route plotted to a
 * delivery three systems over is them stating what they are doing right now -
 * which the kill bar would otherwise sit on top of for the whole flight, because
 * this card applies whenever any pirate contract is open and never asked where
 * the ship was pointed.
 */
public class MassacreObjectiveSource implements HudObjectiveSource {

    /**
     * Rows the renderer keeps - {@code MAX_ROWS} in {@code hud.h}. Rows past the eighth are dropped
     * where the protocol is parsed, so the card has to do its own budgeting.
     */
    private static final int MAX_CARD_ROWS = 8;

    /**
     * Characters a provider's name gets. Nothing on a card wraps or clips (see {@link HudText}), so a
     * longer name would be drawn into its own count - and unlike the labels this app writes, a
     * faction name is the game's and cannot be translated shorter. A row carrying a short value has
     * room for 24 upper-case characters, which all but the longest faction names fit inside whole.
     */
    private static final int MAX_PROVIDER_LABEL = 24;

    /**
     * Shortest a shortened provider name may be cut back to at a word boundary. Below this the words
     * that survive carry too little to tell two providers apart, and a mid-word cut reads better.
     */
    private static final int MIN_PROVIDER_LABEL = 14;

    private final MissionManager missionManager;
    private final Supplier<List<MassacreKill>> kills;
    private final Supplier<String> routeDestination;

    public MassacreObjectiveSource() {
        this(MissionManager.getInstance(),
                () -> MassacreKill.of(PlayerSession.getInstance().getBounties(), CombatBondManager.getInstance().kills()),
                () -> ShipRouteManager.getInstance().getDestination());
    }

    /**
     * Seam for tests.
     *
     * @param kills every kill the journal paid for, bounties and combat bonds alike
     */
    MassacreObjectiveSource(MissionManager missionManager, Supplier<List<MassacreKill>> kills,
                            Supplier<String> routeDestination) {
        this.missionManager = missionManager;
        this.kills = kills;
        this.routeDestination = routeDestination;
    }

    @Override
    public Optional<HudObjective> currentObjective() {
        Map<Long, MissionDto> missions = missionManager.getMassacreStack();
        if (missions == null || missions.isEmpty()) return Optional.empty();
        if (standsDownFor(routeDestination.get(), missions.values())) return Optional.empty();

        // One card, one stack: contracts against different targets share no kills, so they are counted
        // apart and the card shows the one being worked, with a row saying how many others are held.
        List<MassacreKill> paid = kills.get();
        List<MassacreStacks.Stack> stacks = MassacreStacks.of(missions.values(), paid);
        Optional<MassacreStacks.Stack> featured = MassacreStacks.featured(stacks, paid);
        if (featured.isEmpty()) return Optional.empty();
        MassacreStacks.Stack stack = featured.get();
        MassacreProgress progress = stack.progress();
        if (!progress.hasMissions() || progress.killsRequired() <= 0) return Optional.empty();

        // Kills are inferred from what each one paid - a bounty voucher or a combat bond - and that is an
        // estimate either way: a payment is made for a kill someone else finished off, and a wingmate's kill
        // in another instance advances a shared contract without paying us at all. So the bar says it is an
        // estimate until MissionRedirected confirms the contract, which is the one count the game gives us
        // and is exact.
        boolean confirmed = stack.isConfirmed();
        boolean war = stack.missions().stream()
                .anyMatch(mission -> mission.getMissionType() == MissionType.MISSION_MASSACRE_CONFLICT);

        int stacked = stack.missions().size();
        long reward = stack.missions().stream()
                .mapToLong(MissionDto::getReward)
                .sum();
        int otherTargets = stacks.size() - 1;

        List<HudRow> rows = new ArrayList<>();
        rows.add(HudRow.progress(HudText.get(barLabel(war, confirmed)),
                (int) progress.killsDone(), (int) progress.killsRequired(),
                confirmed ? HudRow.State.GOOD : HudRow.State.NORMAL));

        // The rows below the providers are counted out first: they are dropped where the protocol is
        // parsed, not here, so an over-long provider list would silently cost the reward line rather
        // than its own tail.
        int reserved = rows.size() + (stacked > 1 ? 1 : 0) + (otherTargets > 0 ? 1 : 0) + (reward > 0 ? 1 : 0);
        addProviderRows(rows, progress, MAX_CARD_ROWS - reserved);

        if (stacked > 1) {
            rows.add(HudRow.of(HudText.get("overlay.card.row.missions"), String.valueOf(stacked)));
        }
        if (otherTargets > 0) {
            rows.add(HudRow.of(HudText.get("overlay.card.row.otherTargets"), "+" + otherTargets));
        }
        if (reward > 0) {
            rows.add(HudRow.of(HudText.get("overlay.card.row.reward"), HudText.credits(reward)));
        }

        return Optional.of(new HudObjective(
                "massacre-stack",
                HudText.get("overlay.card.title.massacre"),
                progress.targetFaction() == null ? null : progress.targetFaction().toUpperCase(),
                rows,
                HudObjective.PRIORITY_SPECIALISED));
    }

    /**
     * What the bar is counting. A war contract's targets are a faction's warships, not pirates.
     */
    private static String barLabel(boolean war, boolean confirmed) {
        if (war) return confirmed ? "overlay.card.row.kills" : "overlay.card.row.killsEstimated";
        return confirmed ? "overlay.card.row.pirates" : "overlay.card.row.piratesEstimated";
    }

    /**
     * One row per mission provider - its name, and the kills it still wants - in the order their
     * first contract was accepted.
     * <p>
     * The count is the provider's WHOLE queue, not just the mission it has running: a second contract
     * from a provider already in the stack waits for the first and is paid for in full, so a provider
     * reading 200 is 200 more kills whatever the stack total says. That is the number that stops a
     * 60-kill run turning into a 200-kill one.
     * <p>
     * Order is acceptance order rather than anything derived from the numbers, because the card is
     * re-derived on every poll and only written when it differs from the last one: an order that
     * moved as kills landed would rewrite the whole card each time a provider changed places.
     * <p>
     * A single provider gets no rows at all - its count would be a copy of the total above it, since
     * a lone provider's queue IS the stack.
     *
     * @param budget rows left for providers once the total, the count and the reward are paid for
     */
    private static void addProviderRows(List<HudRow> rows, MassacreProgress progress, int budget) {
        Map<String, Integer> remainingByProvider = progress.queueRemainingByFaction();
        List<String> providers = remainingByProvider.keySet().stream()
                .filter(faction -> faction != null && !faction.isBlank())
                .toList();
        if (providers.size() < 2 || budget <= 0) return;

        // One provider over budget still costs a row to say so, so the overflow row pays for itself
        // only when it hides more than the one it displaces.
        int shown = providers.size() <= budget ? providers.size() : budget - 1;

        for (String provider : providers.subList(0, shown)) {
            int remaining = remainingByProvider.getOrDefault(provider, 0);
            // Nothing left to kill for this provider, which only the game's own redirect can bring
            // about - so it is worth saying outright rather than as a green zero.
            rows.add(remaining == 0
                    ? HudRow.of(providerLabel(provider), HudText.get("overlay.card.value.complete"),
                    HudRow.State.GOOD)
                    : HudRow.of(providerLabel(provider), HudText.count(remaining)));
        }

        int hidden = providers.size() - shown;
        if (hidden > 0) {
            rows.add(HudRow.of(HudText.get("overlay.card.row.moreProviders"), "+" + hidden));
        }
    }

    /**
     * A provider's name as it fits on its row: upper-cased like every other name on a card, and cut
     * at a word boundary where one is close enough to the limit, since ED faction names carry what
     * tells them apart at the front.
     */
    static String providerLabel(String faction) {
        String label = faction.trim().toUpperCase(Locale.ROOT);
        if (label.length() <= MAX_PROVIDER_LABEL) return label;

        String cut = label.substring(0, MAX_PROVIDER_LABEL - 1);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace >= MIN_PROVIDER_LABEL) cut = cut.substring(0, lastSpace);
        return cut.strip() + "…";
    }

    /**
     * Whether the plotted route belongs to some other mission, in which case this card gets out of the
     * way and lets {@link MissionObjectiveSource} name the one being flown to.
     * <p>
     * Only a route that names a mission counts. A route to a material trader, an engineer or nowhere in
     * particular says nothing about the mission board, and standing down for it would cost the kill bar
     * for no gain - so the stand-down needs another mission actually ending there.
     *
     * @param destination where the plotted route ends, or null/blank when nothing is plotted
     * @param massacres   the open pirate contracts
     */
    private boolean standsDownFor(String destination, Collection<MissionDto> massacres) {
        if (destination == null || destination.isBlank()) return false;
        if (massacres.stream().anyMatch(mission -> endsAt(mission, destination))) return false;

        // Only now is the full board worth a read: the common case is a route to the hunting ground,
        // which the check above already settled.
        return missionManager.getMissions().values().stream().anyMatch(mission -> endsAt(mission, destination));
    }

    private static boolean endsAt(MissionDto mission, String system) {
        return mission != null && system.equalsIgnoreCase(mission.getDestinationSystem());
    }
}
