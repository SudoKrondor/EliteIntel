package elite.intel.ai.brain.actions.handlers.commands.builtin;

import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.db.FuzzySearch;
import elite.intel.db.managers.ReminderManager;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.journal.events.dto.shiploadout.ShipLoadOutDto;
import elite.intel.integration.FrameShiftLink;
import elite.intel.integration.FrameShiftLink.Engineer;
import elite.intel.integration.FrameShiftLink.EngineerSearchResult;
import elite.intel.integration.FrameShiftLink.FoundEngineers;
import elite.intel.session.PlayerSession;
import elite.intel.ui.overlay.EngineersCard;
import elite.intel.util.StringUtls;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Finding an engineer for a fitted module through FrameShift Command, shared by "who can engineer my FSD" and
 * "navigate to engineer 2": the module the commander named is matched to one on the ship, FrameShift lists the
 * engineers who offer it, and the list goes on {@link EngineersCard}. One engineer is flown to at once.
 */
final class FrameShiftEngineers {

    private FrameShiftEngineers() {
    }

    /**
     * Finds the engineers for the fitted module the commander named; returns the line to speak.
     *
     * @param grade the grade asked for, 1 to 5, or null
     */
    static String find(FrameShiftLink link, String spokenModule, Integer grade) {
        ShipLoadOutDto loadout = PlayerSession.getInstance().getShipLoadout();
        List<FittedModuleMatch.Fitted> fitted = FittedModuleMatch.of(loadout == null ? null : loadout.getModules());
        if (fitted.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.findEngineer.noLoadout");
        Optional<FittedModuleMatch.Fitted> module = FittedModuleMatch.match(spokenModule, fitted,
                spoken -> FuzzySearch.fuzzyShipModuleMatch(spoken, 3));
        if (module.isEmpty())
            return StringUtls.localizedResponse("handler.frameshift.findEngineer.notFitted", spokenModule);

        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.frameshift.findEngineer.asking"), false);
        return switch (link.findEngineer(module.get().symbol(), grade)) {
            case EngineerSearchResult.Found found when FrameShiftBuildShopping.otherCommander(found.fid()) ->
                    StringUtls.localizedResponse("handler.frameshift.builds.otherCommander");
            case EngineerSearchResult.Found found -> listed(found.found(), grade);
            case EngineerSearchResult.Refused refused
                    when "unknown_module".equals(refused.code()) || "not_engineerable".equals(refused.code()) ->
                    StringUtls.localizedResponse("handler.frameshift.findEngineer.notEngineerable",
                            module.get().kind());
            case EngineerSearchResult.Refused refused -> FrameShiftBuildShopping.refused(refused.code());
            case EngineerSearchResult.Offline ignored -> StringUtls.localizedResponse("handler.frameshift.offline");
            case EngineerSearchResult.TimedOut ignored -> StringUtls.localizedResponse("handler.frameshift.timedOut");
        };
    }

    private static String listed(FoundEngineers found, Integer grade) {
        EngineersCard card = EngineersCard.getInstance();
        EngineersCard.Listed listed = new EngineersCard.Listed(found, grade);
        card.show(listed);
        if (found.engineers().isEmpty()) {
            return StringUtls.localizedResponse("handler.frameshift.findEngineer.noneAtGrade", found.moduleName(),
                    String.valueOf(grade == null ? 1 : grade));
        }
        if (found.engineers().size() == 1) return navigate(found.engineers().getFirst(), listed);
        return spoken(listed);
    }

    /**
     * What the commander hears of a list: how many engineers offer the module, the nearest unlocked one or that none
     * is, and how to pick one. Package-private and pure so it can be tested.
     */
    static String spoken(EngineersCard.Listed listed) {
        FoundEngineers found = listed.found();
        List<String> lines = new ArrayList<>();
        String count = String.valueOf(found.engineers().size());
        lines.add(listed.grade() == null
                ? StringUtls.localizedResponse("handler.frameshift.findEngineer.found", count, found.moduleName())
                : StringUtls.localizedResponse("handler.frameshift.findEngineer.foundAtGrade", count,
                found.moduleName(), String.valueOf(listed.grade())));
        // FrameShift sends the unlocked engineers first, each group nearest first.
        found.engineers().stream().filter(Engineer::isUnlocked).findFirst().ifPresentOrElse(
                nearest -> lines.add(StringUtls.localizedResponse("handler.frameshift.findEngineer.nearestUnlocked",
                        nearest.name(), nearest.system())),
                () -> lines.add(StringUtls.localizedResponse("handler.frameshift.findEngineer.noneUnlocked")));
        lines.add(StringUtls.localizedResponse("handler.frameshift.findEngineer.pickNumber"));
        return String.join(" ", lines);
    }

    /**
     * Flies to an engineer on the list: closes the card, sets a reminder at their base naming the module and grade,
     * and plots the route unless the ship is in their system already. A locked engineer is said to be locked.
     */
    static String navigate(Engineer engineer, EngineersCard.Listed listed) {
        EngineersCard.getInstance().close();
        String module = listed.found().moduleName();
        String reminder = listed.grade() == null
                ? StringUtls.localizedResponse("handler.frameshift.findEngineer.reminder", engineer.name(), module)
                : StringUtls.localizedResponse("handler.frameshift.findEngineer.reminderAtGrade", engineer.name(),
                module, String.valueOf(listed.grade()));
        ReminderManager.getInstance().setReminder(reminder, engineer.system(),
                engineer.station().isEmpty() ? null : engineer.station(), null);

        String base = engineer.station().isEmpty() ? engineer.system() : engineer.station();
        String locked = engineer.isUnlocked() ? ""
                : " " + StringUtls.localizedResponse("handler.frameshift.findEngineer.locked", engineer.name());
        if (engineer.system().equalsIgnoreCase(PlayerSession.getInstance().currentStarSystem())) {
            return StringUtls.localizedResponse("handler.frameshift.findEngineer.here", engineer.name(),
                    engineer.system(), base) + locked;
        }
        return new RoutePlotter().plotRouteAnd(StringUtls.localizedResponse("handler.frameshift.findEngineer.routeTo",
                engineer.name(), base, engineer.system()) + locked, engineer.system());
    }
}
