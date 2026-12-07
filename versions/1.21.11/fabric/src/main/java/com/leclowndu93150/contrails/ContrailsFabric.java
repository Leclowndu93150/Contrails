package com.leclowndu93150.contrails;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;

public class ContrailsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ContrailsMod.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ContrailsMod.clear());
        ClientTickEvents.START_WORLD_TICK.register(ContrailsMod::onWorldTick);
        WorldRenderEvents.START_MAIN.register(context ->
                ContrailsMod.render(context.worldState().cameraRenderState.pos, context.worldState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
        WorldRenderEvents.END_MAIN.register(context ->
                ContrailsMod.renderElytra(context.worldState().cameraRenderState.pos, context.worldState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
    }
}
