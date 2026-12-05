package ds.world.modules.missile;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.type.WarheadStorage;
import ds.type.dsUnitTypes.IcbmUnitType;
import ds.type.IcbmWarhead;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.game.Team;
import mindustry.gen.Posc;
import mindustry.gen.Unit;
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

    public void launch(Team team, Unit owner, float x, float y, float rotation, float targetX, float targetY, Posc target){
        if (icbmBody != null) icbmBody.launch(team, owner, x, y, rotation, targetX, targetY, target, warhead);
    }

    public void launch(Team team, Unit owner, float x, float y, float rotation, float targetX, float targetY){
        if (icbmBody != null) icbmBody.launch(team, owner, x, y, rotation, targetX, targetY, null, warhead);
    }

    public void launch(Team team, Unit owner,  float x, float y, float rotation, Posc target){
        if (icbmBody != null) icbmBody.launch(team, owner, x, y, rotation, target.getX(), target.getY(), target, warhead);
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

    /**
     * Сейв: id корпуса (short; id контента переназначаются загрузчиком по именам), имя боеголовки (string; не зависит
     * от порядка регистрации) и количество (int).
     */
    public void write(Writes write) {
        write.s(icbmBody == null ? -1 : icbmBody.id);
        write.str(warhead == null ? "" : warhead.name);
        write.i(amount);
    }

    /**
     * ВСЕГДА читает контейнер целиком, и только потом решает, валиден ли он. Иначе при пропавшем контенте
     * исключение (или ранний выход) оставит часть байт непрочитанными, а в этой версии игры блок читается из общего
     * потока без границ - всё, что дальше по карте, съедет.
     */
    public static IcbmContainer read(Reads read) {
        int bodyId = read.s();
        String warheadName = read.str();
        int amount = read.i();

        UnitType unit = bodyId >= 0 ? Vars.content.unit(bodyId) : null;
        IcbmWarhead warhead = IcbmWarhead.getByName(warheadName);
        if (unit instanceof IcbmUnitType icbmUnit && warhead != null && amount > 0) {
            return new IcbmContainer(icbmUnit, warhead, amount);
        }

        //молча терять ракеты нельзя: причина должна быть видна в логе
        Log.warn("IcbmContainer dropped on load: body id=@ (@), warhead '@' (@), amount=@",
                bodyId, unit == null ? "NOT FOUND" : unit.name, warheadName, warhead == null ? "NOT FOUND" : "ok", amount);
        return null;
    }

    /** Список контейнеров: количество КОНТЕЙНЕРОВ (int) и сами контейнеры. Единственное место записи списка - писать только так. */
    public static void writeAll(Writes write, Seq<IcbmContainer> list) {
        int count = 0;
        for (int i = 0; i < list.size; i++) if (list.get(i) != null) count++;

        Log.debug("IcbmContainer.writeAll: @ container(s)", count);
        write.i(count);
        for (int i = 0; i < list.size; i++) {
            IcbmContainer c = list.get(i);
            if (c != null) c.write(write);
        }
    }

    public static void readAll(Reads read, Seq<IcbmContainer> out) {
        out.clear();
        int count = read.i();
        for (int i = 0; i < count; i++) {
            IcbmContainer c = read(read); //читает всегда, даже если вернёт null
            if (c != null) out.add(c);
        }
        Log.debug("IcbmContainer.readAll: @ of @ container(s) restored", out.size, count);
    }

    /** Сеть: id корпуса и id боеголовки (быстрее и короче, чем имя; обе стороны запущены с тем же модом). */
    public void writeNet(Writes write) {
        write.s(icbmBody.id);
        write.s(warhead.id);
        write.i(amount);
    }

    public static IcbmContainer readNet(Reads read) {
        int bodyId = read.s();
        short warheadId = read.s();
        int amount = read.i();

        UnitType unit = Vars.content.unit(bodyId);
        IcbmWarhead warhead = IcbmWarhead.getByID(warheadId);
        if (unit instanceof IcbmUnitType icbmUnit && warhead != null && amount > 0) {
            return new IcbmContainer(icbmUnit, warhead, amount);
        }
        return null;
    }
}