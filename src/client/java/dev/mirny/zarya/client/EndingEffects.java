package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.CollapseEnding;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class EndingEffects {
    private static final double FOV = CollapseEnding.DEFAULT_STRETCH_FOV;

    private EndingEffects() {
    }

    public static double stretch() {
        double clock = CoreSettings.clock();
        if (!Double.isNaN(clock)) return CollapseEnding.stretch(clock);
        Snapshot s = ClientState.get();
        if (s.meltdown() != Meltdown.P4.ordinal() || s.outcome() != Outcome.NONE.ordinal()) return 0;
        return CollapseEnding.stretch(ClientState.p4Clock());
    }

    public static double black() {
        return CollapseEnding.black(ClientState.endAge());
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        int blast = NukeClient.blastColour();
        if (blast != 0) graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), blast);
        double alpha = black();
        if (alpha <= 0.004) return;
        int a = (int) Math.round(Math.min(1, alpha) * 255);
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), a << 24);
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        double s = stretch();
        if (s <= 0) return;
        double base = event.getFOV();
        event.setFOV(base + (Math.max(base, FOV) - base) * s);
    }
}
