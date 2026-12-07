package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.config.ContrailsConfig;

final class ContrailPainter {

    private static final float AIRCRAFT_UNITS = 8.0F;
    private static final float SEGMENT_GROWTH = 0.03F;
    private static final float DRIFT_WAVELENGTH = 2400.0F;
    private static final float DRIFT_AMOUNT = 1.0F;
    private static final float TRAIL_OPACITY = 0.8F;
    private static final float GAP_LENGTH = 1.5F;
    private static final float BLOOM_LENGTH = 10.0F;
    private static final float CORE_TILE = 24.0F;
    private static final float BILLOW_TILE = 100.0F;
    private static final float WISP_TILE = 320.0F;
    private static final float MIN_TRAIL_ANGLE = 0.0006F;
    private static final float MIN_LIGHT_ANGLE = 0.0009F;
    private static final float ATLAS_TEXELS = 128.0F;
    private static final float REGION_TEXELS = 32.0F;
    private static final int CORE_REGION = 0;
    private static final int BILLOW_REGION = 1;
    private static final int WISP_REGION = 2;
    private static final int SOLID_REGION = 3;

    private static final float[][] ENGINE_LAYOUTS = {
            {0.0F},
            {-1.6F, 1.6F},
            {-1.6F, 0.0F, 1.6F},
            {-2.7F, -1.4F, 1.4F, 2.7F}
    };

    private static final float FUSELAGE_BELLY = 0.88F;
    private static final float FUSELAGE_FLANK = 0.8F;
    private static final float FUSELAGE_SIDE = 0.71F;
    private static final float WING = 0.79F;
    private static final float FLAP = 0.69F;
    private static final float STABILIZER = 0.76F;
    private static final float FIN = 0.82F;
    private static final float NACELLE = 0.62F;
    private static final float NACELLE_SIDE = 0.52F;
    private static final float INTAKE = 0.26F;
    private static final float EXHAUST = 0.42F;

    private static final float NOSE = -5.2F;
    private static final float TAIL = 2.8F;
    private static final float BODY_HALF_WIDTH = 0.4F;
    private static final float WING_ROOT_LEADING = -1.6F;
    private static final float WING_ROOT_TRAILING = 0.2F;
    private static final float WING_SWEEP = 0.475F;
    private static final float WING_TIP_CHORD = 0.5F;
    private static final float FLAP_DEPTH = 0.25F;
    private static final float NACELLE_LEAD = 0.7F;
    private static final float NACELLE_LENGTH = 1.5F;
    private static final float NACELLE_HALF_WIDTH = 0.26F;
    private static final float NAVIGATION_LIGHT = 0.12F;
    private static final float FLASH_LIGHT = 0.18F;

    private final ContrailMesh mesh;
    private final ContrailView view;
    private final ContrailsConfig config;
    private final float originX;
    private final float originY;
    private final float originZ;
    private final float forwardX;
    private final float forwardZ;
    private final float length;
    private final float alpha;
    private final float fadeIn;
    private final float maxLength;
    private final float phase;
    private final float travelled;
    private final float unit;
    private final float width;
    private final float spread;
    private final float[] engines;

    ContrailPainter(ContrailMesh mesh, ContrailView view, float originX, float originY, float originZ, float forwardX, float forwardZ, float length, float maxLength, float alpha, float fadeIn, float phase, float travelled, int engineCount) {
        this.mesh = mesh;
        this.view = view;
        this.config = ContrailsConfig.getInstance();
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.forwardX = forwardX;
        this.forwardZ = forwardZ;
        this.length = length;
        this.alpha = alpha;
        this.fadeIn = fadeIn;
        this.maxLength = maxLength;
        this.phase = phase;
        this.travelled = travelled;
        this.unit = config.aircraftSize * config.visualScale / 100.0F / AIRCRAFT_UNITS;
        this.width = config.trailWidth / 100.0F;
        this.spread = config.tailSpread - 1.0F;
        this.engines = ENGINE_LAYOUTS[Math.max(1, Math.min(ENGINE_LAYOUTS.length, engineCount)) - 1];
    }

    void paint() {
        float start = 0.0F;
        while (start < length) {
            float end = start + Math.max(unit, start * SEGMENT_GROWTH);
            if (config.realisticSmoke) {
                paintSmoke(start, end);
            } else {
                paintFlat(start, end);
            }
            start = end;
        }

        if (config.showAircraft) {
            paintAircraft();
        }
    }

    private void paintSmoke(float start, float end) {
        for (int engine = 0; engine < engines.length; engine++) {
            float engineOffset = engines[engine] * unit;
            strip(coreEdge(start, engineOffset), coreEdge(end, engineOffset), CORE_REGION, CORE_TILE, phase + engine * 0.37F);
        }

        strip(bandEdge(start, billowWeight(start)), bandEdge(end, billowWeight(end)), BILLOW_REGION, BILLOW_TILE, phase * 0.7F);
        strip(bandEdge(start, wispWeight(start)), bandEdge(end, wispWeight(end)), WISP_REGION, WISP_TILE, phase * 0.3F);
    }

    private void paintFlat(float start, float end) {
        for (float engine : engines) {
            float engineOffset = engine * unit;
            strip(flatEdge(start, engineOffset), flatEdge(end, engineOffset), SOLID_REGION, CORE_TILE, 0.0F);
        }
    }

    private Edge coreEdge(float along, float engineOffset) {
        float bloom = Math.min(1.0F, along / (unit * BLOOM_LENGTH));
        float center = engineOffset * (1.0F - merge(along)) + drift(along);
        float halfWidth = Math.max(unit * width * (0.12F + 0.73F * bloom), angularFloor(along, center, MIN_TRAIL_ANGLE));
        float weight = 1.0F - smoothstep(0.05F, 0.2F, progress(along));
        return new Edge(along, center, halfWidth, smokeAlpha(along) * weight);
    }

    private Edge bandEdge(float along, float weight) {
        float bloom = Math.min(1.0F, along / (unit * BLOOM_LENGTH * 3.0F));
        float engineSpan = engineSpan() * (1.0F - merge(along));
        float halfWidth = unit * width * (0.4F + 0.6F * bloom) * (1.0F + spread * 2.0F * progress(along)) + engineSpan;
        return new Edge(along, drift(along), halfWidth, smokeAlpha(along) * weight);
    }

    private Edge flatEdge(float along, float engineOffset) {
        float center = engineOffset + drift(along);
        float halfWidth = Math.max(unit * width * 0.5F * (1.0F + spread * progress(along)), angularFloor(along, center, MIN_TRAIL_ANGLE));
        return new Edge(along, center, halfWidth, Math.max(0.0F, alpha * fadeIn * TRAIL_OPACITY * (1.0F - along / length)));
    }

    private void strip(Edge start, Edge end, int region, float tile, float offset) {
        if (start.alpha() <= 0.0F && end.alpha() <= 0.0F) return;

        float tileLength = tile * unit * width;
        float startU = (start.along() - travelled) / tileLength + offset;
        float endU = (end.along() - travelled) / tileLength + offset;
        float top = (region * REGION_TEXELS + 0.5F) / ATLAS_TEXELS;
        float bottom = (region * REGION_TEXELS + REGION_TEXELS - 0.5F) / ATLAS_TEXELS;
        trailVertex(start.along(), start.center() - start.halfWidth(), startU, top, start.alpha());
        trailVertex(start.along(), start.center() + start.halfWidth(), startU, bottom, start.alpha());
        trailVertex(end.along(), end.center() + end.halfWidth(), endU, bottom, end.alpha());
        trailVertex(end.along(), end.center() - end.halfWidth(), endU, top, end.alpha());
    }

    private void paintAircraft() {
        float opacity = fadeIn;
        float span = Math.max(4.0F, engineSpan() / unit + 1.4F);

        paintFin(opacity);
        for (float side = -1.0F; side <= 1.0F; side += 2.0F) {
            paintWing(side, span, opacity);
            paintStabilizer(side, opacity);
        }
        paintFuselage(opacity);
        for (float engine : engines) {
            paintNacelle(engine, opacity);
        }
        paintLights(span);
    }

    private void paintFuselage(float opacity) {
        float belly = BODY_HALF_WIDTH * 0.25F;
        float flank = BODY_HALF_WIDTH * 0.62F;
        float front = NOSE + 0.6F;
        part(FUSELAGE_SIDE, opacity, NOSE, 0.0F, NOSE + 0.25F, -0.25F, NOSE + 0.25F, 0.25F, NOSE, 0.0F);
        part(FUSELAGE_SIDE, opacity, NOSE + 0.25F, -0.25F, front, -BODY_HALF_WIDTH, front, BODY_HALF_WIDTH, NOSE + 0.25F, 0.25F);
        part(FUSELAGE_FLANK, opacity, NOSE + 0.25F, -0.12F, front, -flank, front, flank, NOSE + 0.25F, 0.12F);
        for (float side = -1.0F; side <= 1.0F; side += 2.0F) {
            part(FUSELAGE_SIDE, opacity, front, side * flank, 2.0F, side * flank, 2.0F, side * BODY_HALF_WIDTH, front, side * BODY_HALF_WIDTH);
            part(FUSELAGE_FLANK, opacity, front, side * belly, 2.0F, side * belly, 2.0F, side * flank, front, side * flank);
        }
        part(FUSELAGE_BELLY, opacity, front, -belly, 2.0F, -belly, 2.0F, belly, front, belly);
        part(FUSELAGE_SIDE, opacity, 2.0F, -BODY_HALF_WIDTH, TAIL, -0.12F, TAIL, 0.12F, 2.0F, BODY_HALF_WIDTH);
        part(FUSELAGE_FLANK, opacity, 2.0F, -flank, TAIL, -0.06F, TAIL, 0.06F, 2.0F, flank);
    }

    private void paintWing(float side, float span, float opacity) {
        float tipLeading = WING_ROOT_LEADING + WING_SWEEP * span;
        float tipTrailing = tipLeading + WING_TIP_CHORD;
        float tip = side * span;
        float root = side * BODY_HALF_WIDTH;
        part(WING, opacity, WING_ROOT_LEADING, root, tipLeading, tip, tipTrailing - FLAP_DEPTH * 0.5F, tip, WING_ROOT_TRAILING - FLAP_DEPTH, root);
        part(FLAP, opacity, WING_ROOT_TRAILING - FLAP_DEPTH, root, tipTrailing - FLAP_DEPTH * 0.5F, tip, tipTrailing, tip, WING_ROOT_TRAILING, root);
    }

    private void paintStabilizer(float side, float opacity) {
        part(STABILIZER, opacity, 1.7F, side * 0.2F, 2.45F, side * 1.6F, 2.85F, side * 1.6F, 2.6F, side * 0.2F);
    }

    private void paintFin(float opacity) {
        partRaised(FIN, opacity, 1.5F, 0.4F, 2.4F, 1.9F, 2.9F, 1.9F, 2.7F, 0.4F);
    }

    private void paintNacelle(float slot, float opacity) {
        float front;
        if (slot == 0.0F) {
            front = TAIL - NACELLE_LENGTH + 0.1F;
        } else {
            front = WING_ROOT_LEADING + WING_SWEEP * Math.abs(slot) - NACELLE_LEAD;
        }

        float back = front + NACELLE_LENGTH;
        float half = NACELLE_HALF_WIDTH;
        float core = half * 0.45F;
        part(NACELLE_SIDE, opacity, front, slot - half, back, slot - half * 0.8F, back, slot + half * 0.8F, front, slot + half);
        part(NACELLE, opacity, front, slot - core, back, slot - core, back, slot + core, front, slot + core);
        part(INTAKE, opacity, front, slot - half, front + 0.14F, slot - half, front + 0.14F, slot + half, front, slot + half);
        part(EXHAUST, opacity, back - 0.18F, slot - half * 0.8F, back, slot - half * 0.5F, back, slot + half * 0.5F, back - 0.18F, slot + half * 0.8F);
    }

    private void paintLights(float span) {
        float time = view.time() + phase;
        float tipAlong = WING_ROOT_LEADING + WING_SWEEP * span + 0.15F;
        light(tipAlong, span, NAVIGATION_LIGHT, 1.0F, 0.12F, 0.1F);
        light(tipAlong, -span, NAVIGATION_LIGHT, 0.15F, 1.0F, 0.35F);
        light(TAIL, 0.0F, NAVIGATION_LIGHT, 1.0F, 1.0F, 1.0F);

        if ((time * 1.1F) % 1.0F < 0.12F) {
            light(-1.0F, 0.0F, FLASH_LIGHT, 1.0F, 0.1F, 0.05F);
        }

        float strobe = (time * 0.9F + 0.5F) % 1.0F;
        if (strobe < 0.05F || (strobe > 0.14F && strobe < 0.19F)) {
            light(tipAlong + 0.3F, span, FLASH_LIGHT, 1.0F, 1.0F, 1.0F);
            light(tipAlong + 0.3F, -span, FLASH_LIGHT, 1.0F, 1.0F, 1.0F);
        }
    }

    private void part(float shade, float opacity, float along0, float across0, float along1, float across1, float along2, float across2, float along3, float across3) {
        aircraftVertex(along0, across0, 0.0F, shade, opacity);
        aircraftVertex(along1, across1, 0.0F, shade, opacity);
        aircraftVertex(along2, across2, 0.0F, shade, opacity);
        aircraftVertex(along3, across3, 0.0F, shade, opacity);
    }

    private void partRaised(float shade, float opacity, float along0, float rise0, float along1, float rise1, float along2, float rise2, float along3, float rise3) {
        aircraftVertex(along0, 0.0F, rise0, shade, opacity);
        aircraftVertex(along1, 0.0F, rise1, shade, opacity);
        aircraftVertex(along2, 0.0F, rise2, shade, opacity);
        aircraftVertex(along3, 0.0F, rise3, shade, opacity);
    }

    private void light(float along, float across, float size, float red, float green, float blue) {
        float centerAlong = along * unit;
        float centerAcross = across * unit;
        float half = Math.max(size * unit, angularFloor(centerAlong, centerAcross, MIN_LIGHT_ANGLE));
        float solid = solidV();
        emit(centerAlong - half, centerAcross - half, 0.0F, 0.5F, solid, red, green, blue, 1.0F);
        emit(centerAlong - half, centerAcross + half, 0.0F, 0.5F, solid, red, green, blue, 1.0F);
        emit(centerAlong + half, centerAcross + half, 0.0F, 0.5F, solid, red, green, blue, 1.0F);
        emit(centerAlong + half, centerAcross - half, 0.0F, 0.5F, solid, red, green, blue, 1.0F);
    }

    private float engineSpan() {
        float span = 0.0F;
        for (float engine : engines) {
            span = Math.max(span, Math.abs(engine));
        }
        return span * unit;
    }

    private float angularFloor(float along, float across, float angle) {
        float x = originX + forwardX * along - forwardZ * across;
        float z = originZ + forwardZ * along + forwardX * across;
        return (float) Math.sqrt(x * x + originY * originY + z * z) * angle;
    }

    private float progress(float along) {
        return Math.min(1.0F, along / maxLength);
    }

    private float merge(float along) {
        return smoothstep(0.03F, 0.16F, progress(along));
    }

    private float billowWeight(float along) {
        float progress = progress(along);
        return smoothstep(0.02F, 0.1F, progress) * (1.0F - smoothstep(0.35F, 0.7F, progress));
    }

    private float wispWeight(float along) {
        return smoothstep(0.3F, 0.65F, progress(along));
    }

    private float smokeAlpha(float along) {
        float endFade = 1.0F - smoothstep(length * 0.55F, length, along);
        return alpha * fadeIn * TRAIL_OPACITY * endFade * smoothstep(0.0F, unit * GAP_LENGTH, along);
    }

    private float drift(float along) {
        float wave = (along - travelled) / (unit * DRIFT_WAVELENGTH) * (float) (Math.PI * 2.0) + phase;
        return (float) Math.sin(wave) * spread * unit * width * DRIFT_AMOUNT * progress(along);
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float t = Math.max(0.0F, Math.min(1.0F, (value - edge0) / (edge1 - edge0)));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float solidV() {
        return (SOLID_REGION * REGION_TEXELS + REGION_TEXELS * 0.5F) / ATLAS_TEXELS;
    }

    private void trailVertex(float along, float across, float u, float v, float vertexAlpha) {
        emit(along, across, 0.0F, u, v, view.red(), view.green(), view.blue(), vertexAlpha);
    }

    private void aircraftVertex(float along, float across, float rise, float shade, float opacity) {
        float lit = shade * view.daylight();
        emit(along * unit, across * unit, rise * unit, 0.5F, solidV(), view.red() * lit, view.green() * lit, view.blue() * lit, opacity);
    }

    private void emit(float along, float across, float rise, float u, float v, float red, float green, float blue, float vertexAlpha) {
        float x = originX + forwardX * along - forwardZ * across;
        float y = originY + rise;
        float z = originZ + forwardZ * along + forwardX * across;
        float distance = (float) Math.sqrt(x * x + y * y + z * z);
        float scale = view.skyRadius() / distance;
        mesh.vertex(x * scale, y * scale, z * scale, u, v, red, green, blue, vertexAlpha * view.visibility() * view.haze(y / distance));
    }

    private record Edge(float along, float center, float halfWidth, float alpha) {}
}
