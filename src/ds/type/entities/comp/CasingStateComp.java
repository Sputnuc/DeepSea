package ds.type.entities.comp;

import arc.util.Log;
import deepsea.gen.CasingStatec;
import ds.type.Casing;
import ent.anno.Annotations.*;
import mindustry.entities.EntityCollisions;
import mindustry.gen.*;

@EntityDef(value = {CasingStatec.class, Childc.class}, pooled = true, serialize = false)
@EntityComponent(base = true)
abstract class CasingStateComp implements Posc, Drawc, Timedc, Rotc, Childc, Timerc, Physicsc{
    @Import float time, lifetime, rotation, x, y;
    @Import int id;

    float rotVel;

    Casing casing;
    Object data;

    @Override
    @Replace
    public float mass(){
        return casing.mass;
    }

    @Override
    public void add(){
        Log.info("Casing entity -> inited - " + self());
    }

    @Override
    public void draw(){
        casing.draw(x, y, rotation, lifetime, data, time);
    }

    @Override
    public void remove(){
        Log.info("Casing entity -> dead - " + self() + " (" + x() + "," + y() + ")");
    }

    @Override
    public void update(){
        casing.update(self());
        rotVel = (1 - drag()) * rotVel;
        rotation += rotVel;
        vel().rotate(rotVel);
    }

    @Replace
    public float clipSize(){
        return casing.clipSize;
    }
}
