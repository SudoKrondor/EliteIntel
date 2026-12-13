package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.brain.vega.VegaRuntime;
import elite.intel.crew.CrewStation;
import elite.intel.gameapi.inputs.RoutePlotter;
import elite.intel.gameapi.search.spansh.station.TradersAndBrokersSearch;
import elite.intel.gameapi.search.spansh.station.traderandbroker.TraderType;
import elite.intel.integration.FrameShiftLink.MaterialKind;
import elite.intel.session.Status;
import elite.intel.ui.overlay.BuildEngineeringCard;
import elite.intel.util.StringUtls;

import java.util.List;
import java.util.stream.Collectors;

/**
 * "Find a trader for my engineering materials" - the nearest material trader of the kind the first suggested trade of
 * the FrameShift engineering plan needs, with that kind's trades in the arrival reminder. The search is the one the
 * plain trader commands use.
 * <p>
 * Offered while the plan on the overlay has trades.
 */
@RegisterCommand(station = CrewStation.LOGISTICS)
public final class FindTraderForFrameShiftEngineeringCommand implements IntelCommand {
    public static final String ID = "find_trader_for_frameshift_engineering";

    private static final int RANGE_LY = 250;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String llmDescription() {
        return "Find and plot a route to the nearest material trader for the trades suggested by the FrameShift ship build engineering plan.";
    }

    @Override
    public boolean isVisibleForLLM(Status status) {
        return !BuildEngineeringCard.getInstance().trades().isEmpty();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        List<BuildEngineeringCard.Trade> trades = BuildEngineeringCard.getInstance().trades();
        if (trades.isEmpty()) return StringUtls.localizedResponse("handler.frameshift.engineering.noTrades");
        MaterialKind kind = trades.getFirst().kind();
        TraderType type = traderType(kind);
        VegaRuntime.narrator().filler(StringUtls.localizedResponse("handler.trader.searching", type.getType()), false);
        String reminder = StringUtls.localizedResponse("handler.frameshift.engineering.tradeReminder",
                trades.stream().filter(t -> t.kind() == kind).map(BuildEngineeringCard.Trade::label)
                        .collect(Collectors.joining("; ")));
        return new RoutePlotter().plotRoute(
                TradersAndBrokersSearch.getInstance().location(type, null, RANGE_LY, reminder));
    }

    /** Trades with no trader kind never reach the card, so {@code OTHER} cannot occur; it maps to raw for safety. */
    static TraderType traderType(MaterialKind kind) {
        return switch (kind) {
            case MANUFACTURED -> TraderType.MANUFACTURED;
            case ENCODED -> TraderType.ENCODED;
            case RAW, OTHER -> TraderType.RAW;
        };
    }
}
