package com.leclowndu93150.contrails;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(value = ContrailsMod.MOD_ID, dist = Dist.CLIENT)
public class ContrailsNeoForge {

    public ContrailsNeoForge(IEventBus modBus) {
        ContrailsMod.init();

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> ContrailsMod.clear());

        modBus.addListener(RegisterRenderPipelinesEvent.class, event -> event.registerPipeline(ContrailRenderType.PIPELINE));

        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Pre.class, event -> {
            if (event.getLevel() instanceof ClientLevel level) {
                ContrailsMod.onWorldTick(level);
            }
        });

        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterOpaqueBlocks.class, event ->
                ContrailsMod.render(event.getLevelRenderState().cameraRenderState.pos, event.getLevelRenderState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));

        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.AfterTranslucentBlocks.class, event ->
                ContrailsMod.renderElytra(event.getLevelRenderState().cameraRenderState.pos, event.getLevelRenderState().skyRenderState.sunriseAndSunsetColor, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
    }
}
