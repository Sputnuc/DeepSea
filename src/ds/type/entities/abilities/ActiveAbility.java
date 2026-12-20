package ds.type.entities.abilities;
import arc.Core;
import arc.graphics.Color;
import arc.math.Angles;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.ui.Bar;

public class ActiveAbility extends Ability {
    public String name;
    public float duration = 60, reload = 100;
    public StatusEffect applyStatus = StatusEffects.fast;
    public StatusEffect endLagEffect;
    public float endLagDuration = 120;
    public boolean onShoot = false;
    public boolean activateOnShoot = true;
    public Effect activeEffect = Fx.bigShockwave;
    public float x, y = 0;
    public boolean parentizeEffects = true;
    public Color color = Color.valueOf("e0ecff");
    public boolean displayBar = false;
    public Color barColor = Pal.ammo;
    public Color activeBarColor = barColor;
    public String barName = "";

    public float damage = 10;

    protected float shootTimer;

    protected float timer;

    protected boolean active = false;

    protected float activeTimer;

    public ActiveAbility(String name){
        this.name = name;
    }

    @Override
    public void addStats(Table t){
        super.addStats(t);
        t.add(Core.bundle.has("ability." + name) ? Core.bundle.get("ability." + name) : name);
        t.row();
        t.add(abilityStat("firingrate", Strings.autoFixed(60f / reload, 2)));
        t.row();
        t.add((applyStatus.hasEmoji() ? applyStatus.emoji() : "") + "[stat]" + applyStatus.localizedName);
    }

    @Override
    public void update(Unit unit){
        if(!active) {
            if((!onShoot || unit.isShooting) && timer < reload) timer += Time.delta;
        } else {
            shootTimer += Time.delta;
            activeTimer -= Time.delta;
            if(activeTimer <= 0){
                if(endLagEffect != null) unit.apply(endLagEffect, endLagDuration);
                activeTimer = 0;
                active = false;
            }
        }

        if(timer >= reload && (!activateOnShoot || unit.isShooting)){
            active = true;
            unit.apply(applyStatus, duration);

            float ex = unit.x + Angles.trnsx(unit.rotation, this.y, this.x), ey = unit.y + Angles.trnsy(unit.rotation, this.y, this.x);
            activeEffect.at(ex, ey, unit.rotation, color, parentizeEffects ? unit : null);

            timer = 0f;
            activeTimer = duration;
        }
    }

    @Override
    public void displayBars(Unit unit, Table bars){
        if(!displayBar) return;
        bars.add(
                new Bar(
                        ()-> barName,
                        ()-> !active ? barColor : activeBarColor,
                        ()-> !active ? timer / reload : activeTimer / duration
                )
        );
    }

}
