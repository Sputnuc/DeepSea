package ds.world.blocks.turret;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Table;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.audio.SoundLoop;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.draw.DrawTurret;
import mindustry.world.meta.Stat;

public class MinigunTurret extends ShellItemTurret {

    public int barrels = 6;
    public float smoothStart = 0.5f, smoothEnd = 0.85f;
    public float cylinderWidth = 2.125f;
    public float barrelDepth = 2;
    public float minFireSpeed = 0.25f;
    public float windUpSpeed = 0.1f;
    public float windDownSpeed = 0.01f;
    public float rps = 15;
    public Sound spinLoopSound = Sounds.none;
    public float spinLoopSoundVolume = 1.7f;
    public float soundPitchFrom = 0.8f, soundPitchTo = 1.25f;
    public String basePrefix = "ds-turret-";
    public Color barrelShadingColor = Color.valueOf("1d1d37");

    @Override
    public void setStats(){
        super.setStats();
        stats.remove(Stat.reload);
        stats.add(Stat.reload, rps * barrels);
    }

    public MinigunTurret(String name) {
        super(name);
        reload = 360f/barrels;
        drawer = new DrawTurret(basePrefix){
            TextureRegion barrel, barrelSmooth;// толщина в пикселях спрайта

// getRegionsToOutline можно удалить совсем: он нужен только для генерации -outline регионов

            @Override
            public void load(Block bl){
                super.load(bl);
                barrel = Core.atlas.find(bl.name + "-barrel");
                barrelSmooth = Core.atlas.find(bl.name + "-barrel-smooth");
            }

            private void drawOutline(TextureRegion region, float x, float y, float rot, Color color, float alpha){
                float off = outlineRadius * Draw.scl;
                Draw.color(Color.white, alpha);
                Draw.mixcol(color, 1f);              // заливает силуэт одним цветом, сохраняя альфу
                for(int dx = -1; dx <= 1; dx++){
                    for(int dy = -1; dy <= 1; dy++){
                        if(dx == 0 && dy == 0) continue;
                        Draw.rect(region, x + dx * off, y + dy * off, rot);
                    }
                }
                Draw.mixcol();
                Draw.color();
            }

            @Override
            public void drawTurret(Turret block, TurretBuild build){

                if(!(build instanceof MinigunTurretBuild m)) return;
                Vec2 v = Tmp.v1;
                float step = 360f / barrels;
                float smooth = Mathf.clamp((m.getSpeedf() - smoothStart) / (smoothEnd - smoothStart));
                Draw.color();
                Draw.z(Layer.turret - 0.01f);
                Draw.rect(outline, build.x + m.recoilOffset.x, build.y + m.recoilOffset.y, build.drawrot());
                for(int i = 0; i < barrels; i++){
                    float a = m.spin - step * i + 90;
                    float depth = Mathf.sinDeg(a);
                    v.trns(m.rotation - 90f, cylinderWidth * Mathf.cosDeg(a), barrelDepth * depth).add(m.recoilOffset);

                    float bx = m.x + v.x, by = m.y + v.y, rot = m.drawrot();

                    // обычный ствол
                    if(smooth < 0.999f){
                        Draw.z(Layer.turret - 0.01f);
                        drawOutline(barrel, bx, by, rot, block.outlineColor, 1f);

                        Draw.z(Layer.turret - 0.005f - depth / 1000f);
                        Draw.mixcol(barrelShadingColor, depth);
                        Draw.rect(barrel, bx, by, rot);
                        Draw.mixcol();
                    }
// сглаженный ствол
                    if(smooth > 0.001f){
                        Draw.z(Layer.turret - 0.01f);
                        drawOutline(barrelSmooth, bx, by, rot, block.outlineColor, smooth);

                        Draw.z(Layer.turret - 0.005f - depth / 1000f + 0.0001f);
                        Draw.color(Color.white, smooth);
                        Draw.rect(barrelSmooth, bx, by, rot);
                        Draw.color();
                    }
                }
                Draw.z(Layer.turret);
                super.drawTurret(block, build);
            }

            @Override
            public void drawHeat(Turret block, TurretBuild build){
            }
        };
    }
    public class MinigunTurretBuild extends AmmoTurretBuild {
        public float spinSpeed = 0;
        public float spin = 0;

        public float getSpeedf(){
            return spinSpeed / rps;
        }

        @Override
        public void updateTile(){
            boolean notShooting = !hasAmmo() || !isShooting();
            if(notShooting) spinSpeed = Mathf.approachDelta(spinSpeed, 0, windDownSpeed);
            if(spinSpeed > rps) spinSpeed = Mathf.approachDelta(spinSpeed, rps, windDownSpeed);
            float pitch = Mathf.lerp(soundPitchFrom, soundPitchTo, getSpeedf());
            Vars.control.sound.loop(spinLoopSound, this, spinLoopSoundVolume * getSpeedf(), pitch);

            super.updateTile();
        }

        @Override
        protected void updateShooting(){
            if(!hasAmmo()) return;

            spinSpeed = Mathf.approachDelta(spinSpeed, rps * efficiencyScale(), windUpSpeed * peekAmmo().reloadMultiplier * timeScale);

            if(reloadCounter >= 360f / barrels && getSpeedf() >= minFireSpeed){
                BulletType type = peekAmmo();

                shoot(type);

                reloadCounter = spin % (360f / barrels);
            }
        }

        @Override
        public void updateReload(){
            float multiplier = hasAmmo() ? peekAmmo().reloadMultiplier : 1f;
            float add = spinSpeed * multiplier * Time.delta;
            spin += add;
            if(getSpeedf() >= minFireSpeed) reloadCounter += add;
        }

        @Override
        protected void handleReload(){
            //turret always reloads regardless of whether it's targeting something
            if((reloadWhileCharging || !charging()) && reloadCounter < reload){
                //update the two reload related methods
                updateCooling();
            }

            updateReload();
        }


        @Override
        public void write(Writes write){
            super.write(write);
            write.f(spinSpeed);
            write.f(spin % 360f);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            spinSpeed = read.f();
            spin = read.f();
        }

    }
}
