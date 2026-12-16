package com.xurify.elytraassistant;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Environment(EnvType.CLIENT)
public final class ClothConfigScreenFactory {
  private ClothConfigScreenFactory() {}

  public static Screen create(Screen parent) {
    ModConfig config = ElytraAssistant.CONFIG;
    ModConfig defaults = new ModConfig();

    ConfigBuilder builder =
        ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("text.autoconfig.elytraassistant.title"))
            .setSavingRunnable(ElytraAssistant::saveConfig);

    ConfigEntryBuilder entryBuilder = builder.entryBuilder();

    ConfigCategory activationCategory =
        builder.getOrCreateCategory(
            Component.translatable(
                "text.autoconfig.elytraassistant.option.elytraActivationSettings"));
    activationCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.autoElytraEnabled"),
                config.elytraActivationSettings.autoElytraEnabled)
            .setDefaultValue(defaults.elytraActivationSettings.autoElytraEnabled)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.autoElytraEnabled.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.elytraActivationSettings.autoElytraEnabled = newValue)
            .build());
    activationCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.restoreChestplateInWater"),
                config.elytraActivationSettings.restoreChestplateInWater)
            .setDefaultValue(defaults.elytraActivationSettings.restoreChestplateInWater)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.restoreChestplateInWater.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.elytraActivationSettings.restoreChestplateInWater = newValue)
            .build());
    activationCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.safeLandingSwapEnabled"),
                config.elytraActivationSettings.safeLandingSwapEnabled)
            .setDefaultValue(defaults.elytraActivationSettings.safeLandingSwapEnabled)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.safeLandingSwapEnabled.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.elytraActivationSettings.safeLandingSwapEnabled = newValue)
            .build());
    activationCategory.addEntry(
        entryBuilder
            .startDoubleField(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.safeLandingDistance"),
                config.elytraActivationSettings.safeLandingDistance)
            .setDefaultValue(defaults.elytraActivationSettings.safeLandingDistance)
            .setMin(1.0)
            .setMax(8.0)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.elytraActivationSettings.safeLandingDistance.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.elytraActivationSettings.safeLandingDistance = newValue)
            .build());

    ConfigCategory durabilityCategory =
        builder.getOrCreateCategory(
            Component.translatable("text.autoconfig.elytraassistant.option.durabilitySettings"));
    durabilityCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningEnabled"),
                config.durabilitySettings.lowDurabilityWarningEnabled)
            .setDefaultValue(defaults.durabilitySettings.lowDurabilityWarningEnabled)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningEnabled.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.durabilitySettings.lowDurabilityWarningEnabled = newValue)
            .build());
    durabilityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningPercent"),
                config.durabilitySettings.lowDurabilityWarningPercent,
                1,
                50)
            .setDefaultValue(defaults.durabilitySettings.lowDurabilityWarningPercent)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningPercent.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.durabilitySettings.lowDurabilityWarningPercent = newValue)
            .build());
    durabilityCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningSound"),
                config.durabilitySettings.lowDurabilityWarningSound)
            .setDefaultValue(defaults.durabilitySettings.lowDurabilityWarningSound)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.lowDurabilityWarningSound.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.durabilitySettings.lowDurabilityWarningSound = newValue)
            .build());
    durabilityCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.autoSwapSpareElytraEnabled"),
                config.durabilitySettings.autoSwapSpareElytraEnabled)
            .setDefaultValue(defaults.durabilitySettings.autoSwapSpareElytraEnabled)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.autoSwapSpareElytraEnabled.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.durabilitySettings.autoSwapSpareElytraEnabled = newValue)
            .build());
    durabilityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.spareElytraSwapThreshold"),
                config.durabilitySettings.spareElytraSwapThreshold,
                2,
                50)
            .setDefaultValue(defaults.durabilitySettings.spareElytraSwapThreshold)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.durabilitySettings.spareElytraSwapThreshold.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.durabilitySettings.spareElytraSwapThreshold = newValue)
            .build());

    ConfigCategory fireworksCategory =
        builder.getOrCreateCategory(
            Component.translatable("text.autoconfig.elytraassistant.option.fireworkRockets"));
    fireworksCategory.addEntry(
        entryBuilder
            .startEnumSelector(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.fireworkRockets.restriction"),
                ModConfig.RocketRestriction.class,
                config.fireworkRockets.restriction)
            .setDefaultValue(defaults.fireworkRockets.restriction)
            .setEnumNameProvider(
                value ->
                    Component.translatable(((ModConfig.RocketRestriction) value).translationKey()))
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.fireworkRockets.restriction.@Tooltip"))
            .setSaveConsumer(newValue -> config.fireworkRockets.restriction = newValue)
            .build());

    ConfigCategory displayCategory =
        builder.getOrCreateCategory(
            Component.translatable("text.autoconfig.elytraassistant.option.displaySettings"));
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.showFlightTime"),
                config.displaySettings.showFlightTime)
            .setDefaultValue(defaults.displaySettings.showFlightTime)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.showFlightTime.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.showFlightTime = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.showFlightHud"),
                config.displaySettings.showFlightHud)
            .setDefaultValue(defaults.displaySettings.showFlightHud)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.showFlightHud.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.showFlightHud = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startEnumSelector(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition"),
                ModConfig.HudPosition.class,
                config.displaySettings.flightHudPosition)
            .setDefaultValue(defaults.displaySettings.flightHudPosition)
            .setEnumNameProvider(
                value -> Component.translatable(((ModConfig.HudPosition) value).translationKey()))
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.flightHudPosition = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudScale"),
                config.displaySettings.flightHudScale,
                50,
                150)
            .setDefaultValue(defaults.displaySettings.flightHudScale)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudScale.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.flightHudScale = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudOffsetX"),
                config.displaySettings.flightHudOffsetX,
                -300,
                300)
            .setDefaultValue(defaults.displaySettings.flightHudOffsetX)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudOffsetX.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.flightHudOffsetX = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudOffsetY"),
                config.displaySettings.flightHudOffsetY,
                -300,
                300)
            .setDefaultValue(defaults.displaySettings.flightHudOffsetY)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.flightHudOffsetY.@Tooltip"))
            .setSaveConsumer(newValue -> config.displaySettings.flightHudOffsetY = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.hudShowSpeed"),
                config.displaySettings.hudShowSpeed)
            .setDefaultValue(defaults.displaySettings.hudShowSpeed)
            .setSaveConsumer(newValue -> config.displaySettings.hudShowSpeed = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.hudShowAltitude"),
                config.displaySettings.hudShowAltitude)
            .setDefaultValue(defaults.displaySettings.hudShowAltitude)
            .setSaveConsumer(newValue -> config.displaySettings.hudShowAltitude = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.hudShowPitch"),
                config.displaySettings.hudShowPitch)
            .setDefaultValue(defaults.displaySettings.hudShowPitch)
            .setSaveConsumer(newValue -> config.displaySettings.hudShowPitch = newValue)
            .build());
    displayCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.displaySettings.hudShowFlightTime"),
                config.displaySettings.hudShowFlightTime)
            .setDefaultValue(defaults.displaySettings.hudShowFlightTime)
            .setSaveConsumer(newValue -> config.displaySettings.hudShowFlightTime = newValue)
            .build());

    ConfigCategory sensitivityCategory =
        builder.getOrCreateCategory(
            Component.translatable("text.autoconfig.elytraassistant.option.sensitivityTweaks"));
    sensitivityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.verticalVelocityThreshold"),
                config.sensitivityTweaks.verticalVelocityThreshold,
                0,
                1000)
            .setDefaultValue(defaults.sensitivityTweaks.verticalVelocityThreshold)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.verticalVelocityThreshold.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.sensitivityTweaks.verticalVelocityThreshold = newValue)
            .build());
    sensitivityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.airTicksThreshold"),
                config.sensitivityTweaks.airTicksThreshold,
                1,
                100)
            .setDefaultValue(defaults.sensitivityTweaks.airTicksThreshold)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.airTicksThreshold.@Tooltip"))
            .setSaveConsumer(newValue -> config.sensitivityTweaks.airTicksThreshold = newValue)
            .build());
    sensitivityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.minFallDistance"),
                config.sensitivityTweaks.minFallDistance,
                0,
                10000)
            .setDefaultValue(defaults.sensitivityTweaks.minFallDistance)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.minFallDistance.@Tooltip"))
            .setSaveConsumer(newValue -> config.sensitivityTweaks.minFallDistance = newValue)
            .build());
    sensitivityCategory.addEntry(
        entryBuilder
            .startIntSlider(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.midAirActivationThreshold"),
                config.sensitivityTweaks.midAirActivationThreshold,
                1,
                100)
            .setDefaultValue(defaults.sensitivityTweaks.midAirActivationThreshold)
            .setTooltip(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.sensitivityTweaks.midAirActivationThreshold.@Tooltip"))
            .setSaveConsumer(
                newValue -> config.sensitivityTweaks.midAirActivationThreshold = newValue)
            .build());

    ConfigCategory debugCategory =
        builder.getOrCreateCategory(
            Component.translatable("text.autoconfig.elytraassistant.option.debugSettings"));
    debugCategory.addEntry(
        entryBuilder
            .startBooleanToggle(
                Component.translatable(
                    "text.autoconfig.elytraassistant.option.debugSettings.enableLogs"),
                config.debugSettings.enableLogs)
            .setDefaultValue(defaults.debugSettings.enableLogs)
            .setSaveConsumer(newValue -> config.debugSettings.enableLogs = newValue)
            .build());

    return builder.build();
  }
}
