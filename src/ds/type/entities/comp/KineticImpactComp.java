package ds.type.entities.comp;

import arc.math.geom.Vec3;
import arc.util.io.Reads;
import deepsea.gen.BallisticMovementc;
import ds.type.dsUnitTypes.IcbmUnitType;
import ds.type.IcbmWarhead;
import ent.anno.Annotations;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.gen.Unitc;
import mindustry.type.UnitType;

@Annotations.EntityComponent
public abstract class KineticImpactComp implements Unitc, BallisticMovementc{

    @Annotations.Import float targetX, targetY, targetZ, time, x, y;
    @Annotations.Import float flightT;

    @Annotations.Import
    UnitType type;

    boolean raised;
    IcbmWarhead warHead;

    public boolean isRaised(){
        if(!(type instanceof IcbmUnitType t)) return false;
        raised = raised || altitude() >= t.raisingAltitude;
        return raised;
    }

    @Override
    public void setType(UnitType type){
        raised = false;
    }

    //for external spawning ICBT with different warheads
    public void setWarHead(IcbmWarhead h){
        warHead = h;
    }

    @Override
    public void update(){
        if(!(type instanceof IcbmUnitType t) || warHead == null) return;

        float currentAlt = altitude();
        float dist3D = Vec3.dst(x, y, currentAlt, targetX, targetY, targetZ);

        if(isRaised() && (warHead.detonateType.detonate(dist3D, time, currentAlt) || currentAlt <= 0f)){
            if(currentAlt < 0f) alt(0f);
            warHead.detonate(self());
        }
    }

}
