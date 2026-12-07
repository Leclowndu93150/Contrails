package com.leclowndu93150.contrails;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Matrix4f;

@Mod(value = ContrailsMod.MOD_ID, dist = Dist.CLIENT)
public class ContrailsNeoForge {

    public ContrailsNeoForge() {
        ContrailsMod.init();

        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, event -> ContrailsMod.clear());

        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Pre.class, event -> {
            if (event.getLevel() instanceof ClientLevel level) {
                ContrailsMod.onWorldTick(level);
            }
        });

        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, event -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
                PoseStack poseStack = new PoseStack();
                poseStack.mulPose(event.getModelViewMatrix());
                ContrailsMod.render(poseStack, event.getCamera().getPosition(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
            } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                ContrailsMod.renderElytra(new Matrix4f(), event.getCamera().getPosition(), event.getPartialTick().getGameTimeDeltaPartialTick(false));
            }
        });
    }
}
