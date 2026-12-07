package com.leclowndu93150.contrails;

import com.leclowndu93150.contrails.mixin.EntityRenderDispatcherAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ElytraAnimationState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ElytraWings {

    private static final double MIN_HORIZONTAL = 1.0E-5;

    private static final Map<Identifier, Integer> COLOURS = new HashMap<>();

    private ElytraWings() {}

    public static void clear() {
        COLOURS.clear();
    }

    public static WingPose pose(AbstractClientPlayer player, float partialTick) {
        float flightTime = player.getFallFlyingTicks() + partialTick;
        float flight = Mth.clamp(flightTime * flightTime / 100.0F, 0.0F, 1.0F);
        float pitch = player.isAutoSpinAttack() ? 0.0F : flight * (-90.0F - player.getXRot(partialTick));
        Vec3 position = new Vec3(Mth.lerp(partialTick, player.xOld, player.getX()), Mth.lerp(partialTick, player.yOld, player.getY()), Mth.lerp(partialTick, player.zOld, player.getZ()));
        float bodyRot = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        Vec3 movement = player.avatarState().deltaMovementOnPreviousTick().lerp(player.getDeltaMovement(), partialTick);
        ElytraAnimationState wings = player.elytraAnimationState;
        return new WingPose(position, player.getScale(), bodyRot, pitch, roll(player.getViewVector(partialTick), movement), wings.getRotX(partialTick), wings.getRotY(partialTick), wings.getRotZ(partialTick));
    }

    public static int colour(AbstractClientPlayer player) {
        Identifier texture = texture(player);
        if (texture == null) return WingTint.WHITE;

        return COLOURS.computeIfAbsent(texture, ElytraWings::sample);
    }

    private static float roll(Vec3 view, Vec3 movement) {
        if (movement.horizontalDistanceSqr() <= MIN_HORIZONTAL || view.horizontalDistanceSqr() <= MIN_HORIZONTAL) return 0.0F;

        double dot = movement.horizontal().normalize().dot(view.horizontal().normalize());
        double sign = movement.x * view.z - movement.z * view.x;
        return (float) (Math.signum(sign) * Math.acos(Math.min(1.0, Math.abs(dot))));
    }

    private static Identifier texture(AbstractClientPlayer player) {
        Equippable equippable = player.getItemBySlot(EquipmentSlot.CHEST).get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.assetId().isEmpty()) return null;

        EntityRenderDispatcherAccessor dispatcher = (EntityRenderDispatcherAccessor) Minecraft.getInstance().getEntityRenderDispatcher();
        List<EquipmentClientInfo.Layer> layers = dispatcher.contrails$getEquipmentAssets().get(equippable.assetId().get()).getLayers(EquipmentClientInfo.LayerType.WINGS);
        if (layers.isEmpty()) return null;

        EquipmentClientInfo.Layer layer = layers.get(0);
        Identifier playerTexture = playerTexture(player);
        return layer.usePlayerTexture() && playerTexture != null ? playerTexture : layer.getTextureLocation(EquipmentClientInfo.LayerType.WINGS);
    }

    private static Identifier playerTexture(AbstractClientPlayer player) {
        PlayerSkin skin = player.getSkin();
        if (skin.elytra() != null) {
            return skin.elytra().texturePath();
        }
        if (skin.cape() != null && player.isModelPartShown(PlayerModelPart.CAPE)) {
            return skin.cape().texturePath();
        }
        return null;
    }

    private static int sample(Identifier location) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getTextureManager().getTexture(location) instanceof DynamicTexture dynamic && dynamic.getPixels() != null) {
            return average(dynamic.getPixels());
        }

        Optional<Resource> resource = minecraft.getResourceManager().getResource(location);
        if (resource.isEmpty()) return WingTint.WHITE;

        try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
            return average(image);
        } catch (IOException exception) {
            return WingTint.WHITE;
        }
    }

    private static int average(NativeImage image) {
        WingTint tint = new WingTint();
        for (int y = WingTint.top(); y < WingTint.bottom(image.getHeight()); y++) {
            for (int x = WingTint.left(image.getWidth()); x < WingTint.right(image.getWidth()); x++) {
                int pixel = image.getPixel(x, y);
                tint.add(pixel >> 16 & 0xFF, pixel >> 8 & 0xFF, pixel & 0xFF, pixel >>> 24);
            }
        }
        return tint.colour();
    }
}
