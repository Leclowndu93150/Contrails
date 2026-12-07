package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.config.ContrailsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class Contrail {

    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ContrailsMod.MOD_ID, "textures/contrail.png");

    private static final double SPAWN_RADIUS = 80000.0;
    private static final double PASS_SPREAD = 0.6;
    private static final double SEA_LEVEL = 63.0;
    private static final double TICKS_PER_SECOND = 20.0;
    private static final double JOIN_ROUTE_FRACTION = 0.85;
    private static final float FADE_IN_TICKS = 100.0F;

    private final double directionX;
    private final double directionZ;
    private final double altitude;
    private final double speed;
    private final float phase;
    private final int engineCount;
    private double x;
    private double z;
    private double prevX;
    private double prevZ;
    private double length;
    private double prevLength;
    private float alpha;
    private float prevAlpha;
    private double travelled;
    private double prevTravelled;
    private int age;

    public Contrail() {
        ContrailsConfig config = ContrailsConfig.getInstance();
        Random rand = new Random();
        LocalPlayer player = Minecraft.getInstance().player;
        double playerX = player == null ? 0.0 : player.getX();
        double playerZ = player == null ? 0.0 : player.getZ();

        double angle = rand.nextDouble() * 2.0 * Math.PI;
        double entryX = playerX + SPAWN_RADIUS * Math.cos(angle);
        double entryZ = playerZ + SPAWN_RADIUS * Math.sin(angle);

        double passAngle = rand.nextDouble() * 2.0 * Math.PI;
        double passDistance = Math.sqrt(rand.nextDouble()) * SPAWN_RADIUS * PASS_SPREAD;
        double awayX = entryX - (playerX + passDistance * Math.cos(passAngle));
        double awayZ = entryZ - (playerZ + passDistance * Math.sin(passAngle));
        double awayLength = Math.sqrt(awayX * awayX + awayZ * awayZ);
        this.directionX = awayX / awayLength;
        this.directionZ = awayZ / awayLength;

        this.altitude = config.altitude + (rand.nextDouble() * 2.0 - 1.0) * config.altitudeVariation;
        this.speed = Math.max(50.0, config.cruiseSpeed + (rand.nextDouble() * 2.0 - 1.0) * config.speedVariation);
        this.phase = rand.nextFloat() * (float) (Math.PI * 2.0);
        int fewestEngines = Math.min(config.minEngineCount, config.maxEngineCount);
        int mostEngines = Math.max(config.minEngineCount, config.maxEngineCount);
        this.engineCount = fewestEngines + rand.nextInt(mostEngines - fewestEngines + 1);

        double chord = 2.0 * ((entryX - playerX) * directionX + (entryZ - playerZ) * directionZ);
        double flown = rand.nextDouble() * chord * JOIN_ROUTE_FRACTION;
        this.x = entryX - directionX * flown;
        this.z = entryZ - directionZ * flown;
        this.prevX = x;
        this.prevZ = z;
        this.travelled = flown;
        this.prevTravelled = flown;
        this.length = Math.min(config.contrailLength * 1000.0, flown);
        this.prevLength = length;
    }

    public void tick(ClientLevel world) {
        ContrailsConfig config = ContrailsConfig.getInstance();
        double maxLength = config.contrailLength * 1000.0;
        if (getHorizontalDistanceFromPlayer() > maxLength + SPAWN_RADIUS) {
            ContrailsMod.CONTRAILS.remove(this);
            return;
        }

        long time = world.getDayTime() % 24000L;
        boolean isNight = time >= 13000L && time <= 23000L;
        double step = speed / TICKS_PER_SECOND;
        age++;
        prevX = x;
        prevZ = z;
        x -= directionX * step;
        z -= directionZ * step;
        prevTravelled = travelled;
        travelled += step;
        prevLength = length;
        if (isNight) {
            length = Math.max(1.0, length - step * 2.0);
        } else {
            length = Math.min(maxLength, length + step);
        }

        prevAlpha = alpha;
        alpha = isNight ? 0.25F : (1.0F - 1.0F / (float) length) * 0.75F;
    }

    public void paint(ContrailMesh mesh, ContrailView view) {
        float partialTick = view.partialTick();
        Vec3 camera = view.camera();
        new ContrailPainter(
                mesh,
                view,
                (float) (Mth.lerp(partialTick, prevX, x) - camera.x),
                (float) (SEA_LEVEL + altitude - camera.y),
                (float) (Mth.lerp(partialTick, prevZ, z) - camera.z),
                (float) directionX,
                (float) directionZ,
                (float) Mth.lerp(partialTick, prevLength, length),
                ContrailsConfig.getInstance().contrailLength * 1000.0F,
                Mth.lerp(partialTick, prevAlpha, alpha),
                Math.min(1.0F, (age + partialTick) / FADE_IN_TICKS),
                phase,
                (float) Mth.lerp(partialTick, prevTravelled, travelled),
                engineCount
        ).paint();
    }

    private double getHorizontalDistanceFromPlayer() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return 0.0;
        }

        double dx = x - player.getX();
        double dz = z - player.getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }
}
