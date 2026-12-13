package elite.intel.ai.brain.actions.handlers.queries;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.queries.struct.AiDataStruct;
import elite.intel.ai.brain.vega.SpokenAmounts;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.CombatBondManager;
import elite.intel.db.managers.MissionManager;
import elite.intel.gameapi.journal.events.dto.BountyDto;
import elite.intel.gameapi.journal.events.dto.MissionDto;
import elite.intel.gameapi.missions.MassacreKill;
import elite.intel.gameapi.missions.MassacreProgress;
import elite.intel.gameapi.missions.MassacreStacks;
import elite.intel.session.PlayerSession;
import elite.intel.util.yaml.ToYamlConvertable;
import elite.intel.util.yaml.YamlFactory;

import java.time.Instant;
import java.util.*;

@RegisterQuery(station = CrewStation.TACTICAL)
public class AnalyzePirateMissionQuery extends BaseQueryAnalyzer implements IntelQuery {
    public static final String ID = "query_pirate_mission";

    @Override
    public String llmDescription() {
        return "Report progress on active massacre (kill) missions, pirate or war: kills remaining per faction and total, and the total combined reward.";
    }


    @Override public String id() { return ID; }


    private final PlayerSession session = PlayerSession.getInstance();
    private final MissionManager missionManager = MissionManager.getInstance();

    @Override
    public JsonObject handle(String action, JsonObject params, String originalUserInput) {
        // The same stack and the same kills as the HUD card, so the bar and the spoken answer agree.
        Map<Long, MissionDto> missions = missionManager.getMassacreStack();
        Set<BountyDto> bounties = session.getBounties();
        String remainingKills = computeKillsRemaining(missions,
                MassacreKill.of(bounties, CombatBondManager.getInstance().kills()));
        long missionProfit = computeMissionProfit(missions, bounties);
        String instructions = """
                Answer the user's question about active massacre (kill) missions.
                
                Data fields:
                - totalMissionKillsLeft: pre-computed kills remaining per faction and total, formatted as a summary string
                - totalMissionProfit: pre-computed total credit reward from missions and bounties combined
                
                Rules:
                - All values are pre-computed. Do not recalculate.
                - If asked about kills remaining: report totalMissionKillsLeft directly.
                - If asked about profit or reward: report totalMissionProfit directly.
                - Otherwise: report both fields as a brief summary.
                """ + SpokenAmounts.RULE;
        return process(new AiDataStruct(instructions, new DataDto(remainingKills, missionProfit)), originalUserInput);
    }

    /**
     * Formats the shared {@link MassacreProgress} computation as prose for the
     * LLM. The simulation itself lives in MassacreProgress so the HUD overlay
     * reports the same numbers; only the wording belongs here.
     * <p>
     * Contracts against different targets - another faction, or the same one in another system - are separate
     * stacks ({@link MassacreStacks}) whose kills never overlap, so each is described under its own target and the total is their sum. A single stack keeps
     * the wording it always had.
     */
    // Package-private for the characterization tests that pin this wording.
    String computeKillsRemaining(Map<Long, MissionDto> missions, Collection<MassacreKill> kills) {
        List<MassacreStacks.Stack> stacks = MassacreStacks.of(missions.values(), kills);
        if (stacks.isEmpty()) {
            return "no missions available";
        }
        if (stacks.size() == 1) {
            return describe(stacks.getFirst().progress());
        }

        long total = stacks.stream().mapToLong(stack -> stack.progress().killsRemaining()).sum();
        StringBuilder sb = new StringBuilder()
                .append(total).append(" kills remain to complete the assignment, across ")
                .append(stacks.size()).append(" separate targets whose kills do not count for each other.");
        for (MassacreStacks.Stack stack : stacks) {
            sb.append(" Target ").append(stack.targetFaction());
            if (stack.targetSystem() != null) sb.append(" in ").append(stack.targetSystem());
            sb.append(": ").append(describe(stack.progress()));
            if (sb.charAt(sb.length() - 1) != '.') sb.append('.');
        }
        return sb.toString();
    }

    /**
     * One stack as prose: what it still needs, then each provider's active mission.
     */
    private static String describe(MassacreProgress progress) {
        List<String> factionSummaries = new ArrayList<>();
        List<String> sortedFactions = new ArrayList<>(progress.killsRemainingByFaction().keySet());
        sortedFactions.sort(String::compareTo);
        for (String faction : sortedFactions) {
            int completed = progress.completedByFaction().getOrDefault(faction, 0);
            int killsRemaining = progress.killsRemainingByFaction().getOrDefault(faction, 0);
            StringBuilder summary = new StringBuilder();
            summary.append(faction).append(" ").append(killsRemaining).append(" Kills remaining");
            if (completed > 0) {
                summary.append(", ").append(completed == 1 ? "one" : completed).append(" mission");
                if (completed > 1) summary.append("s");
                summary.append(" completed");
            }
            factionSummaries.add(summary.toString());
        }

        String summary = String.join(". ", factionSummaries);
        StringBuilder sb = new StringBuilder();
        if (!factionSummaries.isEmpty()) {
            sb.append(progress.killsRemaining()).append(" kills remain to complete the assignment. Summary: ");
        }
        sb.append(summary);
        return sb.toString();
    }

    private Instant missionAcceptedAt(MissionDto m) {
        String ts = m.getAcceptedAt();
        // null = old record with no timestamp; treat as epoch so all bounties count (backward compat)
        return ts != null ? Instant.parse(ts) : Instant.EPOCH;
    }

    private Instant bountyEarnedAt(BountyDto b) {
        String ts = b.getEarnedAt();
        // null = old record with no timestamp; treat as MAX so it counts toward any mission (backward compat)
        return ts != null ? Instant.parse(ts) : Instant.MAX;
    }

    private long computeMissionProfit(Map<Long, MissionDto> missionsMap, Set<BountyDto> bounties) {

        Collection<MissionDto> missions = missionsMap.values();
        long missionReward = 0;
        for (MissionDto mission : missions) {
            missionReward += mission.getReward();
        }

        long bountyReward = 0;
        for (BountyDto bounty : bounties) {
            bountyReward += bounty.getRewards().stream().mapToLong(BountyDto.Reward::getReward).sum();
        }
        return missionReward + bountyReward;
    }

    record DataDto(String totalMissionKillsLeft, long totalMissionProfit) implements ToYamlConvertable {
        @Override public String toYaml() {
            return YamlFactory.toYaml(this) + SpokenAmounts.yamlLine("totalMissionProfit", totalMissionProfit);
        }
    }
}