package elite.intel.ui.i18n;

import elite.intel.crew.CrewStation;

import java.util.Locale;

import static elite.intel.ui.i18n.MultiLingualTextProvider.getText;

/**
 * A crew officer's role as the commander reads it, in the app's language: in the ship settings, and on the HUD
 * displays beside the lines the officer says.
 */
public final class CrewStationLabel {

    private CrewStationLabel() {
    }

    /**
     * @throws IllegalArgumentException for {@link CrewStation#VEGA}, which is named, not a role
     */
    public static String of(CrewStation station) {
        if (station.isVega()) throw new IllegalArgumentException("VEGA has a name, not a role");
        return getText("ship.crew.station." + station.name().toLowerCase(Locale.ROOT));
    }
}
