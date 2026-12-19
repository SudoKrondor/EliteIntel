package elite.intel.ui.screen.settings;


import elite.intel.ai.hands.Bindings;
import elite.intel.bindforge.io.BindingsMonitor;
import elite.intel.bindforge.rules.KeyAccess;
import elite.intel.db.dao.ShipDao;
import elite.intel.db.dao.ShipSettingsDao;
import elite.intel.db.dao.TradeProfileDao;
import elite.intel.db.managers.ShipSettingsManager;
import elite.intel.db.managers.TradeProfileManager;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

public class ShipSettingsPopup {

    /**
     * The ship settings dialog: who speaks aboard (VEGA and the crew) first, then how the hull behaves. On the EDT.
     *
     * @param identifier    the ship's name as the commander reads it, or null when it has none
     * @param triggerAccess whether VEGA can press each of {@link Bindings#HONK_TRIGGERS}, read off the EDT -
     *                      {@link #triggerAccess()}
     */
    public static SettingsPopup create(Component parent, ShipDao.Ship ship, String identifier,
                                       ShipSettingsDao.ShipSettings shipSettings, Map<Integer, KeyAccess> triggerAccess) {
        List<SettingRow> rows = new ArrayList<>();
        rows.add(new CrewSettingsPanel(ship, identifier, shipSettings));
        rows.add(new HonkSystemSettingsPanel(
                getText("automation.honkSystemOnEntry"),
                shipSettings::isHonkOnJump,
                shipSettings::setHonkOnJump,

                List.of("A", "B", "C", "D", "E", "F", "G", "H"),
                shipSettings::getHonkFireGroup,
                shipSettings::setHonkFireGroup,

                Bindings.HONK_TRIGGERS,
                shipSettings::getHonkTrigger,
                shipSettings::setHonkTrigger,
                triggerAccess::get
        ));
        // Directly under the honk row, where the commander is already setting up how this hull behaves.
        rows.add(new VehicleBaySettingsPanel(
                shipSettings::getVehicleBay,
                shipSettings::setVehicleBay
        ));
        rows.add(new CheckboxRow(
                getText("automation.hgeMaterialAlert"),
                shipSettings::isHgeAlerts,
                shipSettings::setHgeAlerts
        ));

        TradeProfileDao.TradeProfile tradeProfile =
                TradeProfileManager.getInstance().getOrCreateProfile(shipSettings.getShipId());
        rows.addAll(TradeProfileSettingsPanel.buildRows(tradeProfile));

        String title = identifier != null ? getText("popup.shipSettings", identifier) : getText("popup.shipSettings.default");
        return new SettingsPopup(parent, title, rows, () -> {
            ShipSettingsManager.getInstance().saveShipSettings(shipSettings);
            TradeProfileManager.getInstance().saveProfile(tradeProfile);
        });
    }

    /**
     * Whether VEGA can press each honk trigger's fire control - a key, and one in no clash - looked up once before the
     * dialog opens: from the services' read of the binds file, or one read of the file itself while they are stopped.
     * Touches the disk - not for the EDT: the fleet grid's gear calls it on a worker, as BindForge's screens read off the
     * EDT.
     */
    public static Map<Integer, KeyAccess> triggerAccess() {
        Map<String, KeyAccess> access = BindingsMonitor.getInstance()
                .keyAccess(Bindings.HONK_TRIGGERS.stream().map(Bindings::honkFireBinding).toList());
        Map<Integer, KeyAccess> byTrigger = new LinkedHashMap<>();
        Bindings.HONK_TRIGGERS.forEach(trigger -> byTrigger.put(trigger, access.get(Bindings.honkFireBinding(trigger))));
        return byTrigger;
    }
}
