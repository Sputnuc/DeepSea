package ds.content.blocks;


import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Interp;
import arc.struct.Seq;
import arc.util.Tmp;
import ds.content.DSFx;
import ds.content.DSSounds;
import ds.content.DSStatusEffects;
import ds.content.items.PiItems;
import ds.content.units.DSUnits;
import ds.type.Casing;
import ds.type.dsUnitTypes.TorpedoUnitType;
import ds.type.entities.bullets.EmptyBulletType;
import ds.world.blocks.crafting.*;
import ds.world.blocks.distribution.*;
import ds.world.blocks.missile.MissileCrafter;
import ds.world.blocks.payload.ClosedPayloadConveyor;
import ds.world.blocks.power.*;
import ds.world.blocks.production.*;
import ds.world.blocks.turret.*;
import ds.world.modules.BaseRecipe;
import ds.draw.drawers.*;
import ds.world.graphics.DSPal;
import ds.world.meta.DSEnv;
import ds.type.entities.bullets.*;
import ds.type.entities.effect.RandRadialEffect;
import ds.type.entities.weapons.DSWeapon;
import mindustry.content.Fx;
import mindustry.entities.UnitSorts;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.entities.pattern.*;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.defense.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.liquid.*;
import mindustry.world.blocks.logic.LogicBlock;
import mindustry.world.blocks.payloads.Constructor;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.storage.*;
import mindustry.world.blocks.units.*;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;


import static ds.content.DSAttributes.*;
import static ds.content.items.PiItems.*;
import static ds.content.liquids.PiLiquids.*;
import static mindustry.Vars.tilesize;
import static mindustry.content.Items.*;
import static mindustry.content.Liquids.*;
import static mindustry.type.ItemStack.*;

public class PiBlocks {
    //TODO ballistic targeting beacon
    public static Block
            //Test
            testMissileTurret,
            //Production
            hydraulicDrill, hydraulicWallDrill, gasBore, detonateDrill,
            //Power
            powerWire, powerTransmitter, powerDistributor, condensator, fuelGenerator, hydroTurbineGenerator, geothermalGenerator,
            //Effect
            lightProjector, sonarBlock, repairModule,
            //Crafting
            ammoPress, hydrogenSulfideCollector, hydrogenSulfideDiffuser, manganeseSynthesizer, decompositionChamber, steelKiln, chemicalPlant,
            //Logistic
            isolatedConveyor, isolatedRouter, isolatedJunction, isolatedSorter, isolatedInvertedSorter, isolatedOverflowGate, isolatedUnderflowGate, isolatedBridge, pipe, liquidDistributor, pipeBridge, pipeJunction,
            //Storage
            pressuredLiquidContainer, pressuredContainer, pressuredUnloader,
            //Cores
            coreInfluence, coreEnforcement, coreEminence,
            //Turrets
            cutoff, irritation, altitude, tornado, hydroid, execution, termination,
            //Defends
            aluminiumWall, aluminiumWallLarge, steelWall, steelWallLarge,
            //Payload
            componentAssembler, isolatedPayloadConveyor, missileAssembler,
            //UnitBlocks
            deepUnitFactory, deepUnitReconstructor,
            //Logic
            logicalExecutor;

    public static void load(){
        loadLogisticBlocks();
        loadProductionBlocks();
        loadPowerBlocks();
        loadCraftBlocks();
        loadEffectBlocks();
        loadTurrets();
        loadDefence();
        loadUnitBlocks();

        logicalExecutor = new LogicBlock("logicalExecutor"){{
            requirements(Category.logic, with(aluminium, 15, silver, 20, manganese, 10));
            instructionsPerTick = 1;
            consumePower(0.1f);
        }};
    }
    public static void loadTurrets(){
        testMissileTurret = new IcbmLauncherTurret("icbm-test-turret"){{
            requirements(Category.turret, with(aluminium, 75, silver, 45));
            size = 3;
            acceptTacticalBodies = true;
            reload = 600;
            missileCapacity = 4;
        }};
        cutoff = new DSHarpoonTurret("cutoff"){{
            emitDirectLight = false;
            scaledHealth = 90;
            requirements(Category.turret, with(aluminium, 75, silver, 45));
            outlineColor = DSPal.dsTurretOutline;
            size = 2;
            reload = 180;
            range = 200;
            shake = 2;
            envRequired = DSEnv.underwaterWarm;
            shootSound = DSSounds.shootHarpoon;
            consumeItem(sulfur, 3);
            shootCone = 1;
            drawer = new DrawTurret("ds-turret-"){{
                parts.add(
                        new RegionPart("-side"){{
                            mirror = true;
                            progress = PartProgress.recoil.blend(PartProgress.warmup, 0.25f);
                            moveRot = -15;
                            under = true;
                        }}
                );
            }};
            shootY = 3.75f;
            shootType = new HarpoonBulletType(22.3f, 30){{
                knockback = 2.3f;
                status = DSStatusEffects.waterLeak;
                statusDuration = 180;
                buildingDamageMultiplier = 0.3f;
                lifetime = 45;
                pierceDrag = 0.25f;
                pierceAccelFactor = 0.06f;
                smokeEffect = DSFx.dsInclinedWave;
                shootEffect = Fx.shootBig;
                layer = Layer.bullet - 3;
                drag = 0.09f;
                frontColor = Color.valueOf("d4d4d4");
                backColor = Color.valueOf("929aa8");
                wireStroke = 1.75f;
                width = 10;
                height = 25;
                returnSpeed = 3;
            }};
        }};
        irritation = new ShellItemTurret("irritation"){{
            lightCone = 45;
            scaledHealth = 90;
            requirements(Category.turret, with(aluminium, 75, silver, 45));
            outlineColor = DSPal.dsTurretOutline;
            size = 2;
            shoot = new ShootSpread(){{
                spread = 1.75f;
                shots = 9;
            }};
            ejectX = 0;
            ejectY = -8.5f;
            ejectRotation = -95;
            casingForce = 1.75f;
            casing = DSFx.baseSmallCasing;
            inaccuracy = 1;
            shootCone = 10;
            velocityRnd = 0.1f;
            shootSound = DSSounds.shootDeepSeaShotgun;
            consumePower(30/60f);
            range = 17 * tilesize;
            reload = 40;
            shake = 2.75f;
            targetAir = false;
            shootEffect = Fx.shootBig;
            smokeEffect = Fx.shootSmallSmoke;
            drawer = new DrawTurret("ds-turret-"){{
                parts.add(
                    new RegionPart("-barrel"){{
                        progress = PartProgress.recoil.curve(Interp.pow5In);
                        moveY = -4;
                        under = true;
                    }}
                );
            }};
            ammo(smallBackshotAmmo, smallClusterAmmo);
            maxAmmo = 10;
        }};
        altitude = new ShellItemTurret("altitude"){{
            requirements(Category.turret, with(aluminium, 95, silver, 75, graphite, 25));
            size = 2;
            consumePower(1);
            float r = range = 45 * tilesize;
            ammo(
                    mediumMortarHeAmmo, mediumMortarClaserAmmo
            );
            recoilTime = 40;
            drawer = new DrawTurret("ds-turret-"){{
                parts.add(new RegionPart("-barrel"){{
                    progress = PartProgress.recoil.curve(Interp.pow5In);
                    moveY = -3.25f;
                    under = true;
                }});
            }};
            /*
            casing = DSFx.casingEffect(60, 0.125f, 4, 3, 3.25f, 5.3f, 0.1f, new ParticleEffect(){{
                particles = 2;
                sizeFrom = 0;
                sizeTo = 0.7f;
                length = 4;
                lifetime = 30;
                colorInterp = Interp.pow5In;
                colorFrom = Color.valueOf("ffffff").a(0.75f);
                colorTo = Color.valueOf("ffffff").a(0);
                lightRadius = lightOpacity = 0 ;
            }}, 2, 0.75f, 6);
             */

            ejectX = 0;
            ejectY = -4.5f;
            casingForce = 3;
            casingForceRnd = 0.75f;
            ejectRotation = -90;
            casing = DSFx.casingEffect(120, 0.1f, 0, 2.5f, 4, 6, 0.15f, DSFx.baseSmallCasing.updateEffect, 1, 0.95f, 4 );
            shootSound = DSSounds.shootMortar;
            shake = 7;
            reload = 120;
            emitDirectLight = false;
            outlineColor = DSPal.dsTurretOutline;
            maxAmmo = 4;
            targetBlocks = false;
            unitSort = UnitSorts.grouped;
            inaccuracy = 5;
            lifeRnd = 0.1f;
            targetAir = false;
        }};
        execution = new AccelItemShellTurret("execution"){{
            lightCone = 45;
            requirements(Category.turret, with(aluminium, 125, silver, 35, graphite, 50, steel, 35));
            size = 3;
            outlineColor = DSPal.dsTurretOutline;
            scaledHealth = 100;
            rotateSpeed = 4.35f;
            targetInterval = 0.5f;
            newTargetInterval = 1;
            shootCone = 13;
            inaccuracy = 2.5f;
            reload = 150;
            maxAccel = 25;
            shake = 3.25f;
            speedUpPerShoot = 3.5f;
            recoil = 0.35f;
            recoilTime = 17f;
            recoils = 2;
            cooldownSpeed = 1f;
            targetGround = false;
            consumePower(1.5f);
            shootSound = DSSounds.shootDeepSeaV1;
            shootSoundVolume = 0.6f;
            range = 30 * tilesize;
            drawer = new DrawTurret("ds-turret-"){{
                for(int i = 0; i < 2; i++){
                    int f = i;
                    parts.add(
                            new RegionPart("-barrel-"+ (f + 1) ){{
                                progress = PartProgress.recoil.curve(Interp.circleIn);
                                recoilIndex = f;
                                moveY = -4;
                            }}
                    );
                }
            }};
            shoot = new ShootAlternate(){{
                barrels = 2;
                spread = 10;
            }};
            casingForce = 3;
            casingForceRnd = 0.85f;
            ejectPositions = new float[]{
                    -7.5f, -7, 115,
                    7.5f, -7, -115
            };

            /*
            ejectEffect = new MultiEffect(Fx.casing3,
                    new ParticleEffect(){{
                        baseRotation = -103;
                        length = 15;
                        sizeFrom = 1f;
                        sizeTo = 0;
                        colorFrom = Color.white;
                        colorTo = Color.valueOf("ffffff").a(0);
                        lifetime = 19;
                        cone = 15;
                    }}
            );
             */
            casing = DSFx.baseSmallCasing;
            velocityRnd = 0.19f;
            ammo(aaApAmmo, aaUfAmmo, aaSdAmmo);
        }};

        tornado = new MinigunTurret("tornado"){{
            outlineColor = DSPal.dsTurretOutline;
            requirements(Category.turret, with(aluminium, 175, silver, 95, steel, 50, molybdenum, 35));
            scaledHealth = 110;
            size = 3;
            rps = 50;
            inaccuracy = 3;
            shake = 0.85f;
            windUpSpeed = 0.15f;
            windDownSpeed = 0.065f;
            barrelDepth = 0.25f;
            minFireSpeed = 0.85f;
            barrels = 6;
            shootSound = DSSounds.shootDeepSeaV1;
            shootSoundVolume = 0.15f;
            soundPitchMin = 1.7f;
            soundPitchMax = 1.85f;
            spinLoopSound = DSSounds.loopMinigun;
            soundPitchTo = 4f;
            recoil = 0.8f;
            ammo(smallApAmmo, smallExAmmo, smallSdAmmo);
            range = smallApAmmo.bullet.speed * smallApAmmo.bullet.lifetime;
            targetInterval = 0.1f;
            newTargetInterval = 0.1f;
            casing = new Casing(35, c ->{
                Draw.color(Pal.lightOrange, Color.lightGray, Tmp.c1.set(Pal.lightishGray) , c.fin(Interp.pow2In));
                Draw.alpha(0.25f + c.fout(Interp.pow5Out) * 0.75f);
                Fill.rect(c.x, c.y, 0.85f + c.fout(Interp.pow2In), 2 + 1 * c.fout(Interp.pow2In) , c.rotation);
            }){
                {
                    drag = 0.175f;
                    angularVelocity = -5;
                    rotationRnd = 6;
                    scalingFromLife = true;
                    effectInterp = Interp.linear;
                    scalingFactor = 5;
                    updateEffectInterval = 2.2f;
                    updateEffectChance = 0.8f;
                    updateEffect = new ParticleEffect() {{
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
                }
            };
            ejectX = 18/4f;
            ejectY = -28/4f;
            ejectRotation = -90;
            consumePower(10);
        }};

        hydroid = new DSItemTurret("hydroid"){{
            lightCone = 15;
            requirements(Category.turret, with(aluminium, 95, silver, 65, manganese, 95, steel, 20));
            size = 3;
            outlineColor = DSPal.dsTurretOutline;
            scaledHealth = 110;
            rotateSpeed = 1.1f;
            shootCone = 1;
            reload = 480;
            targetUnderBlocks = false;
            shootY = -1;
            consumeLiquid(oxygen, 15/60f);
            consumePower(1);
            shootSound = Sounds.shootRetusa;
            minWarmup = 0.94f;
            predictTarget = false;
            unitSort = UnitSorts.strongest;
            shootSoundVolume = 1.45f;
            range = 400;
            shootWarmupSpeed = 0.06f;
            ammoPerShot = 15;
            maxAmmo = 45;
            drawer = new DrawTurret("ds-turret-"){{
                setAmmoParts(
                        PiItems.aluminium, Seq.with(new RegionPart("-draw-torpedo-aluminium"){{
                            progress = PartProgress.reload.curve(Interp.pow2In);
                            colorTo = new Color(1f, 1f, 1f, 0f);
                            color = Color.white;
                            mixColorTo = Pal.accent;
                            mixColor = new Color(1f, 1f, 1f, 0f);
                            outline = false;
                            under = true;
                            layerOffset = -0.01f;
                            moves.add(new PartMove(PartProgress.warmup.inv(), 0f, -2, 0f));
                        }}),
                        PiItems.steel, Seq.with(new RegionPart("-draw-torpedo-steel"){{
                            progress = PartProgress.reload.curve(Interp.pow2In);
                            colorTo = new Color(1f, 1f, 1f, 0f);
                            color = Color.white;
                            mixColorTo = Pal.accent;
                            mixColor = new Color(1f, 1f, 1f, 0f);
                            outline = false;
                            under = true;
                            layerOffset = -0.01f;
                            moves.add(new PartMove(PartProgress.warmup.inv(), 0f, -2, 0f));
                        }})
                );
            }};
            ammo(
                    steel, new EmptyBulletType(){{
                        keepVelocity = false;
                        instantDisappear = true;
                        ammoMultiplier = 2;
                        speed = 0.01f;
                        new TorpedoUnitType("hydroid-torpedo"){{
                            speed = 5;
                            rotateSpeed = 0.75f;
                            deathSound = Sounds.explosionPlasmaSmall;
                            lifetime = 110;
                            health = 60;
                            missileAccelTime = 30f;
                            maxRange = 9;
                            deathSoundVolume = 1.35f;
                            weapons.add(new DSWeapon(){{
                                shootCone = 360f;
                                mirror = false;
                                reload = 1f;
                                shootOnDeath = true;
                                shootSound = Sounds.none;
                                bullet = new ExplosionBulletType(195,5.5f * tilesize){{
                                    buildingDamageMultiplier = 0.15f;
                                    status = DSStatusEffects.waterLeak;
                                    statusDuration = 600;
                                    despawnEffect = new MultiEffect(
                                            Fx.massiveExplosion,
                                            DSFx.smoothColorCircle(Color.white, 5.5f* tilesize, 45, Interp.circleOut)
                                    );
                                    damage = 0;
                                }};
                            }});
                        }};
                    }},
                    aluminium, new EmptyBulletType(){{
                        keepVelocity = false;
                        instantDisappear = true;
                        ammoMultiplier = 1;
                        speed = 0.01f;
                        reloadMultiplier = 1.25f;
                        spawnUnit = DSUnits.icbm;
                        /*
                        spawnUnit = new TorpedoUnitType("hydroid-torpedo-aluminium"){{
                            speed = 8;
                            rotateSpeed = 1.35f;
                            deathSound = Sounds.explosionPlasmaSmall;
                            lifetime = 58;
                            health = 130;
                            missileAccelTime = 15f;
                            maxRange = 10;
                            deathSoundVolume = 1.05f;
                            weapons.add(new DSWeapon(){{
                                shootCone = 360f;
                                mirror = false;
                                reload = 1f;
                                shootOnDeath = true;
                                shootSound = Sounds.none;
                                bullet = new ExplosionBulletType(310,2.15f * tilesize){{
                                    reloadMultiplier = 1.25f;
                                    buildingDamageMultiplier = 0.15f;
                                    status = DSStatusEffects.waterLeak;
                                    statusDuration = 120;
                                    despawnEffect = new MultiEffect(
                                            Fx.massiveExplosion,
                                            DSFx.smoothColorCircle(aluminium.color, 2.15f* tilesize, 45, Interp.circleOut)
                                    );
                                    damage = 0;
                                }};
                            }});
                        }};
                        */
                    }}
            );
        }};
        termination = new DSItemTurret("termination"){{
            lightCone = 45;
            lightLength = 200;
            requirements(Category.turret, with(aluminium, 210, silver, 135, magnesium, 40, molybdenum, 130));
            size = 4;
            outlineColor = DSPal.dsTurretOutline;
            targetBlocks = false;
            shootCone = 1;
            range = 600;
            unitSort = UnitSorts.strongest;
            ammoPerShot = 10;
            maxAmmo = ammoPerShot * 3;
            shake = 7.5f;
            reload = 600;
            scaledHealth = 170;
            rotateSpeed = 1f;
            shootSound = Sounds.shootTank;
            targetAir = false;
            recoil = 1;
            shootY = 14f;
            consumePower(2.5f);
            consumeLiquid(oxygen, 0.5f);
            drawer = new DrawTurret("ds-turret-"){{
                parts.add(new RegionPart("-barrel"){{
                    progress = PartProgress.recoil.curve(Interp.pow2In).blend(PartProgress.warmup, 0.4f);
                    moveY = -4;
                    mirror = false;
                }},
                new RegionPart("-side"){{
                    progress = PartProgress.recoil.curve(Interp.pow2In).blend(PartProgress.warmup, 0.5f);
                    mirror = true;
                    under = true;
                    moveRot = -35;
                }}
                );
            }};
            ammo(
                    steel, new AdvArtilleryBulletType(){{
                        speed = 4;
                        damage = 790;
                        sprite = "shell";
                        hitSize = 8;
                        shadowIncreaseFactor = 0.25f;
                        hitEffect = new MultiEffect(DSFx.dsMassiveExplosion, DSFx.dsMassiveDeepSmoke, DSFx.dsMassiveSparkSpikes);
                        shrinkY = 0.5f;
                        trajectoryZ = 20;
                        angleFactor = 20f;
                        lifetime = 150;
                        height =  24;
                        width = 15;
                        ammoMultiplier = 1;
                        splashDamageRadius  = 70;
                        splashDamage = 370;
                        scaledSplashDamage = true;
                        despawnEffect = Fx.none;
                        backColor = hitColor = trailColor = Color.valueOf("e8aa9b");
                        frontColor = Color.valueOf("f7eeed");
                        trailRotation = true;
                        trailEffect = DSFx.dsColorSparkTrail;
                        trailInterval = 1;
                        trailLength = 30;
                        trailWidth = 2.35f;
                        trailSinScl = 2.5f;
                        trailSinMag = 0.5f;
                        hitShake = 19f;
                        shootEffect = Fx.shootTitan;
                        smokeEffect = Fx.shootSmokeTitan;
                        buildingDamageMultiplier = 0.15f;
                        hitSound = Sounds.explosionMissile;
                        hitSoundPitch *= 0.85f;
                    }}
            );
        }};
    }
    public static void loadEffectBlocks(){
        coreInfluence = new CoreBlock("core-influence"){{
            requirements(Category.effect, with(aluminium, 790, silver, 680));
            size = 3;
            isFirstTier = true;
            alwaysUnlocked = true;
            health = 2100;
            itemCapacity = 5300;
            buildCostMultiplier = 3;
            unitCapModifier = 18;
            unitType = DSUnits.moment;
            envEnabled |= Env.terrestrial | DSEnv.underwaterWarm;
            envDisabled = Env.none;
            squareSprite = false;
        }};
        pressuredContainer = new StorageBlock("pressured-container"){{
            requirements(Category.effect, with(aluminium, 120, silver, 65, steel, 65));
            size = 2;
            itemCapacity = 800;
        }};
        pressuredUnloader = new Unloader("pressured-unloader"){{
            requirements(Category.distribution, with(aluminium, 20, manganese, 15));
            size = 1;
            speed = 4.8f;
        }};
        repairModule = new MendProjector("repair-module"){{
            requirements(Category.effect, with(aluminium, 55, silver, 45, graphite, 30));
            consumePower(1);
            consumeLiquid(hydrogen, 1/60f);
            researchCostMultiplier = 0.5f;
            size = 2;
            reload = 300;
            range = 120;
            healPercent = 15;
            scaledHealth = 55;
            phaseRangeBoost = 0;
            phaseBoost = 0;
            baseColor = phaseColor = Color.valueOf("d1ffff");
        }};
        lightProjector = new LightBlock("light-projector"){{
            requirements(Category.effect, BuildVisibility.lightingOnly, with(aluminium, 25, silver, 15));
            size = 2;
            brightness = 0.575f;
            radius = 15 * tilesize;
            consumePower(0.25f);
        }};
    }
    public static void loadLogisticBlocks(){
        float spd = 0.085f;
        isolatedConveyor = new ClosedConveyor("isolated-conveyor"){{
            requirements(Category.distribution, with(aluminium, 1));
            speed = spd;
            displayedSpeed = 12.5f;
            junctionReplacement = isolatedJunction;
            bridgeReplacement = isolatedBridge;
        }};
        isolatedJunction = new Junction("isolated-junction"){{
            requirements(Category.distribution, with(aluminium, 2));
            speed = 1 / spd;
        }};
        ((ClosedConveyor) isolatedConveyor).junctionReplacement = isolatedJunction;
        isolatedBridge = new ItemBridge("isolated-bridge"){{
            requirements(Category.distribution, with(aluminium, 7, silver, 3));
            range = 5;
            hasPower = false;
            transportTime = 60/13f;
        }};
        ((ClosedConveyor) isolatedConveyor).bridgeReplacement = isolatedBridge;
        isolatedRouter = new Router("isolated-router"){{
            requirements(Category.distribution, with(aluminium, 5));
            speed =  1 / spd;
        }};
        isolatedSorter = new Sorter("isolated-sorter"){{
            requirements(Category.distribution, with(aluminium, 7, silver, 2));
        }};
        isolatedInvertedSorter = new Sorter("isolated-inverted-sorter"){{
            requirements(Category.distribution, with(aluminium, 7, silver, 2));
            invert = true;
        }};
        isolatedOverflowGate = new OverflowGate("isolated-overflow-gate"){{
            requirements(Category.distribution, with(aluminium, 6, silver, 3));
        }};
        isolatedUnderflowGate = new OverflowGate("isolated-underflow-gate"){{
            requirements(Category.distribution, with(aluminium, 6, silver, 3));
            invert = true;
        }};
        pipe = new ArmoredConduit("liquid-pipe"){{
            requirements(Category.liquid, with(silver, 2));
            liquidPressure = 1.025f;
            liquidCapacity = 20;
        }};
        pipeJunction = new LiquidJunction("pipe-junction"){{
            requirements(Category.liquid, with(silver, 5));
            liquidPressure = 1.025f;
        }};
        ((ArmoredConduit) pipe).junctionReplacement = pipeJunction;
        liquidDistributor = new LiquidRouter("liquid-distributor"){{
            requirements(Category.liquid, with(silver, 4));
            liquidPressure = 1.025f;
            liquidCapacity = 40f;
        }};
        pipeBridge = new LiquidBridge("pipe-bridge"){{
            requirements(Category.liquid, with(silver, 9));
            range = 5;
            liquidPressure = 1.025f;
            liquidCapacity = 60;
            hasPower = false;
        }};
        ((ArmoredConduit) pipe).bridgeReplacement = pipeBridge;
        pressuredLiquidContainer = new LiquidRouter("pressured-liquid-container"){{
            requirements(Category.liquid, with(aluminium, 40, silver, 50));
            liquidPressure = 1.025f;
            liquidCapacity = 1900f;
            size = 2;
        }};
    }
    public static void loadProductionBlocks(){
        hydraulicDrill = new BurstDrill("hydraulic-drill"){{
            requirements(Category.production, with(aluminium, 12));
            drillTime = 600;
            liquidBoostIntensity = 1;
            size = 2;
            tier = 4;
            shake = 1.5f;
            drillEffect = DSFx.drillImpact;
            arrows = 0;
        }};
        hydraulicWallDrill = new WallDrill("hydraulic-wall-drill"){{
            requirements(Category.production, with(aluminium, 50, silver, 24));
            drillTime = 240;
            liquidBoostIntensity = 1;
            size = 3;
            tier = 4;
            drillEffectChance = 0.01f;
            drillEffect = Fx.mineWallSmall;
        }};
        gasBore  = new BeamDrill("gas-bore"){{
            requirements(Category.production, with(aluminium, 75, silver, 65, graphite, 70, manganese, 25));
            size = 3;
            range = 3;
            drillTime = 120;
            liquidCapacity = 30;
            optionalBoostIntensity = 1;
            consumePower(2);
            consumeLiquid(oxygen, 3/60f);
            consumeLiquid(hydrogen, 6/60f);
            tier = 5;
        }};
        detonateDrill = new BurstDrill("detonate-drill"){{
            requirements(Category.production, with(aluminium, 85, silver, 55, graphite, 45, manganese, 50, steel, 70));
            size = 4;
            arrows = 1;
            itemCapacity = 70;
            glowColor = Color.valueOf("c9f3ff").a(0.75f);
            arrowColor = Color.valueOf("c9f3ff");
            drillTime = 120;
            liquidBoostIntensity = 1;
            arrowOffset = 2f;
            arrowSpacing = 5f;
            tier = 6;
            consumePower(3);
            consumeLiquid(oxygen, 0.1f);
            consumeLiquid(hydrogen, 0.2f);
            shake = 4;
            drillSoundVolume = 1.4f;
            drillEffect = new MultiEffect(
                    DSFx.drillDetonateEffectTri,
                    DSFx.drillDetonateEffectWave,
                    DSFx.smoothColorCircle(Color.valueOf("fcffeb"), 30, 40, Interp.pow2Out)
            );
        }};
    }
    public static void loadPowerBlocks(){
        powerWire = new PowerWire("power-wire"){{
            requirements(Category.power, with(aluminium, 2));
            glowColor = Color.valueOf("e0efff");
            size = 1;
        }};
        powerTransmitter = new PowerNode("power-transmitter"){{
            requirements(Category.power, with(aluminium, 30, silver, 10, manganese, 14));
            size = 2;
            laserColor1 = Color.valueOf("e0efff");
            laserColor2 = Color.valueOf("7f7dc7");
            laserScale = 0.75f;
            maxNodes = 2;
            laserRange = 25;
            underBullets = true;
            squareSprite = false;
        }};
        powerDistributor = new PowerNode("power-distributor"){{
            requirements(Category.power, with(aluminium, 18, silver, 4, manganese, 10));
            size = 1;
            laserColor1 = Color.valueOf("e0efff");
            laserColor2 = Color.valueOf("7f7dc7");
            laserScale = 0.45f;
            maxNodes = 6;
            laserRange = 10;
            underBullets = true;
            squareSprite = false;
        }};
        condensator = new Battery("condensator"){{
            requirements(Category.power, with(aluminium, 45, silver, 25, graphite, 35));
            size = 2;
            fullLightColor = Color.valueOf("ddbaff");
            consumePowerBuffered(7800f);
            baseExplosiveness = 3.5f;
        }};
        fuelGenerator = new ConsumeGenerator("fuel-generator"){{
            requirements(Category.power, with(aluminium, 65, silver, 95));
            size = 2;
            powerProduction = 0.75f;
            itemDuration = 120;
            consume(new ConsumeItemFlammable(0.45f));
            drawer = new DrawMulti(new DrawDefault(), new DrawWarmupRegion(){{
                color = Color.valueOf("bfe4ff");
            }});
        }};
        hydroTurbineGenerator = new VentGenerator("hydro-turbine-generator"){{
            requirements(Category.power, with(aluminium, 95, silver, 85, graphite, 35));
            displayEfficiencyScale = 1f / 9f;
            minEfficiency = 1.5f - 0.0001f;
            displayEfficiency = false;
            attribute = geyser;
            size = 3;
            powerProduction = 2.5f / 9f;
            outputLiquid = new LiquidStack(hydrogenSulfide, 3f/60f/9f);
            liquidCapacity = 30;
            hasLiquids = true;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrogenSulfide), new DrawBlurSpin("-rotator", 6), new DrawDefault());
        }};
        geothermalGenerator = new AdvancedThermalGenerator("geothermal-generator"){{
            requirements(Category.power, with(aluminium, 100, silver, 95, manganese, 65, steel, 50, lithium, 15));
            size = 4;
            attribute = Attribute.heat;
            powerProduction = 5/16f;
            displayEfficiencyScale = 1/16f;
            effectChance = 0.1f;
            lightRadius = 1;
            generateEffect = new RandRadialEffect(){{
                amount = 3;
                rotationSpacing = 360f / amount;
                effectSpacingRndMultiplier = 1.35f;
                lengthOffset = 42/4f;
                effect = DSFx.geotermalBubbles;
            }};
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawBetterRegion("-coil", -1){{
                        spinSprite = true;
                        rotation = 0;
                    }},
                    new DrawBetterRegion("-coil", -1){{
                        spinSprite = true;
                        rotation = 22.5f;
                    }},
                    new DrawBetterRegion("-coil", -1){{
                        spinSprite = true;
                        rotation = 45f;
                    }},
                    new DrawBetterRegion("-coil", -1){{
                        spinSprite = true;
                        rotation = 67.5f;
                    }},
                    new DrawGlowRegion("-glow"){{
                        color = Color.valueOf("ffabb5");
                        alpha = 0.35f;
                        glowScale = 0.1f;
                    }},
                    new DrawDefault()
            );
        }};
    }
    public static void loadCraftBlocks(){
        ammoPress = new MultiRecipeCrafter("ammo-press"){{
            requirements(Category.crafting, with(aluminium, 75, silver, 50));
            size = 2;
            addRecipes(
                    new BaseRecipe(ItemStack.with(sulfur, 3, aluminium, 2), ItemStack.with(smallBackshotAmmo, 1), 60, 0.25f),
                    new BaseRecipe(ItemStack.with(sulfur, 4, aluminium, 2, steel, 3), ItemStack.with(smallClusterAmmo, 1), 60, 0.25f),
                    new BaseRecipe(ItemStack.with(sulfur, 2, silver, 3), ItemStack.with(smallApAmmo, 1), 60, 0.25f),
                    new BaseRecipe(ItemStack.with(sulfur, 3, aluminium, 4, potassium, 4), ItemStack.with(smallExAmmo, 1), 60, 0.25f),
                    new BaseRecipe(ItemStack.with(sulfur, 3, steel, 5), ItemStack.with(smallSdAmmo, 1), 90, 0.25f),
                    new BaseRecipe(ItemStack.with(sulfur, 5, silver, 8, graphite, 10), ItemStack.with(mediumMortarHeAmmo, 1), 240, 0.5f),
                    new BaseRecipe(ItemStack.with(sulfur, 5, potassium, 4, aluminium, 8, silver, 10, steel, 10), ItemStack.with(mediumMortarClaserAmmo, 1), 270, 0.5f)
            );
            itemCapacity = 24;
        }};
        hydrogenSulfideCollector = new AttributeCrafter("hydrogen-sulfide-collector"){{
            requirements(Category.production, with(aluminium, 65, silver, 25, graphite, 10));
            liquidCapacity = 60;
            attribute = sulfuric;
            boostScale = 1f/9f;
            minEfficiency = 9f - 0.0001f;
            baseEfficiency = 0;
            outputLiquid = new LiquidStack(hydrogenSulfide, 0.15f);
            size = 3;
            consumePower(0.5f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrogenSulfide), new DrawBlurSpin("-rotator", 12), new DrawDefault());
        }};
        hydrogenSulfideDiffuser = new GenericCrafter("hydrogen-sulfide-diffuser"){{
            requirements(Category.crafting, with(aluminium, 85, silver, 55, graphite, 20));
            liquidCapacity = 60;
            size = 3;
            consumeLiquid(hydrogenSulfide, 12/60f);
            consumePower(1);
            craftTime = 15;
            outputItem = new ItemStack(sulfur, 1);
            outputLiquid = new LiquidStack(hydrogen, 9/60f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrogenSulfide), new DrawLiquidTile(hydrogen),new DrawDefault());
            ignoreLiquidFullness = true;
        }};
        manganeseSynthesizer = new GenericCrafter("manganese-synthesizer"){{
            requirements(Category.crafting, with(aluminium, 125, silver, 95, graphite, 30));
            size = 4;
            consumePower(2);
            consumeLiquid(hydrogen, 9/60f);
            consumeItems(with(manganeseHydroxide, 5, aluminium, 2));
            craftTime = 120;
            outputItem = new ItemStack(manganese, 4);
            drawer = new DrawMulti(
                    new DrawRegion("-bottom2"),
                    new DrawLiquidTile(hydrogen),
                    new DrawRegion("-bottom1"),
                    new DrawArcSmelt(){{
                        flameRad = 5;
                        flameColor= Color.valueOf("f5a4de");
                        midColor = Color.valueOf("db6999");
                        circleStroke = 0;
                        particles = 20;
                        particleRad = 8;
                    }},
                    new DrawDefault()
            );
        }};
        decompositionChamber = new AttributeCrafter("decomposition-chamber"){{
            requirements(Category.crafting, with(aluminium, 95, silver, 75, manganese, 85));
            size = 4;
            craftTime = 60;
            attribute = Attribute.heat;
            baseEfficiency = 0.25f;
            boostScale = 1f/16f;
            minEfficiency = 4f;
            rotate = true;
            invertFlip = true;
            group = BlockGroup.liquids;
            liquidCapacity = 90f;
            consumePower(2f);
            outputLiquids = LiquidStack.with(hydrogen, 18/60f, oxygen, 9/60f);
            drawer = new DrawMulti(
                    new DrawRegion("-bottom-1"),
                    new DrawLiquidTile(hydrogen),
                    new DrawRegion("-bottom-2"),
                    new DrawLiquidTile(oxygen, 10),
                    new DrawBubbles(Color.valueOf("ffffff")){{
                        sides = 10;
                        recurrence = 3f;
                        spread = 6;
                        radius = 1.5f;
                        amount = 20;
                    }},
                    new DrawRegion(),
                    new DrawGlowRegion("-glow"){{
                        alpha = 0.6f;
                        color = Color.valueOf("cce4ff");
                        glowIntensity = 0.2f;
                        glowScale = 4f;
                    }},
                    new DrawLiquidOutputs()
            );
            ambientSound = Sounds.loopElectricHum;
            ambientSoundVolume = 0.12f;
            regionRotated1 = 3;
            liquidOutputDirections = new int[]{1, 3};
            envRequired = DSEnv.underwaterWarm;
        }};
        steelKiln = new GenericCrafter("steel-kiln"){{
            requirements(Category.crafting, with(aluminium, 125, silver, 75, graphite, 85, manganese, 35));
            size = 4;
            liquidCapacity = 50;
            consumePower(2);
            consumeItems(ItemStack.with(ironstone, 2, graphite, 1));
            consumeLiquid(oxygen, 0.1f);
            outputItem = new ItemStack(steel, 1);
            craftTime = 60;
            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.19f;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(oxygen),
                    new DrawArcSmelt(){{
                        flameRad = 2;
                        particleRad = 5;
                        midColor = Color.valueOf("fffce5");
                        flameColor = Color.valueOf("f2daaa");
                        flameRadiusMag = 2f;
                        flameRadiusScl = 2.6f;
                    }},
                    new DrawDefault()
            );
        }};
        chemicalPlant = new MultiRecipeCrafter("chemical-plant"){{
            requirements(Category.crafting, with(aluminium, 175, silver, 125, manganese, 85, steel, 120));
            recipesUniqueDrawers = true;
            alwaysUnlocked = true;
            size = 5;
            buildVisibility = BuildVisibility.sandboxOnly;
            itemCapacity = 50;
            liquidCapacity = 220;
            addRecipes(
                    new BaseRecipe(){{
                        liquidInput = LiquidStack.with(hydrogenSulfide, 0.2, hydrogen, 0.1, oxygen, 0.25);
                        liquidOutput = LiquidStack.with(sulfuricAcid, 0.25);
                        craftTime = 60;
                        uniqueDrawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(sulfuricAcid), new DrawDefault(), new DrawRegion("-sulfur"), new DrawGlowRegion("-glow"){{
                            color = Color.valueOf("bae6ff");
                        }});
                        powerUse = 1;
                    }},
                    new BaseRecipe(){{
                        itemInput = ItemStack.with(aluminium, 10, potassium, 5);
                        liquidInput = LiquidStack.with(hydrogen, 0.25);
                        itemOutput = ItemStack.with(sapphire, 2);
                        craftTime = 300;
                    }}
            );
            drawer = new DrawMulti(new DrawRegion("-bottom"),new DrawDefault(), new DrawGlowRegion("-glow"){{
                color = Color.valueOf("bae6ff");
            }});
        }};
    }
    public static void loadUnitBlocks(){

        componentAssembler = new Constructor("component-assembler"){{
            requirements(Category.units, with(aluminium, 60, silver, 50, manganese, 30));
            size = 2;
            hideDetails = false;
            ambientSound = Sounds.loopMachine;
            consumeLiquid(hydrogen, 0.1f);
            consumePower(0.75f);
            filter = Seq.with(steelWall, steelWallLarge);
        }};

        isolatedPayloadConveyor = new ClosedPayloadConveyor("isolated-payload-conveyor"){{
            requirements(Category.units, with(aluminium, 20, graphite, 10));
            solid = true;
            size = 2;
            moveTime = 30;
        }};

        missileAssembler = new MissileCrafter("base-missile-crafter"){{
            requirements(Category.units, with());
            size = 3;
        }};

        deepUnitFactory = new UnitFactory("deep-unit-factory"){{
            requirements(Category.units, with(aluminium, 95, silver, 75, manganese, 55));
            size = 3;
            consumePower(2.5f);
            plans = Seq.with(
                    new UnitPlan(DSUnits.condition, 60f * 25, with(aluminium, 20, silver, 15)),
                    new UnitPlan(DSUnits.note, 60f * 40, with(aluminium, 55, silver, 40, graphite, 45)),
                    new UnitPlan(DSUnits.complicity, 60f * 25, with(silver, 25, manganese, 20))
            );
        }};
        deepUnitReconstructor = new Reconstructor("deep-unit-reconstructor"){{
            requirements(Category.units, with(aluminium, 125, silver, 95, manganese, 75, steel, 55));
            size = 3;
            consumePower(3);
            consumeLiquid(hydrogen, 0.25f);
            consumeItems(with(aluminium, 45, graphite, 55, steel, 30));
            upgrades.addAll(
                    new UnitType[]{DSUnits.condition, DSUnits.oversight},
                    new UnitType[]{DSUnits.complicity, DSUnits.consequences},
                    new UnitType[]{DSUnits.note, DSUnits.sound}
            );
            constructTime = 20 * 60f;
        }};
    }
    public static void loadDefence(){
        float dsWallHealthMultiplier = 150;
        aluminiumWall = new Wall("aluminium-wall"){{
            size = 1;
            health = 300;
            requirements(Category.defense, with(aluminium, 6 * this.size * this.size));
        }};
        aluminiumWallLarge = new Wall("aluminium-wall-large"){{
            researchCostMultiplier = 0.5f;
            size = 2;
            health = 1200;
            requirements(Category.defense, with(aluminium, 6 * this.size * this.size));
        }};
        steelWall = new Wall("steel-wall"){{
            researchCostMultiplier = 0.65f;
            size = 1;
            health = 500;
            armor = 2;
            requirements(Category.defense, with(steel, 8 * this.size * this.size));
        }};
        steelWallLarge = new Wall("steel-wall-large"){{
            researchCostMultiplier = 0.65f;
            size = 2;
            health = 2000;
            armor = 2;
            requirements(Category.defense, with(steel, 8 * this.size * this.size));
        }};
    }
}
