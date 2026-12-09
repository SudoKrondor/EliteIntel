package elite.intel.diagnostics;

import elite.intel.db.util.Database;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.AlertDestination;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerAccess;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.integration.FrameShiftLink.PowerTarget;
import elite.intel.integration.FrameShiftLink.PowerTargets;
import elite.intel.integration.FrameShiftLink.TargetPriority;
import elite.intel.integration.FrameShiftLink.TargetType;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.ui.overlay.ShipBuildsCard;

import java.util.List;

/**
 * Fills overlay cards with made-up rows, so commands offered only while a card holds something can be routed in
 * diagnostics mode. There the command that would fill a card ("show my ship builds") is recorded, never run, so
 * without a seed those commands are never offered to the model at all.
 * <p>
 * {@code frameshift} holds a FrameShift builds list, a shopping list, an engineering plan with trades and an engineer
 * list, all at once, as a commander part-way through a build has them: the commands that share their phrasing are
 * then offered together, which is what a routing run must test. The engineer list is the one on screen, since only
 * one temporary card shows at a time. It also holds a FrameShift alert's destination, as a market alert leaves it,
 * which "take me there" can reach for two minutes, so seed again before testing it later. {@code none} empties them
 * all.
 * <p>
 * {@code powerplay} puts a Powerplay target list on screen, for "navigate to power target N" and its page commands.
 * Showing the list needs the commander pledged, which no seed changes.
 */
final class DiagnosticsSeeds {

    private DiagnosticsSeeds() {
    }

    /** Applies a named seed; returns false for an unknown name. */
    static boolean apply(String name) {
        switch (name) {
            case "frameshift" -> {
                ShipBuildsCard.getInstance().show(List.of(
                        new ShipBuild("diag-1", "Core mining", "anaconda", 1),
                        new ShipBuild("diag-2", "Explorer", "python", 2),
                        new ShipBuild("diag-3", "Bounty hunter", "krait_mkii", null)));
                BuildPartsCard.getInstance().show(new BuildPartsCard.ShoppingList("Core mining",
                        List.of(new BuildPartsCard.Stop("Jameson Memorial", "Shinrarta Dezhra",
                                List.of(new BuildPartsCard.Item("Int_Refinery_Size4_Class5", "Refinery 4A")))),
                        List.of()));
                BuildEngineeringCard.getInstance().show(new BuildEngineeringCard.Plan("Explorer", 2,
                        List.of(new BuildEngineeringCard.Stop("Felicity Farseer", "Deciat", "Farseer Inc", true,
                                List.of(new BuildEngineeringCard.Module("frameshiftdrive",
                                        "Int_Hyperdrive_Size5_Class5", "FSD_LongRange", 5, null,
                                        "Frame Shift Drive: Increased range G5")))),
                        List.of(), List.of("Datamined Wake Exceptions 4/9"),
                        List.of(new BuildEngineeringCard.Trade(MaterialKind.ENCODED,
                                "6 Core Dynamics Composites → 1 Datamined Wake Exceptions"))));
                EngineersCard.getInstance().show(new EngineersCard.Listed(new FoundEngineers(
                        "Int_Hyperdrive_Size5_Class5", "Frame Shift Drive", List.of(
                        new Engineer("Felicity Farseer", "Deciat", 6681123623626L, "Farseer Inc",
                                EngineerAccess.UNLOCKED, 5, 5, 92.4),
                        new Engineer("Mel Brandon", "Luchtaine", null, "The Brig", EngineerAccess.KNOWN, null, 5,
                                21.7))), 5));
                FrameShiftLink.getInstance().holdAlertDestination(
                        new AlertDestination(Database.currentCommander(), "Diaguandri", 670417429889L));
                return true;
            }
            case "powerplay" -> {
                PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(3, List.of(
                        new PowerTarget("Diaguandri", 670417429889L, TargetPriority.HIGH, TargetType.ACQUISITION,
                                18.7),
                        new PowerTarget("Sol", 10477373803L, TargetPriority.NORMAL, TargetType.UNDERMINING, 42.0),
                        new PowerTarget("Lave", null, TargetPriority.LOW, null, null))), "Aisling Duval"));
                return true;
            }
            case "none" -> {
                ShipBuildsCard.getInstance().show(List.of());
                BuildPartsCard.getInstance().close();
                BuildEngineeringCard.getInstance().close();
                EngineersCard.getInstance().show(new EngineersCard.Listed(
                        new FoundEngineers("", "", List.of()), null));
                FrameShiftLink.getInstance().forgetAlertDestination();
                PowerTargetsCard.getInstance().show(new PowerTargetsCard.Listed(new PowerTargets(0, List.of()), null));
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
