package dev.mirny.zarya.client.chat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.chat.ChatCategory;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ChatCommands {
    private ChatCommands() {
    }

    @SubscribeEvent
    public static void onRegister(RegisterClientCommandsEvent event) {
        register(event.getDispatcher());
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("zchat")
                .then(Commands.literal("sample").executes(ctx -> {
                    for (ChatEntry entry : ChatSamples.lines(ChatClock.label(), System.currentTimeMillis())) ChatLog.add(entry);
                    return 1;
                }))
                .then(Commands.literal("linger").then(Commands.argument("seconds", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0)).executes(ctx -> {
                    ChatSettings.setLinger(com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "seconds"));
                    return 1;
                })))
                .then(Commands.literal("backing").then(Commands.argument("strength", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0, 1)).executes(ctx -> {
                    ChatSettings.setBacking(com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(ctx, "strength"));
                    return 1;
                })))
                .then(Commands.literal("reset").executes(ctx -> {
                    ChatSettings.reset();
                    return 1;
                }))
                .then(Commands.literal("clear").executes(ctx -> {
                    ChatLog.clear();
                    return 1;
                }))
                .then(Commands.literal("add")
                        .then(Commands.argument("category", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(ChatCategory.values()).map(c -> c.name().toLowerCase(Locale.ROOT)), builder))
                                .then(Commands.argument("text", StringArgumentType.greedyString()).executes(ctx -> {
                                    ChatCategory category;
                                    try {
                                        category = ChatCategory.valueOf(StringArgumentType.getString(ctx, "category").toUpperCase(Locale.ROOT));
                                    } catch (IllegalArgumentException e) {
                                        return 0;
                                    }
                                    String text = StringArgumentType.getString(ctx, "text");
                                    long now = System.currentTimeMillis();
                                    String time = ChatClock.label();
                                    ChatLog.add(switch (category) {
                                        case DATUM -> ChatEntry.datum("DATUM | NOTICE", text, false, time, now);
                                        case SYSTEM -> ChatEntry.system(text, time, now);
                                        case RADIO -> ChatEntry.radio(dev.mirny.zarya.common.chat.RadioChannel.COMMON, "Test", text, false, time, now);
                                        default -> ChatEntry.speech(category, "Test", text, time, now);
                                    });
                                    return 1;
                                })))));
    }
}
