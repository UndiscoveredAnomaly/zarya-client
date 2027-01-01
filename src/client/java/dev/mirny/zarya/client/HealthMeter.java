package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.mirny.zarya.common.BodyVitals;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;

public final class HealthMeter {
    private static final ResourceLocation FOOD_ICON = ResourceLocation.withDefaultNamespace("hud/food_full");
    private static final ResourceLocation ARMOR_ICON = ResourceLocation.withDefaultNamespace("hud/armor_full");
    private static final ResourceLocation AIR_ICON = ResourceLocation.withDefaultNamespace("hud/air");
    private static final int HALF_HOTBAR = 91;
    private static final int LIFT = 8;
    private static final int SPACE = 2;
    private static final double FULL = 20;
    private static final double HIT_SECONDS = 0.45;
    private static final double SMALLEST_HIT = 2;

    private static HeartTrace trace;
    private static long last;
    private static double clock;
    private static double health = Double.NaN;
    private static double hit;

    private HealthMeter() {
    }

    static void clear() {
        trace = null;
        health = Double.NaN;
        hit = 0;
    }

    private static LocalPlayer shown(Minecraft mc) {
        if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer() || mc.getCameraEntity() != mc.player) return null;
        return mc.player;
    }

    public static void heart(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = shown(mc);
        if (player == null) {
            clear();
            return;
        }
        BodyVitals vitals = BodyVitalsClient.of(player.getUUID());
        if (ScreenEffects.denial()) {
            pulse(g, BodyVitals.MAX_HEALTH, BodyVitals.STABLE, false);
            return;
        }
        double now = vitals == null ? player.getHealth() / player.getMaxHealth() * BodyVitals.MAX_HEALTH : vitals.health();
        pulse(g, now, vitals == null ? BodyVitals.STABLE : vitals.state(), vitals != null && vitals.heartStopped());
    }

    static void corpse(GuiGraphics g, LocalPlayer player) {
        BodyVitals vitals = BodyVitalsClient.of(player.getUUID());
        pulse(g, vitals == null ? 0 : vitals.health(), vitals == null ? BodyVitals.DEAD : vitals.state(), vitals == null || vitals.heartStopped());
        food(g, player);
    }

    private static void pulse(GuiGraphics g, double now, String state, boolean stopped) {
        Minecraft mc = Minecraft.getInstance();
        HeartRhythm rhythm = HeartRhythm.of(now, state, stopped);
        long time = Util.getMillis();
        double seconds = trace == null || mc.isPaused() ? 0 : (time - last) / 1000.0;
        last = time;
        if (trace == null) trace = new HeartTrace(rhythm);
        trace.advance(seconds, rhythm);
        clock += seconds;
        hit = Math.max(0, hit - seconds / HIT_SECONDS);
        if (health - now >= SMALLEST_HIT) hit = 1;
        health = now;
        int x = g.guiWidth() / 2 - HALF_HOTBAR;
        int y = g.guiHeight() - mc.gui.leftHeight + LIFT - HealthMeterPaint.HEIGHT;
        g.drawManaged(() -> HealthMeterPaint.heart(canvas(g), x, y, trace, rhythm, rhythm.lit(clock), hit));
        mc.gui.leftHeight += HealthMeterPaint.HEIGHT + SPACE;
    }

    public static void hunger(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = shown(mc);
        if (player != null) food(g, player);
    }

    private static void food(GuiGraphics g, LocalPlayer player) {
        strip(g, false, HealthMeterPaint.HEIGHT, player.getFoodData().getFoodLevel() / FULL, HealthMeterPaint.FOOD, FOOD_ICON);
    }

    public static void armor(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = shown(mc);
        if (player == null || player.getArmorValue() <= 0) return;
        strip(g, true, HealthMeterPaint.THIN, player.getArmorValue() / FULL, HealthMeterPaint.ARMOR, ARMOR_ICON);
    }

    public static void air(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = shown(mc);
        if (player == null || !player.isEyeInFluid(FluidTags.WATER) && player.getAirSupply() >= player.getMaxAirSupply()) return;
        strip(g, false, HealthMeterPaint.THIN, player.getAirSupply() / (double) player.getMaxAirSupply(), HealthMeterPaint.AIR, AIR_ICON);
    }

    private static void strip(GuiGraphics g, boolean left, int height, double share, int colour, ResourceLocation icon) {
        Gui gui = Minecraft.getInstance().gui;
        int x = g.guiWidth() / 2 + (left ? -HALF_HOTBAR : HALF_HOTBAR - HealthMeterPaint.WIDTH);
        int y = g.guiHeight() - (left ? gui.leftHeight : gui.rightHeight) + LIFT - height;
        g.drawManaged(() -> HealthMeterPaint.strip(canvas(g), x, y, height, share, colour, left));
        RenderSystem.enableBlend();
        g.blitSprite(icon, left ? x + 2 : x + HealthMeterPaint.WIDTH - HealthMeterPaint.ICON - 2, y + (height - HealthMeterPaint.ICON) / 2, HealthMeterPaint.ICON, HealthMeterPaint.ICON);
        RenderSystem.disableBlend();
        if (left) gui.leftHeight += height + SPACE;
        else gui.rightHeight += height + SPACE;
    }

    private static HealthMeterPaint.Canvas canvas(GuiGraphics g) {
        return (left, top, width, height, colour) -> g.fill(left, top, left + width, top + height, colour);
    }
}
