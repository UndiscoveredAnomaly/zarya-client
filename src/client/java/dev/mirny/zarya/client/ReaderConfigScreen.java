package dev.mirny.zarya.client;

import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.Department;
import dev.mirny.zarya.access.ReaderConfigData;
import dev.mirny.zarya.net.ReaderConfigSavePayload;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ReaderConfigScreen extends Screen {
    private static final int ROW = 22;
    private static final int GAP = 4;
    private static final int ON = 0xFF58C800;

    private final ReaderConfigData data;
    private final Set<AccessFlag> flags = EnumSet.noneOf(AccessFlag.class);
    private boolean requireAll;
    private boolean remote;
    private boolean toggle;
    private Department department;
    private final boolean locker;
    private Button modeButton;
    private Button outputButton;
    private Button accessButton;
    private Button departmentButton;
    private Button saveButton;
    private EditBox pulseBox;
    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private int left;
    private int top;
    private int panelWidth;

    public ReaderConfigScreen(ReaderConfigData data) {
        super(Component.literal(data.locker() ? "Secure Locker" : "Keycard Reader"));
        this.data = data;
        locker = data.locker();
        flags.addAll(data.required());
        requireAll = data.requireAll();
        remote = data.remote();
        toggle = data.toggle();
        department = data.department();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(420, width - 16);
        left = (width - panelWidth) / 2;
        top = Math.max(8, (height - 214 - 2 * ROW) / 2) + 26;
        int half = (panelWidth - GAP) / 2;
        if (locker) {
            initLocker(half);
            return;
        }
        int y = top;

        modeButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            remote = !remote;
            refresh();
        }).bounds(left, y, half, 20).build());
        outputButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            toggle = !toggle;
            refresh();
        }).bounds(left + half + GAP, y, half, 20).build());
        y += ROW;

        int boxWidth = (panelWidth - 48 - 2 * GAP) / 3;
        xBox = coordinate(left + 48, y, boxWidth, "X", data.target() == null ? 0 : data.target().getX());
        yBox = coordinate(left + 48 + boxWidth + GAP, y, boxWidth, "Y", data.target() == null ? 0 : data.target().getY());
        zBox = coordinate(left + 48 + 2 * (boxWidth + GAP), y, boxWidth, "Z", data.target() == null ? 0 : data.target().getZ());
        y += ROW;

        pulseBox = addRenderableWidget(new EditBox(font, left + 66, y, 36, 20, Component.literal("Pulse")));
        pulseBox.setFilter(s -> s.matches("\\d{0,2}"));
        pulseBox.setMaxLength(2);
        pulseBox.setValue(Integer.toString(Math.max(ReaderConfigData.MIN_PULSE, Math.min(ReaderConfigData.MAX_PULSE, data.pulseSeconds()))));
        pulseBox.setResponder(s -> refresh());
        departmentButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            department = department.next();
            refresh();
        }).bounds(left + half + GAP, y, half, 20).build());
        y += ROW;

        accessButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            requireAll = !requireAll;
            refresh();
        }).bounds(left, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear access"), b -> flags.clear())
                .bounds(left + half + GAP, y, half, 20).build());
        y += ROW + 2;

        int columns = 4;
        int flagWidth = (panelWidth - (columns - 1) * GAP) / columns;
        AccessFlag[] all = AccessFlag.values();
        for (int i = 0; i < all.length; i++) {
            int cx = left + (i % columns) * (flagWidth + GAP);
            int cy = y + (i / columns) * ROW;
            addRenderableWidget(new FlagButton(cx, cy, flagWidth, 20, all[i]));
        }
        y += (all.length + columns - 1) / columns * ROW + 4;

        saveButton = addRenderableWidget(Button.builder(Component.literal("Save"), b -> save(false))
                .bounds(left, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left + half + GAP, y, half, 20).build());
        refresh();
    }

    private void initLocker(int half) {
        top = Math.max(8, (height - 150) / 2) + 26;
        int y = top;
        accessButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            requireAll = !requireAll;
            refresh();
        }).bounds(left, y, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Clear access"), b -> flags.clear())
                .bounds(left + half + GAP, y, half, 20).build());
        y += ROW + 2;
        int columns = 4;
        int flagWidth = (panelWidth - (columns - 1) * GAP) / columns;
        AccessFlag[] all = AccessFlag.values();
        for (int i = 0; i < all.length; i++) {
            addRenderableWidget(new FlagButton(left + (i % columns) * (flagWidth + GAP), y + (i / columns) * ROW, flagWidth, 20, all[i]));
        }
        y += (all.length + columns - 1) / columns * ROW + 4;
        int third = (panelWidth - 2 * GAP) / 3;
        addRenderableWidget(Button.builder(Component.literal("Sync"), b -> save(true))
                .bounds(left, y, third, 20).build());
        saveButton = addRenderableWidget(Button.builder(Component.literal("Save"), b -> save(false))
                .bounds(left + third + GAP, y, third, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left + 2 * (third + GAP), y, third, 20).build());
        refresh();
    }

    private EditBox coordinate(int x, int y, int w, String hint, int value) {
        EditBox box = addRenderableWidget(new EditBox(font, x, y, w, 20, Component.literal(hint)));
        box.setFilter(s -> s.matches("-?\\d{0,9}"));
        box.setMaxLength(10);
        box.setHint(Component.literal(hint));
        box.setValue(Integer.toString(value));
        box.setResponder(s -> refresh());
        return box;
    }

    private static Integer parse(EditBox box) {
        try {
            return Integer.parseInt(box.getValue());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BlockPos target() {
        Integer x = parse(xBox);
        Integer y = parse(yBox);
        Integer z = parse(zBox);
        return x == null || y == null || z == null ? null : new BlockPos(x, y, z);
    }

    private int pulse() {
        Integer value = parse(pulseBox);
        return value == null ? 0 : value;
    }

    private boolean valid() {
        if (locker) return true;
        if (remote && target() == null) return false;
        return toggle || (pulse() >= ReaderConfigData.MIN_PULSE && pulse() <= ReaderConfigData.MAX_PULSE);
    }

    private void refresh() {
        if (saveButton == null) return;
        if (locker) {
            accessButton.setMessage(Component.literal("Needs: " + (requireAll ? "All selected" : "Any selected")));
            return;
        }
        modeButton.setMessage(Component.literal("Output: " + (remote ? "Remote redstone block" : "Normal")));
        outputButton.setMessage(Component.literal("Type: " + (toggle ? "Toggle" : "Push")));
        accessButton.setMessage(Component.literal("Needs: " + (requireAll ? "All selected" : "Any selected")));
        departmentButton.setMessage(Component.literal("Department: " + department.displayName()));
        for (EditBox box : new EditBox[] {xBox, yBox, zBox}) {
            box.setEditable(remote);
            box.active = remote;
        }
        pulseBox.setEditable(!toggle);
        pulseBox.active = !toggle;
        saveButton.active = valid();
    }

    private void save(boolean sync) {
        if (!valid()) return;
        if (locker) {
            PacketDistributor.sendToServer(new ReaderConfigSavePayload(new ReaderConfigData(data.pos(), flags, requireAll, false,
                    false, null, data.pulseSeconds(), Department.NONE, true, sync)));
            onClose();
            return;
        }
        BlockPos target = target();
        PacketDistributor.sendToServer(new ReaderConfigSavePayload(new ReaderConfigData(data.pos(), flags, requireAll, remote,
                toggle, target, toggle ? data.pulseSeconds() : pulse(), department, false, false)));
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
        graphics.drawCenteredString(font, locker ? "Secure Locker" : "Keycard Reader", width / 2, top - 24, 0xFFFFFFFF);
        if (valid()) {
            graphics.drawCenteredString(font, "at " + pos.getX() + " " + pos.getY() + " " + pos.getZ(), width / 2, top - 13, 0xFF9A958B);
        } else {
            String problem = remote && target() == null ? "Enter all three target coordinates." : "Pulse must be 1 to 60 seconds.";
            graphics.drawCenteredString(font, problem, width / 2, top - 13, 0xFFFF6A5A);
        }
        if (locker) return;
        int labelColor = remote ? 0xFFD9D4CB : 0xFF6B675F;
        graphics.drawString(font, "Target", left, top + ROW + 6, labelColor);
        graphics.drawString(font, "Pulse (s)", left, top + 2 * ROW + 6, toggle ? 0xFF6B675F : 0xFFD9D4CB);
        int swatchX = departmentButton.getX() + departmentButton.getWidth() - 14;
        graphics.fill(swatchX, departmentButton.getY() + 6, swatchX + 8, departmentButton.getY() + 14, 0xFF000000 | department.rgb());
    }

    private final class FlagButton extends Button {
        private final AccessFlag flag;

        FlagButton(int x, int y, int w, int h, AccessFlag flag) {
            super(x, y, w, h, Component.literal(flag.displayName()), b -> {
                if (!flags.remove(flag)) flags.add(flag);
            }, DEFAULT_NARRATION);
            this.flag = flag;
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
            if (!flags.contains(flag)) return;
            graphics.renderOutline(getX(), getY(), getWidth(), getHeight(), ON);
            graphics.fill(getX(), getY(), getX() + 3, getY() + getHeight(), ON);
        }
    }
}
