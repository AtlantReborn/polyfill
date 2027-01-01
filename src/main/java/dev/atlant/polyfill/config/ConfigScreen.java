package dev.atlant.polyfill.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ConfigScreen {

    private ConfigScreen() {
    }

    static Screen create(Screen parent) {
        ModConfig config = ModConfig.get();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("PolyFill"))
                .setSavingRunnable(ModConfig::save);

        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("polyfill.config.general"));
        general.addEntry(
                builder.entryBuilder()
                        .startBooleanToggle(Component.translatable("polyfill.config.enabled"), config.enabled)
                        .setDefaultValue(true)
                        .setTooltip(Component.translatable("polyfill.config.enabled.tooltip"))
                        .setSaveConsumer(value -> config.enabled = value)
                        .build());
        general.addEntry(
                builder.entryBuilder()
                        .startBooleanToggle(Component.translatable("polyfill.config.flashback_hud"), config.flashbackHud)
                        .setDefaultValue(true)
                        .setTooltip(Component.translatable("polyfill.config.flashback_hud.tooltip"))
                        .setSaveConsumer(value -> config.flashbackHud = value)
                        .build());
        general.addEntry(
                builder.entryBuilder()
                        .startBooleanToggle(Component.translatable("polyfill.config.flashback_hud_any"), config.flashbackHudAnyCamera)
                        .setDefaultValue(false)
                        .setTooltip(Component.translatable("polyfill.config.flashback_hud_any.tooltip"))
                        .setSaveConsumer(value -> config.flashbackHudAnyCamera = value)
                        .build());

        return builder.build();
    }
}
