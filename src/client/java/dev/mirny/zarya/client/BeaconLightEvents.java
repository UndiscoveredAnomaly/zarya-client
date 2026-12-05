package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.mirny.zarya.ZaryaMod;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class BeaconLightEvents {
    private BeaconLightEvents() {
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zlight")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("on").then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                    BeaconLightSettings.setEnabled(BoolArgumentType.getBool(ctx, "on"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("gain").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 40F)).executes(ctx -> {
                    BeaconLightSettings.setGain(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("peak").then(Commands.argument("value", FloatArgumentType.floatArg(0.5F, 6F)).executes(ctx -> {
                    BeaconLightSettings.setPeak(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("floor").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 1F)).executes(ctx -> {
                    BeaconLightSettings.setFloor(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("range").then(Commands.argument("blocks", FloatArgumentType.floatArg(2F, BeaconLightMath.RADIUS)).executes(ctx -> {
                    BeaconLightSettings.setRange(FloatArgumentType.getFloat(ctx, "blocks"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("beam").then(Commands.argument("degrees", FloatArgumentType.floatArg(3F, 40F)).executes(ctx -> {
                    BeaconLightSettings.setBeam(FloatArgumentType.getFloat(ctx, "degrees"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("spread").then(Commands.argument("degrees", FloatArgumentType.floatArg(10F, 80F)).executes(ctx -> {
                    BeaconLightSettings.setSpread(FloatArgumentType.getFloat(ctx, "degrees"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("ambient").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 0.5F)).executes(ctx -> {
                    BeaconLightSettings.setAmbient(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("blend").then(Commands.argument("mode", StringArgumentType.word())
                        .suggests((ctx, b) -> {
                            for (BeaconLightSettings.Blend mode : BeaconLightSettings.Blend.values()) b.suggest(mode.name().toLowerCase(Locale.ROOT));
                            return b.buildFuture();
                        })
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "mode").toUpperCase(Locale.ROOT);
                            try {
                                BeaconLightSettings.setBlend(BeaconLightSettings.Blend.valueOf(name));
                            } catch (IllegalArgumentException e) {
                                ctx.getSource().sendFailure(Component.literal("Blend is multiply, screen or add."));
                                return 0;
                            }
                            return status(ctx.getSource());
                        })))
                .then(Commands.literal("debug").then(Commands.argument("mode", IntegerArgumentType.integer(0, 4)).executes(ctx -> {
                    BeaconLightSettings.setDebug(IntegerArgumentType.getInteger(ctx, "mode"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("reset").executes(ctx -> {
                    BeaconLightSettings.reset();
                    return status(ctx.getSource());
                })));
    }

    private static int status(CommandSourceStack source) {
        String text = BeaconLights.status();
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
