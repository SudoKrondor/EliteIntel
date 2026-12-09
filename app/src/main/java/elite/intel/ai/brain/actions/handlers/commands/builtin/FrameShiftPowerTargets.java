package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.PowerTargetsResult;
import elite.intel.session.PlayerSession;
import elite.intel.ui.overlay.PowerTargetsCard;
import elite.intel.util.StringUtls;

/**
 * The commander's saved Powerplay targets, read from FrameShift Command and numbered on the overlay: what
 * {@link ShowFrameShiftPowerTargetsCommand} says, and whether the commander is pledged at all, which every target
 * command needs.
 */
final class FrameShiftPowerTargets {

    private FrameShiftPowerTargets() {
    }

    /** The power the commander is pledged to, or null when they are not or the journal has not said. */
    static String pledgedPower() {
        var ranks = PlayerSession.getInstance().getRankAndProgressDto();
        return ranks != null && ranks.isPledged() ? ranks.getPledgedToPower() : null;
    }

    /** Lists the targets on the overlay; returns the line to speak. */
    static String show(FrameShiftLink link, String power) {
        return switch (link.listPowerTargets()) {
            case PowerTargetsResult.Found found when FrameShiftBuildShopping.otherCommander(found.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case PowerTargetsResult.Found found -> {
                PowerTargetsCard.Listed listed = new PowerTargetsCard.Listed(found.found(), power);
                PowerTargetsCard.getInstance().show(listed);
                yield spoken(listed);
            }
            case PowerTargetsResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case PowerTargetsResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case PowerTargetsResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    /** How many are on screen, and how many more FrameShift keeps than it sent. Pure, so it can be tested. */
    static String spoken(PowerTargetsCard.Listed listed) {
        int shown = listed.targets().targets().size();
        if (shown == 0) return StringUtls.localizedResponse("handler.frameshift.powerTargets.none");
        String line = StringUtls.localizedResponse("handler.frameshift.powerTargets.found", String.valueOf(shown));
        int count = listed.targets().count();
        if (count > shown) {
            line += " " + StringUtls.localizedResponse("handler.frameshift.powerTargets.more", String.valueOf(count),
                    String.valueOf(shown));
        }
        return line;
    }
}
