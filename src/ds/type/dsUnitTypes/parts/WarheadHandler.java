package ds.type.dsUnitTypes.parts;

import arc.struct.ObjectMap;
import arc.struct.Seq;

public class WarheadHandler {
    private static final Seq<IcbmWarhead> all = new Seq<>();
    private static final ObjectMap<String, IcbmWarhead> byName = new ObjectMap<>();

    public static <T extends IcbmWarhead> T register(String name, T warhead) {
        warhead.name = name;
        warhead.id = (short) all.size;
        all.add(warhead);
        byName.put(name, warhead);
        return warhead;
    }

    public static IcbmWarhead get(String name) {
        return byName.get(name);
    }

    public static IcbmWarhead get(short id) {
        return id >= 0 && id < all.size ? all.get(id) : null;
    }
}
