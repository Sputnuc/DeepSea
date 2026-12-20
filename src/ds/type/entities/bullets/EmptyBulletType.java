package ds.type.entities.bullets;

import arc.math.Mathf;
import ds.utilities.Utilities;
import mindustry.entities.bullet.BulletType;
import mindustry.type.UnitType;
//For torpedoes
public class EmptyBulletType extends BulletType {
    public EmptyBulletType(){
        speed = 0.0001f;
        instantDisappear = true;
        keepVelocity = false;
    }

    protected float calculateRange(){
        if(rangeOverride > 0) return rangeOverride;
        if(spawnUnit != null) return calculateUnitRange(spawnUnit);
        if(despawnUnit != null) return calculateUnitRange(despawnUnit);
        return Math.max(Mathf.zero(drag) ? speed * lifetime : speed * (1f - Mathf.pow(1f - drag, lifetime)) / drag, maxRange);
    }

    public static float calculateUnitRange(UnitType unit){
        return Utilities.calculateRange(unit.speed, unit.lifetime, unit.missileAccelTime);
    }


}
