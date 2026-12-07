package com.leclowndu93150.contrails;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

public class ContrailsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ContrailsMod.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ContrailsMod.clear());
        ClientTickEvents.START_WORLD_TICK.register(ContrailsMod::onWorldTick);
        WorldRenderEvents.AFTER_SETUP.register(context ->
                ContrailsMod.render(context.matrixStack(), context.camera().getPosition(), context.tickDelta()));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                ContrailsMod.renderElytra(context.matrixStack().last().pose(), context.camera().getPosition(), context.tickDelta()));
    }
}
