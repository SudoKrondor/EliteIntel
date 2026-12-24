package elite.intel.gameapi.journal.subscribers;

import com.google.common.eventbus.Subscribe;
import elite.intel.ai.mouth.EventNarrator;
import elite.intel.announcements.Announcement;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.AnnouncementManager;
import elite.intel.db.managers.MissionManager;
import elite.intel.gameapi.journal.events.ShipTargetedEvent;
import elite.intel.gameapi.missions.MassacreStacks;
import elite.intel.session.PlayerSession;
import elite.intel.util.Ranks;
import elite.intel.util.TTSFriendlyNumberConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import static elite.intel.util.StringUtls.localizedEvent;

public class ShipTargetedEventSubscriber {

    /**
     * The combat rank names ShipTargeted reports in {@code PilotRank}, ordered so the list index is
     * the rank number {@link Ranks#getCombatRankMap()} is keyed by. The journal gives the target's
     * rank as a name while the rank map is numeric, so this is the bridge between the two.
     */
    private static final List<String> PILOT_COMBAT_RANKS = List.of(
            "Harmless", "Mostly Harmless", "Novice", "Competent", "Expert", "Master",
            "Dangerous", "Deadly", "Elite", "Elite I", "Elite II", "Elite III", "Elite IV", "Elite V"
    );

    private final Logger log = LogManager.getLogger(ShipTargetedEventSubscriber.class);
    private final PlayerSession playerSession = PlayerSession.getInstance();
    private final MissionManager missionManager = MissionManager.getInstance();

    @Subscribe public void onShipTargetedEvent(ShipTargetedEvent event) {

        log.debug(event.toJson());

        String pilotRankLocalized = localizedCombatRank(event.getPilotRank());

        String legalStatus = event.getLegalStatus() == null ? null : event.getLegalStatus().toLowerCase();
        int bounty = event.getBounty();
        String missionTargetOrNull = isMissionTargetOrNull(event);

        float shieldHealth = event.getShieldHealth();
        float hullHealth = event.getHullHealth();
        // Asked before the contact is marked as announced, so one scanned while this was off is still called out
        // once it is on.
        if (announceScan(event, legalStatus, missionTargetOrNull) && AnnouncementManager.getInstance().allows(Announcement.TARGETS)) {

            String contactType = missionTargetOrNull.trim().equals("Mission Target")
                    ? localizedEvent("event.target.missionTarget")
                    : localizedEvent("event.target.legalTarget");

            // Assembled as a joined list rather than by appending separators, so a detail that is
            // absent (undamaged shields, intact hull) leaves no dangling comma for TTS to read out.
            List<String> details = new ArrayList<>();
            // No legal status among them: only a wanted ship is announced, and "Legal Target" (or "Mission
            // Target") already tells the commander it can be shot. A word less in a combat callout.
            details.add(pilotRankLocalized == null ? localizedEvent("event.target.rankUnknown") : pilotRankLocalized);
            details.add(bounty == 0 ? localizedEvent("event.target.noBounty") : localizedEvent("event.target.bounty", TTSFriendlyNumberConverter.formatBountyForSpeech(bounty)));

            StringBuilder info = new StringBuilder(localizedEvent("event.target.contact", contactType))
                    .append(' ').append(String.join(", ", details)).append('.');

            if (shieldHealth == 0) {
                info.append(' ').append(localizedEvent("event.target.shieldsOffline"));
            } else if (shieldHealth < 50) {
                info.append(' ').append(localizedEvent("event.target.shields", String.format("%.0f", shieldHealth)));
            }
            if (hullHealth < 50) {
                info.append(' ').append(localizedEvent("event.target.hull", String.format("%.0f", hullHealth)));
            }

            // WHY: the dedupe is an optimisation on top of the callout, never a gate on it. A contact whose
            // raw identity is incomplete cannot be keyed, so it is announced every time rather than silenced:
            // hearing the same contact twice costs the commander a repeated sentence, missing it once costs
            // them the contact. A guard rather than a routine path - a real journal of 2132 events held no
            // stage-3 Wanted scan missing any of the three components.
            ShipScanIdentity identity = ShipScanIdentity.fromRaw(
                    event.getPilotName(), event.getShip(), event.getFaction()).orElse(null);
            if (identity == null) {
                // Logged like the eviction miss in BountyEventSubscriber, so both ends of the identity
                // contract report the same way when the journal does not carry what it needs.
                log.debug("Ship-scan dedupe skipped for ShipTargeted; incomplete raw identity:"
                                + " PilotName={}, Ship={}, Faction={}",
                        event.getPilotName(), event.getShip(), event.getFaction());
            } else {
                String existingScan = playerSession.getShipScan(identity.key());
                if (existingScan != null && !existingScan.isEmpty()) return;
                playerSession.putShipScan(identity.key(), identity.preimage());
            }
            EventNarrator.critical(CrewStation.TACTICAL, info.toString());
        }
    }


    /**
     * Translates the target's combat rank name into the active language, or returns {@code null}
     * when the journal reported no rank or one we do not know, so the caller can fall back to
     * "rank unknown" rather than announce a wrong rank.
     */
    static String localizedCombatRank(String pilotRank) {
        if (pilotRank == null || pilotRank.isBlank()) return null;
        int rankNumber = PILOT_COMBAT_RANKS.indexOf(pilotRank.trim());
        if (rankNumber < 0) return null;
        return Ranks.getCombatRankMap().get(rankNumber);
    }

    private String isMissionTargetOrNull(ShipTargetedEvent event) {
        String faction = event.getFaction();
        String legalStatus = event.getLegalStatus();
        if (faction == null || faction.isBlank()) return null;
        if (legalStatus == null || legalStatus.isBlank()) return null;

        // A ship is a mission target only where a contract would count its kill: its faction, in its system.
        String here = PlayerSession.getInstance().currentStarSystem();
        boolean missionTarget = missionManager.getMissions(missionManager.getPirateMissionTypes()).values().stream()
                .anyMatch(contract -> MassacreStacks.countsToward(contract, faction, here));
        if (missionTarget) {
            return " Mission Target ";
        }

        if (event.isWanted()) {
            return " Legal Target ";
        } else return null;
    }

    private boolean announceScan(ShipTargetedEvent event, String legalStatus, String missionTarget) {
        if (missionTarget == null || missionTarget.isBlank()) return false;
        if (legalStatus == null) return false;
        if (event == null) return false;
        if (legalStatus.isBlank()) return false;
        if ("clean".equalsIgnoreCase(legalStatus)) return false;
        // Bounty is only populated at the final scan stage (3); announcing earlier reports a real
        // bounty as "no bounty" and the dedup then suppresses the corrected stage-3 announcement.
        if (event.getScanStage() < 3) return false;
        return event.isWanted();
    }
}
