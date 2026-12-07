package com.leclowndu93150.contrails;

import com.leclowndu93150.baguettelib.config.ConfigScreens;
import com.leclowndu93150.baguettelib.platform.Services;
import com.leclowndu93150.contrails.compat.IrisCompat;
import com.leclowndu93150.contrails.config.ContrailsConfig;
import com.leclowndu93150.contrails.config.ContrailsConfigScreen;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4fc;


import java.util.ArrayList;
import java.util.List;

public final class ContrailsMod {

    public static final String MOD_ID = "contrails";
    public static final List<Contrail> CONTRAILS = new ArrayList<>();

    private ContrailsMod() {}

    public static void init() {
        ContrailsConfig.HANDLER.load();
        ConfigScreens.register(MOD_ID, ContrailsConfigScreen::create);
        if (Services.PLATFORM.isModLoaded("iris")) {
            IrisCompat.register();
        }
    }

    public static void clear() {
        CONTRAILS.clear();
        ElytraTrails.clear();
    }

    public static void onWorldTick(ClientLevel world) {
        ElytraTrails.tick(world);
        Minecraft client = Minecraft.getInstance();
        ContrailsConfig config = ContrailsConfig.getInstance();
        if (config.enabled && config.maxTrailCount >= CONTRAILS.size() && config.dimensions.contains(world.dimension().identifier().toString())) {
            if (client.player != null
                    && client.player.tickCount % 20 == 0
                    && CONTRAILS.size() < config.maxTrailCount
                    && world.getRandom().nextDouble() <= config.trailChance * 0.01F) {
                CONTRAILS.add(new Contrail());
            }

            List.copyOf(CONTRAILS).forEach(contrail -> contrail.tick(world));
        } else {
            CONTRAILS.clear();
        }
    }

    public static void render(SubmitNodeCollector collector, PoseStack poseStack, Vec3 cameraPos, Vector4fc sunriseColor, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        ContrailView view = ContrailView.create(level, cameraPos, sunriseColor, partialTick);
        if (!CONTRAILS.isEmpty()) {
            List<Contrail> contrails = List.copyOf(CONTRAILS);
            collector.submitCustomGeometry(poseStack, ContrailRenderType.get(), (pose, buffer) -> {
                ContrailMesh mesh = new ContrailMesh(buffer, pose.pose());
                contrails.forEach(contrail -> contrail.paint(mesh, view));
            });
        }

        if (!ElytraTrails.isEmpty()) {
            collector.submitCustomGeometry(poseStack, ContrailRenderType.get(), (pose, buffer) -> ElytraTrails.paint(new ContrailMesh(buffer, pose.pose()), view, level));
        }
    }
}
