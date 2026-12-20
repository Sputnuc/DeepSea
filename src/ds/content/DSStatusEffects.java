package ds.content;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.struct.Seq;
import ds.type.dsUnitTypes.DSMechUnitType;
import ds.type.dsUnitTypes.SubmarineUnitType;
import ds.world.meta.DSEnv;
import mindustry.Vars;
import mindustry.entities.effect.ParticleEffect;
import mindustry.entities.units.StatusEntry;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.world.meta.Env;

public class DSStatusEffects {
    public static StatusEffect waterLeak;
    public static ParticleEffect waterLeakEffect = new ParticleEffect(){{
        particles = 1;
        lightScl = 0;
        lightOpacity = 0;
        sizeFrom = 0.65f;
        sizeTo = 1;
        lifetime = 40;
        length = 35;
        rotWithParent = false;
        useRotation = false;
        baseRotation = 90;
        colorTo = Color.valueOf("ffffff").a(0);
        region = "deepsea-water-bubble";
        cone = 10;
    }};
    public static void load(){
        waterLeak = new dsStatusEffect("water-leak"){

            @Override
            public void update(Unit unit, StatusEntry entry){
                super.update(unit, entry);
                if(!(Vars.state.rules.hasEnv(DSEnv.underwaterWarm) || Vars.state.rules.hasEnv(Env.underwater))) {
                    unit.unapply(this);
                    return;
                }
                if (unit.type instanceof SubmarineUnitType) {
                    float mult = Math.max((1 - (2 * unit.health / unit.maxHealth)) * -1, 0);
                    float odamage = 10f / 60f * mult;
                    if(Mathf.chance(0.1f * mult) && Vars.state.rules.hasEnv(DSEnv.underwaterWarm))waterLeakEffect.at(unit.x + Mathf.range(unit.hitSize / 2f), unit.y + Mathf.range(unit.hitSize / 2f), Mathf.range(360f));
                    if(mult > 0.001f) unit.damageContinuous(odamage);
                    unit.speedMultiplier = Math.max(0.25f, unit.health / unit.maxHealth);
                    unit.healthMultiplier = 0.8f;
                } else if (unit.type instanceof DSMechUnitType){
                    float mult = Math.max((1 - (2 * unit.health / unit.maxHealth)) * -1, 0);
                    float odamage = 30f / 60 * (mult * 0.75f);
                    if(Mathf.chance(0.1f * mult) && Vars.state.rules.hasEnv(DSEnv.underwaterWarm))waterLeakEffect.at(unit.x + Mathf.range(unit.hitSize / 2f), unit.y + Mathf.range(unit.hitSize / 2f), Mathf.range(360f));
                    if(mult > 0.001f) unit.damageContinuous(odamage);
                    unit.healthMultiplier = 0.85f;
                } else unit.unapply(this);
            }
        };


    }

    public static class dsStatusEffect extends StatusEffect {
        public Seq<StatusEffect> override = new Seq<>();
        public dsStatusEffect(String name) {
            super(name);
            outline = false;
        }

        @Override
        public void update(Unit unit, StatusEntry entry) {
            super.update(unit, entry);
            override.each(unit::unapply);
        }

    }
}
