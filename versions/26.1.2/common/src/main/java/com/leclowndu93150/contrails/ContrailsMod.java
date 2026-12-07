package com.leclowndu93150.contrails;

import com.leclowndu93150.baguettelib.config.ConfigScreens;
import com.leclowndu93150.baguettelib.platform.Services;
import com.leclowndu93150.contrails.compat.IrisCompat;
import com.leclowndu93150.contrails.config.ContrailsConfig;
import com.leclowndu93150.contrails.config.ContrailsConfigScreen;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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

    public static void render(Vec3 cameraPos, int sunriseColor, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || CONTRAILS.isEmpty()) return;

        ContrailView view = ContrailView.create(level, cameraPos, sunriseColor, partialTick);
        draw(mesh -> CONTRAILS.forEach(contrail -> contrail.paint(mesh, view)));
    }

    public static void renderElytra(Vec3 cameraPos, int sunriseColor, float partialTick) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || ElytraTrails.isEmpty()) return;

        ContrailView view = ContrailView.create(level, cameraPos, sunriseColor, partialTick);
        draw(mesh -> ElytraTrails.paint(mesh, view, level));
    }

    private static void draw(Consumer<ContrailMesh> painter) {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        painter.accept(new ContrailMesh(buffer, new Matrix4f()));
        MeshData data = buffer.build();
        if (data != null) {
            ContrailRenderType.get().draw(data);
        }
    }
}
