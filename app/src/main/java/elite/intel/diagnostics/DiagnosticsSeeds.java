package elite.intel.diagnostics;

import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.integration.FrameShiftLink.ShipBuild;
import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.ui.overlay.BuildPartsCard;
import elite.intel.ui.overlay.ShipBuildsCard;

import java.util.List;

/**
 * Fills overlay cards with made-up rows, so commands offered only while a card holds something can be routed in
 * diagnostics mode. There the command that would fill a card ("show my ship builds") is recorded, never run, so
 * without a seed those commands are never offered to the model at all.
 * <p>
 * {@code frameshift} holds a FrameShift builds list, a shopping list and an engineering plan with trades, all at
 * once, as a commander part-way through a build has them: the commands that share their phrasing are then offered
 * together, which is what a routing run must test. {@code none} empties all three.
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
                return true;
            }
            case "none" -> {
                ShipBuildsCard.getInstance().show(List.of());
                BuildPartsCard.getInstance().close();
                BuildEngineeringCard.getInstance().close();
                return true;
            }
            default -> {
                return false;
            }
        }
    }
}
