package ds.world.modules.missile;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.type.WarheadStorage;
import ds.type.dsUnitTypes.IcbmUnitType;
import ds.type.dsUnitTypes.parts.IcbmWarhead;
import ds.type.dsUnitTypes.parts.WarheadHandler;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Posc;
import mindustry.type.UnitType;

public class IcbmContainer {
    public IcbmUnitType icbmBody;
    public IcbmWarhead warhead;
    public int amount = 1;

    public void draw(float x, float y, float r, float w, float h){
        TextureRegion reg = icbmBody.verticalRegion;
        Draw.rect(reg, x, y, w, h, r);
    }

    public void setWarhead(WarheadStorage st){
        warhead = st.getWarhead();
    }

    public IcbmContainer(IcbmUnitType icbmBody, WarheadStorage warhead){
        setWarhead(warhead);
        this.icbmBody = icbmBody;
    }

    public IcbmContainer(IcbmUnitType icbmBody, WarheadStorage warhead, int amount){
        this(icbmBody, warhead);
        this.amount = amount;
    }

    public IcbmContainer(IcbmUnitType icbmBody, IcbmWarhead warhead){
        this.icbmBody = icbmBody;
        this.warhead = warhead;
    }

    public IcbmContainer(IcbmUnitType icbmBody, IcbmWarhead warhead, int amount){
        this(icbmBody, warhead);
        this.amount = amount;
    }

    public boolean strategic(){
        return icbmBody.strategic && warhead.stategic;
    }

    public boolean tactical(){
        return !strategic();
    }

    public void launch(Team team, float x, float y, float rotation, float targetX, float targetY, Posc target){
        if (icbmBody != null) icbmBody.launch(team, x, y, rotation, targetX, targetY, target, warhead);
    }

    public void launch(Team team, float x, float y, float rotation, float targetX, float targetY){
        if (icbmBody != null) icbmBody.launch(team, x, y, rotation, targetX, targetY, null, warhead);
    }

    public void launch(Team team, float x, float y, float rotation, Posc target){
        if (icbmBody != null) icbmBody.launch(team, x, y, rotation, target.getX(), target.getY(), target, warhead);
    }

    public boolean sameAs(IcbmContainer missile){
        return missile.icbmBody == this.icbmBody && missile.warhead == this.warhead;
    }

    public void putSame(IcbmContainer missile){
        amount += missile.amount;
    }

    public IcbmContainer takeMissiles(int amount) {
        int taken = Math.min(amount, this.amount);
        this.amount -= taken;
        return new IcbmContainer(icbmBody, warhead, taken);
    }

    //Region TypeIO

    public void write(Writes write) {
        write.s(icbmBody.id);
        write.str(warhead.name);
        write.i(amount);
    }

    public static IcbmContainer read(Reads read) {
        UnitType unit = Vars.content.unit(read.s());
        IcbmWarhead warhead = WarheadHandler.get(read.str());
        int amount = read.i();
        if (unit instanceof IcbmUnitType icbmUnit && warhead != null) {
            IcbmContainer c = new IcbmContainer(icbmUnit, warhead);
            c.amount = amount;
            return c;
        }
        return null;
    }

    public void writeNet(Writes write) {
        write.s(icbmBody.id);
        write.s(warhead.id);
        write.i(amount);
    }

    public static IcbmContainer readNet(Reads read) {
        UnitType unit = Vars.content.unit(read.s());
        IcbmWarhead warhead = WarheadHandler.get(read.s());
        int amount = read.i();
        if (unit instanceof IcbmUnitType icbmUnit && warhead != null && amount > 0) {
            return new IcbmContainer(icbmUnit, warhead, amount);
        }
        return null;
    }
}
