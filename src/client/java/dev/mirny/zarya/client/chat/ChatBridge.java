package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.chat.ChatCategory;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ChatBridge {
    private ChatBridge() {
    }

    @SubscribeEvent
    public static void onChat(ClientChatReceivedEvent event) {
        long now = System.currentTimeMillis();
        String time = ChatClock.label();
        if (event instanceof ClientChatReceivedEvent.Player player) {
            String speaker = event.getBoundChatType().name().getString();
            ChatLog.add(ChatEntry.speech(ChatCategory.SAY, speaker, player.getPlayerChatMessage().decoratedContent().getString(), time, now));
            return;
        }
        if (event instanceof ClientChatReceivedEvent.System system && system.isOverlay()) return;
        ComponentContents contents = event.getMessage().getContents();
        if (contents instanceof TranslatableContents translatable && ChatClassifier.joinOrLeave(translatable.getKey())) return;
        ChatLog.add(ChatClassifier.system(event.getMessage().getString(), time, now));
    }
}
