package ds.draw;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Tmp;
import ds.DSSetting;
import mindustry.graphics.Drawf;
import mindustry.world.Block;

import static ds.content.blocks.PiEnv.*;
import static ds.utilities.Utilities.*;
import static mindustry.content.Blocks.*;

//Draws lights from cone
//TODO Better organisation

public class DrawDirLight {
    public static Seq<Block> exceptionsBlocks = Seq.with(empty, geothermalRift);

    public static void DrawLightBeamNonTileable(float tx, float ty, float beamRotation, float length, float cone, float rayW){
        drawLightBeam(tx, ty, beamRotation, length, cone, rayW, false);
    }

    public static void DrawBasicRay(float x1, float y1, float stroke, float length, float rD, float intensity){
        if(!Float.isFinite(length) || !Float.isFinite(stroke) || length <= 0f || stroke <= 0f) return;
        float endX = x1 + Mathf.cosDeg(rD) * length;
        float endY = y1 + Mathf.sinDeg(rD) * length;
        drawRaySegments(x1, y1, endX, endY, stroke, intensity, 10, 0f, 0.7f);
    }

    public static void DrawLightBeam(float tx, float ty, float beamRotation, float length, float cone, float rayW){
        drawLightBeam(tx, ty, beamRotation, length, cone, rayW, true);
    }

    public static void DrawRayCastRay(float x1, float y1, float stroke, float length, float rD, float intensity){
        drawRayCastRay(x1, y1, stroke, length, rD, intensity, 0f);
    }

    private static void drawLightBeam(float x, float y, float rotation, float length, float cone, float stroke, boolean tileable){
        if(!Float.isFinite(length) || !Float.isFinite(cone) || !Float.isFinite(stroke)
            || length <= 0f || cone < 0f || stroke <= 0f) return;

        float quality = Float.isFinite(DSSetting.rayAmountMultiplier)
            ? Math.max(1f, DSSetting.rayAmountMultiplier) : 1f;
        float halfCone = cone * 0.5f;
        if(halfCone == 0f){
            drawRay(x, y, stroke, length, rotation, 1f, 0f, tileable);
            return;
        }

        float minAngle = 2f * (float)Math.toDegrees(Math.atan(stroke / (2f * length))) / quality;
        int sideRays = Math.max(1, (int)Math.ceil(halfCone / minAngle));
        float angularStep = halfCone / sideRays;
        for(int i = 0; i <= sideRays; i++){
            float normalizedOffset = i / (float)sideRays;
            float angleOffset = i * angularStep;
            float intensity = 1f - 0.5f * normalizedOffset;
            if(i == 0){
                drawRay(x, y, stroke, length, rotation, intensity, angularStep, tileable);
            }else{
                drawRay(x, y, stroke, length, rotation - angleOffset, intensity, angularStep, tileable);
                drawRay(x, y, stroke, length, rotation + angleOffset, intensity, angularStep, tileable);
            }
        }
    }

    private static void drawRay(float x, float y, float stroke, float length, float rotation, float intensity, float angularStep, boolean tileable){
        if(tileable){
            drawRayCastRay(x, y, stroke, length, rotation, intensity, angularStep);
        }else{
            float endX = x + Mathf.cosDeg(rotation) * length;
            float endY = y + Mathf.sinDeg(rotation) * length;
            drawRaySegments(x, y, endX, endY, stroke, intensity, 10, angularStep, 0.7f);
        }
    }

    private static void drawRayCastRay(float x, float y, float stroke, float length, float rotation, float intensity, float angularStep){
        if(!Float.isFinite(length) || !Float.isFinite(stroke) || length <= 0f || stroke <= 0f) return;
        float endX = x + Mathf.cosDeg(rotation) * length;
        float endY = y + Mathf.sinDeg(rotation) * length;
        rayCastVec(x, y, endX, endY, Tmp.v1);

        float rayLength = Mathf.dst(x, y, Tmp.v1.x, Tmp.v1.y);
        if(rayLength <= 0f) return;
        float quality = Float.isFinite(DSSetting.rayAmountMultiplier)
            ? Math.max(1f, DSSetting.rayAmountMultiplier) : 1f;
        int segments = Math.max(1, Math.round(10f * quality * rayLength / length));
        drawRaySegments(x, y, Tmp.v1.x, Tmp.v1.y, stroke, intensity, segments, angularStep, rayLength / length);
    }

    private static void drawRaySegments(float x1, float y1, float x2, float y2, float stroke, float intensity, int segments, float angularStep, float fadeAmount){
        float rayLength = Mathf.dst(x1, y1, x2, y2);
        if(rayLength <= 0f || !Float.isFinite(stroke) || stroke <= 0f || segments <= 0) return;

        float dirX = (x2 - x1) / rayLength;
        float dirY = (y2 - y1) / rayLength;
        float segmentLength = rayLength / segments;
        float angularStepRad = angularStep * Mathf.degRad;
        for(int j = 0; j < segments; j++){
            float startDistance = segmentLength * j;
            float endDistance = segmentLength * (j + 1);
            float segmentStartX = x1 + dirX * startDistance;
            float segmentStartY = y1 + dirY * startDistance;
            float segmentEndX = x1 + dirX * endDistance;
            float segmentEndY = y1 + dirY * endDistance;
            float overlapFactor = angularStep > 0f
                ? 0.75f + 0.25f * Mathf.clamp((startDistance + endDistance) * 0.5f * angularStepRad / stroke)
                : 1f;
            float distanceFade = Mathf.clamp(1f - (j / (float)segments) * fadeAmount);
            float segmentAlpha = intensity * distanceFade * overlapFactor * 0.75f;
            Drawf.light(segmentStartX, segmentStartY, segmentEndX, segmentEndY, stroke, Color.white, segmentAlpha);
        }
    }
}
