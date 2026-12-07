package com.leclowndu93150.contrails;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(ContrailsMod.MOD_ID)
public class ContrailsForge {

    public ContrailsForge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ContrailsForgeClient.init();
        }
    }
}
