package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.ShutdownTimeline;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class FailureEffects {
    private static double lastAge = -1;
    private static boolean seen;
    private static double lastShutdown = -1;
    private static boolean seenShutdown;

    private FailureEffects() {
    }

    public static void tick() {
        tickShutdown();
        double age = ClientState.failAge();
        if (age < 0) {
            lastAge = -1;
            seen = false;
            return;
        }

        if (!seen) {
            seen = true;
            lastAge = age < 1 ? -1 : age;
        }
        if (lastAge < ReactorConstants.FAIL_FLASH_AT && age >= ReactorConstants.FAIL_FLASH_AT) {
            play(ModSounds.CORE_SHOCKWAVE.get());
        }
        double fadeStart = ReactorConstants.FAIL_FLASH_AT + ReactorConstants.FAIL_WHITE_HOLD;
        if (lastAge < fadeStart && age >= fadeStart) play(ModSounds.EAR_RINGING.get());
        lastAge = age;
    }

    private static void tickShutdown() {
        double age = ClientState.shutdownAge();
        if (age < 0 || !ClientState.get().cblStuck()) {
            lastShutdown = -1;
            seenShutdown = false;
            return;
        }
        if (!seenShutdown) {
            seenShutdown = true;
            lastShutdown = age < ShutdownTimeline.WHITE_AT + 1 ? -1 : age;
        }
        if (lastShutdown < ShutdownTimeline.WHITE_AT && age >= ShutdownTimeline.WHITE_AT) play(ModSounds.CORE_SHOCKWAVE.get());
        double fadeStart = ShutdownTimeline.WHITE_AT + ReactorConstants.FAIL_WHITE_HOLD;
        if (lastShutdown < fadeStart && age >= fadeStart) play(ModSounds.EAR_RINGING.get());
        lastShutdown = age;
    }

    private static double shutdownFlash() {
        double age = ClientState.shutdownAge();
        return age < 0 || !ClientState.get().cblStuck() ? 0 : ShutdownTimeline.flashAlpha(age);
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        double age = ClientState.failAge();
        double alpha = Math.max(Math.max(Math.max(age < 0 ? 0 : ReactorConstants.flashAlpha(age), StartupEffects.flashAlpha()), CollapseEffects.flashAlpha()), shutdownFlash());
        if (alpha <= 0.004) return;
        int a = (int) Math.round(alpha * 255);
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), (a << 24) | 0xFFFFFF);
    }

    public static void reset() {
        lastAge = -1;
        seen = false;
        lastShutdown = -1;
        seenShutdown = false;
    }

    static void play(SoundEvent event) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(event.getLocation(), SoundSource.MASTER,
                1.0F, 1.0F, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }
}
