package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.config.ContrailsConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ElytraTrails {

    private static final float MIN_HALF_WIDTH = 0.03F;
    private static final float MAX_HALF_WIDTH = 0.45F;
    private static final float START_ALPHA = 0.65F;
    private static final float FORM_LENGTH = 0.4F;
    private static final float TILE_LENGTH = 6.0F;
    private static final float CORE_TOP = 0.5F / 128.0F;
    private static final float CORE_BOTTOM = 31.5F / 128.0F;

    private static final Map<Integer, Trail> TRAILS = new HashMap<>();

    private ElytraTrails() {}

    public static void clear() {
        TRAILS.clear();
        ElytraWings.clear();
    }

    public static boolean isEmpty() {
        return TRAILS.isEmpty();
    }

    public static void tick(ClientLevel level) {
        ContrailsConfig config = ContrailsConfig.getInstance();
        long now = level.getGameTime();
        long lifetime = config.elytraTrailDuration * 20L;
        Set<Integer> present = new HashSet<>();
        for (AbstractClientPlayer player : level.players()) {
            present.add(player.getId());
            TRAILS.computeIfAbsent(player.getId(), id -> new Trail()).update(player, now, config);
        }

        TRAILS.entrySet().removeIf(entry -> {
            Trail trail = entry.getValue();
            trail.expire(now, lifetime);
            return trail.samples.isEmpty() && !present.contains(entry.getKey());
        });
    }

    public static void paint(ContrailMesh mesh, ContrailView view, ClientLevel level) {
        ContrailsConfig config = ContrailsConfig.getInstance();
        if (!config.elytraTrails) return;

        float now = level.getGameTime() - 1.0F + view.partialTick();
        float lifetime = config.elytraTrailDuration * 20.0F;
        for (Map.Entry<Integer, Trail> entry : TRAILS.entrySet()) {
            Trail trail = entry.getValue();
            Sample head = null;
            if (trail.active && level.getEntity(entry.getKey()) instanceof AbstractClientPlayer player) {
                WingPose pose = ElytraWings.pose(player, view.partialTick());
                head = new Sample(pose.wingtip(0), pose.wingtip(1), now, player.tickCount, true);
            }

            float red = view.red() * (trail.colour >> 16 & 0xFF) / 255.0F;
            float green = view.green() * (trail.colour >> 8 & 0xFF) / 255.0F;
            float blue = view.blue() * (trail.colour & 0xFF) / 255.0F;
            Paint paint = new Paint(mesh, view, now, lifetime, red, green, blue);
            for (int side = 0; side < 2; side++) {
                paintSide(paint, trail, head, side);
            }
        }
    }

    private static void paintSide(Paint paint, Trail trail, Sample head, int side) {
        List<Sample> run = new ArrayList<>();
        for (Sample sample : trail.samples) {
            if (head != null && sample.entityTick() >= head.entityTick()) break;
            if (!sample.connected() && !run.isEmpty()) {
                paintRun(paint, run, side);
                run.clear();
            }
            run.add(sample);
        }
        if (head != null) {
            run.add(head);
        }
        paintRun(paint, run, side);
    }

    private static void paintRun(Paint paint, List<Sample> run, int side) {
        if (run.size() < 2) return;

        float[] fromHead = new float[run.size()];
        for (int i = run.size() - 2; i >= 0; i--) {
            fromHead[i] = fromHead[i + 1] + (float) run.get(i).wingtip(side).distanceTo(run.get(i + 1).wingtip(side));
        }

        Vec3 camera = paint.view().camera();
        for (int i = 0; i < run.size() - 1; i++) {
            Vec3 start = run.get(i).wingtip(side);
            Vec3 end = run.get(i + 1).wingtip(side);
            Vec3 tangent = end.subtract(start);
            if (tangent.lengthSqr() < 1.0E-6) continue;

            Vec3 startSide = side(tangent, start, camera, halfWidth(run.get(i), paint));
            Vec3 endSide = side(tangent, end, camera, halfWidth(run.get(i + 1), paint));
            float startAlpha = alpha(run.get(i), fromHead[i], paint);
            float endAlpha = alpha(run.get(i + 1), fromHead[i + 1], paint);
            if (startAlpha <= 0.0F && endAlpha <= 0.0F) continue;

            float startU = fromHead[i] / TILE_LENGTH;
            float endU = fromHead[i + 1] / TILE_LENGTH;
            vertex(paint, start.subtract(startSide), startU, CORE_TOP, startAlpha);
            vertex(paint, start.add(startSide), startU, CORE_BOTTOM, startAlpha);
            vertex(paint, end.add(endSide), endU, CORE_BOTTOM, endAlpha);
            vertex(paint, end.subtract(endSide), endU, CORE_TOP, endAlpha);
        }
    }

    private static Vec3 side(Vec3 tangent, Vec3 point, Vec3 camera, float halfWidth) {
        Vec3 across = tangent.cross(point.subtract(camera));
        double length = across.length();
        return length < 1.0E-6 ? Vec3.ZERO : across.scale(halfWidth / length);
    }

    private static float age(Sample sample, Paint paint) {
        return Math.max(0.0F, Math.min(1.0F, (paint.now() - sample.tick()) / paint.lifetime()));
    }

    private static float halfWidth(Sample sample, Paint paint) {
        return MIN_HALF_WIDTH + (MAX_HALF_WIDTH - MIN_HALF_WIDTH) * age(sample, paint);
    }

    private static float alpha(Sample sample, float fromHead, Paint paint) {
        float fade = 1.0F - age(sample, paint);
        float form = Math.min(1.0F, fromHead / FORM_LENGTH);
        return START_ALPHA * fade * (float) Math.sqrt(fade) * form * paint.view().daylight();
    }

    private static void vertex(Paint paint, Vec3 point, float u, float v, float alpha) {
        Vec3 camera = paint.view().camera();
        paint.mesh().vertex((float) (point.x - camera.x), (float) (point.y - camera.y), (float) (point.z - camera.z), u, v, paint.red(), paint.green(), paint.blue(), alpha);
    }

    private record Paint(ContrailMesh mesh, ContrailView view, float now, float lifetime, float red, float green, float blue) {}

    private record Sample(Vec3 left, Vec3 right, float tick, int entityTick, boolean connected) {

        Vec3 wingtip(int side) {
            return side == 0 ? left : right;
        }
    }

    private static final class Trail {

        private final ArrayDeque<Sample> samples = new ArrayDeque<>();
        private Vec3 lastPosition;
        private boolean active;
        private int colour = WingTint.WHITE;

        void update(AbstractClientPlayer player, long now, ContrailsConfig config) {
            Vec3 position = player.position();
            double speed = lastPosition == null ? 0.0 : position.distanceTo(lastPosition) * 20.0;
            lastPosition = position;

            boolean trailing = config.elytraTrails && player.isFallFlying() && speed >= config.elytraMinSpeed;
            if (trailing) {
                WingPose pose = ElytraWings.pose(player, 1.0F);
                samples.addLast(new Sample(pose.wingtip(0), pose.wingtip(1), now, player.tickCount, active));
                colour = config.colouredElytraTrails ? ElytraWings.colour(player) : WingTint.WHITE;
            }
            active = trailing;
        }

        void expire(long now, long lifetime) {
            while (!samples.isEmpty() && now - samples.peekFirst().tick() > lifetime) {
                samples.removeFirst();
            }
        }
    }
}
