package com.leclowndu93150.contrails.config;

import com.leclowndu93150.contrails.ContrailsMod;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.isxander.yacl3.platform.YACLPlatform;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ContrailsConfig {

    public static final ConfigClassHandler<ContrailsConfig> HANDLER = ConfigClassHandler.createBuilder(ContrailsConfig.class)
            .id(ResourceLocation.fromNamespaceAndPath(ContrailsMod.MOD_ID, "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(YACLPlatform.getConfigDir().resolve(ContrailsMod.MOD_ID + ".json"))
                    .build())
            .build();

    @SerialEntry
    public boolean enabled = true;

    @SerialEntry
    public int maxTrailCount = 3;

    @SerialEntry
    public int trailChance = 10;

    @SerialEntry
    public int contrailLength = 20;

    @SerialEntry
    public int altitude = 10500;

    @SerialEntry
    public int altitudeVariation = 1000;

    @SerialEntry
    public int cruiseSpeed = 240;

    @SerialEntry
    public int speedVariation = 20;

    @SerialEntry
    public int aircraftSize = 60;

    @SerialEntry
    public int visualScale = 175;

    @SerialEntry
    public int trailWidth = 100;

    @SerialEntry
    public int minEngineCount = 1;

    @SerialEntry
    public int maxEngineCount = 4;

    @SerialEntry
    public int tailSpread = 10;

    @SerialEntry
    public boolean realisticSmoke = true;

    @SerialEntry
    public boolean showAircraft = true;

    @SerialEntry
    public boolean sunsetTint = true;

    @SerialEntry
    public boolean horizonHaze = true;

    @SerialEntry
    public boolean hideInRain = true;

    @SerialEntry
    public boolean elytraTrails = true;

    @SerialEntry
    public int elytraTrailDuration = 4;

    @SerialEntry
    public int elytraMinSpeed = 25;

    @SerialEntry
    public boolean colouredElytraTrails = true;

    @SerialEntry
    public List<String> dimensions = new ArrayList<>(List.of("minecraft:overworld"));

    public static ContrailsConfig getInstance() {
        return HANDLER.instance();
    }
}
