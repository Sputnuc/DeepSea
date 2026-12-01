package ds.world.modules.missile;

public interface MissileConsumer extends MissileBlock {

    void consumeMissile(IcbmContainer missile);

    boolean acceptMissile(IcbmContainer missile);

    int getMissileAmount();
}
