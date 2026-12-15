package ds.world.blocks.power;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Eachable;
import mindustry.Vars;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.Autotiler;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Stat;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;
import static mindustry.input.Placement.calculateBridges;

public class PowerWire extends PowerNode implements Autotiler {
    public TextureRegion connectorRegionExt = new TextureRegion();

    public Color glowColor = Color.valueOf("ffa6b0");

    public float glowWidth = 6;

    public TextureRegion[] regions;

    @Override
    public void load(){
        super.load();
        regions = new TextureRegion[16];
        for(int i = 0; i < 16; i++){
            regions[i] = Core.atlas.find(name + "-" + i);
        }
        connectorRegionExt = Core.atlas.find(this.name + "-connector-extended");
    }


    public PowerWire(String name) {
        super(name);
        hasPower = true;
        conductivePower = true;
        laserRange = 0f;
        maxNodes = 0;
        conveyorPlacement = true;
        solid = false;
        underBullets = true;
        configurable = false;
        enableDrawStatus = false;
        swapDiagonalPlacement = false;
        group = BlockGroup.power;
        squareSprite = false;
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.remove(Stat.powerRange);
        stats.remove(Stat.powerConnections);
    }

    @Override
    public void setBars() {
        super.setBars();
        removeBar("connections");
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        drawPotentialLinks(x, y);
        drawOverlay(x * tilesize + offset, y * tilesize + offset, rotation);
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        int[] bits = getTiling(plan, list);
        if(bits == null) return;

        int connect = 0;
        for(int i = 0; i < 4; i++){
            if((bits[3] & (1 << i)) != 0){
                connect |= 1 << Mathf.mod(plan.rotation - i, 4);
            }
        }
        Draw.rect(regions[connect], plan.drawx(), plan.drawy());
        super.drawPlanRegion(plan, list);
    }
    @Override
    public void changePlacementPath(Seq<Point2> points, int rotation) {
        //no
    }

    @Override
    public void drawLaser(float x1, float y1, float x2, float y2, int size1, int size2) {
        //no
    }

    @Override
    public boolean blends(Tile tile, int rotation, int otherx, int othery, int otherrot, Block otherblock) {

        return otherblock.hasPower;
    }

    public class WireBuild extends PowerNodeBuild{

        @Override
        public void draw() {
            int mask = 0;
            for(int i = 0; i < 4; i++){
                if(blends(tile, 0, Mathf.mod(-i, 4))){
                    mask |= 1 << i;
                }
            }
            Draw.rect(regions[mask], x, y);

            int trns = block.size/2 + 1;
            for(int i = 0; i < 4; i++){
                Building accept = this.nearby(Geometry.d4(i).x * trns, Geometry.d4(i).y * trns);
                if(accept != null && accept.block.hasPower && !accept.block.squareSprite && accept.block != this.block){
                    Draw.rect(connectorRegionExt, x, y, Angles.angle(Geometry.d4(i).x, Geometry.d4(i).y));
                }
            }
        }

        @Override
        public void drawSelect(){
            Lines.stroke(1f);
            int trns = block.size/2 + 1;
            for(int i = 0; i < 4; i++){
                Building accept = this.nearby(Geometry.d4(i).x * trns, Geometry.d4(i).y * trns);
                if(accept != null && accept.block.hasPower && accept.block != this.block){
                    Drawf.square(accept.x, accept.y, accept.block.size * tilesize / 2f + 2, 90, Pal.place);
                }
            }
            Draw.reset();
        }
    }
}
