package com.leclowndu93150.contrails;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

public final class ElytraWings {

    private static final ResourceLocation WINGS_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/elytra.png");
    private static final float GLIDE_ROT_X = (float) (Math.PI / 9);
    private static final float GLIDE_ROT_Z = (float) (-Math.PI / 2);
    private static final float DIVE_ROT_X = (float) (Math.PI / 12);
    private static final float DIVE_ROT_Z = (float) (-Math.PI / 12);

    private static final Map<ResourceLocation, Integer> COLOURS = new HashMap<>();

    private ElytraWings() {}

    public static void clear() {
        COLOURS.clear();
    }

    public static WingPose pose(AbstractClientPlayer player, float partialTick) {
        float flightTime = player.getFallFlyingTicks() + partialTick;
        float flight = Mth.clamp(flightTime * flightTime / 100.0F, 0.0F, 1.0F);
        float pitch = player.isAutoSpinAttack() ? 0.0F : flight * (-90.0F - player.getViewXRot(partialTick));
        Vec3 position = new Vec3(Mth.lerp(partialTick, player.xOld, player.getX()), Mth.lerp(partialTick, player.yOld, player.getY()), Mth.lerp(partialTick, player.zOld, player.getZ()));
        float bodyRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        float roll = roll(player.getViewVector(partialTick), player.getDeltaMovementLerped(partialTick));
        if (hiddenInFirstPerson(player)) {
            float glide = glideAmount(player.getDeltaMovement());
            return new WingPose(position, player.getScale(), bodyRot, pitch, roll, Mth.lerp(glide, DIVE_ROT_X, GLIDE_ROT_X), 0.0F, Mth.lerp(glide, DIVE_ROT_Z, GLIDE_ROT_Z));
        }
        return new WingPose(position, player.getScale(), bodyRot, pitch, roll, player.elytraRotX, player.elytraRotY, player.elytraRotZ);
    }

    public static int colour(AbstractClientPlayer player) {
        ResourceLocation texture = texture(player);
        Integer colour = COLOURS.get(texture);
        if (colour == null) {
            colour = sample(texture);
            if (colour == null) return WingTint.WHITE;
            COLOURS.put(texture, colour);
        }
        return colour;
    }

    private static float roll(Vec3 view, Vec3 motion) {
        double motionSqr = motion.horizontalDistanceSqr();
        double viewSqr = view.horizontalDistanceSqr();
        if (motionSqr <= 0.0 || viewSqr <= 0.0) return 0.0F;

        double cos = (motion.x * view.x + motion.z * view.z) / Math.sqrt(motionSqr * viewSqr);
        return (float) (Math.signum(motion.x * view.z - motion.z * view.x) * Math.acos(Mth.clamp(cos, -1.0, 1.0)));
    }

    private static boolean hiddenInFirstPerson(AbstractClientPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        return player == minecraft.getCameraEntity() && minecraft.options.getCameraType().isFirstPerson();
    }

    private static float glideAmount(Vec3 motion) {
        return motion.y < 0.0 ? 1.0F - (float) Math.pow(-motion.normalize().y, 1.5) : 1.0F;
    }

    private static ResourceLocation texture(AbstractClientPlayer player) {
        PlayerSkin skin = player.getSkin();
        if (skin.elytraTexture() != null) {
            return skin.elytraTexture();
        }
        if (skin.capeTexture() != null && player.isModelPartShown(PlayerModelPart.CAPE)) {
            return skin.capeTexture();
        }
        return WINGS_LOCATION;
    }

    private static Integer sample(ResourceLocation location) {
        AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(location);
        RenderSystem.bindTexture(texture.getId());
        int width = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int height = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (width <= 0 || height <= 0) return null;

        try (NativeImage image = new NativeImage(width, height, false)) {
            image.downloadTexture(0, false);
            WingTint tint = new WingTint();
            for (int y = WingTint.top(); y < WingTint.bottom(height); y++) {
                for (int x = WingTint.left(width); x < WingTint.right(width); x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    tint.add(pixel & 0xFF, pixel >> 8 & 0xFF, pixel >> 16 & 0xFF, pixel >>> 24);
                }
            }
            return tint.colour();
        }
    }
}
