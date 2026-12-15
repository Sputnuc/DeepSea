package ds.content;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Tmp;
import ds.type.Casing;
import ds.world.graphics.DSPal;
import mindustry.entities.Effect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;

import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;

public class DSFx {
    public static final Rand rand = new Rand();
    public static final Vec2 v = new Vec2();
    public static Effect
    dsInclinedWave = new Effect(30, e -> {
        color(Color.valueOf("ffffff"), Color.valueOf("ffffff00"), e.fin());
        stroke(1 * e.fout(Interp.circleOut));
        float foffset = 3;
        float eX = Mathf.cosDeg(e.rotation)* foffset;
        float eY = Mathf.sinDeg(e.rotation) * foffset;
        Lines.ellipse(e.x + eX, e.y + eY, 0.45f * e.fin()+ 0.45f, 2.5f, 8, e.rotation);
    }),
    dsColorSparkSmall = new Effect(15f, e -> {
        color(e.color);
        stroke(e.fout() * 1.1f + 0.5f);

        randLenVectors(e.id, 2, 14f * e.fin(), e.rotation, 0f, (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 5f + 0.5f);
        });
    }),
            dslightning = new Effect(10f, 500f, e -> {
                if(!(e.data instanceof Seq)) return;
                Seq<Vec2> lines = e.data();

                stroke(3f * e.fout());
                color(e.color, Color.white, e.fin());

                for(int i = 0; i < lines.size - 1; i++){
                    Vec2 cur = lines.get(i);
                    Vec2 next = lines.get(i + 1);
                    Drawf.light(cur.x, cur.y, next.x, next.y, 5f * e.fout(Interp.circleOut), e.color, e.fout(Interp.circleOut));
                    Lines.line(cur.x, cur.y, next.x, next.y, false);
                }

                for(Vec2 p : lines){
                    Fill.circle(p.x, p.y, Lines.getStroke() / 2f);
                }
            }),
    dsMoveEffect = new Effect(45, e -> {
        if(!(e.data instanceof Float f)) return;
        color(Color.valueOf("e0f4ff"), Color.valueOf("bfe0f200"), e.fin());
        randLenVectors(e.id, 1 + Mathf.round(f), 6 * e.fin() + (1.75f * f * e.fin()) + 2, (x, y)->{
            Fill.circle(e.x + x, e.y + y, e.fin() * 1.5f * f + 0.75f);
        });
    }),
    missileAltitudeTrailSmoke = new Effect(180f, 300f, b -> {
        float intensity = 2f;
        if(b.data instanceof Float f){
            intensity = 1 +  f;
        }
        color(b.color, intensity * 0.7f);
        for(int i = 0; i < 2 + Math.round(intensity * 2); i++){
            rand.setSeed(b.id*2 + i);
            float lenScl = rand.random(0.5f, 1f);
            int fi = i;
            float finalIntensity = intensity;
            b.scaled(b.lifetime * lenScl, e -> {
                randLenVectors(e.id + fi - 1, e.fin(Interp.pow10Out), (int)(2.9f * finalIntensity), 13f * finalIntensity, (x, y, in, out) -> {
                    float fout = e.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                    float rad = fout * ((2f + finalIntensity) * 2.35f);

                    Fill.circle(e.x + x, e.y + y, rad);
                    Drawf.light(e.x + x, e.y + y, rad * 2.5f, b.color, 0.5f);
                });
            });
        }
    }).layer(Layer.bullet - 1f),
    waterBlood = new Effect(600, e ->{
        color(Color.valueOf("e52020fe"), Color.valueOf("9e191900"), e.fin());
        randLenVectors(e.id, 9, 8f * e.fin(Interp.circleOut) * 4.25f, (x, y) -> {
            Fill.circle(e.x + x, e.y + y, e.fin(Interp.circleOut) * 5f + 0.75f);
        });
    }),
    staticBlackSmoke = new Effect(60, e ->{
        color(Color.valueOf("141414"), Color.valueOf("05040400"), e.fin());
        Draw.z(90);
        randLenVectors(e.id, 4, 40f * e.fin(Interp.circleOut) + 25f, (x, y) -> {
            Fill.circle(e.x + x, e.y + y, e.fin(Interp.circleOut) * 6f + 4.75f);
        });
    }),
    drillImpact = new Effect(150, e->{
        color(Color.valueOf("525570"), Color.valueOf("a4adfc00"), e.fin(Interp.circleOut));
        randLenVectors(e.id, 7, 30 * e.fin(), (x, y)->{
            Fill.circle(e.x + x, e.y + y, e.fin() * 1.75f + 1.5f);
        });
    }),
    dsShoot = new Effect(15, e->{
        color(e.color, Color.valueOf("ffffff"), e.color, e.fin());
        Drawf.tri(e.x, e.y, 1.75f * e.fout(Interp.circleOut), 5.75f * e.fout(), e.rotation - 90);
        Drawf.tri(e.x, e.y, 1.75f * e.fout(Interp.circleOut), 5.75f * e.fout(), e.rotation + 90);
        Drawf.tri(e.x, e.y, 2.5f * e.fout(Interp.circleOut), 2 + 7 * e.fout(), e.rotation);
        Drawf.tri(e.x, e.y, 2.5f * e.fout(Interp.circleOut), 1 + 1 * e.fout(), e.rotation + 180);
    }),
    dsShootBig = new Effect(15, e->{
        color(e.color, Color.valueOf("ffffff"), e.color, e.fin());
        Drawf.tri(e.x, e.y, 2.75f * e.fout(Interp.circleOut), 8.75f * e.fout(), e.rotation - 90);
        Drawf.tri(e.x, e.y, 2.75f * e.fout(Interp.circleOut), 8.75f * e.fout(), e.rotation + 90);
        Drawf.tri(e.x, e.y, 3.75f * e.fout(Interp.circleOut), 2 + 10 * e.fout(), e.rotation);
        Drawf.tri(e.x, e.y, 3.75f * e.fout(Interp.circleOut), 1 + 2.5f * e.fout(), e.rotation + 180);
        stroke(1 * e.fout(Interp.circleOut));
        float foffset = 2 + 2 * e.fin();
        float eX = Mathf.cosDeg(e.rotation)* foffset;
        float eY = Mathf.sinDeg(e.rotation) * foffset;
        Lines.ellipse(e.x + eX, e.y + eY, 0.45f * e.fin()+ 0.25f, 1.5f, 3, e.rotation);
    }),
    dsShootTank = new Effect(16, e->{
        color(e.color, Color.valueOf("ffffff"), e.color, e.fin());
        for(int sign : Mathf.signs){
            Drawf.tri(e.x, e.y, 4 * e.fout(Interp.circleOut), 8 * e.fin(), e.rotation + 45 * sign + (65 * sign * e.fout(Interp.pow5Out)));
            Drawf.tri(e.x, e.y, 6 * e.fout(Interp.pow3Out), 13 * e.fin(), e.rotation);
            color(e.color);
            stroke(1 * e.fout(Interp.circleOut));
            float foffset = 2 + 14 * e.fin(Interp.circleOut);
            float eX = Mathf.cosDeg(e.rotation)* foffset;
            float eY = Mathf.sinDeg(e.rotation) * foffset;
            Lines.ellipse(e.x + eX, e.y + eY, 0.45f * e.fin()+ 0.25f, 2.5f, 8, e.rotation);
        };
    }),
    dsShootBigMech = new Effect(18, e->{
        color(e.color, Color.valueOf("ffffff"), e.color, e.fin());
        for(int sign : Mathf.signs){
            Drawf.tri(e.x, e.y, 6 * e.fout(Interp.pow5In), 5 + 8 * e.fin(Interp.slope), e.rotation + 90 * sign);
        }
        Drawf.tri(e.x, e.y, 6 * e.fout() + 2 * e.fin(Interp.slope), 14 * e.fin(Interp.pow5Out), e.rotation);
        Drawf.tri(e.x, e.y, 6 * e.fout() + 2 * e.fin(Interp.slope), 3 * e.fout(Interp.pow5Out), e.rotation + 180);

        float foffset = 4 + 14 * e.fin(Interp.circleOut);
        float eX = Mathf.cosDeg(e.rotation)* foffset;
        float eY = Mathf.sinDeg(e.rotation) * foffset;
        drawElipse(e.x, e.y, e.rotation, 1.15f * e.fin()+ 0.4f, 1 + 9 * e.fin(Interp.circleOut), 3, 9, 2f * e.fout(Interp.circleOut));
        drawElipse(e.x, e.y, e.rotation, 1.15f * e.fin()+ 0.4f, 1 + 9 * e.fin(Interp.circleOut), 3f, 9 - 2 * e.fout(Interp.circleOut), 2f * e.fout(Interp.circleOut));
        stroke(1.8f * e.fout(Interp.circleOut));
        Lines.ellipse(e.x + eX, e.y + eY, 0.75f * e.fin()+ 0.35f, 2.1f, 8, e.rotation);
        Lines.ellipse(e.x + eX, e.y + eY, 0.75f * e.fin()+ 0.35f, 2.1f, 8 - 1.7f * e.fout(Interp.circleOut), e.rotation);
    }),
    dsBulletTrail = new Effect(12, e ->{
        color(e.color);
        alpha(e.fout());
        randLenVectors(e.id, 3, 5 * e.fin(), (x, y)->{
            Fill.circle(e.x + x, e.y + y, e.fin() * 0.85f + 0.45f);
        });
    }),
    dsBulletSparkTrail = new Effect(4, e ->{
        color(Color.valueOf("ffffff"), e.color, e.fin());
        stroke(0.75f);
        randLenVectors(e.id, 3, 6 * e.fin(), (x, y)->{
            float ang = Mathf.angle(x, y);
            lineAngle(e.x + x, e.y + y, ang, e.fout() * 3);
        });
        Drawf.light(e.x, e.y, 6 * e.fin(), e.color, 0.2f * e.fout());
        stroke(1.5f * e.fout());
    }),
    dsHaproonRipple = new Effect(120, e->{
        color(e.color, new Color(e.color).a(0), e.fin());
        randLenVectors(e.id, 1, 5 + 3 * e.fin(Interp.pow2Out), (x, y)->{
            Fill.circle(e.x + x, e.y + y, e.fin(Interp.pow2Out) * 0.85f + 0.2f);
        });
    }),
    dsBulletHit = new Effect(15, e->{
        Color eColor = e.color;
        color(Color.valueOf("ffffff"), eColor, e.fin());
        stroke(0.75f);
        randLenVectors(e.id, 6, 3 + 13 * e.fin(), (x, y)->{
            float ang = Mathf.angle(x, y);
            lineAngle(e.x + x, e.y + y, ang, e.fout() * 6);
        });
        stroke(1.5f * e.fout());
        Lines.circle(e.x, e.y, 10 * e.fin());
        Drawf.light(e.x, e.y, 4 + 7 * e.fout(), Color.valueOf("ccdef0"), 0.7f * e.fout());
    }),
    dsMassiveExplosion = new Effect(90, e ->{
        color(e.color);
        stroke(e.fout() * 2.5f);
        float circleRad = 6f + e.finpow() * 90f;
        Lines.circle(e.x, e.y, circleRad);
        stroke(e.fout() * 0.25f + 0.9f);
        rand.setSeed(e.id);
        for(int i = 0; i < 19; i++){
            float angle = rand.random(360f);
            float lenRand = rand.random(0.5f, 1f);
            Lines.lineAngle(e.x, e.y, angle, e.foutpow() * 40f * rand.random(1f, 0.8f) + 2f, e.finpow() * 89f * lenRand + 6f);
        }
        Drawf.light(e.x, e.y, circleRad * 2.5f, e.color, e.fout());
    }),
    dsMassiveDeepSmoke = new Effect(170, e ->{
        color(e.color ,Color.valueOf("b5b3b3").a(0.8f), Color.valueOf("212121").a(0), e.fin());
        randLenVectors(e.id, 14, 70f * e.fin(Interp.pow5Out), (x, y) -> {
            Fill.circle(e.x + x, e.y + y, e.fout(Interp.circleOut) * 4 + 1.45f);
        });
        randLenVectors(e.id+1, 8, 60f * e.fin(Interp.pow5Out), (x, y) -> {
            Fill.circle(e.x + x, e.y + y, e.fout() * 2 + 0.95f);
        });
    }),
    dsMassiveSparkSpikes = new Effect(49, e->{
        color(e.color);
        rand.setSeed(e.id);
        for(int i = 0; i < 5; i++){
            float len = rand.random(50, 90);
            float wid = rand.random(1, 2);
            float rot = rand.random(360);
            Drawf.tri(e.x, e.y, wid * e.fout(Interp.pow3Out), len * 0.8f + (len * 0.2f * e.fin()), rot);
        }
        rand.setSeed(e.id+1);
        for(int i = 0; i < 3; i++){
            float len = rand.random(90, 140);
            float wid = rand.random(8, 6);
            float rot = rand.random(360);
            Drawf.tri(e.x, e.y, wid * e.fout(Interp.pow3Out), len * e.fin(), rot);
        }
    }),
    dsColorSparkTrail = new Effect(12, e->{
        color(e.color);
        stroke(0.6f + e.fout() * 1.1f);
        rand.setSeed(e.id);

        for(int i = 0; i < 3; i++){
            float rot = e.rotation + rand.range(15f) + 180f;
            v.trns(rot, rand.random(e.fin() * 25f));
            lineAngle(e.x + v.x, e.y + v.y, rot, e.fout() * rand.random(4f, 9f) + 1.2f);
        }
        rand.setSeed(e.id+1);
        for(int s : Mathf.signs){
            lineAngle(e.x, e.y, e.rotation + 90 * s + 20 * s * e.fin(Interp.circleOut), e.fout(Interp.circleOut) * 5 + 1.2f);
        }
        Drawf.light(e.x, e.y,  e.fout(Interp.circleOut) * 10, e.color, e.fout() * 0.5f);
    }),
    dsFastSparkTrail = new ParticleEffect(){{
        cone = 12.5f;
        length = -16;
        lifetime = 15;
        particles = 3;
        line = true;
        lenFrom = 3;
        lenTo = 5.85f;
        interp = Interp.linear;
        sizeInterp = Interp.circleOut;
        strokeFrom = 1.75f;
        strokeTo = 0;
        colorFrom = DSPal.dsBulletFront;
        colorTo = DSPal.dsBulletBack;
    }},
    sulfurVentSteam = new Effect(250f, e -> {
        color(e.color, Color.valueOf("22261000"), e.fin());

        alpha(e.fslope() * 0.78f);

        float length = 3f + e.finpow() * 15f;
        rand.setSeed(e.id);
        for(int i = 0; i < rand.random(3, 5); i++){
            v.trns(rand.random(360f), rand.random(length));
            Fill.circle(e.x + v.x, e.y + v.y, rand.random(1.2f, 2.5f) + e.fin() * 1.95f);
        }
    }).layer(Layer.darkness - 1),

    geyserSteam = new Effect(60f, e -> {
        color(e.color, Color.valueOf("22261000"), e.fin());

        alpha(e.fslope() * 0.78f);

        float length = 3f + e.finpow() * 5f;
        rand.setSeed(e.id);
        for(int i = 0; i < rand.random(3, 5); i++){
            v.trns(rand.random(360f), rand.random(length));
            Fill.circle(e.x + v.x, e.y + v.y, rand.random(1.2f, 2.5f) + e.fin() * 1.95f);
        }
    }).layer(Layer.darkness - 1),

    geotermalBubbles = new ParticleEffect(){{
        particles = 1;
        lifetime = 240;
        region = "deepsea-water-bubble";
        cone = 10;
        lightScl = 0;
        lightOpacity = 0;
        rotWithParent = false;
        useRotation = false;
        baseRotation = 90;
        length = 45;
        interp = Interp.circleOut;
        sizeInterp = Interp.pow5Out;
        sizeFrom = 1; sizeTo = 0.35f;
        colorFrom = Color.white;
        colorTo = Color.valueOf("ffffff").a(0);
    }},

    drillDetonateEffectTri = new Effect(70, e ->{
        color(Color.valueOf("fcffeb"), Color.valueOf("d1c497"), e.fin());
        float rotation = Mathf.randomSeedRange(e.id, 35);
        for(int sign : Mathf.signs){
            float cOut = e.fout(Interp.circleOut);
            Drawf.tri(e.x, e.y, 12 * cOut, 30 * e.fin(Interp.bounceOut), 90 + rotation + 90 * sign);
            Drawf.light(e.x, e.y, 30 * cOut, Color.valueOf("fcffeb"), 0.4f * cOut + 0.15f);
            stroke(e.fout(Interp.circleOut) * 1.15f);
            randLenVectors(e.id + 1, 9, 3 + 50 * e.fin(Interp.pow5Out), 90 + rotation + 90 * sign, 35, (x, y)->{
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 1f + e.fout(Interp.pow5Out) * 6f);
            });

        }
    }),
    drillDetonateEffectWave = new Effect(40, e ->{
        color(Color.valueOf("fcffeb"), Color.valueOf("d1c497"), e.fin());

        stroke(e.fout(Interp.circleOut) * 1.85f);
        randLenVectors(e.id + 1, 12, 1f + 33f * e.fin(Interp.pow2Out), (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 1f + e.fout() * 7f);
        });
        stroke(e.fout(Interp.circleOut));
        Lines.circle(e.x, e.y, e.fin(Interp.pow2Out) * 29f + 1);
    });

    public static Casing
        baseSmallCasing = new Casing(45, c ->{
        Draw.color(Pal.lightOrange, Color.lightGray, Tmp.c1.set(Pal.lightishGray) , c.fin(Interp.pow2In));
        Draw.alpha(0.25f + c.fout(Interp.pow5Out) * 0.75f);
        Fill.rect(c.x, c.y, 1.5f + c.fout(Interp.pow2In), 3 + 1 * c.fout(Interp.pow2In) , c.rotation);
    }){{
        drag = 0.135f;
        angularVelocity = -5;
        rotationRnd = 6;
        scalingFromLife = true;
        effectInterp = Interp.linear;
        scalingFactor = 5;
        updateEffectInterval = 2;
        updateEffectChance = 0.85f;
        updateEffect = new ParticleEffect(){{
            particles = 2;
            sizeFrom = 0;
            sizeTo = 0.7f;
            length = 4;
            lifetime = 30;
            colorInterp = Interp.pow5In;
            colorFrom = Color.valueOf("ffffff").a(0.75f);
            colorTo = Color.valueOf("ffffff").a(0);
            lightOpacity = 0;
            lightScl = 0;
        }};
    }};


    public static void drawElipse(float x, float y, float rotation, float size, float moveLen, float w, float h, float stroke){
        Lines.stroke(stroke);
        float dx = Mathf.cosDeg(rotation) * moveLen, dy = Mathf.sinDeg(rotation) * moveLen;
        Lines.ellipse(x + dx, y + dy, size, w, h, rotation);
    }

    //FX Functions

    public static Effect inclinedWave(Color color, float lifetime, float elipseStroke, float elipseWidth, float elipseHeight, float elipseSizeTo, float moveLen){
        return inclinedWave(color, lifetime, elipseStroke, elipseWidth, elipseHeight, 0, elipseSizeTo, 0, moveLen, Interp.linear);
    }

    public static Effect inclinedWave(Color color, float lifetime, float elipseStroke, float elipseWidth, float elipseHeight, float elipseSizeFrom, float elipseSizeTo, float baseLen, float moveLen, Interp interp){
        return inclinedWave(color, color, lifetime, elipseStroke, elipseWidth, elipseHeight, elipseSizeFrom, elipseSizeTo, 0, baseLen, moveLen, interp, interp, interp);
    }

    public static Effect inclinedWave(Color colorFrom, Color colorTo, float lifetime, float elipseStroke, float elipseWidth, float elipseHeight, float elipseSizeFrom, float elipseSizeTo, float rotationOffset, float baseLen, float moveLen, Interp interp, Interp colorInterp, Interp elipseInterp){
        return new Effect(lifetime, e->{
            color(colorFrom, colorTo, e.fin(colorInterp));
            stroke(elipseStroke * e.fout(elipseInterp));
            float len = moveLen * e.fin(interp) + baseLen;
            float eX = Mathf.cosDeg(e.rotation + rotationOffset)* len;
            float eY = Mathf.sinDeg(e.rotation + rotationOffset) * len;
            float size = elipseSizeFrom + (elipseSizeTo - elipseSizeFrom) * e.fin(interp);
            Lines.ellipse(e.x + eX, e.y + eY, size, elipseWidth, elipseHeight, e.rotation + rotationOffset);
        });
    }

    public static Casing casingEffect(float lifetime, float casingDrag, float angVelocity, float angularVelocityRnd, float width, float height, float sizeChangeFraction, Effect updateEff, float updateEffectInterv, float updateEffectCh, float effectScaling){
        return new Casing(lifetime, c ->{
            float stat = 1 - sizeChangeFraction;
            Draw.color(Pal.lightOrange, Color.lightGray, Tmp.c1.set(Pal.lightishGray) , c.fin(Interp.pow2In));
            Draw.alpha(0.25f + c.fout(Interp.pow5Out) * 0.75f);
            Fill.rect(c.x, c.y, width * stat + width * sizeChangeFraction * c.fout(Interp.pow2In), height * stat + height * sizeChangeFraction * c.fout(Interp.pow2In), c.rotation);
        }){{
            drag = casingDrag;
            angularVelocity = -angVelocity;
            rotationRnd = angularVelocityRnd;
            scalingFromLife = true;
            effectInterp = Interp.linear;
            scalingFactor = effectScaling;
            updateEffectInterval = updateEffectInterv;
            updateEffectChance = updateEffectCh;
            updateEffect = updateEff;
        }};
    }

    public static Casing casingEffect(float lifetime, float angVelocity, float angularVelocityRnd, float width, float height, Effect updateEff, float updateEffectInterv, float updateEffectCh){
        return casingEffect(lifetime, 0.135f, angVelocity, angularVelocityRnd, width, height, 0.25f, updateEff, updateEffectInterv, updateEffectCh, 5);
    }

    public static Casing casingEffect(float lifetime, float angVelocity, float width, float height, Effect updateEff, float updateEffectInterv){
        return casingEffect(lifetime, 0.135f, angVelocity, 0, width, height, 0.25f, updateEff, updateEffectInterv, 1, 5);
    }

    public static Casing casingEffect(float lifetime, float angVelocity, float width, float height, Effect updateEff){
        return casingEffect(lifetime, 0.135f, angVelocity, 0, width, height, 0.25f, updateEff, 1, 1, 5);
    }

    public static Effect smoothColorCircle(Color out, float rad, float lifetime, Interp interpolation) {
        return smoothColorCircle(out, rad, lifetime, interpolation, Interp.pow5Out);
    }

    public static Effect smoothColorCircle(Color out, float rad, float lifetime, Interp interpolation, Interp colorInterp) {
       return smoothColorCircle(out,1, rad, lifetime, interpolation, colorInterp);
    }

    public static Effect smoothColorCircle(Color out, float a, float rad, float lifetime, Interp interpolation) {
        return smoothColorCircle(out,a, rad, lifetime, interpolation, Interp.pow5Out);
    }

    public static Effect smoothColorCircle(Color out, float a, float rad, float lifetime, Interp interpolation, Interp colorInterp) {
        return new Effect(lifetime, rad * 2, e -> {
            Draw.blend(Blending.additive);
            float radius = e.fin(interpolation) * rad;
            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(out).a(e.fout(colorInterp) * a));
            Drawf.light(e.x, e.y, radius * 1.3f, out, 0.7f * e.fout(0.23f));
            Draw.blend();
        }).layer(Layer.effect + 0.15f);
    }

    public static Effect spikesEffect(Color color, float radius, float radiusRnd, float width, float widthRnd, float lifetime, int spikes, float range){
        return new Effect(lifetime, radius + radiusRnd, e->{
            color(color);
            rand.setSeed(e.id);
            for(int i = 0; i < spikes; i++){
                float len = rand.random(radius - radiusRnd, radius + radiusRnd);
                float wid = rand.random(width - widthRnd, width + widthRnd);
                float rot = e.rotation + rand.range(range);
                Drawf.tri(e.x, e.y, wid * e.fout(Interp.pow3Out), len * 0.8f + (len * 0.2f * e.fin()), rot);
            }
        });
    }

    public static Effect spikesEffect(Color color, float radius, float width, float lifetime, int spikes, float range){
        return spikesEffect(color, radius, 0, width, 0, lifetime, spikes, range);
    }

    public static Effect spikesEffect(Color color, float radius, float width, float lifetime, int spikes){
        return spikesEffect(color, radius, 0, width, 0, lifetime, spikes, 360);
    }
}
