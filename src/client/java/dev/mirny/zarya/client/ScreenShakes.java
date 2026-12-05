package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import dev.mirny.zarya.ZaryaMod;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ScreenShakes {
    static final ScreenShake.Spec TEST = new ScreenShake.Spec(2.5F, 1.5F, 14F, 2F);

    private static final ScreenShake ENGINE = new ScreenShake();
    private static final float[] TURN = new float[3];
    private static volatile boolean enabled = true;
    private static volatile float scale = 1F;

    private ScreenShakes() {
    }

    public static void shake(ScreenShake.Spec spec, double scale) {
        if (!enabled) return;
        ENGINE.add(spec, scale * ScreenShakes.scale, now());
    }

    public static boolean enabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) ENGINE.clear();
    }

    public static float scale() {
        return scale;
    }

    public static void setScale(float value) {
        scale = Math.max(0F, Math.min(2F, value));
    }

    public static void reset() {
        ENGINE.clear();
    }

    private static double now() {
        return System.nanoTime() / 1e9;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (ENGINE.count() == 0) return;
        ENGINE.sample(now(), TURN);
        event.setPitch(event.getPitch() + TURN[0]);
        event.setYaw(event.getYaw() + TURN[1]);
        event.setRoll(event.getRoll() + TURN[2]);
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zshake")
                .executes(ctx -> fire(ctx.getSource(), TEST))
                .then(Commands.literal("scale").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 2F)).executes(ctx -> {
                    setScale(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("enabled").then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> {
                    setEnabled(BoolArgumentType.getBool(ctx, "on"));
                    return status(ctx.getSource());
                })))
                .then(Commands.argument("amplitude", FloatArgumentType.floatArg(0F, 12F))
                        .executes(ctx -> fire(ctx.getSource(), new ScreenShake.Spec(FloatArgumentType.getFloat(ctx, "amplitude"),
                                TEST.duration(), TEST.frequency(), TEST.decay())))
                        .then(Commands.argument("seconds", FloatArgumentType.floatArg(0.1F, 30F))
                                .executes(ctx -> fire(ctx.getSource(), new ScreenShake.Spec(FloatArgumentType.getFloat(ctx, "amplitude"),
                                        FloatArgumentType.getFloat(ctx, "seconds"), TEST.frequency(), TEST.decay())))
                                .then(Commands.argument("hertz", FloatArgumentType.floatArg(0.5F, 60F))
                                        .executes(ctx -> fire(ctx.getSource(), new ScreenShake.Spec(FloatArgumentType.getFloat(ctx, "amplitude"),
                                                FloatArgumentType.getFloat(ctx, "seconds"), FloatArgumentType.getFloat(ctx, "hertz"), TEST.decay())))
                                        .then(Commands.argument("decay", FloatArgumentType.floatArg(0.1F, 8F)).executes(ctx -> fire(ctx.getSource(),
                                                new ScreenShake.Spec(FloatArgumentType.getFloat(ctx, "amplitude"), FloatArgumentType.getFloat(ctx, "seconds"),
                                                        FloatArgumentType.getFloat(ctx, "hertz"), FloatArgumentType.getFloat(ctx, "decay")))))))));
    }

    private static int fire(CommandSourceStack source, ScreenShake.Spec spec) {
        shake(spec, 1);
        return status(source);
    }

    private static int status(CommandSourceStack source) {
        String text = String.format(Locale.ROOT, "Screen shake: %s, scale %.2f (a test shake is /zshake [amplitude [seconds [hertz [decay]]]], now %.1f degrees, %.1f s, %.0f Hz, decay %.1f)",
                enabled ? "on" : "off", scale, TEST.amplitude(), TEST.duration(), TEST.frequency(), TEST.decay());
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
