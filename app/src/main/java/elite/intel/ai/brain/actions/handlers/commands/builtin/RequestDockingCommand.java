package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.Bindings;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.session.Status;
import elite.intel.session.ui.UINavigator;
import elite.intel.util.StringUtls;

/**
 * Stage-4b self-describing command for "request docking".
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class RequestDockingCommand implements IntelCommand {
    public static final String ID = "request_docking";

    @Override
    public String llmDescription() {
        return "Request docking permission at the nearby station or outpost (contact traffic control for a landing pad).";
    }


    private final UINavigator navigator = new UINavigator();
    private final Status status = Status.getInstance();

    @Override
    public String id() {
        return ID;
    }

    /// Ship, Fighter, Nomad or Rhino - the ship hovers and opens its bay for the Rhino; a wheeled SRV cannot dock
    @Override
    public boolean isVisibleForLLM(Status status) {
        return status.isInMainShip() || status.isInFighter() || status.isInNomad() || status.isInRhino();
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        if (status.isInMainShip()) {
            return requestFromLeftPanel();
        }
        else {
            // The Nomad and the Rhino report as an SRV, and their panels answer the SRV's keys, not the fighter's.
            String rolePanel = status.isInSrv()
                    ? Bindings.GameCommand.BINDING_FOCUS_ROLE_PANEL_BUGGY.getGameBinding()
                    : Bindings.GameCommand.BINDING_FOCUS_ROLE_PANEL.getGameBinding();
            GameControllerBus.publish(GameInputSequenceEvent.of(
                    GameInputStep.bindingTap(rolePanel),
                    GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_LEFT.getGameBinding()),
                    GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_DOWN.getGameBinding()),
                    GameInputStep.bindingTap(Bindings.GameCommand.BINDING_UI_RIGHT.getGameBinding()),
                    GameInputStep.bindingHold(Bindings.GameCommand.BINDING_UI_SELECT.getGameBinding(), 120),
                    GameInputStep.bindingTap(rolePanel)
            ));
        }
        return null;
    }

    /**
     * Requests docking from the left panel, proven by the journal - see {@link LeftPanelDockingRequest}.
     * A request that went out needs no line of ours: the station's grant or refusal is voiced as its radio.
     */
    private String requestFromLeftPanel() {
        LeftPanelDockingRequest.Outcome outcome;
        try (DockingReplyWatch replies = new DockingReplyWatch()) {
            outcome = new LeftPanelDockingRequest(new ShipLeftPanelControls(navigator, replies)).run();
        }
        return switch (outcome) {
            case SENT -> null;
            case NOT_SENT -> StringUtls.localizedResponse("handler.docking.notSent");
            case NOT_SENT_TAB_ASSUMED -> StringUtls.localizedResponse("handler.docking.notSentTabAssumed");
            case LOST_THE_PANEL -> StringUtls.localizedResponse("handler.docking.panelLost");
        };
    }
}
