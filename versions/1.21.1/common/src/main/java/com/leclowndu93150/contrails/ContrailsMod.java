package com.leclowndu93150.contrails;

import com.leclowndu93150.baguettelib.config.ConfigScreens;
import com.leclowndu93150.contrails.config.ContrailsConfig;
import com.leclowndu93150.contrails.config.ContrailsConfigScreen;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ContrailsMod {

    public static final String MOD_ID = "contrails";
    public static final List<Contrail> CONTRAILS = new ArrayList<>();

    private ContrailsMod() {}

    public static void init() {
        ContrailsConfig.HANDLER.load();
        ConfigScreens.register(MOD_ID, ContrailsConfigScreen::create);
    }

    public static void clear() {
        CONTRAILS.clear();
        ElytraTrails.clear();
    }

    public static void onWorldTick(ClientLevel world) {
        ElytraTrails.tick(world);
        Minecraft client = Minecraft.getInstance();
        ContrailsConfig config = ContrailsConfig.getInstance();
        if (config.enabled && config.maxTrailCount >= CONTRAILS.size() && config.dimensions.contains(world.dimension().location().toString())) {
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

    public static void render(PoseStack poseStack, Vec3 cameraPos, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || CONTRAILS.isEmpty()) return;

        ContrailView view = ContrailView.create(level, cameraPos, partialTick);
        draw(poseStack.last().pose(), mesh -> CONTRAILS.forEach(contrail -> contrail.paint(mesh, view)));
    }

    public static void renderElytra(Matrix4f pose, Vec3 cameraPos, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || ElytraTrails.isEmpty()) return;

        ContrailView view = ContrailView.create(level, cameraPos, partialTick);
        draw(pose, mesh -> ElytraTrails.paint(mesh, view, level));
    }

    private static void draw(Matrix4f pose, Consumer<ContrailMesh> painter) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, Contrail.TEXTURE);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        painter.accept(new ContrailMesh(buffer, pose));
        MeshData data = buffer.build();
        if (data != null) {
            BufferUploader.drawWithShader(data);
        }
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
