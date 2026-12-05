package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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
public final class ShockwaveCommands {
    private ShockwaveCommands() {
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        for (ShockwaveSettings.Param param : ShockwaveSettings.Param.values()) {
            set.then(Commands.literal(param.key).then(Commands.argument("value", FloatArgumentType.floatArg(param.min, param.max)).executes(ctx -> {
                ShockwaveSettings.set(param, FloatArgumentType.getFloat(ctx, "value"));
                return status(ctx.getSource());
            })));
        }
        LiteralArgumentBuilder<CommandSourceStack> trigger = Commands.literal("trigger");
        for (ShockwaveSettings.Trigger t : ShockwaveSettings.Trigger.values()) {
            trigger.then(Commands.literal(t.key).then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                ShockwaveSettings.setOn(t, BoolArgumentType.getBool(ctx, "on"));
                return status(ctx.getSource());
            })));
        }
        dispatcher.register(Commands.literal("zshock")
                .executes(ctx -> fire(ctx.getSource(), ShockwaveSettings.spec()))
                .then(set)
                .then(trigger)
                .then(Commands.literal("fire")
                        .then(Commands.argument("radius", FloatArgumentType.floatArg(ShockwaveSettings.Param.RADIUS.min, ShockwaveSettings.Param.RADIUS.max))
                                .executes(ctx -> fire(ctx.getSource(), withRadius(FloatArgumentType.getFloat(ctx, "radius"), ShockwaveSettings.get(ShockwaveSettings.Param.DURATION))))
                                .then(Commands.argument("seconds", FloatArgumentType.floatArg(ShockwaveSettings.Param.DURATION.min, ShockwaveSettings.Param.DURATION.max))
                                        .executes(ctx -> fire(ctx.getSource(), withRadius(FloatArgumentType.getFloat(ctx, "radius"), FloatArgumentType.getFloat(ctx, "seconds")))))))
                .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                .then(Commands.literal("reset").executes(ctx -> {
                    ShockwaveSettings.reset();
                    return status(ctx.getSource());
                })));
    }

    private static Shockwave.Spec withRadius(float radius, float seconds) {
        Shockwave.Spec s = ShockwaveSettings.spec();
        return new Shockwave.Spec(radius, seconds, s.ease(), s.opacity(), s.fade(), s.range(), s.volume(), s.pitch(), s.shake());
    }

    private static int fire(CommandSourceStack source, Shockwave.Spec spec) {
        if (!Shockwaves.trigger(spec)) {
            source.sendFailure(Component.literal("Not in a world."));
            return 0;
        }
        return 1;
    }

    private static int status(CommandSourceStack source) {
        StringBuilder text = new StringBuilder("Shockwave:");
        for (ShockwaveSettings.Param p : ShockwaveSettings.Param.values()) {
            text.append(String.format(Locale.ROOT, "\n  %s = %s  (%s; %s to %s)", p.key, trim(ShockwaveSettings.get(p)), p.about, trim(p.min), trim(p.max)));
        }
        text.append("\n  fires by itself on:");
        for (ShockwaveSettings.Trigger t : ShockwaveSettings.Trigger.values()) {
            text.append(String.format(Locale.ROOT, "\n    %s: %s (%s)", t.key, ShockwaveSettings.on(t) ? "on" : "off", t.about));
        }
        String out = text.toString();
        source.sendSuccess(() -> Component.literal(out), false);
        return 1;
    }

    private static String trim(float v) {
        return v == Math.rint(v) ? String.format(Locale.ROOT, "%.0f", v) : String.format(Locale.ROOT, "%.2f", v);
    }
}
