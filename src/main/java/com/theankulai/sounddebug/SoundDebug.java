package com.theankulai.sounddebug;

import com.theankulai.sounddebug.config.SoundFixYaclScreen;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SoundDebug.MOD_ID)
public class SoundDebug {
    public static final String MOD_ID = "aeronautic_sound_fix";
    public static final Logger LOGGER = LoggerFactory.getLogger("AeronauticSoundFix");

    public SoundDebug(ModContainer container) {
        container.registerConfig(
                ModConfig.Type.CLIENT,
                SoundFixConfig.SPEC,
                "aeronautic_sound_fix-client.toml"
        );

        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (modContainer, parentScreen) -> SoundFixYaclScreen.create(parentScreen)
        );

        LOGGER.info("Aeronautic Sound Fix loaded.");
    }
}