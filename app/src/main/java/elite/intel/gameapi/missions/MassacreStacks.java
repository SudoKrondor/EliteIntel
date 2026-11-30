package elite.intel.gameapi.missions;

import elite.intel.gameapi.journal.events.dto.MissionDto;

import java.time.Instant;
import java.util.*;

/**
 * Massacre contracts split into stacks, one per target faction in its target system.
 * <p>
 * Contracts only share kills when they name the same target in the same system: a kill of one faction's ship
 * advances every contract against that faction in the system where it was made, and none against any other
 * faction - nor any contract against the same faction in another system, since a contract counts only kills
 * made in the system it names. A commander holding contracts against two targets is therefore flying two
 * stacks, each with its own bar, its own provider queues and its own cost -
 * and the cost of both is the sum of the two, not the longer one. This happens in ordinary play: a board
 * offers contracts against two pirate factions in the same target system, or a finished stack waits to be
 * handed in while the next one is flown.
 * <p>
 * Counting them as one stack is what this replaced. It took the first-accepted contract's target, applied
 * only that faction's kills, and applied them to every provider - so the other target's contracts advanced on
 * kills they never got and ignored the ones they did, and the stack total charged the shared-kill rule across
 * targets that share nothing. Reported by Gray (Massacre Brain research, 2026-11-29) with a fixture now in
 * {@code MassacreStacksTest}.
 * <p>
 * A stack's system is each contract's {@link MissionDto#getTargetSystem() target system}, and a kill's is where
 * the commander was when it was paid ({@link MassacreKill#starSystem()}). Records from before either was kept
 * are read generously rather than ruled out:
 * <ul>
 *   <li>A kill with no system counts toward its faction's stacks wherever they are, as every kill used to.</li>
 *   <li>A contract with no target system, not yet redirected, is still at its hunting ground, so its destination
 *       is the target system.</li>
 *   <li>One already redirected has lost that destination to its turn-in. It joins its faction's stack when that
 *       faction has only one - the usual case, a stack part-redirected when the app was updated - and otherwise
 *       forms a stack with no system, which takes its faction's kills from anywhere.</li>
 * </ul>
 */
public final class MassacreStacks {

    private MassacreStacks() {
    }

    /**
     * One target's contracts and the progress they share.
     *
     * @param targetFaction the faction every contract in the stack names
     * @param targetSystem  the system its kills must be made in, or null when no contract in it says
     * @param missions      the contracts, in the order they were accepted
     * @param progress      their shared progress
     */
    public record Stack(String targetFaction, String targetSystem, List<MissionDto> missions,
                        MassacreProgress progress) {

        /**
         * Whether the game has confirmed every contract in the stack, leaving only the turn-in.
         */
        public boolean isConfirmed() {
            return progress.killsRemaining() == 0;
        }
    }

    /**
     * The contracts grouped by target, each group counted on its own. Stacks come back in the order their first
     * contract was accepted, so a caller that lists them gets a stable order across polls.
     *
     * @return the stacks, never null; empty when no contract names a target
     */
    public static List<Stack> of(Collection<MissionDto> missions, Collection<MassacreKill> kills) {
        List<MissionDto> sorted = missions.stream()
                .filter(Objects::nonNull)
                .filter(mission -> mission.getMissionTargetFaction() != null)
                .sorted(MassacreProgress.ACCEPTANCE_ORDER)
                .toList();

        // Contracts whose system is known decide which stacks exist; the ones that lost it join afterwards.
        Map<StackKey, List<MissionDto>> byTarget = new LinkedHashMap<>();
        List<MissionDto> systemUnknown = new ArrayList<>();
        for (MissionDto mission : sorted) {
            String system = targetSystemOf(mission);
            if (system == null) {
                systemUnknown.add(mission);
            } else {
                byTarget.computeIfAbsent(new StackKey(mission.getMissionTargetFaction(), system),
                        key -> new ArrayList<>()).add(mission);
            }
        }
        for (MissionDto mission : systemUnknown) {
            List<StackKey> sameFaction = byTarget.keySet().stream()
                    .filter(key -> key.faction().equals(mission.getMissionTargetFaction()) && key.system() != null)
                    .toList();
            StackKey key = sameFaction.size() == 1
                    ? sameFaction.getFirst()
                    : new StackKey(mission.getMissionTargetFaction(), null);
            byTarget.computeIfAbsent(key, k -> new ArrayList<>()).add(mission);
        }

        List<Stack> stacks = new ArrayList<>();
        byTarget.forEach((key, group) -> {
            List<MissionDto> contracts = group.stream().sorted(MassacreProgress.ACCEPTANCE_ORDER).toList();
            String system = key.system() == null ? null : targetSystemOf(contracts.stream()
                    .filter(mission -> targetSystemOf(mission) != null).findFirst().orElseThrow());
            List<MassacreKill> counted = kills.stream()
                    .filter(Objects::nonNull)
                    .filter(kill -> madeIn(kill, system))
                    .toList();
            stacks.add(new Stack(key.faction(), system, contracts, MassacreProgress.fromKills(contracts, counted)));
        });
        // Acceptance order of each stack's first contract, which a late joiner may have moved earlier.
        stacks.sort(Comparator.comparing(stack -> stack.missions().getFirst(), MassacreProgress.ACCEPTANCE_ORDER));
        return List.copyOf(stacks);
    }

    /**
     * Whether a kill of this faction in this system counts toward this contract - the same test a stack applies
     * to its kills, for a caller that has one kill and wants to know whose it is.
     *
     * @param starSystem where the kill was made, or null when that is not known
     */
    public static boolean countsToward(MissionDto contract, String victimFaction, String starSystem) {
        return victimFaction != null
                && victimFaction.equals(contract.getMissionTargetFaction())
                && madeIn(new MassacreKill(victimFaction, null, starSystem), targetSystemOf(contract));
    }

    /**
     * Where a contract's kills must be made, or null when that is no longer on record. See the class comment.
     */
    static String targetSystemOf(MissionDto mission) {
        String system = mission.getTargetSystem();
        if (system == null && mission.getRedirectedAt() == null) system = mission.getDestinationSystem();
        return system == null || system.isBlank() ? null : system;
    }

    /**
     * Whether a kill can count toward a stack in this system. Either side unknown is not a mismatch.
     */
    private static boolean madeIn(MassacreKill kill, String system) {
        return system == null || kill.starSystem() == null || system.equalsIgnoreCase(kill.starSystem());
    }

    /**
     * A stack's identity: the target, and its system compared without case, since the journal and the
     * position the app keeps both spell it but not necessarily alike.
     */
    private record StackKey(String faction, String system) {
        StackKey {
            system = system == null ? null : system.toLowerCase(Locale.ROOT);
        }
    }

    /**
     * The stack the commander is working, for a caller that can show only one.
     * <ol>
     *   <li><b>One still owing kills beats one the game has confirmed.</b> A confirmed stack is waiting for
     *       its turn-in and has nothing left to count.</li>
     *   <li><b>Then the one whose target was killed most recently.</b> That is the hunt the commander is on
     *       right now. Only a kill made after the stack's first contract was accepted says so; one from
     *       before it, or with no readable time, says nothing about this stack.</li>
     *   <li><b>Then the one taken first</b>, the order {@link #of} returns.</li>
     * </ol>
     *
     * @return the featured stack, or empty when there are none
     */
    public static Optional<Stack> featured(List<Stack> stacks, Collection<MassacreKill> kills) {
        Comparator<Stack> order = Comparator
                .comparing(Stack::isConfirmed)
                .thenComparing(stack -> latestKill(stack, kills), Comparator.reverseOrder());
        // List.sort is stable, so stacks still tied keep the acceptance order they came in.
        List<Stack> ranked = new ArrayList<>(stacks);
        ranked.sort(order);
        return ranked.stream().findFirst();
    }

    /**
     * When the stack's target was last killed since the stack was opened, or epoch when it has not been.
     */
    private static Instant latestKill(Stack stack, Collection<MassacreKill> kills) {
        Instant opened = MassacreProgress.acceptedAt(stack.missions().getFirst());
        return kills.stream()
                .filter(Objects::nonNull)
                .filter(kill -> stack.targetFaction().equals(kill.victimFaction()))
                .filter(kill -> madeIn(kill, stack.targetSystem()))
                .map(kill -> MassacreProgress.parseOr(kill.earnedAt(), null))
                .filter(Objects::nonNull)
                .filter(earned -> !earned.isBefore(opened))
                .max(Comparator.naturalOrder())
                .orElse(Instant.EPOCH);
    }
}
