package ds.type;

import mindustry.ctype.UnlockableContent;

public interface WarheadStorage {
    IcbmWarhead getWarhead();

    UnlockableContent getContent();

    short ID();
}
