package ds.io;

import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.type.IcbmWarhead;
import ent.anno.Annotations;

@Annotations.TypeIOHandler
public class IcbmTypeIO{

    public static void writeWarhead(Writes write, IcbmWarhead warhead){
        IcbmWarhead.write(write, warhead);
    }

    public static IcbmWarhead readWarhead(Reads read){
        return IcbmWarhead.read(read);
    }
}