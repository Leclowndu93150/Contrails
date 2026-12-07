package com.leclowndu93150.contrails;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

public final class ContrailsForgeClient {

    private ContrailsForgeClient() {}

    public static void init() {
        ContrailsMod.init();

        MinecraftForge.EVENT_BUS.<ClientPlayerNetworkEvent.LoggingIn>addListener(event -> ContrailsMod.clear());

        MinecraftForge.EVENT_BUS.<TickEvent.LevelTickEvent>addListener(event -> {
            if (event.phase == TickEvent.Phase.START && event.level instanceof ClientLevel level) {
                ContrailsMod.onWorldTick(level);
            }
        });

        MinecraftForge.EVENT_BUS.<RenderLevelStageEvent>addListener(event -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
                ContrailsMod.render(event.getPoseStack(), event.getCamera().getPosition(), event.getPartialTick());
            } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                ContrailsMod.renderElytra(event.getPoseStack().last().pose(), event.getCamera().getPosition(), event.getPartialTick());
            }
        });
    }
}
