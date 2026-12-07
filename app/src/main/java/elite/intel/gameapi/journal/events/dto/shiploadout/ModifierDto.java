package elite.intel.gameapi.journal.events.dto.shiploadout;

import elite.intel.gameapi.gamestate.dtos.BaseJsonDto;
import elite.intel.util.json.ToJsonConvertible;

public class ModifierDto extends BaseJsonDto implements ToJsonConvertible {

    private String label;
    private float value;
    /** The stock value the modifier changed. Null in a loadout stored before it was kept, until the next Loadout. */
    private Float originalValue;
    /** A text modifier's value ("Kinetic" for DamageType), which then has no numeric value. */
    private String valueText;
    //private int lessIsGood;

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    public Float getOriginalValue() {
        return originalValue;
    }

    public void setOriginalValue(Float originalValue) {
        this.originalValue = originalValue;
    }

    public String getValueText() {
        return valueText;
    }

    public void setValueText(String valueText) {
        this.valueText = valueText;
    }
}
