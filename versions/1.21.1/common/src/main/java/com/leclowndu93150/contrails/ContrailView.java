package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.config.ContrailsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record ContrailView(Vec3 camera, float partialTick, float time, float daylight, float red, float green, float blue, float visibility, float skyRadius, boolean horizonHaze) {

    private static final float SKY_RADIUS = 0.85F;
    private static final float NIGHT_LIGHT = 0.33F;
    private static final float HAZE_START = 0.026F;
    private static final float HAZE_END = 0.2F;

    public static ContrailView create(ClientLevel level, Vec3 camera, float partialTick) {
        ContrailsConfig config = ContrailsConfig.getInstance();
        float[] sunrise = config.sunsetTint ? level.effects().getSunriseColor(level.getTimeOfDay(partialTick), partialTick) : null;
        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (sunrise != null) {
            red = Mth.lerp(sunrise[3], 1.0F, sunrise[0]);
            green = Mth.lerp(sunrise[3], 1.0F, sunrise[1]);
            blue = Mth.lerp(sunrise[3], 1.0F, sunrise[2]);
        }

        float visibility = config.hideInRain ? 1.0F - level.getRainLevel(partialTick) : 1.0F;
        float far = Minecraft.getInstance().gameRenderer.getDepthFar();
        long dayTime = level.getDayTime() % 24000L;
        float daylight = dayTime >= 13000L && dayTime <= 23000L ? NIGHT_LIGHT : 1.0F;
        return new ContrailView(camera, partialTick, (level.getGameTime() + partialTick) / 20.0F, daylight, red, green, blue, visibility, far * SKY_RADIUS, config.horizonHaze);
    }

    public float haze(float elevation) {
        if (elevation <= 0.0F) return 0.0F;
        if (!horizonHaze) return 1.0F;
        float t = Mth.clamp((elevation - HAZE_START) / (HAZE_END - HAZE_START), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }
}
