package ds.world.modules.missile;

public interface MissileProducer extends MissileBlock {

    IcbmContainer provideMissile();

    IcbmContainer unloadMissile();
}
