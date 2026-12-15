package ds.type;

import arc.graphics.Color;
import mindustry.ctype.UnlockableContent;
import mindustry.type.Item;

public class WarheadItem extends Item implements WarheadStorage{
    public IcbmWarhead warhead;

    public WarheadItem(String name, IcbmWarhead warhead) {
        super(name);
        this.warhead = warhead;
        this.warhead.source = this;
        this.warhead.rename(name);
    }

    public WarheadItem(String name, Color color, IcbmWarhead warhead) {
        super(name, color);
        this.warhead = warhead;
        this.warhead.source = this;
        this.warhead.rename(name);
    }

    @Override
    public IcbmWarhead getWarhead() {
        return warhead;
    }

    @Override
    public UnlockableContent getContent(){
        return this;
    }

    @Override
    public short ID() {
        return id;
    }
}