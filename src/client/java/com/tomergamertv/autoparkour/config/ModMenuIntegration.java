package com.tomergamertv.autoparkour.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.text.Text;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.translatable("title.autoparkour.config"));

            builder.setSavingRunnable(ModConfig::save);

            ConfigCategory general = builder.getOrCreateCategory(Text.translatable("category.autoparkour.general"));
            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            general.addEntry(entryBuilder.startBooleanToggle(Text.translatable("option.autoparkour.auto_parkour"), ModConfig.INSTANCE.autoParkourEnabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.autoParkourEnabled = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(Text.translatable("option.autoparkour.auto_sprint"), ModConfig.INSTANCE.autoSprintEnabled)
                    .setDefaultValue(false)
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.autoSprintEnabled = newValue)
                    .build());

            general.addEntry(entryBuilder.startDoubleField(Text.translatable("option.autoparkour.min_depth"), ModConfig.INSTANCE.minDepth)
                    .setDefaultValue(0.5)
                    .setMin(0.0)
                    .setMax(5.0)
                    .setTooltip(Text.translatable("option.autoparkour.min_depth.tooltip"))
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.minDepth = newValue)
                    .build());

            general.addEntry(entryBuilder.startDoubleField(Text.translatable("option.autoparkour.edge_distance"), ModConfig.INSTANCE.edgeDistance)
                    .setDefaultValue(0.001)
                    .setMin(0.0)
                    .setMax(1.0)
                    .setTooltip(Text.translatable("option.autoparkour.edge_distance.tooltip"))
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.edgeDistance = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(Text.translatable("option.autoparkour.sneak_jump"), ModConfig.INSTANCE.jumpWhileSneaking)
                    .setDefaultValue(false)
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.jumpWhileSneaking = newValue)
                    .build());

            general.addEntry(entryBuilder.startIntField(Text.translatable("option.autoparkour.cooldown"), ModConfig.INSTANCE.minimumJumpCooldown)
                    .setDefaultValue(10)
                    .setMin(0)
                    .setMax(40)
                    .setTooltip(Text.translatable("option.autoparkour.cooldown.tooltip"))
                    .setSaveConsumer(newValue -> ModConfig.INSTANCE.minimumJumpCooldown = newValue)
                    .build());

            return builder.build();
        };
    }
}
