package ds.content.units;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import deepsea.gen.*;
import ds.content.DSFx;
import ds.content.DSSounds;
import ds.content.DSStatusEffects;
import ds.content.items.PiItems;
import ds.type.dsUnitTypes.*;
import ds.type.entities.abilities.ActiveAbility;
import ds.type.entities.abilities.AdvancedArmorPlateAbility;
import ds.type.entities.bullets.EmptyBulletType;
import ds.type.entities.weapons.AntiTorpedoesWeapon;
import ds.type.entities.weapons.TorpedoesLightWeapon;
import ds.world.graphics.DSPal;
import ds.type.entities.weapons.AdvancedLightWeapon;
import ds.type.entities.weapons.DSWeapon;
import ent.anno.Annotations;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.MinerAI;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.abilities.ForceFieldAbility;
import mindustry.entities.abilities.RegenAbility;
import mindustry.entities.abilities.ShieldArcAbility;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.entities.effect.WaveEffect;
import mindustry.entities.pattern.ShootMulti;
import mindustry.entities.pattern.ShootPattern;
import mindustry.gen.Sounds;
import mindustry.gen.UnitEntity;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.stroke;
import static arc.math.Angles.*;
import static mindustry.Vars.tilesize;
import static mindustry.content.Fx.*;

public class DSUnits {
    public static float[] tierMultipliers = {1, 2f, 4f, 8f, 20f};
    public static Seq<UnitType> pi312units = new Seq<>();
    public static UnitType
            //Support units
            sprig,
            //Assault units
                //Mechs
            condition, oversight, control, oppression, suppression,
                //Tanks
            note, sound, chord, melody, composition,
                //Submarines

    //fauna
            untitledFish, angler,
            //DO NOT ASK
            annihilator;

    //Submarines
    @Annotations.EntityDef(SubmarineUnitc.class) public static UnitType
            //Core units
            moment,
            //Assault submarines
            complicity, consequences, correlation, culmination, cessation
            ;

    @Annotations.EntityDef(value = {SubmarineUnitc.class, TestRadialBarc.class}) public static UnitType anotherTestSubmarine;

    //For generate torpedo units
    @Annotations.EntityDef(value = {TorpedoUnitc.class}) public static UnitType torpedo;
    @Annotations.EntityDef(BallisticMissilec.class) public static UnitType icbm;
    public static void loadUnits(){
        //Core units
        moment = new SubmarineUnitType("moment"){{
            setUndEngines(0, -5, 180, false);
            undEngines.get(0).efficiencyMultiplier = 1.5f;
            undEngines.get(0).engineEffectInterval = 1.85f;
            omniMovement = true;
            strafePenalty = 0.45f;
            speed = 2.5f;
            health = 125;
            buildRange = 20 * tilesize;
            buildSpeed = 2.75f;
            mineSpeed = 6.25f;
            mineFloor = true;
            mineWalls = true;
            drawCell = false;
            mineTier = 3;
            weapons.add(new AdvancedLightWeapon(){{
                x = 2;
                y = 1;
                shootCone = 15;
                lightCone = 30;
                lightLength = 13f * 8;
                lightTileable = false;
                shootSound = Sounds.shootAlpha;
                rotate = false;
                mirror = true;
                reload = 12;
                bullet = new LaserBoltBulletType(4, 12){{
                    width = 1;
                    height = 8;
                    buildingDamageMultiplier = 0.01f;
                    backColor = DSPal.dsBulletFront;
                    frontColor = Color.white;
                    despawnEffect = hitEffect = DSFx.dsBulletHit;
                    shootEffect = DSFx.dsShoot;
                    smokeEffect = none;
                    lifetime = 22;
                }};
            }});
        }};
        //Support submarines
        sprig = new SubmarineUnitType("sprig"){{
            setUndEngines(0, -3, 180, false);
            mineItems = Seq.with(PiItems.aluminium, PiItems.silver);
            defaultCommand = UnitCommand.mineCommand;
            aiController = MinerAI::new;
            speed = 1.2f;
            health = 60;
            hitSize = 6;
            isEnemy = false;
            mineTier = 4;
            mineSpeed = 1.5f;
            mineFloor = true;
            mineWalls = true;
            canAttack = false;
            weapons.add(new AdvancedLightWeapon(){{
                y = 1;
                shootCone = 0;
                lightCone = 35;
                lightLength = 17 * tilesize;
                lightTileable = false;
                rotate = false;
                mirror = false;
                reload = 0;
                bullet = new BulletType(0, 0){{
                    instantDisappear = true;
                    hitEffect = shootEffect = despawnEffect = smokeEffect = none;
                }};
            }});
        }};
        //Assault Submarines
        complicity = new SubmarineUnitType("complicity"){{
            setUndEngines(0, -5, 180, false);
            undEngines.get(0).efficiencyMultiplier = 1.65f;
            rotateSpeed = 1.95f;
            speed = 2.65f;
            health = 95;
            omniMovement = true;
            hitSize = 8;
            moveSound = Sounds.none;
            weapons.add(new TorpedoesLightWeapon(){{
                x = 0; y = 3;
                mirror = false;
                lightCone = 30;
                lightLength = 19 * tilesize;
                shootSound = Sounds.shootRetusa;
                lightTileable = false;
                reload = 90;
                rotate = false;
                shootCone = 40;
                inaccuracy = 7;
                bullet = new EmptyBulletType(){{
                    instantDisappear = true;
                    keepVelocity = false;
                    speed = 0.001f;
                    spawnUnit = new TorpedoUnitType("basic-torpedo"){{
                        speed = 2.5f;
                        lifetime = 60f;
                        rotateSpeed = 1.75f;
                        maxRange = 5;
                        deathSound = Sounds.explosionPlasmaSmall;
                        deathSoundVolume = 0.65f;
                        weapons.add(new DSWeapon(){{
                            shootCone = 360f;
                            mirror = false;
                            reload = 1f;
                            shootOnDeath = true;
                            shootSound = Sounds.none;
                            bullet = new ExplosionBulletType(31,3.5f * tilesize){{
                                buildingDamageMultiplier = 0.75f;
                                despawnEffect = new MultiEffect(Fx.massiveExplosion, DSFx.smoothColorCircle(Color.white, 0.75f, 3 * tilesize, 18, Interp.linear, Interp.pow2Out));
                                damage = 0;
                            }};
                        }});
                    }};
                }};
            }});
        }};
        consequences = new SubmarineUnitType("consequences"){{
            setUndEngines(18/4f, -26/4f, 180, true);
            speed = 1.85f;
            rotateSpeed = 1.75f;
            health = 395;
            hitSize = 14;
            omniMovement = true;
            strafePenalty = 0.25f;
            weapons.add(new TorpedoesLightWeapon(){{
                x = 24/4f; y = 1;
                shootY = 4;
                mirror = true;
                lightCone = 35;
                lightLength = 30 * tilesize;
                shootSound = Sounds.shootRetusa;
                lightTileable = false;
                reload = 60;
                rotate = false;
                alternate = false;
                shootCone = 13;
                bullet = new EmptyBulletType(){{
                    instantDisappear = true;
                    keepVelocity = false;
                    speed = 0.01f;
                    rangeOverride = 240;
                    spawnUnit = new TorpedoUnitType("consequences-torpedo"){{
                        missileAccelTime = 80;
                        speed = 4f;
                        rotateSpeed = 2.25f;
                        lifetime = 110;
                        maxRange = 6f;
                        deathSound = Sounds.explosionPlasmaSmall;
                        weapons.add(new DSWeapon(){{
                            shootCone = 360f;
                            mirror = false;
                            reload = 1f;
                            shootOnDeath = true;
                            shootSound = Sounds.none;
                            bullet = new ExplosionBulletType(49,4.5f * tilesize){{
                                buildingDamageMultiplier = 0.75f;
                                despawnEffect = new MultiEffect(Fx.massiveExplosion, DSFx.smoothColorCircle(new Color(Color.white).a(0.15f), 4* tilesize, 21, Interp.linear));
                                status = DSStatusEffects.waterLeak;
                                statusDuration = 300;
                                damage = 0;
                            }};
                        }});
                    }};
                }};
            }});
        }};
        //Mech
        condition = new DSMechUnitType("condition"){{
            speed = 0.38f;
            health = 180;
            armor = 2;
            hitSize = 8;
            stepSound = DSSounds.dsMechStep;
            stepSoundVolume *= 0.23f;
            weapons.add(new AdvancedLightWeapon("deepsea-condition-weapon"){{
                x = -18 / 4f; y = 5 / 4f;
                reload = 15;
                rotate = false;
                top = false;
                mirror = true;
                lightCone = 25;
                lightLength = 26 * tilesize;
                shootSound = DSSounds.shootSmallWeapon;
                shootSoundVolume = 0.35f;
                shake = 1.5f;
                bullet = new BasicBulletType(8f, 20){{
                    height = 13;
                    width = 10;
                    lightOpacity = 0.75f;
                    lightRadius = 5f;
                    trailInterval = 0.85f;
                    hitShake = 3;
                    despawnShake = 1.75f;
                    trailEffect = DSFx.dsBulletTrail;
                    shootEffect = DSFx.dsShoot;
                    lightColor = Color.valueOf("bfe8ff");
                    frontColor = hitColor = trailColor = DSPal.dsBulletFront;
                    backColor = DSPal.dsBulletBack;
                    lifetime = 14;
                    hitEffect = despawnEffect = DSFx.dsBulletHit;
                }};
            }});
        }};
        oversight = new DSMechUnitType("oversight"){{
            speed = 0.4f;
            health = 620;
            armor = 2 * tierMultipliers[1];
            hitSize = 13;
            stepSound = DSSounds.dsMechStep;
            abilities.add(new AdvancedArmorPlateAbility(StatusEffects.slow, 10){{
                healthMultiplier = 0.65f;
            }});
            stepSoundPitch = 0.7f;
            stepSoundVolume *= 0.31f;
            weapons.add(
                    new AdvancedLightWeapon("deepsea-oversight-weapon"){{
                        x = -7.875f; y = 0;
                        mirror = true;
                        rotate = false;
                        top = false;
                        reload = 50;
                        shake = 3.5f;
                        recoil = 2.1f;
                        shootSound = DSSounds.shootDeepSeaShotgun;
                        shootSoundVolume = 1.25f;
                        lightLength = 15 * tilesize;
                        lightCone = 35f;
                        shootY = 6;
                        inaccuracy = 10;
                        shootStatusDuration = 70;
                        shoot.shots = 9;
                        velocityRnd = 0.25f;
                        bullet = new BasicBulletType(12, 24.5f){{
                            recoil = 0.03f;
                            pierce = true;
                            pierceCap = 2;
                            pierceBuilding = true;
                            lifetime = 10;
                            trailLength = 6;
                            trailWidth = 0.6f;
                            width = 4;
                            height = 14;
                            shootEffect = DSFx.dsShoot;
                            smokeEffect = none;
                            frontColor = hitColor = Color.valueOf("7cbcf7");
                            backColor = trailColor = Color.valueOf("6783e5");
                            hitEffect = despawnEffect = Fx.hitBulletColor;
                            trailInterval = 2;
                            trailEffect = DSFx.dsBulletSparkTrail;
                        }};
                    }}
            );
        }};
        control = new DSMechUnitType("control"){{
            speed = 0.37f;
            health = 800;
            armor = 3 * tierMultipliers[2];
            rotateSpeed *= 0.43f;
            hitSize = 16;
            stepSound = DSSounds.dsMechStep;
            stepSoundPitch = 0.65f;
            stepSoundVolume *= 0.56f;
            stepShake = 1.25f;

            abilities.add(new ForceFieldAbility(64, 0.25f, 600, 900){{
                sides = 4;
            }});

            weapons.add(new AdvancedLightWeapon("deepsea-control-weapon"){{
                lightCone = 35f;
                shootY = 6.85f;
                xRand = 2;
                x = 12f; y = 1.75f;
                mirror = true;
                rotate = false;
                top = false;
                recoil = 2.85f;
                reload = 42;
                shoot.shots = 3;
                shoot.shotDelay = 6;
                shake = 1.15f;
                shootSound = DSSounds.shootImpulse;
                shootSoundVolume = 0.25f;
                inaccuracy = 5.85f;
                bullet = new BasicBulletType(16, 26, "shell"){{
                    followAimSpeed = 0.02f;
                    splashDamage = 13;
                    splashDamageRadius = 18;
                    scaleLife = true;
                    lifetime = 12;
                    trailLength = 8;
                    trailWidth = 0.9f;
                    width = 5;
                    height = 19;
                    shootEffect = DSFx.dsShoot;
                    frontColor = hitColor = Color.valueOf("7cbcf7");
                    backColor = trailColor = Color.valueOf("6783e5");
                    hitEffect = despawnEffect = new MultiEffect(Fx.hitBulletColor, DSFx.dsBulletHit);
                    fragBullets = 6;
                    fragBullet = new BasicBulletType(10f, 16, "shell"){{
                        drag = 0.18f;
                        lifetime = 13;
                        shrinkY = 1;
                        shrinkX = 0.35f;
                        frontColor = hitColor = Color.valueOf("7cbcf7");
                        backColor = trailColor = Color.valueOf("6783e5");
                        trailLength = 1;
                        trailWidth = 0.2f;
                        width = 2;
                        height = 11;
                        hitEffect = despawnEffect = none;
                    }};
                }};
            }});
        }};

        oppression = new DSMechUnitType("oppression"){{
            mechFrontSway = 0.085f;
            speed = 0.35f;
            health = 9400;
            rotateSpeed *= 0.35f;
            armor = 3 * tierMultipliers[3];
            hitSize = 26;
            abilities.add(
                    new ShieldArcAbility(){{
                        radius = 25;
                        regen = 0.25f;
                        max = 350;
                        cooldown = 240;
                        angle = 140;
                        width = 3.75f;
                        chanceDeflect = 0.35f;
                    }},
                    new ActiveAbility("Overload"){{
                        activateOnShoot = true;
                        onShoot = false;
                        endLagDuration = 1800;
                        duration = 1200;
                        reload = 1800;
                        applyStatus = StatusEffects.overclock;
                        endLagEffect = StatusEffects.sapped;
                        displayBar = true;
                        activeBarColor = Pal.accent;
                        barName = Core.bundle.get("ability.oppression.overload");
                    }}
            );
            stepSound = DSSounds.dsMechStep;
            stepSoundPitch = 0.5f;
            stepSoundVolume *= 0.78f;
            stepShake = 2.75f;
            weapons.add(
                    new AdvancedLightWeapon("deepsea-oppression-weapon"){{
                        x = 16.75f; y = 0;
                        mirror = true;
                        rotate = true;
                        rotateSpeed = 0.85f;
                        rotationLimit = 15f;
                        shootCone = 25f;
                        top = false;
                        reload = 15;
                        shake = 5.5f;
                        recoil = 4.1f;
                        shootSound = DSSounds.shootHeavy;
                        shootSoundVolume = 0.55f;
                        lightLength = 19 * tilesize;
                        lightCone = 35f;
                        shootY = 13;
                        inaccuracy = 4;
                        ejectX = 3.5f;
                        ejectY = -5;
                        ejectEffect = casing4;

                        bullet = new BasicBulletType(20, 140){{
                            splashDamage = 56;
                            splashDamageRadius = 20;
                            sprite = "missile-large";
                            lifetime = 11;
                            trailLength = 8;
                            trailWidth = 1f;
                            width = 10;
                            height = 25;
                            shootEffect = DSFx.dsShootBigMech;
                            smokeEffect = new ParticleEffect(){{
                                line = true;
                                cone = 15;
                                length = 40;
                                lifetime = 20;
                                interp = Interp.pow5Out;
                                sizeInterp = Interp.linear;
                                colorFrom = colorTo = Color.valueOf("7cbcf7");
                                lenFrom = 6;
                                lenTo = 0;
                                strokeTo = 0.85f;
                                strokeFrom = 1f;
                            }};
                            frontColor = hitColor = Color.valueOf("7cbcf7");
                            backColor = trailColor = Color.valueOf("6783e5");
                            hitEffect = new MultiEffect(
                                    new Effect(10 ,e->{
                                        color(Color.valueOf("7cbcf7"));
                                        Drawf.light(e.x, e.y, e.fin() * 14 + 9, e.color, e.fout(Interp.circleOut));
                                        for(int i = 0; i < 3; i++){
                                            Drawf.tri(e.x, e.y, e.fout() * 3 + 1, e.fin() * 44 + 2, e.rotation + Mathf.randomSeedRange(e.id + i, 90));
                                            Drawf.tri(e.x, e.y, e.fout() * 3 + 1, e.fout() * 17, e.rotation + Mathf.randomSeedRange(e.id + i, 90) + 180);
                                            float x2 = e.x + Mathf.cosDeg(e.rotation + Mathf.randomSeedRange(e.id + i, 90)) * 44 * e.fin();
                                            float y2 = e.y + Mathf.sinDeg(e.rotation + Mathf.randomSeedRange(e.id + i, 90)) * 44 * e.fin();
                                            Drawf.light(e.x, e.y, x2, y2, e.fout() * 3.85f + 2.25f, e.color, e.fout(Interp.circleOut));
                                        }
                                    }),
                                    DSFx.dsBulletHit
                            );
                            trailEffect = DSFx.dsFastSparkTrail;
                            trailInterval = 0.5f;
                            trailRotation = true;
                            despawnEffect = new MultiEffect(
                                    new WaveEffect(){{
                                        lifetime = 8;
                                        sizeFrom = 3;
                                        sizeTo = 14;
                                        strokeFrom = 2;
                                        strokeTo = 0;
                                        colorFrom = colorTo = Color.valueOf("7cbcf7");
                                    }},

                                    new ParticleEffect(){{
                                        cone = 46;
                                        length = -50;
                                        lifetime = 10;
                                        particles = 9;
                                        line = true;
                                        lenFrom = 6;
                                        lenTo = 0;
                                        interp = Interp.pow5Out;
                                        sizeInterp = Interp.linear;
                                        strokeFrom = 1.75f;
                                        strokeTo = 1;
                                        colorFrom = colorTo = Color.valueOf("7cbcf7");
                                    }}
                            );
                        }};
                    }},
                    new AntiTorpedoesWeapon("deepsea-oppression-ats"){{
                        x = 8; y = -3;
                        alternate = false;
                        baseRotation = -45f;
                        mirror = true;
                        rotate = true;
                        rotateSpeed = 5;
                        reload = 3;
                        inaccuracy = 3.75f;
                        shootCone = 0.85f;
                        recoil = 1;
                        shake = 1;
                        shootSound = Sounds.shootBreach;
                        shootSoundVolume *= 0.65f;
                        bullet = new RailBulletType(){{
                            collidesGround = false;
                            length = 17 * tilesize;
                            damage = 40;
                            hitColor = DSPal.dsBulletFront;
                            hitEffect = Fx.hitBulletColor;
                            despawnEffect = none;
                            pierceDamageFactor = 0.2f;
                            endEffect = new Effect(14f, e -> {
                                color(e.color);
                                Drawf.tri(e.x, e.y, e.fout() * 3, 3 + 12 * e.fin(), e.rotation);
                            });

                            shootEffect = new Effect(10, e ->{
                                color(e.color);
                                Drawf.tri(e.x, e.y, 1.25f+  1.25f * e.fout(Interp.circleOut), 20f * e.fout(), e.rotation);
                                color(e.color);
                                for(int sign : Mathf.signs){
                                    Drawf.tri(e.x, e.y, 0.85f + e.fout(), 9f * e.fout(), e.rotation + sign * 140 + (e.fout() * 20 * sign));
                                }
                            });
                            smokeEffect = none;
                            lineEffect = new Effect(20, e->{
                                if(!(e.data instanceof Vec2 v)) return;
                                color(e.color);
                                stroke(e.fout() * 0.8f + 0.4f);
                                Fx.rand.setSeed(e.id);
                                for(int i = 0; i < 9; i++){
                                    Fx.v.trns(e.rotation, Fx.rand.random(10f, v.dst(e.x, e.y) - 10f));
                                    Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);

                                    e.scaled(14f, b -> {
                                        stroke(b.fout() * 1.1f);
                                        color(e.color);
                                        Lines.line(e.x, e.y, v.x, v.y);
                                        Drawf.light(e.x, e.y, v.x, v.y, b.fout(Interp.circleOut) * 2 + 1.15f, e.color, b.fout());
                                    });
                                }
                            });
                        }};
                    }}
            );
        }};
        //Tanks
        note = new DSTankUnitType("note"){{
            speed = 0.2f;
            health = 420;
            armor = 7;
            hitSize = 12;
            treadRects = new Rect[] {
                    new Rect(-22f, -24f, 11, 50)
            };
            tankMoveVolume *= 0.22f;
            tankMoveSound = Sounds.tankMoveSmall;
            weapons.add(new AdvancedLightWeapon("deepsea-note-weapon"){{
                x = 0;
                y = -1;
                shootY = 6;
                mirror = false;
                rotate = true;
                rotateSpeed = 1.35f;
                reload = 90;
                lightCone = 30;
                lightLength = 30 * tilesize;
                shootSound = DSSounds.shootSmallHeavy;
                shake = 3.25f;
                bullet = new BasicBulletType(16f, 40){{
                    height = 13;
                    width = 9;
                    sprite = "missile-large";
                    lightOpacity = 0.85f;
                    lightRadius = 9f;
                    trailInterval = 0.5f;
                    trailEffect = DSFx.dsBulletTrail;
                    shootEffect = DSFx.dsShootBig;
                    lightColor = Color.valueOf("bfe8ff");
                    frontColor = hitColor = DSPal.dsBulletFront;
                    backColor = DSPal.dsBulletBack;
                    trailColor = DSPal.dsBulletBack;
                    hitShake = 3;
                    despawnShake = 2.35f;
                    trailLength = 5;
                    trailWidth = 0.75f;
                    lifetime = 13;
                    hitEffect = despawnEffect = DSFx.dsBulletHit;
                }};
            }});
        }};
        sound = new DSTankUnitType("sound"){{
            speed = 0.18f;
            health = 1300;
            armor = 7 * tierMultipliers[1];
            hitSize = 16;
            treadRects = new Rect[] {
                    new Rect(-26f, -31f, 11, 66)
            };
            treadPullOffset = 5;
            tankMoveVolume *= 0.35f;
            tankMoveSound = Sounds.tankMove;
            healColor = Color.valueOf("7ba8db");
            abilities.add(
                    new RegenAbility(){{
                        amount = 0.1f;
                    }}
            );
            weapons.add(
                    new DSWeapon("deepsea-sound-light-weapon"){{
                        x = -30 / 4f; y = -20 / 4f;
                        rotateSpeed = 3.5f;
                        rotate = true;
                        mirror = true;
                        reload = 25;
                        shootSound = Sounds.shootLocus;
                        bullet = new RailBulletType(){{
                            length = 17 * tilesize;
                            damage = 36;
                            hitColor = DSPal.dsBulletFront;
                            hitEffect = Fx.hitBulletColor;
                            despawnEffect = none;
                            pierceDamageFactor = 0.2f;
                            endEffect = new Effect(14f, e -> {
                                color(e.color);
                                for(int sign : Mathf.signs) {
                                    Drawf.tri(e.x, e.y, e.fout() * 2, 5f + 9 * e.fin(), e.rotation + 45 * sign);
                                }
                                Drawf.tri(e.x, e.y, e.fout() * 3, 3 + 12 * e.fin(), e.rotation);
                                Drawf.tri(e.x, e.y, e.fout() * 3, 2 + 5 * e.fout(), e.rotation + 180);
                            });

                            shootEffect = new Effect(10, e ->{
                                color(e.color);
                                Drawf.tri(e.x, e.y, 1.25f+  1.25f * e.fout(Interp.circleOut), 20f * e.fout(), e.rotation);
                                color(e.color);
                                for(int sign : Mathf.signs){
                                    Drawf.tri(e.x, e.y, 0.85f +  1.25f * e.fout(), 14f * e.fout(), e.rotation + sign * 90f);
                                    Drawf.tri(e.x, e.y, 0.85f + e.fout(), 9f * e.fout(), e.rotation + sign * 140 + (e.fout() * 20 * sign));
                                }
                            });
                            smokeEffect = none;
                            lineEffect = new Effect(20, e->{
                                if(!(e.data instanceof Vec2 v)) return;
                                color(e.color);
                                stroke(e.fout() * 0.8f + 0.4f);
                                Fx.rand.setSeed(e.id);
                                for(int i = 0; i < 7; i++){
                                    Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                                    Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);

                                    e.scaled(14f, b -> {
                                        stroke(b.fout() * 1.1f);
                                        color(e.color);
                                        Lines.line(e.x, e.y, v.x, v.y);
                                        Drawf.light(e.x, e.y, v.x, v.y, b.fout(Interp.circleOut) * 2 + 1.15f, e.color, b.fout());
                                    });
                                }
                            });
                        }};
                    }},
                    new AdvancedLightWeapon("deepsea-sound-weapon"){{
                        x = 0; y = 0;
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 1.25f;
                        reload = 150;
                        lightCone = 35;
                        lightLength = 28 * tilesize;
                        recoil = 3;
                        shootSound = DSSounds.shootMediumTank;
                        shootY = 30 / 4f;
                        shake = 4;
                        bullet = new BasicBulletType(16, 130){{
                            lifetime = 28 * tilesize / 16f;
                            width = 8;
                            height = 16;
                            sprite = "missile-large";
                            shootEffect = DSFx.dsShootTank;
                            lightColor = Color.valueOf("bfe8ff");
                            frontColor = hitColor = DSPal.dsBulletFront;
                            backColor = DSPal.dsBulletBack;
                            trailColor = DSPal.dsBulletBack;
                            pierce = true;
                            pierceBuilding = true;
                            pierceDamageFactor = 0.4f;
                            trailRotation = true;
                            despawnEffect = new MultiEffect(
                                    DSFx.dsBulletHit,
                                    hitSquaresColor,
                                    circleColorSpark
                            );
                            hitEffect = new Effect(15, e->{
                                color(e.color);
                                for(int sign : Mathf.signs){
                                    Drawf.tri(e.x, e.y, 3.45f * e.fout(Interp.circleOut), 3 + 12 * e.fin(), e.rotation - 75 * sign);
                                }
                                Drawf.tri(e.x,e.y, 5 * e.fout(Interp.circleOut), 17 * e.fin(), e.rotation);
                                color(e.color, e.fin());
                                stroke(e.fout() * 0.65f);
                                Lines.circle(e.x, e.y, 9 * e.fin(Interp.circleOut));
                                randLenVectors(e.id, 8, 19 * e.fin(), e.rotation, 55, (x, y)->{
                                    Fill.circle(e.x + x, e.y + y, e.fin() * 0.75f);
                                });
                                Drawf.light(e.x, e.y, 20, e.color, e.fout(Interp.circleOut));
                            });
                            hitShake = 3;
                            despawnShake = 3;
                            trailEffect = DSFx.dsFastSparkTrail;
                            trailLength = 8;
                            trailWidth = 1.55f;
                            lightOpacity = 1.95f;
                            lightRadius = 15f;
                            trailInterval = 1f;
                        }};
                    }}
            );
        }};
        //End load
        loadFauna();
        pi312units.addAll(moment, condition, complicity, note);

        anotherTestSubmarine = new SubmarineUnitType("test-submarine"){{
            setUndEngines(5, -5, 0, true);
        }};
        icbm = new IcbmUnitType("test-icbt"){{
            strafePenalty = 0.85f;
            peakAltitude = 150;
            raisingAltitude = 75;
            missileAccelTime = 180;
            alignmentDistance = 300;
            speed = 8;
            physics = false;
            useUnitCap = false;
            lifetime = 320 * 8 / speed;
            raiseSpeed = 1.45f;
            rotateSpeed = 6;
            shrinkPower = 0.45f;
        }};
    }
    public static void loadFauna(){
        untitledFish = new FaunaUnitType("untitled-fish"){{
            speed = 1;
            health = 30;
            constructor = UnitEntity::create;
            flying = true;
        }};
        angler = new EntityUnitType("angler"){{
            constructor = UnitEntity::create;
            health = 2900;
            loopSound = DSSounds.loopAngler;
            attackSound = DSSounds.loopAnglerAttack;
            loopShakeIntensity = 2;
            hitSize = 24;
        }};

        annihilator = new UnitType("kill-everyone"){{
            constructor = UnitEntity::create;
            flying = true;
            speed = 5;
            health = Float.POSITIVE_INFINITY;
            armor = Float.POSITIVE_INFINITY;
            strafePenalty = 1;
            weapons.add(
                    new Weapon(){{
                        mirror = rotate = false;
                        x = 0;
                        y = 0;
                        reload = 1200;
                        shoot.firstShotDelay = 600;
                        parentizeEffects = true;
                        bullet = new PointBulletType(){{
                            chargeEffect = new WaveEffect(){{
                                followParent = true;
                                rotWithParent = true;
                                sizeFrom = 120;
                                sizeTo = 0;
                                strokeFrom = 0;
                                strokeTo = 5;
                                lifetime = 600;
                                colorFrom = Color.valueOf("fd82ff");
                                colorTo = Color.valueOf("7a1ba6");
                            }};
                            damage = 999999999;
                            trailEffect = none;
                            despawnShake = 20;
                            lifetime = 300;
                            shootEffect = none;
                            fragBullets = 1;
                            fragLifeMax = fragLifeMin = 1;
                            fragOnHit = true;
                            fragRandomSpread = 0;
                            despawnSound = Sounds.explosionReactor2;
                            despawnEffect = new MultiEffect(new WaveEffect(){{
                                sizeFrom = 90;
                                sizeTo = 0;
                                strokeFrom = 0;
                                strokeTo = 5;
                                lifetime = 90;
                                colorFrom = Color.valueOf("ffffff");
                                colorTo = Color.valueOf("ffffff");
                            }},
                            DSFx.smoothColorCircle(Color.valueOf("ffffff"), 70, 25, Interp.pow3Out)
                            );
                            fragBullet = new BulletType(0.000001f, 0){{
                                collides = false;
                                splashDamageRadius = 60 * tilesize;
                                lifetime = 120;
                                despawnShake = 40;
                                despawnSound = Sounds.explosionReactor2;
                                despawnEffect = new MultiEffect(
                                    new WaveEffect(){{
                                        sizeFrom = 20;
                                        sizeTo = 60 * tilesize;
                                        strokeFrom = 40;
                                        strokeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 120;
                                    }},
                                    new WaveEffect(){{
                                        sides = 3;
                                        rotate = true;
                                        rotateSpeed = 40;
                                        rotation = 60;
                                        sizeFrom = 20;
                                        sizeTo = 60 * tilesize;
                                        strokeFrom = 40;
                                        strokeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 125;
                                    }},
                                    new WaveEffect(){{
                                        sides = 3;
                                        rotate = true;
                                        rotateSpeed = 40;
                                        rotation = 120;
                                        sizeFrom = 20;
                                        sizeTo = 60 * tilesize;
                                        strokeFrom = 40;
                                        strokeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 130;
                                    }},
                                        new WaveEffect(){{
                                            sides = 3;
                                            rotate = true;
                                            rotateSpeed = 40;
                                            rotation = 30;
                                            sizeFrom = 20;
                                            sizeTo = 60 * tilesize;
                                            strokeFrom = 40;
                                            strokeTo = 0;
                                            colorFrom = Color.valueOf("fd82ff");
                                            colorTo = Color.valueOf("7a1ba6");
                                            lifetime = 65;
                                        }},
                                        new WaveEffect(){{
                                            sides = 3;
                                            rotate = true;
                                            rotateSpeed = 40;
                                            rotation = 90;
                                            sizeFrom = 20;
                                            sizeTo = 60 * tilesize;
                                            strokeFrom = 40;
                                            strokeTo = 0;
                                            colorFrom = Color.valueOf("fd82ff");
                                            colorTo = Color.valueOf("7a1ba6");
                                            lifetime = 80;
                                        }},

                                    new WaveEffect(){{
                                        sides = 3;
                                        rotate = true;
                                        rotateSpeed = 40;
                                        sizeFrom = 20;
                                        sizeTo = 60 * tilesize;
                                        strokeFrom = 40;
                                        strokeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 160;
                                    }},
                                    new ParticleEffect(){{
                                        particles = 40;
                                        length = 60 * tilesize;
                                        sizeFrom = 12;
                                        sizeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 175;
                                    }},
                                    new ParticleEffect(){{
                                        particles = 30;
                                        length = 69 * tilesize;
                                        sizeFrom = 8;
                                        sizeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 165;
                                    }},
                                    new ParticleEffect(){{
                                        particles = 25;
                                        line = true;
                                        length = 69 * tilesize;
                                        lenFrom = 10;
                                        lenTo = 0;
                                        strokeFrom = 3;
                                        strokeTo = 1;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 185;
                                    }},
                                        new ParticleEffect(){{
                                            particles = 30;
                                            length = 69 * tilesize;
                                            sizeFrom = 8;
                                            sizeTo = 0;
                                            colorFrom = Color.valueOf("fd82ff");
                                            colorTo = Color.valueOf("7a1ba6");
                                            lifetime = 165;
                                        }},
                                        new ParticleEffect(){{
                                            particles = 25;
                                            line = true;
                                            length = 69 * tilesize;
                                            lenFrom = 10;
                                            lenTo = 0;
                                            strokeFrom = 3;
                                            strokeTo = 1;
                                            colorFrom = Color.valueOf("fd82ff");
                                            colorTo = Color.valueOf("7a1ba6");
                                            lifetime = 185;
                                        }},
                                        DSFx.smoothColorCircle( Color.valueOf("fd82ff"), 600, 600, Interp.linear)

                                );
                                fragBullets = 360;
                                fragSpread = 1;
                                fragRandomSpread = 0;
                                fragLifeMax = fragLifeMin = fragVelocityMin = fragVelocityMax = 1;
                                fragBullet = new BulletType(1, 999999999){{
                                    pierce = true;
                                    pierceBuilding = true;
                                    absorbable = false;
                                    trailLength = 60;
                                    trailWidth = 3;
                                    trailColor = Color.valueOf("db98fa");
                                    lifetime = 600;
                                    splashDamage = 300000000;
                                    splashDamageRadius = 64;
                                    despawnEffect = new WaveEffect(){{
                                        sides = 3;
                                        rotate = true;
                                        sizeFrom = 20;
                                        sizeTo = 10 * tilesize;
                                        strokeFrom = 40;
                                        strokeTo = 0;
                                        colorFrom = Color.valueOf("fd82ff");
                                        colorTo = Color.valueOf("7a1ba6");
                                        lifetime = 80;
                                    }};
                                    hitEffect = none;
                                }};
                            }};
                        }};
                    }}
            );
        }};
    }
}
