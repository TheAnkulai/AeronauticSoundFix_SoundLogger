package com.theankulai.sounddebug;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class SoundFixConfig {
    public enum Mode {
        LOG_ONLY,
        BLOCK_ONLY,
        LOG_AND_BLOCK
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.EnumValue<Mode> MODE;
    public static final ModConfigSpec.IntValue LOG_INTERVAL_SECONDS;
    public static final ModConfigSpec.BooleanValue LOG_ALLOWED_SOUNDS;
    public static final ModConfigSpec.BooleanValue LOG_BLOCKED_SOUNDS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED_SOUNDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("general");

        MODE = builder
                .comment("Mod mode: LOG_ONLY, BLOCK_ONLY, LOG_AND_BLOCK")
                .defineEnum("mode", Mode.LOG_AND_BLOCK);

        LOG_INTERVAL_SECONDS = builder
                .comment("How often sound statistics are printed to the log, in seconds.")
                .defineInRange("log_interval_seconds", 300, 1, 3600);

        LOG_ALLOWED_SOUNDS = builder
                .comment("Whether to log allowed sounds.")
                .define("log_allowed_sounds", false);

        LOG_BLOCKED_SOUNDS = builder
                .comment("Whether to log blocked sounds.")
                .define("log_blocked_sounds", true);

        BLOCKED_SOUNDS = builder
                .comment("Sound IDs to block. Example: aeronautics:block.hot_air_burner.head")
                .defineListAllowEmpty(
                        "blocked_sounds",
                        List.of(
                                "aeronautics:block.steam_vent.head",
                                "aeronautics:block.hot_air_burner.head"
                        ),
                        value -> value instanceof String s && s.contains(":")
                );

        builder.pop();

        SPEC = builder.build();
    }
}