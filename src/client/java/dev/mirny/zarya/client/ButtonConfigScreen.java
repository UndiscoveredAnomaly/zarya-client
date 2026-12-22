package dev.mirny.zarya.client;

import dev.mirny.zarya.access.ButtonConfigData;
import dev.mirny.zarya.access.ReaderConfigData;
import dev.mirny.zarya.block.ButtonColour;
import dev.mirny.zarya.net.ButtonConfigSavePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ButtonConfigScreen extends Screen {
    private static final int ROW = 22;
    private static final int GAP = 4;
    private static final int PANEL = 240;

    private final ButtonConfigData data;
    private boolean toggle;
    private ButtonColour colour;
    private boolean remote;
    private Button outputButton;
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private Button typeButton;
    private Button colourButton;
    private Button saveButton;
    private EditBox pulseBox;
    private int left;
    private int top;

    public ButtonConfigScreen(ButtonConfigData data) {
        super(Component.literal("Wall Button"));
        this.data = data;
        toggle = data.toggle();
        colour = data.colour();
        remote = data.remote();
    }

    @Override
    protected void init() {
        left = (width - PANEL) / 2;
        top = Math.max(34, height / 2 - 60);
        int half = (PANEL - GAP) / 2;
        typeButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            toggle = !toggle;
            refresh();
        }).bounds(left, top, half, 20).build());
        colourButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            colour = colour.next();
            refresh();
        }).bounds(left + half + GAP, top, half, 20).build());
        outputButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            remote = !remote;
            refresh();
        }).bounds(left, top + ROW, PANEL, 20).build());
        int boxWidth = (PANEL - 48 - 2 * GAP) / 3;
        BlockPos target = data.target() == null ? BlockPos.ZERO : data.target();
        xBox = coordinate(left + 48, "X", target.getX(), boxWidth);
        yBox = coordinate(left + 48 + boxWidth + GAP, "Y", target.getY(), boxWidth);
        zBox = coordinate(left + 48 + 2 * (boxWidth + GAP), "Z", target.getZ(), boxWidth);
        pulseBox = addRenderableWidget(new EditBox(font, left + 66, top + 3 * ROW, 36, 20, Component.literal("Pulse")));
        pulseBox.setFilter(s -> s.matches("\\d{0,2}"));
        pulseBox.setMaxLength(2);
        pulseBox.setValue(Integer.toString(Math.max(ReaderConfigData.MIN_PULSE, Math.min(ReaderConfigData.MAX_PULSE, data.pulseSeconds()))));
        pulseBox.setResponder(s -> refresh());
        saveButton = addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
                .bounds(left, top + 4 * ROW + 4, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left + half + GAP, top + 4 * ROW + 4, half, 20).build());
        refresh();
    }

    private EditBox coordinate(int x, String hint, int value, int w) {
        EditBox box = addRenderableWidget(new EditBox(font, x, top + 2 * ROW, w, 20, Component.literal(hint)));
        box.setFilter(s -> s.matches("-?\\d{0,9}"));
        box.setMaxLength(10);
        box.setHint(Component.literal(hint));
        box.setValue(Integer.toString(value));
        box.setResponder(s -> refresh());
        return box;
    }

    private BlockPos target() {
        try {
            return new BlockPos(Integer.parseInt(xBox.getValue()), Integer.parseInt(yBox.getValue()), Integer.parseInt(zBox.getValue()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int pulse() {
        try {
            return Integer.parseInt(pulseBox.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean valid() {
        if (remote && target() == null) return false;
        return toggle || pulse() >= ReaderConfigData.MIN_PULSE && pulse() <= ReaderConfigData.MAX_PULSE;
    }

    private void refresh() {
        if (saveButton == null) return;
        typeButton.setMessage(Component.literal("Type: " + (toggle ? "Toggle" : "Push")));
        String name = colour.getSerializedName();
        colourButton.setMessage(Component.literal("Colour: " + Character.toUpperCase(name.charAt(0)) + name.substring(1)));
        outputButton.setMessage(Component.literal("Output: " + (remote ? "Remote redstone block" : "Normal")));
        for (EditBox box : new EditBox[] {xBox, yBox, zBox}) {
            box.setEditable(remote);
            box.active = remote;
        }
        pulseBox.setEditable(!toggle);
        pulseBox.active = !toggle;
        saveButton.active = valid();
    }

    private void save() {
        if (!valid()) return;
        PacketDistributor.sendToServer(new ButtonConfigSavePayload(new ButtonConfigData(data.pos(), toggle,
                toggle ? data.pulseSeconds() : pulse(), colour, data.linked(), remote, target())));
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        BlockPos pos = data.pos();
        graphics.drawCenteredString(font, "Wall Button", width / 2, top - 24, 0xFFFFFFFF);
        String where = "at " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + (data.linked() ? ", linked" : ", not linked");
        String problem = remote && target() == null ? "Enter all three target coordinates." : "Pulse must be 1 to 60 seconds.";
        graphics.drawCenteredString(font, valid() ? where : problem, width / 2, top - 13,
                valid() ? 0xFF9A958B : 0xFFFF6A5A);
        graphics.drawString(font, "Target", left, top + 2 * ROW + 6, remote ? 0xFFD9D4CB : 0xFF6B675F);
        graphics.drawString(font, "Pulse (s)", left, top + 3 * ROW + 6, toggle ? 0xFF6B675F : 0xFFD9D4CB);
    }
}
