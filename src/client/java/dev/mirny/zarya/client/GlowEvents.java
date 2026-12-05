package dev.mirny.zarya.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import dev.mirny.zarya.ZaryaMod;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class GlowEvents {
    private GlowEvents() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            Glow.beginFrame();
            Lens.beginFrame();
            BeaconLights.beginFrame();
            CoreLights.beginFrame();
            CoreVolume.beginFrame();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            BeaconLights.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            CoreLights.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            CoreVolume.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Glow.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Lens.run(event.getModelViewMatrix(), event.getProjectionMatrix());
            Glow.runLate(event.getModelViewMatrix(), event.getProjectionMatrix());
        }
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zglow")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("gain").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 20F)).executes(ctx -> {
                    GlowSettings.setGain(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("radius").then(Commands.argument("value", FloatArgumentType.floatArg(0.25F, 4F)).executes(ctx -> {
                    GlowSettings.setRadius(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("test").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                    GlowSettings.setTest(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("depth").then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                    GlowSettings.setDepthTest(BoolArgumentType.getBool(ctx, "on"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("margin").then(Commands.argument("value", FloatArgumentType.floatArg(0.05F, 20F)).executes(ctx -> {
                    GlowSettings.setMargin(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("reset").executes(ctx -> {
                    GlowSettings.reset();
                    return status(ctx.getSource());
                })));
    }

    private static int status(CommandSourceStack source) {
        String text = String.format(Locale.ROOT, "Glow: gain %.2f, radius %.2f, test %.2f (0 is off), depth test %s (%s), margin %.2f",
                GlowSettings.gain(), GlowSettings.radius(), GlowSettings.test(), GlowSettings.depthTest() ? "on" : "off",
                ShaderPacks.inUse() ? "shader pack: sampled with a margin" : "no shader pack: hardware", GlowSettings.margin());
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
