package ds.type;

import arc.struct.ObjectMap;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.struct.Seq;
import ds.type.dsUnitTypes.parts.patterns.DetonateType;
import ds.type.dsUnitTypes.parts.patterns.KineticDetonateType;
import mindustry.ctype.Content;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.ctype.UnlockableContent;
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
    /** Предмет (или другой контент), из которого эта боеголовка берётся. Нужен для сохранения: контент стабильно сохраняется по id. */
    public WarheadStorage source;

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

    /** Переименование с обновлением реестра. Менять name напрямую нельзя: реестр byName остаётся со старым ключом. */
    public void rename(String newName){
        if(byName.get(name) == this) byName.remove(name);
        name = newName;
        byName.put(newName, this);
    }

    /**
     * Сохранение: если боеголовка пришла из контента ({@link #source}) - тип контента (byte) и его id (short);
     * иначе -1 и имя (string). Единственное место записи боеголовки: контейнеры, блоки и поля сущностей пишут через него.
     */
    public static void write(Writes write, IcbmWarhead warhead){
        UnlockableContent src = warhead == null || warhead.source == null ? null : warhead.source.getContent();
        if(src != null){
            write.b(src.getContentType().ordinal());
            write.s(src.id);
        }else{
            write.b(-1);
            write.str(warhead == null ? "" : warhead.name);
        }
    }

    /** Всегда читает ровно столько байт, сколько записал {@link #write}. @return боеголовка или null, если её больше нет */
    public static IcbmWarhead read(Reads read){
        int type = read.b();
        if(type < 0) return getByName(read.str());

        int id = read.s();
        if(type >= ContentType.all.length) return null;
        Object c = Vars.content.getByID(ContentType.all[type], id);
        return c instanceof WarheadStorage storage ? storage.getWarhead() : null;
    }

    public static IcbmWarhead getByID(short id){
        return id >= 0 && id < warheads.size ? warheads.get(id) : null;
    }

    public static IcbmWarhead getByName(String name){
        return name == null ? null : byName.get(name);
    }
}