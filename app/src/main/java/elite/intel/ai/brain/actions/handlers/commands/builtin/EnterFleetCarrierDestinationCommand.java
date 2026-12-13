package elite.intel.ai.brain.actions.handlers.commands.builtin;

import com.google.gson.JsonObject;
import elite.intel.ai.brain.actions.handlers.commands.IntelCommand;
import elite.intel.ai.brain.actions.handlers.commands.RegisterCommand;
import elite.intel.ai.hands.KeyProcessor;
import elite.intel.ai.hands.events.GameInputSequenceEvent;
import elite.intel.ai.hands.events.GameInputStep;
import elite.intel.crew.CrewStation;
import elite.intel.db.managers.FleetCarrierRouteManager;
import elite.intel.eventbus.GameControllerBus;
import elite.intel.eventbus.GameEventBus;
import elite.intel.gameapi.search.spansh.carrierroute.CarrierJump;
import elite.intel.session.Status;
import elite.intel.util.AudioPlayer;
import elite.intel.util.PlayBeepEvent;
import elite.intel.util.StringUtls;

import java.util.Collections;
import java.util.Map;

import static elite.intel.ai.hands.Bindings.GameCommand.*;

/**
 * Owns its own execution: body migrated 1:1 from the legacy EnterNextCarrierDestinationHandler,
 * routed through CommandRegistry via the self-describing model.
 */
@RegisterCommand(station = CrewStation.NAVIGATION)
public final class EnterFleetCarrierDestinationCommand implements IntelCommand {
    public static final String ID = "enter_fleet_carrier_destination";

    @Override
    public String llmDescription() {
        return "Type the next fleet-carrier route leg's destination system into the carrier navigation field and confirm it (used after calculating a carrier route with the carrier/galaxy map open). Takes no arguments: the system name is read from the stored route, never asked for.";
    }


    @Override
    public String id() {
        return ID;
    }

    /**
     * available anywhere. Used on fleet carrier management map which is available in any state
     */
    @Override
    public boolean isVisibleForLLM(Status status) {
        return true;
    }

    @Override
    public String execute(JsonObject params, String responseText) {
        Map<Integer, CarrierJump> fleetCarrierRoute = FleetCarrierRouteManager.getInstance().getFleetCarrierRoute();

        // WHY spoken rather than silent: an arrival consumes the leg it lands on, so a carrier at its final
        // destination reads exactly like one that never had a route, and the commander heard only "aye-aye"
        // and nothing typed. Either way there is no next leg - say so.
        if (fleetCarrierRoute.isEmpty()) {
            return StringUtls.localizedResponse("handler.fleetCarrierRoute.noLegsAhead");
        }

        Integer nextLeg = Collections.min(fleetCarrierRoute.keySet());
        CarrierJump carrierJump = fleetCarrierRoute.get(nextLeg);
        if (carrierJump.getSystemName() != null) {
            GameControllerBus.publish(GameInputSequenceEvent.of(
                    GameInputStep.text(carrierJump.getSystemName()),
                    GameInputStep.rawKey(KeyProcessor.KEY_ENTER, 0, 0),
                    GameInputStep.delay(500), // Required minimum delay
                    GameInputStep.bindingTap(BINDING_UI_UP.getGameBinding()),
                    GameInputStep.delay(500), // Required minimum delay
                    GameInputStep.bindingTap(BINDING_UI_RIGHT.getGameBinding()),
                    GameInputStep.delay(500), // Required minimum delay
                    GameInputStep.bindingTap(BINDING_UI_SELECT.getGameBinding())
            ));
            GameEventBus.publish(new PlayBeepEvent(AudioPlayer.BEEP_2));
        }
        return null;
    }
}
