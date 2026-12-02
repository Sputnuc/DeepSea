package ds.world.blocks.missile;

import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.type.dsUnitTypes.IcbmUnitType;
import ds.type.dsUnitTypes.parts.IcbmWarhead;
import ds.world.modules.missile.IcbmContainer;
import ds.world.modules.missile.MissileProducer;
import mindustry.gen.Building;
import mindustry.world.Block;

public class MissileCrafter extends Block {
    public int missileCapacity = 1;
    public boolean allowDifferentMissiles = true;

    public MissileCrafter(String name) {
        super(name);
    }

    public class MissileCrafterBuild extends Building implements MissileProducer{
        public IcbmWarhead loadedWarhead;
        public IcbmUnitType loadedIcbmBody;
        public Seq<IcbmContainer> missiles = new Seq<>();
        public int missilesAmount = 0;

        @Override
        public IcbmContainer provideMissile() {
            return missiles.first();
        }

        @Override
        public IcbmContainer unloadMissile() {
            missiles.remove(0);
            return missiles.first();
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
