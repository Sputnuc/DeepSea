package ds.wprocesses;

import arc.struct.Seq;
import ds.draw.DrawDirLight;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Unit;

public class GlobalLightProcess extends GlobalProcess {
    private static final Seq<DirectionalLightSource> lights = new Seq<>();

    public GlobalLightProcess(String name){
        super(name);
    }

    public static void updateLight(Unit unit, WeaponMount mount, float x, float y, float rotation, float length, float cone, float rayWidth, boolean tileable){
        DirectionalLightSource source = findSource(unit, mount);
        if(source == null){
            source = new DirectionalLightSource(unit, mount);
            lights.add(source);
        }
        source.update(x, y, rotation, length, cone, rayWidth, tileable);
    }

    public static void removeLight(Unit unit, WeaponMount mount){
        DirectionalLightSource source = findSource(unit, mount);
        if(source != null) lights.remove(source, true);
    }

    private static DirectionalLightSource findSource(Unit unit, WeaponMount mount){
        for(DirectionalLightSource source : lights){
            if(source.unit == unit && source.mount == mount) return source;
        }
        return null;
    }

    @Override
    public void visualUpdate(){
        for(DirectionalLightSource light : lights) light.draw();
    }

    @Override
    public void update(){
        for(int i = lights.size - 1; i >= 0; i--){
            Unit unit = lights.get(i).unit;
            if(!unit.isValid() || unit.dead()) lights.remove(i);
        }
    }

    @Override
    public void reset(){
        lights.clear();
    }

    private static class DirectionalLightSource{
        final Unit unit;
        final WeaponMount mount;
        float x, y, rotation, length, cone, rayWidth;
        boolean tileable;

        DirectionalLightSource(Unit unit, WeaponMount mount){
            this.unit = unit;
            this.mount = mount;
        }

        void update(float x, float y, float rotation, float length, float cone, float rayWidth, boolean tileable){
            this.x = x;
            this.y = y;
            this.rotation = rotation;
            this.length = length;
            this.cone = cone;
            this.rayWidth = rayWidth;
            this.tileable = tileable;
        }

        void draw(){
            if(tileable){
                DrawDirLight.DrawLightBeam(x, y, rotation, length, cone, rayWidth);
            }else{
                DrawDirLight.DrawLightBeamNonTileable(x, y, rotation, length, cone, rayWidth);
            }
        }
    }
}
