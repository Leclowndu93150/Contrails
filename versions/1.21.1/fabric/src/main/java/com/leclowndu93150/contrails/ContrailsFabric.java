package com.leclowndu93150.contrails;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import org.joml.Matrix4f;

public class ContrailsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ContrailsMod.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ContrailsMod.clear());
        ClientTickEvents.START_WORLD_TICK.register(ContrailsMod::onWorldTick);
        WorldRenderEvents.AFTER_SETUP.register(context -> {
            PoseStack poseStack = new PoseStack();
            poseStack.mulPose(context.positionMatrix());
            ContrailsMod.render(poseStack, context.camera().getPosition(), context.tickCounter().getGameTimeDeltaPartialTick(false));
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                ContrailsMod.renderElytra(new Matrix4f(), context.camera().getPosition(), context.tickCounter().getGameTimeDeltaPartialTick(false)));
    }
}
