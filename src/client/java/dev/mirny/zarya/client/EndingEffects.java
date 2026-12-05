package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.Meltdown;
import dev.mirny.zarya.common.Outcome;
import dev.mirny.zarya.common.CollapseEnding;
import dev.mirny.zarya.common.Snapshot;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class EndingEffects {
    private static volatile double fov = CollapseEnding.DEFAULT_STRETCH_FOV;
    private static volatile double forcedStretch = Double.NaN;
    private static volatile double forcedBlack = Double.NaN;

    private EndingEffects() {
    }

    public static double stretch() {
        if (!Double.isNaN(forcedStretch)) return forcedStretch;
        double clock = CoreSettings.clock();
        if (!Double.isNaN(clock)) return CollapseEnding.stretch(clock);
        Snapshot s = ClientState.get();
        if (s.meltdown() != Meltdown.P4.ordinal() || s.outcome() != Outcome.NONE.ordinal()) return 0;
        return CollapseEnding.stretch(ClientState.p4Clock());
    }

    public static double black() {
        if (!Double.isNaN(forcedBlack)) return forcedBlack;
        return CollapseEnding.black(ClientState.endAge());
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        double alpha = black();
        if (alpha <= 0.004) return;
        int a = (int) Math.round(Math.min(1, alpha) * 255);
        graphics.fill(RenderType.guiOverlay(), 0, 0, graphics.guiWidth(), graphics.guiHeight(), a << 24);
    }

    public static void reset() {
        forcedStretch = Double.NaN;
        forcedBlack = Double.NaN;
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        double s = stretch();
        if (s <= 0) return;
        double base = event.getFOV();
        event.setFOV(base + (Math.max(base, fov) - base) * s);
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zending")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("fov").then(Commands.argument("degrees", DoubleArgumentType.doubleArg(30, 175)).executes(ctx -> {
                    fov = DoubleArgumentType.getDouble(ctx, "degrees");
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("stretch")
                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                            forcedStretch = FloatArgumentType.getFloat(ctx, "amount");
                            return status(ctx.getSource());
                        }))
                        .then(Commands.literal("auto").executes(ctx -> {
                            forcedStretch = Double.NaN;
                            return status(ctx.getSource());
                        })))
                .then(Commands.literal("black")
                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                            forcedBlack = FloatArgumentType.getFloat(ctx, "amount");
                            return status(ctx.getSource());
                        }))
                        .then(Commands.literal("auto").executes(ctx -> {
                            forcedBlack = Double.NaN;
                            return status(ctx.getSource());
                        })))
                .then(Commands.literal("auto").executes(ctx -> {
                    reset();
                    return status(ctx.getSource());
                })));
    }

    private static int status(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal(String.format(Locale.ROOT, "Ending: stretch %s, black %s, widest FOV %.0f degrees. Without a forced value the stretch follows the phase 4 clock (or /zcore clock).",
                Double.isNaN(forcedStretch) ? String.format(Locale.ROOT, "auto (%.2f)", stretch()) : String.format(Locale.ROOT, "forced %.2f", forcedStretch),
                Double.isNaN(forcedBlack) ? String.format(Locale.ROOT, "auto (%.2f)", black()) : String.format(Locale.ROOT, "forced %.2f", forcedBlack),
                fov)), false);
        return 1;
    }
}
