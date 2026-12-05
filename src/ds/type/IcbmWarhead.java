package ds.type;

import arc.struct.ObjectMap;
import arc.util.Log;
import arc.struct.Seq;
import ds.type.dsUnitTypes.parts.patterns.DetonateType;
import ds.type.dsUnitTypes.parts.patterns.KineticDetonateType;
import mindustry.ctype.Content;
import mindustry.ctype.ContentType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Unit;
import mindustry.type.ItemStack;

public class IcbmWarhead{
    public DetonateType detonateType = new KineticDetonateType();
    public static final Seq<IcbmWarhead> warheads = new Seq<>();
    public static final ObjectMap<String, IcbmWarhead> byName = new ObjectMap<>();
    public short id;
    public String name;
    public BulletType bullet;
    public ItemStack[] requirements;
    public boolean stategic = false;

    public void detonate(Unit unit){
        bullet.create(unit, unit.team(), unit.x(), unit.y(), unit.rotation());
        unit.destroy();
    }

    public IcbmWarhead(String name, BulletType bullet, ItemStack[] requirements){
        this.bullet = bullet;
        this.requirements = requirements;
        this.name = name;
        this.id = (short)(warheads.size);
        warheads.add(this);
        //имя - ключ сохранения: второй объект с тем же именем перекрывает первый, и после загрузки ракета получит "не ту" боеголовку
        if(byName.containsKey(name)) Log.warn("IcbmWarhead: duplicate name '@' - save/load will resolve to the last created one", name);
        byName.put(name, this);
    }

    /** Не бросает исключение при неверном id (старый сейв, изменившийся мод) - возвращает null. */
    public static IcbmWarhead getByID(short id){
        return id >= 0 && id < warheads.size ? warheads.get(id) : null;
    }

    /** Имя стабильно между запусками, в отличие от id (порядок регистрации). Используется для сейвов. */
    public static IcbmWarhead getByName(String name){
        return name == null ? null : byName.get(name);
    }
}