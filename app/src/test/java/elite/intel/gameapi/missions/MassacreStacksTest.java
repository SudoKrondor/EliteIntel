package elite.intel.gameapi.missions;

import com.google.gson.JsonParser;
import elite.intel.gameapi.journal.events.MissionAcceptedEvent;
import elite.intel.gameapi.journal.events.dto.MissionDto;
import elite.intel.util.json.GsonFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MassacreStacksTest {

    /**
     * Gray's mixed-target fixture (Massacre Brain research handoff, 2026-11-29): three providers, two targets
     * in one system, two kills of X and three of Y. Counted as one stack, Y's contract advanced on X's two kills
     * while its own three were ignored, and the whole set was costed at 7 kills instead of 7 + 6.
     */
    @Test
    @DisplayName("contracts against different targets are counted as separate stacks")
    void grayMixedTargetFixture() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 5, "2026-11-01T00:00:00Z"),
                mission(2, "Provider B", "Target X", 7, "2026-11-01T00:00:00Z"),
                mission(3, "Provider C", "Target Y", 6, "2026-11-01T00:00:00Z"));
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 2, "2026-11-01T00:01:00Z"));
        kills.addAll(kills("Target Y", 3, "2026-11-01T00:02:00Z"));

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(missions, kills);

        assertEquals(List.of("Target X", "Target Y"), stacks.stream().map(MassacreStacks.Stack::targetFaction).toList());
        MassacreProgress x = stacks.get(0).progress();
        MassacreProgress y = stacks.get(1).progress();
        assertEquals(3, x.killsRemainingByFaction().get("Provider A"), "M1: 5 - 2");
        assertEquals(5, x.killsRemainingByFaction().get("Provider B"), "M2: 7 - 2");
        assertEquals(3, y.killsRemainingByFaction().get("Provider C"), "M3: 6 - 3, its own kills only");
        assertFalse(x.killsRemainingByFaction().containsKey("Provider C"));
        assertEquals(7, x.killsRequired());
        assertEquals(6, y.killsRequired());
        assertEquals(13, x.killsRequired() + y.killsRequired(), "two targets share no kills, so their costs add");
    }

    /**
     * The common way to hold two targets: the first stack is done but not yet handed in, and the next is being
     * flown. Counted as one stack, the first-accepted target was the only one whose kills counted.
     */
    @Test
    @DisplayName("a confirmed stack waiting to be handed in does not swallow the next stack's kills")
    void aConfirmedStackDoesNotSwallowTheNextOnesKills() {
        MissionDto done = mission(1, "Provider A", "Old Pirates", 4, "2026-11-01T00:00:00Z");
        done.setRedirectedAt("2026-11-01T01:00:00Z");
        MissionDto next = mission(2, "Provider B", "New Pirates", 10, "2026-11-01T02:00:00Z");
        List<MassacreKill> kills = kills("New Pirates", 6, "2026-11-01T03:00:00Z");

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(List.of(done, next), kills);
        MassacreStacks.Stack featured = MassacreStacks.featured(stacks, kills).orElseThrow();

        assertEquals("New Pirates", featured.targetFaction());
        assertEquals(6, featured.progress().killsDone());
        assertTrue(stacks.getFirst().isConfirmed());
    }

    @Test
    @DisplayName("the featured stack is the open one whose target was killed last")
    void theFeaturedStackIsTheOneBeingHunted() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"),
                mission(2, "Provider B", "Target Y", 10, "2026-11-01T00:00:00Z"));
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 3, "2026-11-01T01:00:00Z"));
        kills.addAll(kills("Target Y", 1, "2026-11-01T02:00:00Z"));

        assertEquals("Target Y", featured(missions, kills));
    }

    @Test
    @DisplayName("with no kills to go on, the stack taken first is featured")
    void withNoKillsTheFirstStackIsFeatured() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"),
                mission(2, "Provider B", "Target Y", 10, "2026-11-01T01:00:00Z"));

        assertEquals("Target X", featured(missions, List.of()));
    }

    @Test
    @DisplayName("a kill made before a stack was opened does not make it the one being hunted")
    void aKillBeforeTheStackWasOpenedSaysNothingAboutIt() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"),
                mission(2, "Provider B", "Target Y", 10, "2026-11-01T05:00:00Z"));
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 1, "2026-11-01T02:00:00Z"));
        kills.addAll(kills("Target Y", 1, "2026-11-01T03:00:00Z"));

        assertEquals("Target X", featured(missions, kills));
    }

    @Test
    @DisplayName("one provider's contracts against two targets run side by side, not in a queue")
    void oneProviderAgainstTwoTargetsDoesNotQueue() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 5, "2026-11-01T00:00:00Z"),
                mission(2, "Provider A", "Target Y", 5, "2026-11-01T00:00:00Z"));
        List<MassacreKill> kills = kills("Target Y", 2, "2026-11-01T01:00:00Z");

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(missions, kills);

        assertEquals(5, stacks.get(0).progress().killsRemaining());
        assertEquals(3, stacks.get(1).progress().killsRemaining());
    }

    @Test
    void noMissionsMeansNoStacks() {
        assertTrue(MassacreStacks.of(List.of(), List.of()).isEmpty());
        assertTrue(MassacreStacks.featured(List.of(), List.of()).isEmpty());
    }

    @Test
    @DisplayName("a mixed set handed straight to MassacreProgress is refused, not miscounted")
    void progressRefusesAMixedSet() {
        List<MissionDto> missions = List.of(
                mission(1, "Provider A", "Target X", 5, "2026-11-01T00:00:00Z"),
                mission(2, "Provider B", "Target Y", 5, "2026-11-01T00:00:00Z"));

        assertThrows(IllegalArgumentException.class, () -> MassacreProgress.fromKills(missions, List.of()));
    }

    // -- target system ---------------------------------------------------------

    /**
     * A contract counts only kills made in the system it names, so one faction hunted in two systems is two
     * stacks - Gray's negative control, which Massacre Brain also counted in both.
     */
    @Test
    @DisplayName("one faction in two systems is two stacks, each counting only its own system's kills")
    void oneFactionInTwoSystemsIsTwoStacks() {
        List<MissionDto> missions = List.of(
                inSystem(mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"), "Alpha"),
                inSystem(mission(2, "Provider B", "Target X", 10, "2026-11-01T00:00:00Z"), "Beta"));
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 3, "2026-11-01T01:00:00Z", "Alpha"));
        kills.addAll(kills("Target X", 1, "2026-11-01T01:00:00Z", "BETA"));

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(missions, kills);

        assertEquals(List.of("Alpha", "Beta"), stacks.stream().map(MassacreStacks.Stack::targetSystem).toList());
        assertEquals(3, stacks.get(0).progress().killsDone());
        assertEquals(1, stacks.get(1).progress().killsDone(), "systems are matched without case");
    }

    @Test
    @DisplayName("a kill recorded before systems were kept still counts, wherever the stack is")
    void aKillWithNoSystemIsNotRuledOut() {
        List<MissionDto> missions = List.of(
                inSystem(mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"), "Alpha"));

        MassacreStacks.Stack stack = MassacreStacks.of(missions, kills("Target X", 2, "2026-11-01T01:00:00Z"))
                .getFirst();

        assertEquals(2, stack.progress().killsDone());
    }

    /**
     * The redirect moves the destination to the turn-in. The target system is kept apart, so a confirmed
     * contract stays in the stack it was flown in.
     */
    @Test
    @DisplayName("a redirect does not move a contract out of its stack")
    void aRedirectKeepsTheTargetSystem() {
        MissionDto done = inSystem(mission(1, "Provider A", "Target X", 4, "2026-11-01T00:00:00Z"), "Alpha");
        done.setDestinationSystem("Turn-in");
        done.setRedirectedAt("2026-11-01T01:00:00Z");
        MissionDto open = inSystem(mission(2, "Provider B", "Target X", 10, "2026-11-01T00:00:00Z"), "Alpha");

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(List.of(done, open), List.of());

        assertEquals(1, stacks.size());
        assertEquals("Alpha", stacks.getFirst().targetSystem());
    }

    /**
     * Stored before the target system was kept: not yet redirected, the destination still is the hunting ground.
     */
    @Test
    @DisplayName("an older contract still at its hunting ground takes its destination as the target system")
    void anOlderOpenContractUsesItsDestination() {
        MissionDto older = mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z");
        older.setDestinationSystem("Alpha");
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 2, "2026-11-01T01:00:00Z", "Alpha"));
        kills.addAll(kills("Target X", 5, "2026-11-01T01:00:00Z", "Elsewhere"));

        MassacreStacks.Stack stack = MassacreStacks.of(List.of(older), kills).getFirst();

        assertEquals("Alpha", stack.targetSystem());
        assertEquals(2, stack.progress().killsDone());
    }

    /**
     * The update-day case: a provider's first contract redirected before the target system was kept, its second
     * still running. The first has lost its system to the turn-in, but must stay in the stack, or the second loses
     * the redirect that says when it started counting and takes its predecessor's kills too.
     */
    @Test
    @DisplayName("an older redirected contract joins its faction's only stack, keeping the provider's queue")
    void anOlderRedirectedContractJoinsItsFactionsStack() {
        MissionDto first = mission(1, "Provider A", "Target X", 4, "2026-11-01T00:00:00Z");
        first.setDestinationSystem("Turn-in");
        first.setRedirectedAt("2026-11-01T01:00:00Z");
        MissionDto second = inSystem(mission(2, "Provider A", "Target X", 8, "2026-11-01T00:00:00Z"), "Alpha");
        List<MassacreKill> kills = new ArrayList<>();
        kills.addAll(kills("Target X", 4, "2026-11-01T00:30:00Z", "Alpha"));
        kills.addAll(kills("Target X", 3, "2026-11-01T02:00:00Z", "Alpha"));

        List<MassacreStacks.Stack> stacks = MassacreStacks.of(List.of(first, second), kills);

        assertEquals(1, stacks.size());
        assertEquals(1, stacks.getFirst().progress().completedByFaction().get("Provider A"));
        assertEquals(5, stacks.getFirst().progress().killsRemainingByFaction().get("Provider A"),
                "only the three kills after the redirect are the second contract's");
    }

    /**
     * The target system comes from the accepted contract's destination and is not touched by the redirect,
     * which is what moves the destination to the turn-in.
     */
    @Test
    @DisplayName("an accepted kill contract keeps its destination as its target system")
    void anAcceptedContractRecordsItsTargetSystem() {
        String json = """
                {"timestamp":"2026-06-11T20:02:45Z","event":"MissionAccepted","Faction":"Defence Force of Chup Kamui",
                 "Name":"Mission_MassacreWing","LocalisedName":"Kill Crew of Nanabozho faction Pirates",
                 "TargetType":"$MissionUtil_FactionTag_Pirate;","TargetFaction":"Crew of Nanabozho",
                 "KillCount":24,"DestinationSystem":"Nanabozho","Expiry":"2026-06-18T20:02:45Z","Wing":true,
                 "Influence":"++","Reputation":"++","Reward":5000000,"MissionID":1}
                """;
        MissionDto contract = new MissionDto(new MissionAcceptedEvent(JsonParser.parseString(json).getAsJsonObject()));
        contract.setDestinationSystem("Chup Kamui");
        contract.setRedirectedAt("2026-06-13T03:37:24Z");

        assertEquals("Nanabozho", contract.getTargetSystem());
        assertEquals("Nanabozho", MassacreStacks.of(List.of(contract), List.of()).getFirst().targetSystem());
    }

    @Test
    @DisplayName("a kill counts toward a contract only in its target system")
    void countsTowardChecksFactionAndSystem() {
        MissionDto contract = inSystem(mission(1, "Provider A", "Target X", 10, "2026-11-01T00:00:00Z"), "Alpha");

        assertTrue(MassacreStacks.countsToward(contract, "Target X", "alpha"));
        assertTrue(MassacreStacks.countsToward(contract, "Target X", null), "position unknown is not ruled out");
        assertFalse(MassacreStacks.countsToward(contract, "Target X", "Beta"));
        assertFalse(MassacreStacks.countsToward(contract, "Target Y", "Alpha"));
    }

    private static String featured(List<MissionDto> missions, List<MassacreKill> kills) {
        return MassacreStacks.featured(MassacreStacks.of(missions, kills), kills).orElseThrow().targetFaction();
    }

    private static List<MassacreKill> kills(String faction, int count, String earnedAt) {
        List<MassacreKill> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(new MassacreKill(faction, earnedAt));
        return out;
    }

    private static List<MassacreKill> kills(String faction, int count, String earnedAt, String starSystem) {
        List<MassacreKill> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(new MassacreKill(faction, earnedAt, starSystem));
        return out;
    }

    private static MissionDto inSystem(MissionDto mission, String targetSystem) {
        mission.setTargetSystem(targetSystem);
        mission.setDestinationSystem(targetSystem);
        return mission;
    }

    private static MissionDto mission(long id, String provider, String target, int kills, String acceptedAt) {
        String json = "{"
                + "\"missionId\":" + id + ","
                + "\"faction\":\"" + provider + "\","
                + "\"missionTargetFaction\":\"" + target + "\","
                + "\"killCount\":" + kills + ","
                + "\"acceptedAt\":\"" + acceptedAt + "\","
                + "\"reward\":0}";
        return GsonFactory.getGson().fromJson(json, MissionDto.class);
    }
}
