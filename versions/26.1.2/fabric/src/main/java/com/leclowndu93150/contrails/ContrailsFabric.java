package com.leclowndu93150.contrails;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;

public class ContrailsFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ContrailsMod.init();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ContrailsMod.clear());
        ClientTickEvents.START_LEVEL_TICK.register(ContrailsMod::onWorldTick);
        LevelRenderEvents.START_MAIN.register(context ->
                ContrailsMod.render(context.levelState().cameraRenderState.pos, context.levelState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context ->
                ContrailsMod.renderElytra(context.levelState().cameraRenderState.pos, context.levelState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
    }
}
