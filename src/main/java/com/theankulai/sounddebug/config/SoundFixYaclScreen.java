package com.theankulai.sounddebug.config;

import com.theankulai.sounddebug.SoundFixConfig;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class SoundFixYaclScreen {
    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Aeronautic Sound Fix"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("General"))

                        .option(Option.<SoundFixConfig.Mode>createBuilder()
                                .name(Component.literal("Mode"))
                                .description(OptionDescription.of(Component.literal(
                                        "LOG_ONLY logs sounds without blocking. BLOCK_ONLY only blocks listed sounds. LOG_AND_BLOCK does both."
                                )))
                                .binding(
                                        SoundFixConfig.Mode.LOG_AND_BLOCK,
                                        () -> SoundFixConfig.MODE.get(),
                                        value -> SoundFixConfig.MODE.set(value)
                                )
                                .controller(option -> EnumControllerBuilder.create(option)
                                        .enumClass(SoundFixConfig.Mode.class))
                                .build())

                        .option(Option.<Integer>createBuilder()
                                .name(Component.literal("Log interval, seconds"))
                                .description(OptionDescription.of(Component.literal("How often sound statistics are printed to the log.")))
                                .binding(
                                        300,
                                        () -> SoundFixConfig.LOG_INTERVAL_SECONDS.get(),
                                        value -> SoundFixConfig.LOG_INTERVAL_SECONDS.set(value)
                                )
                                .controller(option -> IntegerSliderControllerBuilder.create(option)
                                        .range(1, 3600)
                                        .step(1))
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Log allowed sounds"))
                                .description(OptionDescription.of(Component.literal("Print top non-blocked sounds. Useful for diagnostics, noisy for normal gameplay.")))
                                .binding(
                                        false,
                                        () -> SoundFixConfig.LOG_ALLOWED_SOUNDS.get(),
                                        value -> SoundFixConfig.LOG_ALLOWED_SOUNDS.set(value)
                                )
                                .controller(BooleanControllerBuilder::create)
                                .build())

                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Log blocked sounds"))
                                .description(OptionDescription.of(Component.literal("Print blocked sound counts.")))
                                .binding(
                                        true,
                                        () -> SoundFixConfig.LOG_BLOCKED_SOUNDS.get(),
                                        value -> SoundFixConfig.LOG_BLOCKED_SOUNDS.set(value)
                                )
                                .controller(BooleanControllerBuilder::create)
                                .build())

                        .option(Option.<String>createBuilder()
                                .name(Component.literal("Blocked sounds"))
                                .description(OptionDescription.of(Component.literal(
                                        "Comma-separated sound IDs to block, e.g. aeronautics:block.steam_vent.head,aeronautics:block.hot_air_burner.head"
                                )))
                                .binding(
                                        String.join(",", SoundFixConfig.BLOCKED_SOUNDS.get()),
                                        () -> String.join(",", SoundFixConfig.BLOCKED_SOUNDS.get()),
                                        value -> SoundFixConfig.BLOCKED_SOUNDS.set(parseSoundList(value))
                                )
                                .controller(StringControllerBuilder::create)
                                .build())

                        .build())
                .save(SoundFixConfig.SPEC::save)
                .build()
                .generateScreen(parent);
    }

    private static List<String> parseSoundList(String raw) {
        List<String> result = new ArrayList<>();

        for (String part : raw.split(",")) {
            String value = part.trim();

            if (!value.isEmpty() && value.contains(":")) {
                result.add(value);
            }
        }

        return result;
    }
}