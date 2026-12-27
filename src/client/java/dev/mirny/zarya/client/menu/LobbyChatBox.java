package dev.mirny.zarya.client.menu;

import dev.mirny.zarya.client.chat.ChatLogView;
import dev.mirny.zarya.client.chat.ChatLook;
import dev.mirny.zarya.client.chat.ChatMode;
import dev.mirny.zarya.client.chat.RadioBypass;
import dev.mirny.zarya.common.chat.LobbyChat;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

final class LobbyChatBox {
    private static final int MAX_TYPED = 254;
    private static final int SUGGESTION_GAP = 15;
    private static final float LABEL_SCALE = 0.85f;
    private static final float HINT_SCALE = 0.75f;
    private static final String HINT = "/ COMMAND";
    private static final String PLACEHOLDER = "Type a message";

    private final ChatLogView log = new ChatLogView(e -> LobbyChat.shows(e.category(), e.speaker(), RadioBypass.on()));
    private final Anchor anchor = new Anchor();
    private EditBox input;
    private CommandSuggestions suggestions;
    private boolean typing;
    private int historyPos;
    private String historyBuffer = "";
    private boolean shownBypass;
    private IntermissionScreen.Box box = new IntermissionScreen.Box(0, 0, 0, 0);
    private IntermissionScreen.Box row = new IntermissionScreen.Box(0, 0, 0, 0);
    private float scale = 1f;
    private float ui = 1f;

    private static final class Anchor extends Screen {
        private Anchor() {
            super(Component.empty());
        }
    }

    void init(Minecraft mc, Font font) {
        String kept = input == null ? "" : input.getValue();
        input = new EditBox(font, 0, 0, 100, 12, Component.translatable("chat.editBox"));
        input.setBordered(false);
        input.setMaxLength(MAX_TYPED);
        input.setCanLoseFocus(true);
        input.setValue(kept);
        suggestions = new CommandSuggestions(mc, anchor, input, font, false, false, 1, 10, true, 0xD0000000);
        suggestions.setAllowHiding(false);
        input.setResponder(value -> {
            suggestions.setAllowSuggestions(!value.isEmpty());
            suggestions.updateCommandInfo();
        });
        anchor.setFocused(input);
        input.setFocused(typing);
        historyPos = mc.gui.getChat().getRecentChat().size();
    }

    boolean typing() {
        return typing;
    }

    private void setTyping(boolean on) {
        typing = on;
        input.setFocused(on);
        if (!on) suggestions.hide();
    }

    void layout(float s, IntermissionScreen.Box chat, IntermissionScreen.Box entry, Font font) {
        if (shownBypass != RadioBypass.on()) {
            shownBypass = RadioBypass.on();
            log.refresh();
        }
        ui = s;
        box = chat;
        row = entry;
        scale = Math.max(0.7f, 15 * s / 9f);
        int pad = Math.round(16 * s);
        log.frame(new ChatLogView.Frame(chat.x() + 1, chat.y() + Math.round(8 * s), chat.x() + chat.w(), chat.y() + chat.h() - Math.round(10 * s),
                chat.x() + pad, chat.w() - 2 * pad - 6, scale, Math.round(12 * scale + 2), Math.max(1, Math.round(2 * s)),
                Math.round(7 * s), Math.max(1, Math.round(2 * s))));
        float labelRight = 18 * s + font.width(mode().text()) * scale * LABEL_SCALE + 14 * s;
        input.setX(Math.round(labelRight / scale));
        input.setY(Math.round((entry.y() + entry.h() / 2f) / scale - 4));
        input.setWidth(Math.max(40, Math.round((entry.w() - 18 * s - labelRight) / scale)));
        anchor.width = Math.round(chat.w() / scale);
        anchor.height = (int) ((entry.y() - 2 * s) / scale) + SUGGESTION_GAP;
    }

    private ChatMode.Label mode() {
        return ChatMode.of(LobbyChat.outgoing(input.getValue(), RadioBypass.on()));
    }

    private double localX(double x) {
        return (x - box.x()) / scale;
    }

    private double localY(double y) {
        return y / scale;
    }

    void render(GuiGraphics g, Font font, int mouseX, int mouseY, float partial) {
        log.render(g, font);
        ChatMode.Label mode = mode();
        float middle = row.y() + row.h() / 2f;
        text(g, font, mode.text(), row.x() + 18 * ui, middle - 3 * scale, scale * LABEL_SCALE, 0xFF000000 | mode.colour());
        boolean empty = input.getValue().isEmpty();
        if (empty) {
            float small = scale * HINT_SCALE;
            text(g, font, HINT, row.x() + row.w() - 18 * ui - font.width(HINT) * small, middle - 3 * scale, small, 0xFF000000 | ChatLook.TIME);
        }
        g.pose().pushPose();
        g.pose().translate(box.x(), 0, 0);
        g.pose().scale(scale, scale, 1f);
        if (empty && !typing) g.drawString(font, PLACEHOLDER, input.getX(), input.getY(), 0xFF8F8A80, true);
        else input.render(g, (int) localX(mouseX), (int) localY(mouseY), partial);
        if (typing) {
            g.pose().translate(0, 0, 200);
            suggestions.render(g, (int) localX(mouseX), (int) localY(mouseY));
        }
        g.pose().popPose();
    }

    private static void text(GuiGraphics g, Font font, String text, float x, float y, float scale, int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, text, 0, 0, colour, true);
        g.pose().popPose();
    }

    Style styleAt(Font font, double x, double y) {
        return log.styleAt(font, x, y);
    }

    void startTyping(String first) {
        setTyping(true);
        if (!first.isEmpty()) input.insertText(first);
    }

    void insert(String text, boolean overwrite) {
        setTyping(true);
        if (overwrite) input.setValue(text);
        else input.insertText(text);
    }

    boolean charTyped(char c, int modifiers) {
        return input.charTyped(c, modifiers);
    }

    boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_PAGE_UP || key == GLFW.GLFW_KEY_PAGE_DOWN) {
            log.page(key == GLFW.GLFW_KEY_PAGE_UP ? 1 : -1);
            return true;
        }
        if (!typing) return false;
        if (suggestions.keyPressed(key, scan, modifiers)) return true;
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> setTyping(false);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                send();
                setTyping(false);
            }
            case GLFW.GLFW_KEY_UP -> history(-1);
            case GLFW.GLFW_KEY_DOWN -> history(1);
            default -> input.keyPressed(key, scan, modifiers);
        }
        return true;
    }

    private void history(int step) {
        List<String> recent = List.copyOf(Minecraft.getInstance().gui.getChat().getRecentChat());
        int next = Mth.clamp(historyPos + step, 0, recent.size());
        if (next == historyPos) return;
        if (historyPos >= recent.size()) historyBuffer = input.getValue();
        input.setValue(next == recent.size() ? historyBuffer : recent.get(next));
        suggestions.setAllowSuggestions(false);
        historyPos = next;
    }

    private void send() {
        Minecraft mc = Minecraft.getInstance();
        String typed = StringUtil.trimChatMessage(StringUtils.normalizeSpace(input.getValue().trim()));
        input.setValue("");
        if (typed.isEmpty() || mc.player == null) return;
        String out = LobbyChat.outgoing(typed, RadioBypass.on());
        mc.gui.getChat().addRecentChat(out);
        historyPos = mc.gui.getChat().getRecentChat().size();
        historyBuffer = "";
        if (out.startsWith("/")) mc.player.connection.sendCommand(out.substring(1));
        else mc.player.connection.sendChat(out);
        log.toNewest();
    }

    boolean mouseClicked(double x, double y, int button) {
        if (typing && suggestions.mouseClicked(localX(x), localY(y), button)) return true;
        boolean onRow = row.has(x, y);
        if (button != 0) return false;
        setTyping(onRow);
        if (!onRow) return false;
        input.mouseClicked(localX(x), localY(y), button);
        return true;
    }

    boolean mouseScrolled(double x, double y, double amount) {
        double step = Mth.clamp(amount, -1.0, 1.0);
        if (typing && suggestions.isVisible()) return suggestions.keyPressed(step > 0 ? GLFW.GLFW_KEY_UP : GLFW.GLFW_KEY_DOWN, 0, 0);
        if (!box.has(x, y)) return false;
        log.scrollNotches(step);
        return true;
    }
}
