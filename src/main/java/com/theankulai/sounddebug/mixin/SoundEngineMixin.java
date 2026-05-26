package com.theankulai.sounddebug.mixin;

import com.theankulai.sounddebug.SoundDebug;
import com.theankulai.sounddebug.SoundFixConfig;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {

    @Unique
    private static final Map<String, Integer> sounddebug$allowedCounts = new HashMap<>();

    @Unique
    private static final Map<String, Integer> sounddebug$blockedCounts = new HashMap<>();

    @Unique
    private static long sounddebug$lastDumpTime = System.currentTimeMillis();

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void sounddebug$handleSound(SoundInstance sound, CallbackInfo ci) {
        try {
            if (sound == null) return;

            ResourceLocation id = sound.getLocation();
            if (id == null) return;

            String idString = id.toString();

            // Получаем текущий режим работы из конфига
            SoundFixConfig.Mode mode = SoundFixConfig.MODE.get();
            List<? extends String> blockedSounds = SoundFixConfig.BLOCKED_SOUNDS.get();
            boolean logAllowed = SoundFixConfig.LOG_ALLOWED_SOUNDS.get();
            boolean logBlocked = SoundFixConfig.LOG_BLOCKED_SOUNDS.get();
            long intervalMs = SoundFixConfig.LOG_INTERVAL_SECONDS.get() * 1000L;

            // Блокируем звук, если он в списке заблокированных и режим подразумевает блокировку
            if ((mode == SoundFixConfig.Mode.BLOCK_ONLY || mode == SoundFixConfig.Mode.LOG_AND_BLOCK)
                    && blockedSounds.contains(idString)) {

                if (logBlocked || mode == SoundFixConfig.Mode.LOG_AND_BLOCK) {
                    sounddebug$blockedCounts.merge(idString, 1, Integer::sum);
                    sounddebug$dumpIfNeeded(intervalMs);
                }

                ci.cancel();
                return;
            }

            // Логируем все звуки, если выбран режим LOG_ONLY или LOG_AND_BLOCK
            if (mode == SoundFixConfig.Mode.LOG_ONLY || mode == SoundFixConfig.Mode.LOG_AND_BLOCK) {
                SoundSource source = sound.getSource();
                String sourceName = source == null ? "UNKNOWN" : source.toString();
                String key = idString + " | source=" + sourceName;

                if (logAllowed) {
                    sounddebug$allowedCounts.merge(key, 1, Integer::sum);
                    sounddebug$dumpIfNeeded(intervalMs);
                }
            }
        } catch (Throwable t) {
            SoundDebug.LOGGER.warn("SoundFixMixin failed: {}", t.toString());
        }
    }

    @Unique
    private static void sounddebug$dumpIfNeeded(long intervalMs) {
        long now = System.currentTimeMillis();
        if (now - sounddebug$lastDumpTime < intervalMs) return;

        sounddebug$lastDumpTime = now;
        sounddebug$dumpStats();
    }

    @Unique
    private static void sounddebug$dumpStats() {
        if (sounddebug$blockedCounts.isEmpty() && sounddebug$allowedCounts.isEmpty()) return;

        SoundDebug.LOGGER.warn("========== Aeronautics Sound Fix: sound stats ==========");

        if (!sounddebug$blockedCounts.isEmpty()) {
            SoundDebug.LOGGER.warn("---- Blocked sounds ----");
            sounddebug$blockedCounts.forEach((id, count) ->
                    SoundDebug.LOGGER.warn("{}x BLOCKED | {}", count, id));
        }

        if (!sounddebug$allowedCounts.isEmpty()) {
            SoundDebug.LOGGER.warn("---- Top allowed sounds ----");
            sounddebug$allowedCounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(30)
                    .forEach(entry -> SoundDebug.LOGGER.warn("{}x | {}", entry.getValue(), entry.getKey()));
        }

        SoundDebug.LOGGER.warn("=========================================================");

        sounddebug$blockedCounts.clear();
        sounddebug$allowedCounts.clear();
    }
}