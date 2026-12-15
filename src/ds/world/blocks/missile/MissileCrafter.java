package ds.world.blocks.missile;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Eachable;
import arc.util.Nullable;
import arc.util.Strings;
import arc.util.io.Reads;
import arc.util.io.Writes;
import ds.type.WarheadStorage;
import ds.type.dsUnitTypes.IcbmUnitType;
import ds.type.IcbmWarhead;
import ds.world.modules.missile.IcbmContainer;
import ds.world.modules.missile.MissileConsumer;
import ds.world.modules.missile.MissileProducer;
import mindustry.Vars;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.ui.Bar;
import mindustry.world.blocks.payloads.*;
import mindustry.world.draw.*;

import static mindustry.Vars.tilesize;

public class MissileCrafter extends PayloadBlock {
    public int missileCapacity = 1;
    public boolean allowDifferentMissiles = true;
    public boolean allowFastUnload = true;
    public float unloadTime = 30;
    //Can be changed with IcbmUnitType's "cost"
    public float baseCraftTime = 600;

    public DrawBlock drawer = new DrawDefault();
    @Nullable
    public DrawBlock overlayDrawer;

    public MissileCrafter(String name) {
        super(name);
        hasItems = true;
        itemCapacity = 1;
        acceptsPayload = true;
        outputsPayload = false;
        rotate = true;
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("progress", (MissileCrafterBuild e) -> new Bar(
                () -> Core.bundle.format("bar.progress", Strings.autoFixed(e.progress * 100f, 0)),
                () -> Pal.ammo,
                () -> e.progress
        ));
        addBar("rockets", (MissileCrafterBuild entity) ->
                new Bar(
                        () -> Core.bundle.format("bar.missiles-amount") + " " + entity.missilesAmount + "/" + missileCapacity,
                        ()-> Pal.lightOrange,
                        () -> (float) entity.missilesAmount / missileCapacity
                )
        );
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list){
        Draw.rect(region, plan.drawx(), plan.drawy());
        Draw.rect(inRegion, plan.drawx(), plan.drawy(), plan.rotation * 90);
        Draw.rect(topRegion, plan.drawx(), plan.drawy());
    }

    @Override
    public TextureRegion[] icons(){
        return new TextureRegion[]{region, inRegion, topRegion};
    }

    public class MissileCrafterBuild extends PayloadBlockBuild<Payload> implements MissileProducer{
        public IcbmWarhead loadedWarhead;
        public IcbmUnitType loadedIcbmBody;
        public Seq<IcbmContainer> missiles = new Seq<>();
        public int missilesAmount = 0;

        public float progress, time, speedScl;
        public float totalProgress;
        public float unloadingProgress;

        @Override
        public boolean acceptPayload(Building source, Payload payload){
            return (
                    payload.content() instanceof WarheadStorage w && loadedWarhead == null && w.getWarhead() != null && (loadedIcbmBody == null || loadedIcbmBody.compatibleWithWarhead(w.getWarhead())) ||
                            payload.content() instanceof IcbmUnitType r && loadedIcbmBody == null && (loadedWarhead == null || r.compatibleWithWarhead(loadedWarhead))
            );
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            return (item instanceof WarheadStorage w && loadedWarhead == null && w.getWarhead() != null && (loadedIcbmBody == null || loadedIcbmBody.compatibleWithWarhead(w.getWarhead())));
        }


        @Override
        public void handleItem(Building source, Item item){
            if(item instanceof WarheadStorage s)loadedWarhead = s.getWarhead();
        }

        @Override
        public void handlePayload(Building source, Payload payload){
            if(payload.content() instanceof WarheadStorage s) loadedWarhead = s.getWarhead();
            if(payload.content() instanceof IcbmUnitType t) loadedIcbmBody = t;
        }

        @Override
        public IcbmContainer provideMissile() {
            if(missiles.isEmpty()) return null;
            return missiles.first();
        }

        @Override
        public IcbmContainer takeMissile() {
            IcbmContainer m = missiles.get(0);
            if(m.amount > 1) return m.takeMissiles(1);
            missiles.remove(0);
            return m;
        }


        @Override
        public IcbmContainer getCurrentMissile() {
            return missiles.isEmpty() ? null : missiles.first(); //Seq.first() на пустом списке бросает исключение
        }

        protected void updateMissileAmount(){
            missilesAmount = missiles.size;
        }

        @Override
        public void updateTile(){
            updateMissileAmount();
            boolean valid = false;
            if(efficiency > 0) {
                if (constructing()) {
                    valid = true;
                    progress += edelta() / constructTime();
                    totalProgress += edelta();
                    if (progress >= 1) craftMissile();
                }

                if (allowFastUnload && (front() instanceof MissileConsumer c) && provideMissile() != null && c.acceptMissile(provideMissile())) {
                    if (unloadingProgress >= 1) {
                        c.consumeMissile(takeMissile());
                        unloadingProgress = unloadingProgress % 1;
                    } else unloadingProgress += edelta() / unloadTime;
                } else unloadingProgress = Mathf.approachDelta(unloadingProgress, 0, 0.1f);
            }
            speedScl = Mathf.lerpDelta(speedScl, Mathf.num(valid), 0.05f);
            time += edelta() * speedScl;
        }

        @Override
        public float totalProgress(){
            return totalProgress;
        }

        public float unloadingProgress(){
            return unloadingProgress;
        }

        public boolean constructing(){
            return loadedIcbmBody != null && loadedWarhead != null && missilesAmount < missileCapacity;
        }

        public float constructTime(){
            return baseCraftTime;
        }


        protected void craftMissile(){
            progress = 0;
            if(loadedIcbmBody == null || loadedWarhead == null || !canConsume() || missilesAmount >= missileCapacity) return;
            IcbmContainer missile = new IcbmContainer(loadedIcbmBody, loadedWarhead);
            if(!allowDifferentMissiles && !missiles.get((missiles.size - 1)).sameAs(missile)) return;
            consume();
            missiles.add(missile);
            updateMissileAmount();
        }


        @Override
        public void draw(){
            drawer.draw(this);
            //draw input
            boolean fallback = true;
            for(int i = 0; i < 4; i++){
                if(blends(i) && i != rotation){
                    Draw.rect(inRegion, x, y, (i * 90) - 180);
                    fallback = false;
                }
            }
            if(fallback) Draw.rect(inRegion, x, y, rotation * 90);

            if(constructing() && hasArrived()){
                Draw.draw(Layer.blockOver, () -> {
                    float moveX = Mathf.cosDeg(rotation * 90) * size * tilesize * unloadingProgress(), moveY = Mathf.sinDeg(rotation * 90) * size * tilesize * unloadingProgress();
                    Draw.alpha(progress);
                    Draw.rect(loadedIcbmBody.fullIcon, x, y, rotation * 90 - 90);
                    Draw.alpha(1);
                    if(unloadingProgress > 0.05f) Draw.rect(loadedIcbmBody.fullIcon, x + moveX, y + moveY, rotation * 90 - 90);
                    Draw.reset();
                    Drawf.construct(this, loadedIcbmBody, rotation * 90 - 90, progress / constructTime(), speedScl, time);
                });
            }else{
                Draw.z(Layer.blockOver);

                drawPayload();
            }

            if(overlayDrawer != null) overlayDrawer.draw(this);
        }




        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            progress = read.f();
            unloadingProgress = read.f();

            //загруженные в крафтер корпус и боеголовка тоже состояние: без них после загрузки сборка "теряет" ввод
            int bodyId = read.s();
            loadedIcbmBody = bodyId >= 0 && Vars.content.unit(bodyId) instanceof IcbmUnitType t ? t : null;
            loadedWarhead = IcbmWarhead.read(read);

            IcbmContainer.readAll(read, missiles);
            updateMissileAmount();
        }

        @Override
        public void write(Writes writes){
            super.write(writes);
            writes.f(progress);
            writes.f(unloadingProgress);
            writes.s(loadedIcbmBody == null ? -1 : loadedIcbmBody.id);
            IcbmWarhead.write(writes, loadedWarhead);
            IcbmContainer.writeAll(writes, missiles);
        }
    }
}