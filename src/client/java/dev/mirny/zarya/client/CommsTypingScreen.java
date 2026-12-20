package dev.mirny.zarya.client;

import dev.mirny.zarya.access.IdCardRules;
import dev.mirny.zarya.block.CommsConsoleBE;
import dev.mirny.zarya.client.comms.CommsPages;
import dev.mirny.zarya.comms.BannerTiming;
import dev.mirny.zarya.comms.CommsScreenState;
import net.minecraft.util.StringUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class CommsTypingScreen extends Screen {
    private final BlockPos pos;
    private final CommsPages.Model model;

    public CommsTypingScreen(BlockPos pos) {
        super(Component.empty());
        this.pos = pos;
        this.model = CommsClientState.slot(pos).model;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        GLFW.glfwSetInputMode(mc.getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        boolean live = mc.player != null && mc.level != null
                && mc.level.getBlockEntity(pos) instanceof CommsConsoleBE be
                && be.screen(mc.level.getGameTime()) == CommsScreenState.ONLINE
                && mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 36;
        if (!live) onClose();
    }

    @Override
    public void removed() {
        if (model.modal != CommsPages.Modal.NONE && model.modal != CommsPages.Modal.CONFIRM) {
            model.modal = CommsPages.Modal.NONE;
            model.text = "";
        }
    }

    private boolean accepts(char ch) {
        return switch (model.modal) {
            case AGE -> Character.isDigit(ch) && model.text.length() < 2;
            case NAME, TITLE -> StringUtil.isAllowedChatCharacter(ch) && model.text.length() < IdCardRules.NAME_LIMIT;
            default -> StringUtil.isAllowedChatCharacter(ch) && model.text.length() < BannerTiming.ANNOUNCEMENT_LIMIT;
        };
    }

    private boolean ready() {
        String t = model.text.strip();
        return switch (model.modal) {
            case AGE -> t.length() == 2;
            case NAME, TITLE -> !t.isEmpty();
            default -> t.length() >= BannerTiming.MIN_MESSAGE;
        };
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        if (accepts(ch)) model.text += ch;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            if (ready()) {
                CommsInteraction.submit(pos, model);
                onClose();
            }
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!model.text.isEmpty()) model.text = model.text.substring(0, model.text.length() - 1);
        } else if (key == GLFW.GLFW_KEY_V && hasControlDown()) {
            String clip = Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\r\\n\\t]+", " ");
            StringBuilder out = new StringBuilder(model.text);
            for (char ch : clip.toCharArray()) {
                String before = model.text;
                model.text = out.toString();
                if (accepts(ch)) out.append(ch);
                model.text = before;
            }
            model.text = out.toString();
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return true;
    }
}
