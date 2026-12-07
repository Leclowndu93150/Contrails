package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.config.ContrailsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4fc;

public record ContrailView(Vec3 camera, float partialTick, float time, float daylight, float red, float green, float blue, float visibility, float skyRadius, boolean horizonHaze) {

    private static final float SKY_RADIUS = 0.85F;
    private static final float NIGHT_LIGHT = 0.33F;
    private static final float HAZE_START = 0.026F;
    private static final float HAZE_END = 0.2F;

    public static ContrailView create(ClientLevel level, Vec3 camera, Vector4fc sunriseColor, float partialTick) {
        ContrailsConfig config = ContrailsConfig.getInstance();
        float red = 1.0F;
        float green = 1.0F;
        float blue = 1.0F;
        if (config.sunsetTint && sunriseColor != null) {
            red = Mth.lerp(sunriseColor.w(), 1.0F, sunriseColor.x());
            green = Mth.lerp(sunriseColor.w(), 1.0F, sunriseColor.y());
            blue = Mth.lerp(sunriseColor.w(), 1.0F, sunriseColor.z());
        }

        float visibility = config.hideInRain ? 1.0F - level.getRainLevel(partialTick) : 1.0F;
        Options options = Minecraft.getInstance().options;
        float far = Math.max(options.getEffectiveRenderDistance() * 64.0F, options.cloudRange().get() * 16.0F);
        long dayTime = level.getDefaultClockTime() % 24000L;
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
