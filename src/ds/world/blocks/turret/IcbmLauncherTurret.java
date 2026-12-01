package ds.world.blocks.turret;

import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.world.modules.missile.MissileConsumer;
import ds.world.modules.missile.IcbmContainer;

public class IcbmLauncherTurret extends DSTurret{

    boolean acceptStrategicBodies = true;
    boolean acceptTacticalBodies = true;
    boolean manual = false;

    public IcbmLauncherTurret(String name) {
        super(name);
    }

    public class IcbmLauncherTurretBuild extends DSTurretBuild implements MissileConsumer{
        public int missilesAmount = 0;
        public Seq<IcbmContainer> missiles = new Seq<>();

        @Override
        public void consumeMissile(IcbmContainer missile) {
            missiles.add(missile);
        }

        @Override
        public boolean acceptMissile(IcbmContainer missile) {
            return (missile.strategic() && acceptStrategicBodies) || (missile.tactical() && acceptTacticalBodies);
        }

        @Override
        public int getMissileAmount() {
            return missilesAmount;
        }

        @Override
        public IcbmContainer getCurrentMissile() {
            return missiles.first();
        }



        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            missilesAmount = read.i();

            missiles.clear();

            for(int i = 0; i < missilesAmount; i++){
                IcbmContainer missile = IcbmContainer.read(read);
                if(missiles != null) missiles.add(missile);
            }
        }

        @Override
        public void write(Writes writes){
            super.write(writes);
            writes.i(missilesAmount);

            for (int i = 0; i < missiles.size; i++) {
                missiles.get(i).write(writes);
            }
        }

    }
}
