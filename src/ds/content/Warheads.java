package ds.content;

import ds.type.IcbmWarhead;
import mindustry.content.Fx;
import mindustry.entities.bullet.ExplosionBulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Sounds;
import mindustry.type.ItemStack;

public class Warheads {
    public static IcbmWarhead
        baseHE;

    public static void load(){
        baseHE = new IcbmWarhead("warhead_base-he",
                new ExplosionBulletType(){{
                    despawnEffect = new MultiEffect(DSFx.dsMassiveExplosion, Fx.massiveExplosion);
                    splashDamage = 120;
                    splashDamageRadius = 120;
                    hitShake = 19;
                    hitSound = Sounds.explosionMissile;
                }}, ItemStack.empty);
    }
}
