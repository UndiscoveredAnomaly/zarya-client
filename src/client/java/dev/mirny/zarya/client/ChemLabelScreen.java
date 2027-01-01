package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineKind;
import dev.mirny.zarya.common.ChemScreen;
import dev.mirny.zarya.net.ChemLabelPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class ChemLabelScreen extends Screen {
    private static final double REACH = 6;

    private static final int NUMBER_LIMIT = 6;

    private final BlockPos pos;
    private final String field;
    private String text;

    ChemLabelScreen(BlockPos pos, String field, String text) {
        super(Component.empty());
        this.pos = pos;
        this.field = field;
        this.text = text;
    }

    static String typing(BlockPos pos) {
        return Minecraft.getInstance().screen instanceof ChemLabelScreen screen && screen.pos.equals(pos) ? screen.text : null;
    }

    static String field(BlockPos pos) {
        return Minecraft.getInstance().screen instanceof ChemLabelScreen screen && screen.pos.equals(pos) ? screen.field : null;
    }

    private void add(String more) {
        StringBuilder out = new StringBuilder(text);
        boolean name = field.equals("name");
        for (char ch : more.toCharArray()) {
            boolean allowed = name ? StringUtil.isAllowedChatCharacter(ch) : Character.isDigit(ch) || ch == '.' || ch == ',';
            if (allowed && out.length() < (name ? ChemScreen.NAME_LIMIT : NUMBER_LIMIT)) out.append(ch);
        }
        text = out.toString();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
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
        boolean live = mc.player != null && mc.level != null && mc.level.getBlockEntity(pos) instanceof MachineBE be && be.kind() == MachineKind.CHEM_MASTER
                && !be.screen().isEmpty() && mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= REACH * REACH;
        if (!live) onClose();
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        add(String.valueOf(ch));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            PacketDistributor.sendToServer(new ChemLabelPayload(pos, field, text));
            onClose();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!text.isEmpty()) text = text.substring(0, text.length() - 1);
        } else if (key == GLFW.GLFW_KEY_V && hasControlDown()) {
            add(Minecraft.getInstance().keyboardHandler.getClipboard().replaceAll("[\\r\\n\\t]+", " "));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return true;
    }
}
