package ds.type.entities.weapons;

import arc.math.Angles;
import ds.wprocesses.GlobalLightProcess;
import mindustry.Vars;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Unit;

public class AdvancedLightWeapon extends DSWeapon {
    public float lightLength = 180;
    public float rayWidth = 10;
    public float lightCone = 90;
    public boolean dispelsFog = true;
    public boolean lightTileable = true;

    public AdvancedLightWeapon(String name){
        super(name);
    }
    public AdvancedLightWeapon(){
        super();
    }

    @Override
    public void update(Unit unit, WeaponMount mount){
        super.update(unit, mount);
        if (Vars.state.rules.lighting && unit.team == Vars.player.team()){
            updateLight(unit, mount);
        }else{
            GlobalLightProcess.removeLight(unit, mount);
        }
    }

    private void updateLight(Unit unit, WeaponMount mount){
        float mountX = unit.x + Angles.trnsx(unit.rotation - 90, x, y);
        float mountY = unit.y + Angles.trnsy(unit.rotation - 90, x, y);
        float weaponRotation = unit.rotation - 90 + (rotate ? mount.rotation : baseRotation);
        float lightX = mountX + Angles.trnsx(weaponRotation, shootX, shootY);
        float lightY = mountY + Angles.trnsy(weaponRotation, shootX, shootY);
        GlobalLightProcess.updateLight(unit, mount, lightX, lightY, mount.rotation + unit.rotation(), lightLength, lightCone, rayWidth, lightTileable);
    }
}
