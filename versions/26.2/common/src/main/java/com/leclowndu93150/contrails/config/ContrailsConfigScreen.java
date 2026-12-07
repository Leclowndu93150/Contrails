package com.leclowndu93150.contrails.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ContrailsConfigScreen {

    private ContrailsConfigScreen() {}

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.create(ContrailsConfig.HANDLER, (defaults, config, builder) -> builder
                .title(Component.translatable("contrails.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("contrails.config.category.general"))
                        .option(toggle("enabled", defaults.enabled, () -> config.enabled, value -> config.enabled = value).build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("contrails.config.group.spawning"))
                                .option(slider("maxTrailCount", 1, 64, 1, null, defaults.maxTrailCount, () -> config.maxTrailCount, value -> config.maxTrailCount = value).build())
                                .option(slider("trailChance", 1, 100, 1, "percent", defaults.trailChance, () -> config.trailChance, value -> config.trailChance = value)
                                        .description(tooltip("trailChance"))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("contrails.config.group.flight"))
                                .option(slider("altitude", 5000, 13000, 100, "metres", defaults.altitude, () -> config.altitude, value -> config.altitude = value)
                                        .description(tooltip("altitude"))
                                        .build())
                                .option(slider("altitudeVariation", 0, 3000, 100, "metres", defaults.altitudeVariation, () -> config.altitudeVariation, value -> config.altitudeVariation = value)
                                        .description(tooltip("altitudeVariation"))
                                        .build())
                                .option(slider("cruiseSpeed", 100, 300, 5, "speed", defaults.cruiseSpeed, () -> config.cruiseSpeed, value -> config.cruiseSpeed = value)
                                        .description(tooltip("cruiseSpeed"))
                                        .build())
                                .option(slider("speedVariation", 0, 60, 5, "speed", defaults.speedVariation, () -> config.speedVariation, value -> config.speedVariation = value)
                                        .description(tooltip("speedVariation"))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("contrails.config.group.appearance"))
                                .option(slider("contrailLength", 2, 100, 1, "kilometres", defaults.contrailLength, () -> config.contrailLength, value -> config.contrailLength = value)
                                        .description(tooltip("contrailLength"))
                                        .build())
                                .option(slider("aircraftSize", 20, 100, 5, "metres", defaults.aircraftSize, () -> config.aircraftSize, value -> config.aircraftSize = value)
                                        .description(tooltip("aircraftSize"))
                                        .build())
                                .option(slider("visualScale", 100, 500, 25, "percent", defaults.visualScale, () -> config.visualScale, value -> config.visualScale = value)
                                        .description(tooltip("visualScale"))
                                        .build())
                                .option(slider("trailWidth", 25, 300, 5, "percent", defaults.trailWidth, () -> config.trailWidth, value -> config.trailWidth = value)
                                        .description(tooltip("trailWidth"))
                                        .build())
                                .option(slider("minEngineCount", 1, 4, 1, null, defaults.minEngineCount, () -> config.minEngineCount, value -> config.minEngineCount = value)
                                        .description(tooltip("minEngineCount"))
                                        .build())
                                .option(slider("maxEngineCount", 1, 4, 1, null, defaults.maxEngineCount, () -> config.maxEngineCount, value -> config.maxEngineCount = value)
                                        .description(tooltip("maxEngineCount"))
                                        .build())
                                .option(slider("tailSpread", 1, 40, 1, null, defaults.tailSpread, () -> config.tailSpread, value -> config.tailSpread = value)
                                        .description(tooltip("tailSpread"))
                                        .build())
                                .option(toggle("realisticSmoke", defaults.realisticSmoke, () -> config.realisticSmoke, value -> config.realisticSmoke = value)
                                        .description(tooltip("realisticSmoke"))
                                        .build())
                                .option(toggle("showAircraft", defaults.showAircraft, () -> config.showAircraft, value -> config.showAircraft = value)
                                        .description(tooltip("showAircraft"))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("contrails.config.group.environment"))
                                .option(toggle("sunsetTint", defaults.sunsetTint, () -> config.sunsetTint, value -> config.sunsetTint = value)
                                        .description(tooltip("sunsetTint"))
                                        .build())
                                .option(toggle("horizonHaze", defaults.horizonHaze, () -> config.horizonHaze, value -> config.horizonHaze = value)
                                        .description(tooltip("horizonHaze"))
                                        .build())
                                .option(toggle("hideInRain", defaults.hideInRain, () -> config.hideInRain, value -> config.hideInRain = value)
                                        .description(tooltip("hideInRain"))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("contrails.config.group.elytra"))
                                .option(toggle("elytraTrails", defaults.elytraTrails, () -> config.elytraTrails, value -> config.elytraTrails = value)
                                        .description(tooltip("elytraTrails"))
                                        .build())
                                .option(slider("elytraTrailDuration", 1, 15, 1, "seconds", defaults.elytraTrailDuration, () -> config.elytraTrailDuration, value -> config.elytraTrailDuration = value)
                                        .description(tooltip("elytraTrailDuration"))
                                        .build())
                                .option(slider("elytraMinSpeed", 0, 80, 1, "speed", defaults.elytraMinSpeed, () -> config.elytraMinSpeed, value -> config.elytraMinSpeed = value)
                                        .description(tooltip("elytraMinSpeed"))
                                        .build())
                                .option(toggle("colouredElytraTrails", defaults.colouredElytraTrails, () -> config.colouredElytraTrails, value -> config.colouredElytraTrails = value)
                                        .description(tooltip("colouredElytraTrails"))
                                        .build())
                                .build())
                        .group(ListOption.<String>createBuilder()
                                .name(Component.translatable("contrails.config.option.dimensions"))
                                .description(tooltip("dimensions"))
                                .binding(defaults.dimensions, () -> config.dimensions, value -> config.dimensions = value)
                                .controller(StringControllerBuilder::create)
                                .initial("")
                                .build())
                        .build()))
                .generateScreen(parent);
    }

    private static Option.Builder<Boolean> toggle(String key, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(Component.translatable("contrails.config.option." + key))
                .binding(defaultValue, getter, setter)
                .controller(option -> BooleanControllerBuilder.create(option).yesNoFormatter().coloured(true));
    }

    private static Option.Builder<Integer> slider(String key, int min, int max, int step, String unit, int defaultValue, Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Integer>createBuilder()
                .name(Component.translatable("contrails.config.option." + key))
                .binding(defaultValue, getter, setter)
                .controller(option -> {
                    IntegerSliderControllerBuilder controller = IntegerSliderControllerBuilder.create(option).range(min, max).step(step);
                    return unit == null ? controller : controller.formatValue(value -> Component.translatable("contrails.config.unit." + unit, value));
                });
    }

    private static OptionDescription tooltip(String key) {
        return OptionDescription.of(Component.translatable("contrails.config.option." + key + ".tooltip"));
    }
}
