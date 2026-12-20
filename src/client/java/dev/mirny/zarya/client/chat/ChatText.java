package dev.mirny.zarya.client.chat;

import dev.mirny.zarya.common.chat.RankTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public final class ChatText {
    private ChatText() {
    }

    private static Style colour(int rgb) {
        return Style.EMPTY.withColor(TextColor.fromRgb(rgb));
    }

    private static MutableComponent part(String text, Style style) {
        return Component.literal(text).withStyle(style);
    }

    private static void appendRankTag(MutableComponent out, String tag) {
        RankTag.Decoded rank = RankTag.decode(tag);
        if (rank != null) out.append(part("[" + rank.text() + "] ", colour(rank.color())));
    }

    public static Component build(ChatEntry e, boolean withTime) {
        MutableComponent out = Component.empty();
        if (withTime) out.append(part(e.time() + " ", colour(ChatLook.TIME)));
        int body = ChatLook.bodyColour(e);
        switch (e.category()) {
            case SAY -> {
                out.append(part(e.speaker(), colour(ChatLook.WHITE)));
                out.append(part(": " + e.text(), colour(body)));
            }
            case WHISPER -> {
                Style italic = colour(body).withItalic(true);
                out.append(part(e.speaker(), colour(ChatLook.WHITE).withItalic(true)));
                out.append(part(" (whispers) " + e.text(), italic));
            }
            case EMOTE -> {
                Style italic = colour(body).withItalic(true);
                out.append(part("*" + e.speaker() + " " + e.text() + "*", italic));
            }
            case LOOC, OOC -> {
                out.append(part("(" + ChatLook.label(e.category()) + ") ", colour(body)));
                appendRankTag(out, e.tag());
                out.append(part(e.speaker() + ": " + e.text(), colour(body)));
            }
            case RADIO -> {
                Style style = colour(body);
                out.append(part("[" + e.channel().label().toUpperCase(java.util.Locale.ROOT) + "] ", style));
                out.append(part(e.speaker(), style.withBold(true)));
                out.append(part(": " + e.text(), style));
            }
            case DATUM -> {
                if (e.rich() != null) {
                    out.append(e.rich());
                    break;
                }
                out.append(part("[" + e.tag() + "] ", colour(ChatLook.DATUM_TAG)));
                out.append(part(e.text(), colour(body)));
            }
            case STAFF -> {
                Style style = colour(body);
                out.append(part("[STAFF] ", style));
                appendRankTag(out, e.tag());
                out.append(part(e.speaker(), style.withBold(true)));
                out.append(part(": " + e.text(), style));
            }
            case SYSTEM -> {
                if (e.rich() != null) out.append(Component.empty().withStyle(colour(body)).append(e.rich()));
                else out.append(part(e.text(), colour(body)));
            }
        }
        return out;
    }
}
