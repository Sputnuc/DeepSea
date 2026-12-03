package ds.type;

import arc.func.Cons;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Scaled;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Nullable;
import arc.util.Tmp;
import deepsea.gen.CasingState;
import ds.world.meta.DSEnv;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.graphics.Layer;

import static mindustry.Vars.headless;

public class Casing {
    public static final Seq<Casing> all = new Seq<>();
    public final int id;
    private transient boolean initialized;
    public float clipSize = 90;
    public Effect updateEffect = Fx.none;
    public float updateEffectInterval = 4, updateEffectChance = -1;
    public int effectEnv = DSEnv.underwaterWarm;
    public boolean scalingFromLife = true;
    public float scalingFactor = 5;
    public Interp effectInterp = Interp.pow2In;
    public float lifetime = 60;
    public CasingContainer container = new CasingContainer();
    public float layer = Layer.effect;
    public float hitSize = 3;
    public Cons<CasingContainer> renderer = c -> {};
    public float drag = 0.01f;
    public float mass = 1.2f;
    public float rotationRnd = 1;
    public float angularVelocity = 4;

    public Casing(){
        this.id = all.size;
        all.add(this);
    }

    public Casing(float lifetime, Cons<CasingContainer> casingContainer){
        this.lifetime = lifetime;
        this.renderer = casingContainer;
        this.id = all.size;
        all.add(this);
    }

    public void create(float x, float y, float rotation, float angularVelocity, float force, Object data){
        if(!shouldCreate())return;
        if(!initialized){
            initialized = true;
            init();
        }
        Log.info("Casing entity -> Created");
        add(x, y, rotation, angularVelocity, force, data);
    }

    public void create(float x, float y, float rotation, float force, Object data){
        if(!shouldCreate())return;
        if(!initialized){
            initialized = true;
            init();
        }
        Log.info("Casing entity -> Created");
        add(x, y, rotation, force, data);
    }

    public void create(float x, float y, float rotation, float force){
        create(x, y, rotation, force, null);
    }

    protected void add(float x, float y, float rotation, float force, Object data){
        var entity = CasingState.create();
        entity.casing = this;
        entity.rotation = rotation;
        entity.data = data;
        entity.lifetime = lifetime;
        entity.set(x, y);
        entity.hitSize = hitSize;
        entity.drag = drag;
        Log.info("Casing entity -> added " + "(" + entity.x() + "," + entity.y() + ")");
        entity.add();
        entity.rotVel = angularVelocity + Mathf.randomSeedRange(entity.id, rotationRnd);
        entity.impulse(Mathf.cosDeg(rotation) * force, Mathf.sinDeg(rotation) * force);
    }

    protected void add(float x, float y, float rotation, float angularVelocity, float force, Object data){
        var entity = CasingState.create();
        entity.casing = this;
        entity.rotation = rotation;
        entity.data = data;
        entity.lifetime = lifetime;
        entity.set(x, y);
        entity.hitSize = hitSize;
        entity.drag = drag;
        Log.info("Casing entity -> added " + "(" + entity.x() + "," + entity.y() + ")");
        entity.add();
        entity.rotVel = angularVelocity + Mathf.randomSeedRange(entity.id, rotationRnd);
        entity.impulse(Mathf.cosDeg(rotation) * force, Mathf.sinDeg(rotation) * force);
    }

    public void init(){}

    public boolean shouldCreate(){
        return !headless;
    }

    public void draw(float x, float y, float rotation, float lifetime, Object data, float time){
        container.set(x, y, rotation, lifetime, data, time);
        Draw.z(layer);
        Draw.reset();
        render(container);
        Draw.reset();
    }

    public void render(CasingContainer c){
        renderer.get(c);
    }

    public void update(CasingState state){
        if(Vars.state.rules.hasEnv(effectEnv) || effectEnv == -1){
            if (state.timer(0, scalingFromLife ? (state.fin(effectInterp) * scalingFactor) + updateEffectInterval : updateEffectInterval)) {
                if (Mathf.chance(scalingFromLife ? updateEffectChance * state.fout(effectInterp) : updateEffectChance) || updateEffectChance == -1)
                    updateEffect.at(state.x(), state.y(), state.rotation(), state.data);
            }

        }
    }

    public static class CasingContainer implements Scaled {
        public float x, y, rotation, lifetime, time;
        public Object data;

        public void set(float x, float y, float rotation, float lifetime, Object data, float time){
            this.x = x;
            this.y = y;
            this.rotation = rotation;
            this.lifetime = lifetime;
            this.data = data;
            this.time = time;
        }

        public <T> T data(){
            return (T)data;
        }

        @Override
        public float fin() {
            return time / lifetime;
        }
    }
}
