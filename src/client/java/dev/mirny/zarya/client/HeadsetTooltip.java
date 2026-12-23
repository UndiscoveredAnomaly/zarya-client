package dev.mirny.zarya.client;

import com.mojang.datafixers.util.Either;
import dev.mirny.zarya.client.chat.ChatLook;
import dev.mirny.zarya.common.chat.RadioAccess;
import dev.mirny.zarya.common.chat.RadioChannel;
import dev.mirny.zarya.item.HeadsetItem;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

public final class HeadsetTooltip {
    private HeadsetTooltip() {
    }

    public static void gather(RenderTooltipEvent.GatherComponents event) {
        if (!(event.getItemStack().getItem() instanceof HeadsetItem)) return;
        var lines = event.getTooltipElements();
        int at = Math.min(2, lines.size());
        for (RadioChannel channel : RadioAccess.listed(HeadsetItem.keys(event.getItemStack()))) {
            lines.add(at++, Either.left(Component.literal(RadioAccess.prefix(channel) + " - " + channel.label())
                    .withColor(ChatLook.channelColour(channel))));
        }
    }
}
