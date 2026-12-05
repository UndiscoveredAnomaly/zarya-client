package dev.mirny.zarya.client;

import com.mojang.brigadier.CommandDispatcher;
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

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class CblCommands {
    private CblCommands() {
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zcbl")
                .executes(ctx -> status(ctx.getSource()))
                .then(Commands.literal("scale").then(Commands.argument("value", FloatArgumentType.floatArg(0.1F, 5F)).executes(ctx -> {
                    CblSettings.setScale(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("bloom").then(Commands.argument("value", FloatArgumentType.floatArg(0F, 5F)).executes(ctx -> {
                    CblSettings.setBloom(FloatArgumentType.getFloat(ctx, "value"));
                    return status(ctx.getSource());
                })))
                .then(Commands.literal("test")
                        .then(Commands.argument("power", FloatArgumentType.floatArg(0F, 100F)).executes(ctx -> {
                            CblSettings.setTest(FloatArgumentType.getFloat(ctx, "power"), 0F);
                            return status(ctx.getSource());
                        }).then(Commands.argument("heat", FloatArgumentType.floatArg(0F, 100F)).executes(ctx -> {
                            CblSettings.setTest(FloatArgumentType.getFloat(ctx, "power"), FloatArgumentType.getFloat(ctx, "heat"));
                            return status(ctx.getSource());
                        }))))
                .then(Commands.literal("auto").executes(ctx -> {
                    CblSettings.clearTest();
                    return status(ctx.getSource());
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    CblSettings.reset();
                    return status(ctx.getSource());
                })));
    }

    private static int status(CommandSourceStack source) {
        float power = CblSettings.testPower();
        String test = power < 0 ? "off (the lasers follow the reactor)"
                : String.format(Locale.ROOT, "every laser lit at power %.0f, heat %.0f", power, CblSettings.testHeat());
        String text = String.format(Locale.ROOT, "CBL beams: scale %.2f, bloom %.2f, test %s", CblSettings.scale(), CblSettings.bloom(), test);
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
