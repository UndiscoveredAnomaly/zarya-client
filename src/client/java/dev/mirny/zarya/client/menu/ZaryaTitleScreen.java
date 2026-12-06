package dev.mirny.zarya.client.menu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import dev.mirny.zarya.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.gui.ModListScreen;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

public final class ZaryaTitleScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final float DESIGN_HEIGHT = 1006f;
    private static final int COLUMN_X = 32;
    private static final int COLUMN_W = 573;
    private static final int HALF_W = 264;
    private static final long STATUS_MS = 4000;
    private static final String DISCORD_INVITE = "https://discord.gg/yS6ATak2RA";

    static ZaryaTitleScreen current;

    private final MenuBackground background = new MenuBackground();
    private final List<MenuButton> buttons = new ArrayList<>();
    private final MenuButton playButton;
    private final LoginPanel panel = new LoginPanel(this);
    private int focus = -1;
    private String status = "";
    private long statusUntil;
    private long lastNanos = System.nanoTime();

    public ZaryaTitleScreen() {
        super(Component.literal("Project ZARYA"));
        playButton = new MenuButton("PLAY", COLUMN_X, 294, COLUMN_W, 133, true, panel::play);
        buttons.add(playButton);
        buttons.add(new MenuButton("OPEN SKIN EDITOR", COLUMN_X, 469, COLUMN_W, 90, false, this::openSkinEditor));
        buttons.add(new MenuButton("MODS", COLUMN_X, 601, HALF_W, 90, false,
                () -> Minecraft.getInstance().setScreen(new ModListScreen(this))));
        buttons.add(new MenuButton("OPTIONS", COLUMN_X + COLUMN_W - HALF_W, 601, HALF_W, 90, false,
                () -> Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))));
        buttons.add(new MenuButton("QUIT", COLUMN_X, 733, HALF_W, 90, false, () -> Minecraft.getInstance().stop()));
        buttons.add(new MenuButton("DISCORD", COLUMN_X + COLUMN_W - HALF_W, 733, HALF_W, 90, false,
                () -> Util.getPlatform().openUri(DISCORD_INVITE)));
    }

    void connect(LoginFlow.Purpose purpose) {
        Minecraft mc = Minecraft.getInstance();
        LoginFlow.start(purpose);
        String address = MenuServer.address();
        ServerData data = new ServerData("Project ZARYA", address, ServerData.Type.OTHER);
        data.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
        ConnectScreen.startConnecting(this, mc, ServerAddress.parseString(address), data, false, null);
    }

    private void openSkinEditor() {
        try {
            CpmEditor.open(this);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Could not open the CPM editor", e);
            status = "Skin editor unavailable";
            statusUntil = System.currentTimeMillis() + STATUS_MS;
        }
    }

    LoginPanel devPanel() {
        return panel;
    }

    void playClick() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(ModSounds.MENU_CLICK.get(), 1f, 1f));
    }

    void clearButtonFocus() {
        focus = -1;
    }

    @Override
    protected void init() {
        current = this;
        panel.onShown();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    }

    void renderWhileConnecting(GuiGraphics g, int screenWidth, int screenHeight, float partialTick) {
        this.width = screenWidth;
        this.height = screenHeight;
        render(g, -1, -1, partialTick);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;
        boolean busy = LoginFlow.active();

        background.render(g, width, height);

        float s = height / DESIGN_HEIGHT;
        double vx = mouseX / s;
        double vy = mouseY / s;
        playButton.enabled = LoginSession.loggedIn() && !busy;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.scale(s, s, 1f);
        MenuText.draw(g, "PROJECT ZARYA", COLUMN_X, 130f, 92f, 0.2f, 0xFFF1EDE6);
        for (int i = 0; i < buttons.size(); i++) {
            MenuButton b = buttons.get(i);
            boolean on = !busy && (b.contains(vx, vy) || i == focus);
            b.hover = Mth.clamp(b.hover + (on ? 1 : -1) * dt * 8f, 0f, 1f);
            b.draw(g);
        }
        panel.render(g, vx, vy, dt, System.currentTimeMillis(), Math.round(width / s));
        pose.popPose();

        if (System.currentTimeMillis() < statusUntil) {
            g.drawString(font, status, 8, height - 14, 0xFFD9D4CB, true);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        float s = height / DESIGN_HEIGHT;
        double vx = mouseX / s;
        double vy = mouseY / s;
        if (panel.mouseClicked(vx, vy, Math.round(width / s))) return true;
        if (LoginFlow.active()) return true;
        for (MenuButton b : buttons) {
            if (b.contains(vx, vy)) {
                if (b == playButton && !b.enabled) {
                    panel.play();
                    return true;
                }
                playClick();
                b.action.run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return panel.charTyped(codePoint) || super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (panel.keyPressed(keyCode, modifiers)) return true;
        if (LoginFlow.active() || panel.hasFocus()) return super.keyPressed(keyCode, scanCode, modifiers);
        int n = buttons.size();
        if (keyCode == GLFW.GLFW_KEY_DOWN || keyCode == GLFW.GLFW_KEY_TAB && (modifiers & GLFW.GLFW_MOD_SHIFT) == 0) {
            focus = (focus + 1) % n;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_UP || keyCode == GLFW.GLFW_KEY_TAB) {
            focus = focus <= 0 ? n - 1 : focus - 1;
            return true;
        }
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER || keyCode == GLFW.GLFW_KEY_SPACE)
                && focus >= 0) {
            MenuButton b = buttons.get(focus);
            if (b == playButton && !b.enabled) {
                panel.play();
                return true;
            }
            playClick();
            b.action.run();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
