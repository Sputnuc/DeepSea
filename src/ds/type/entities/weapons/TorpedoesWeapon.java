package ds.type.entities.weapons;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import deepsea.gen.SubmarineUnit;
import deepsea.gen.SubmarineUnitc;
import ds.type.dsUnitTypes.TorpedoUnitType;
import mindustry.Vars;
import mindustry.audio.SoundLoop;
import mindustry.entities.Predict;
import mindustry.entities.Sized;
import mindustry.entities.Units;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.Weapon;
import mindustry.world.Tile;

import static mindustry.Vars.headless;

public class TorpedoesWeapon extends DSWeapon{
    private static final java.util.WeakHashMap<Unit, ReachabilityCache> reachabilityCache = new java.util.WeakHashMap<>();

    public TorpedoesWeapon(String name){
        super(name);
    }
    public TorpedoesWeapon(){
        super();
    }

    @Override
    public void update(Unit unit, WeaponMount mount){
        boolean can = unit.canShoot();
        if(unit instanceof SubmarineUnitc s){
            can = can || s.underwaterShooting();
        }
        float lastReload = mount.reload;
        mount.reload = Math.max(mount.reload - Time.delta * unit.reloadMultiplier, 0);
        mount.recoil = Mathf.approachDelta(mount.recoil, 0, unit.reloadMultiplier / recoilTime);
        if(recoils > 0){
            if(mount.recoils == null) mount.recoils = new float[recoils];
            for(int i = 0; i < recoils; i++){
                mount.recoils[i] = Mathf.approachDelta(mount.recoils[i], 0, unit.reloadMultiplier / recoilTime);
            }
        }
        mount.smoothReload = Mathf.lerpDelta(mount.smoothReload, mount.reload / reload, smoothReloadSpeed);
        mount.charge = mount.charging && shoot.firstShotDelay > 0 ? Mathf.approachDelta(mount.charge, 1, 1 / shoot.firstShotDelay) : 0;

        float warmupTarget = (can && mount.shoot) || (continuous && mount.bullet != null) || mount.charging ? 1f : 0f;
        if(linearWarmup){
            mount.warmup = Mathf.approachDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
        }else{
            mount.warmup = Mathf.lerpDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
        }

        float
                mountX = unit.x + Angles.trnsx(unit.rotation - 90, x, y),
                mountY = unit.y + Angles.trnsy(unit.rotation - 90, x, y);

        //find a new target
        if(!controllable && autoTarget){
            if((mount.retarget -= Time.delta) <= 0f){
                mount.target = findTarget(unit, mountX, mountY, range(), bullet.collidesAir, bullet.collidesGround);
                mount.retarget = mount.target == null ? targetInterval : targetSwitchInterval;
            }

            if(mount.target != null && checkTarget(unit, mount.target, mountX, mountY, range())){
                mount.target = null;
            }

            boolean shoot = false;

            if(mount.target != null){
                shoot = mount.target.within(mountX, mountY, range() + Math.abs(shootY) + (mount.target instanceof Sized s ? s.hitSize()/2f : 0f)) && can;

                if(predictTarget && !targetUnitPointPosition){
                    Vec2 to = Predict.intercept(unit, mount.target, bullet);
                    mount.aimX = to.x;
                    mount.aimY = to.y;
                }else{
                    mount.aimX = mount.target.x();
                    mount.aimY = mount.target.y();
                }
            }

            mount.shoot = mount.rotate = shoot;

            //note that shooting state is not affected, as these cannot be controlled
            //logic will return shooting as false even if these return true, which is fine
        }

        //rotate if applicable
        if(rotate && (mount.rotate || mount.shoot) && can){
            float axisX = unit.x + Angles.trnsx(unit.rotation - 90,  x, y),
                    axisY = unit.y + Angles.trnsy(unit.rotation - 90,  x, y);

            mount.targetRotation = Angles.angle(axisX, axisY, mount.aimX, mount.aimY) - unit.rotation;
            mount.rotation = Angles.moveToward(mount.rotation, mount.targetRotation, rotateSpeed * Time.delta);
            if(rotationLimit < 360){
                float dst = Angles.angleDist(mount.rotation, baseRotation);
                if(dst > rotationLimit/2f){
                    mount.rotation = Angles.moveToward(mount.rotation, baseRotation, dst - rotationLimit/2f);
                }
            }
        }else if(!rotate){
            mount.rotation = baseRotation;
            mount.targetRotation = unit.angleTo(mount.aimX, mount.aimY);
        }

        float
                weaponRotation = unit.rotation - 90 + (rotate ? mount.rotation : baseRotation),
                bulletX = mountX + Angles.trnsx(weaponRotation, this.shootX, this.shootY),
                bulletY = mountY + Angles.trnsy(weaponRotation, this.shootX, this.shootY),
                shootAngle = bulletRotation(unit, mount, bulletX, bulletY);

        if(alwaysShooting) mount.shoot = true;

        //update continuous state
        if(continuous && mount.bullet != null){
            if(!mount.bullet.isAdded() || mount.bullet.time >= mount.bullet.lifetime || mount.bullet.type != bullet){
                mount.bullet = null;
            }else{
                mount.bullet.rotation(weaponRotation + 90);
                mount.bullet.set(bulletX, bulletY);
                mount.reload = reload;
                mount.recoil = 1f;
                unit.vel.add(Tmp.v1.trns(mount.bullet.rotation() + 180f, mount.bullet.type.recoil * Time.delta));
                if(shootSound != Sounds.none && !headless){
                    if(mount.sound == null) mount.sound = new SoundLoop(shootSound, 1f);
                    mount.sound.update(bulletX, bulletY, true);
                }

                //target length of laser
                float shootLength = Math.min(Mathf.dst(bulletX, bulletY, mount.aimX, mount.aimY), range());
                //current length of laser
                float curLength = Mathf.dst(bulletX, bulletY, mount.bullet.aimX, mount.bullet.aimY);
                //resulting length of the bullet (smoothed)
                float resultLength = Mathf.approachDelta(curLength, shootLength, aimChangeSpeed);
                //actual aim end point based on length
                Tmp.v1.trns(shootAngle, mount.lastLength = resultLength).add(bulletX, bulletY);

                mount.bullet.aimX = Tmp.v1.x;
                mount.bullet.aimY = Tmp.v1.y;

                if(alwaysContinuous && mount.shoot){
                    mount.bullet.time = mount.bullet.lifetime * mount.bullet.type.optimalLifeFract * mount.warmup;
                    mount.bullet.keepAlive = true;

                    unit.apply(shootStatus, shootStatusDuration);
                }
            }
        }else{
            //heat decreases when not firing
            mount.heat = Math.max(mount.heat - Time.delta * unit.reloadMultiplier / cooldownTime, 0);

            if(mount.sound != null){
                mount.sound.update(bulletX, bulletY, false);
            }
        }

        //flip weapon shoot side for alternating weapons
        boolean wasFlipped = mount.side;
        if(otherSide >= 0 && alternate && mount.side == flipSprite && otherSide < unit.mounts.length && mount.reload <= reload / 2f && lastReload > reload / 2f){
            unit.mounts[otherSide].side = !unit.mounts[otherSide].side;
            mount.side = !mount.side;
        }

        if(!headless && activeSound != Sounds.none && mount.shoot && can && mount.warmup >= minWarmup){
            Vars.control.sound.loop(activeSound, unit, activeSoundVolume);
        }

        float velLen = unit.isRemote() ? unit.vel.len() : unit.deltaLen() / Time.delta;

        //shoot if applicable
        if(mount.shoot && //must be shooting
                can && //must be able to shoot
                !(bullet.killShooter && mount.totalShots > 0) && //if the bullet kills the shooter, you should only ever be able to shoot once
                (!alternate || wasFlipped == flipSprite) &&
                mount.warmup >= minWarmup && //must be warmed up
                velLen >= minShootVelocity && //check velocity requirements
                (mount.reload <= 0.0001f || (alwaysContinuous && mount.bullet == null)) && //reload has to be 0, or it has to be an always-continuous weapon
                (alwaysShooting || Angles.within(rotate ? mount.rotation : unit.rotation + baseRotation, mount.targetRotation, shootCone)) //has to be within the cone
        ){
            shoot(unit, mount, bulletX, bulletY, shootAngle);

            mount.reload = reload;

        }
    }

    @Override
    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground){
        float effectiveRange = range();
        ReachableWater reachable = reachableWater(unit, effectiveRange);
        float searchRadius = effectiveRange + Math.abs(shootY) + Vars.tilesize * 8f + detonationRadius();
        return Units.closestTarget(
            unit.team, x, y, searchRadius,
            target -> target.checkTarget(air, ground) &&
                reachable.canReach(target.x, target.y, target.hitSize / 2f + detonationRadius()),
            building -> ground && (unit.type.targetUnderBlocks || building.block.underBullets) &&
                reachable.canReach(building.x, building.y, building.hitSize() / 2f + detonationRadius())
        );
    }

    @Override
    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range){
        if(super.checkTarget(unit, target, x, y, range)) return true;
        return !reachableWater(unit, range()).canReach(
            target.x(), target.y(),
            (target instanceof Sized sized ? sized.hitSize() / 2f : 0f) + detonationRadius()
        );
    }

    private static ReachableWater reachableWater(Unit unit, float range){
        Tile start = unit.tileOn();
        long tick = (long)(Vars.state.tick / 10f);
        ReachabilityCache cached = reachabilityCache.get(unit);
        if(cached == null || cached.world != Vars.world || cached.tick != tick ||
            cached.startX != (start == null ? -1 : start.x) || cached.startY != (start == null ? -1 : start.y) ||
            cached.range != range){
            cached = new ReachabilityCache(Vars.world, tick, start == null ? -1 : start.x, start == null ? -1 : start.y,
                range, new ReachableWater(unit, range));
            reachabilityCache.put(unit, cached);
        }
        return cached.reachable;
    }

    private float detonationRadius(){
        float radius = 0f;
        if(bullet.spawnUnit instanceof TorpedoUnitType torpedo){
            radius = torpedo.hitSize / 2f;
            for(Weapon weapon : torpedo.weapons){
                if(weapon.bullet != null){
                    radius = Math.max(radius, torpedo.hitSize / 2f + weapon.bullet.splashDamageRadius);
                }
            }
        }
        return radius;
    }

    private static class ReachableWater{
        private final int width, height;
        private final float maxDistance;
        private final float[] distances;
        private final boolean[] navigable;

        ReachableWater(Unit unit, float maxDistance){
            width = Vars.world.width();
            height = Vars.world.height();
            this.maxDistance = maxDistance;
            distances = new float[width * height];
            java.util.Arrays.fill(distances, Float.POSITIVE_INFINITY);
            navigable = new boolean[distances.length];

            for(int y = 0; y < height; y++){
                for(int x = 0; x < width; x++){
                    Tile tile = Vars.world.tile(x, y);
                    navigable[index(x, y)] = tile != null && tile.floor().isLiquid && tile.passable();
                }
            }

            Tile start = unit.tileOn();
            if(start == null) return;
            int startIndex = index(start.x, start.y);
            distances[startIndex] = 0f;
            java.util.PriorityQueue<TileDistance> queue = new java.util.PriorityQueue<>();
            queue.add(new TileDistance(startIndex, 0f));

            while(!queue.isEmpty()){
                TileDistance current = queue.poll();
                if(current.distance != distances[current.index] || current.distance > maxDistance) continue;
                int tileX = current.index % width;
                int tileY = current.index / width;
                for(int dx = -1; dx <= 1; dx++){
                    for(int dy = -1; dy <= 1; dy++){
                        if(dx == 0 && dy == 0) continue;
                        int nextX = tileX + dx, nextY = tileY + dy;
                        if(nextX < 0 || nextY < 0 || nextX >= width || nextY >= height) continue;
                        int nextIndex = index(nextX, nextY);
                        if(!navigable[nextIndex]) continue;
                        if(dx != 0 && dy != 0 &&
                            !navigable[index(tileX + dx, tileY)] && !navigable[index(tileX, tileY + dy)]) continue;
                        float step = Vars.tilesize * (dx != 0 && dy != 0 ? 1.41421356f : 1f);
                        float nextDistance = current.distance + step;
                        if(nextDistance > maxDistance || nextDistance >= distances[nextIndex]) continue;
                        distances[nextIndex] = nextDistance;
                        queue.add(new TileDistance(nextIndex, nextDistance));
                    }
                }
            }
        }

        boolean canReach(float targetX, float targetY, float radius){
            int minX = Math.max((int)((targetX - radius) / Vars.tilesize), 0);
            int maxX = Math.min((int)((targetX + radius) / Vars.tilesize), width - 1);
            int minY = Math.max((int)((targetY - radius) / Vars.tilesize), 0);
            int maxY = Math.min((int)((targetY + radius) / Vars.tilesize), height - 1);
            for(int y = minY; y <= maxY; y++){
                for(int x = minX; x <= maxX; x++){
                    int tileIndex = index(x, y);
                    if(distances[tileIndex] <= maxDistance && navigable[tileIndex]){
                        Tile tile = Vars.world.tile(x, y);
                        if(tile != null && Mathf.dst(tile.worldx(), tile.worldy(), targetX, targetY) <= radius) return true;
                    }
                }
            }
            return false;
        }

        private int index(int x, int y){
            return y * width + x;
        }
    }

    private static class TileDistance implements Comparable<TileDistance>{
        final int index;
        final float distance;

        TileDistance(int index, float distance){
            this.index = index;
            this.distance = distance;
        }

        @Override
        public int compareTo(TileDistance other){
            return Float.compare(distance, other.distance);
        }
    }

    private static class ReachabilityCache{
        final mindustry.core.World world;
        final long tick;
        final int startX, startY;
        final float range;
        final ReachableWater reachable;

        ReachabilityCache(mindustry.core.World world, long tick, int startX, int startY, float range, ReachableWater reachable){
            this.world = world;
            this.tick = tick;
            this.startX = startX;
            this.startY = startY;
            this.range = range;
            this.reachable = reachable;
        }
    }
}
