package ds.world.blocks.turret;

import arc.Core;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.world.modules.missile.MissileConsumer;
import ds.world.modules.missile.IcbmContainer;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;

public class IcbmLauncherTurret extends DSTurret{

    private BulletType plug = new BulletType();
    public boolean acceptStrategicBodies = true;
    public boolean acceptTacticalBodies = true;
    public boolean manual = false;
    public int missileCapacity = 4;

    public IcbmLauncherTurret(String name) {
        super(name);
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("rockets", (IcbmLauncherTurretBuild entity) ->
                new Bar(
                        () -> Core.bundle.format("bar.missiles-amount") + " " + entity.getMissileAmount() + "/" + missileCapacity,
                        ()-> Pal.lightOrange,
                        () -> (float) entity.getMissileAmount() / missileCapacity
                )
        );
    }

    public class IcbmLauncherTurretBuild extends DSTurretBuild implements MissileConsumer{
        public Seq<IcbmContainer> missiles = new Seq<>();

        //combining identical missiles into a single container
        @Override
        public void consumeMissile(IcbmContainer missile) {
            for(int i = 0; i < missiles.size; i++){
                if(missiles.get(i).sameAs(missile)){
                    missiles.get(i).putSame(missile);
                    return;
                }
            }
            missiles.add(missile);
        }

        @Override
        public boolean acceptMissile(IcbmContainer missile) {
            return ((missile.strategic() && acceptStrategicBodies) || (missile.tactical() && acceptTacticalBodies)) && getMissileAmount() + missile.amount <= missileCapacity;
        }

        @Override
        public int getMissileAmount() {
            int am = 0;
            for(IcbmContainer c : missiles){
                am += c.amount;
            }
            return am;
        }

        @Override
        public boolean hasAmmo(){
            return canConsume() && getCurrentMissile() != null;
        }

        @Override
        public IcbmContainer getCurrentMissile() {
            if(missiles.isEmpty()) return null;
            return missiles.first();
        }

        @Override
        public BulletType peekAmmo(){
            return plug;
        }

        @Override
        public BulletType useAmmo(){
            consume();
            return plug;
        }

        protected void updateShooting(){

            if(reloadCounter >= reload && !charging() && shootWarmup >= minWarmup && getCurrentMissile() != null){

                launch();

                reloadCounter %= reload;
            }
        }

        public IcbmContainer takeMissile() {
            IcbmContainer m = missiles.get(0);
            if(m.amount > 1) return m.takeMissiles(1);
            missiles.remove(0);
            return m;
        }

        public void launch(){
            IcbmContainer missile = takeMissile();
            missile.launch(team, this.unit(), x, y, rotation, targetPos.x, targetPos.y, target);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            IcbmContainer.readAll(read, missiles);
        }

        @Override
        public void write(Writes writes){
            super.write(writes);
            IcbmContainer.writeAll(writes, missiles);
        }

    }
}