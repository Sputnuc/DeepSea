package ds.type.dsUnitTypes;

import arc.graphics.Color;
import mindustry.gen.MechUnit;

public class DSMechUnitType extends DSUnitType {
    public DSMechUnitType(String name) {
        super(name);
        lightRadius = 0;
        lightOpacity = 0;
        mechLegColor = Color.valueOf("131623");
        constructor = MechUnit::create;
    }
}
