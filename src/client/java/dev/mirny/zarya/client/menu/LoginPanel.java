package dev.mirny.zarya.client.menu;

import com.mojang.logging.LogUtils;
import dev.mirny.zarya.client.ZaryaClientConfig;
import dev.mirny.zarya.client.auth.AuthClient;
import dev.mirny.zarya.client.auth.SavedLogin;
import dev.mirny.zarya.common.auth.AuthMessages;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

final class LoginPanel {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MIN_LEFT = 650;
    private static final int RIGHT_MARGIN = 90;
    private static final int W = 580;
    private static final int CENTER_Y = 503;
    private static final int FIELD_STEP = 100;
    private static final int HEADER_H = 90;
    private static final int IDENTITY_H = 120;
    private static final int MESSAGE_LINES = 4;
    private static final int REMEMBER_H = 56;
    private static final int BOX = 28;
    private static final int ACTION_H = 84;
    private static final int LINK_H = 64;
    private static final float MESSAGE_EM = 22f;
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");
    private static final IntPredicate NAME_CHARS = c -> c < 128 && (Character.isLetterOrDigit(c) || c == '_');
    private static final IntPredicate CODE_CHARS = c -> c < 128 && (Character.isLetterOrDigit(c) || c == '-');
    private static final IntPredicate ANY = c -> true;
    private static boolean devLoginTried;
    private static boolean devPlayTried;
    private static boolean savedTried;
    private static Boolean rememberChoice;

    private final ZaryaTitleScreen screen;
    private final MenuTextField username = new MenuTextField("USERNAME", 16, NAME_CHARS, false);
    private final MenuTextField password = new MenuTextField("PASSWORD", 128, ANY, true);
    private final MenuTextField code = new MenuTextField("CODE FROM THE DISCORD", 9, CODE_CHARS, false);
    private final MenuTextField newPassword = new MenuTextField("NEW PASSWORD", 128, ANY, true);
    private final MenuTextField confirm = new MenuTextField("CONFIRM NEW PASSWORD", 128, ANY, true);
    private final MenuButton loginButton = new MenuButton("LOGIN", 0, 0, W, ACTION_H, true, 32f, this::submit);
    private final MenuButton setButton = new MenuButton("SET PASSWORD", 0, 0, W, ACTION_H, true, 32f, this::submit);
    private final MenuButton logoutButton = new MenuButton("LOG OUT", 0, 0, W, ACTION_H, true, 32f, this::logout);
    private final MenuButton busyButton = new MenuButton("CONTACTING SERVER", 0, 0, W, ACTION_H, true, 32f, () -> { });
    private final MenuButton toFirstTime = new MenuButton("FIRST TIME OR FORGOT PASSWORD", 0, 0, W, 50, false, 20f,
            () -> switchMode(LoginOutcome.Mode.FIRST_TIME));
    private final MenuButton toLogin = new MenuButton("BACK TO LOGIN", 0, 0, W, 50, false, 20f,
            () -> switchMode(LoginOutcome.Mode.LOGIN));
    private MenuTextField focus;
    private boolean reveal;
    private int rememberY;
    private int left = 1170;
    private int top;
    private int height;
    private int messageY;
    private int showX;
    private int showY;
    private int showW;

    LoginPanel(ZaryaTitleScreen screen) {
        this.screen = screen;
        busyButton.enabled = false;
    }

    void onShown() {
        LoginFlow.Finished finished = LoginFlow.finish();
        if (finished != null) {
            LoginSession.finish(finished.result(), finished.reason());
            keepSavedLogin(finished.result());
            LOGGER.info("Login {} finished: mode={}, message='{}'", finished.purpose(), LoginSession.mode(), LoginSession.message());
            username.model.set(LoginSession.username());
            if (LoginSession.loggedIn()) rememberUsername(LoginSession.username());
        }
        if (LoginSession.takeClearSecrets()) clearSecrets();
        if (username.model.length() == 0) {
            String start = !LoginSession.username().isEmpty() ? LoginSession.username() : ZaryaClientConfig.lastUsername();
            username.model.set(start);
        }
        if (focus == null || !fields().contains(focus)) focusFirstEmpty();
        runDevHooks();
        loginWithSaved();
    }

    private static boolean remember() {
        if (rememberChoice == null) rememberChoice = SavedLogin.load() != null || Boolean.getBoolean("zarya.auth.remember");
        return rememberChoice;
    }

    private void keepSavedLogin(AuthMessages.Result result) {
        if (result == null) return;
        if (result.status() == dev.mirny.zarya.common.auth.AuthStatus.OK) {
            if (result.token() != null && !result.token().isEmpty()) {
                try {
                    SavedLogin.save(LoginSession.pendingUsername(), result.token());
                } catch (java.io.IOException e) {
                    LOGGER.warn("The saved login could not be written: {}", e.getMessage());
                }
            }
        } else if (LoginSession.usedToken() && LoginOutcome.dropsSavedLogin(result.status())) {
            SavedLogin.clear();
        }
    }

    private void loginWithSaved() {
        if (savedTried || LoginSession.loggedIn() || LoginFlow.active() || LoginSession.mode() != LoginOutcome.Mode.LOGIN) return;
        if (Boolean.getBoolean("zarya.auth.autologin")) return;
        savedTried = true;
        SavedLogin.Saved saved = SavedLogin.load();
        if (saved == null) return;
        username.model.set(saved.username());
        Minecraft.getInstance().execute(() -> {
            if (LoginFlow.active()) return;
            LoginSession.beginToken(LoginOutcome.Mode.LOGIN, saved.username(), saved.token());
            AuthClient.set(new AuthClient.Credentials(saved.username(), AuthMessages.Kind.TOKEN, "", "", "", true, false, saved.token()));
            screen.connect(LoginFlow.Purpose.PROBE);
        });
    }

    private static void rememberUsername(String name) {
        try {
            ZaryaClientConfig.setLastUsername(name);
        } catch (RuntimeException ignored) {

        }
    }

    void devShow(boolean revealPasswords, boolean firstTime, String user, String codeText, String pass) {
        reveal = revealPasswords;
        if (firstTime) {
            LoginSession.setMode(LoginOutcome.Mode.FIRST_TIME);
            username.model.set(user);
            code.model.set(codeText);
            newPassword.model.set(pass);
            confirm.model.set(pass);
            focus = code;
        }
    }

    private void runDevHooks() {
        Minecraft mc = Minecraft.getInstance();
        if (Boolean.getBoolean("zarya.auth.prefill") && username.model.length() == 0) {
            username.model.set(System.getProperty("zarya.auth.user", ""));
            password.model.set(System.getProperty("zarya.auth.password", ""));
            focus = password;
        }
        if (!devLoginTried && Boolean.getBoolean("zarya.auth.autologin") && !LoginSession.loggedIn() && !LoginFlow.active()) {
            String user = System.getProperty("zarya.auth.user");
            String pass = System.getProperty("zarya.auth.password");
            String firstCode = System.getProperty("zarya.auth.code");
            String firstPassword = System.getProperty("zarya.auth.newPassword");
            if (user != null && firstCode != null && firstPassword != null) {
                devLoginTried = true;
                LoginSession.setMode(LoginOutcome.Mode.FIRST_TIME);
                username.model.set(user);
                code.model.set(firstCode);
                newPassword.model.set(firstPassword);
                confirm.model.set(firstPassword);
                mc.execute(this::submit);
            } else if (user != null && pass != null) {
                devLoginTried = true;
                username.model.set(user);
                password.model.set(pass);
                mc.execute(this::submit);
            }
        } else if (!devPlayTried && Boolean.getBoolean("zarya.auth.autoplay") && LoginSession.loggedIn() && !LoginFlow.active()) {
            devPlayTried = true;
            mc.execute(this::play);
        }
    }

    private List<MenuTextField> fields() {
        return switch (LoginSession.mode()) {
            case LOGIN -> List.of(username, password);
            case FIRST_TIME -> List.of(username, code, newPassword, confirm);
            case LOGGED_IN -> List.of();
        };
    }

    private void focusFirstEmpty() {
        focus = null;
        for (MenuTextField f : fields()) {
            if (f.model.length() == 0) {
                focus = f;
                return;
            }
        }
    }

    private void clearSecrets() {
        password.model.clear();
        code.model.clear();
        newPassword.model.clear();
        confirm.model.clear();
    }

    private void switchMode(LoginOutcome.Mode mode) {
        screen.playClick();
        LoginSession.setMode(mode);
        clearSecrets();
        focusFirstEmpty();
    }

    void submit() {
        if (LoginFlow.active()) return;
        String user = username.model.text().trim();
        if (!NAME.matcher(user).matches()) {
            LoginSession.notice("Enter your username: 3 to 16 letters, digits or underscores.", LoginOutcome.Tone.ERROR);
            return;
        }
        LoginOutcome.Mode mode = LoginSession.mode();
        if (mode == LoginOutcome.Mode.LOGIN) {
            String pass = password.model.text();
            if (pass.isEmpty()) {
                LoginSession.notice("Enter your password.", LoginOutcome.Tone.ERROR);
                return;
            }
            LoginSession.begin(mode, user, pass);
            AuthClient.set(new AuthClient.Credentials(user, AuthMessages.Kind.LOGIN, pass, "", "", true, remember(), ""));
            screen.connect(LoginFlow.Purpose.PROBE);
        } else if (mode == LoginOutcome.Mode.FIRST_TIME) {
            String codeText = code.model.text().trim();
            String fresh = newPassword.model.text();
            if (codeText.isEmpty()) {
                LoginSession.notice("Enter the code you got on the Discord.", LoginOutcome.Tone.ERROR);
                return;
            }
            if (fresh.length() < 8 || fresh.length() > 128) {
                LoginSession.notice("The password must be 8 to 128 characters.", LoginOutcome.Tone.ERROR);
                return;
            }
            if (!fresh.equals(confirm.model.text())) {
                LoginSession.notice("The two passwords are not the same.", LoginOutcome.Tone.ERROR);
                return;
            }
            LoginSession.begin(mode, user, fresh);
            AuthClient.set(new AuthClient.Credentials(user, AuthMessages.Kind.SET_PASSWORD, "", codeText, fresh, true, remember(), ""));
            screen.connect(LoginFlow.Purpose.PROBE);
        }
    }

    void play() {
        if (LoginFlow.active()) return;
        if (!LoginSession.loggedIn()) {
            LoginSession.notice("Log in to play.", LoginOutcome.Tone.INFO);
            return;
        }
        String user = LoginSession.username();
        String pass = LoginSession.loggedPassword();
        String token = LoginSession.loggedToken();
        if (pass.isEmpty() && !token.isEmpty()) {
            LoginSession.beginToken(LoginOutcome.Mode.LOGGED_IN, user, token);
            AuthClient.set(new AuthClient.Credentials(user, AuthMessages.Kind.TOKEN, "", "", "", false, false, token));
        } else {
            LoginSession.begin(LoginOutcome.Mode.LOGGED_IN, user, pass);
            AuthClient.set(new AuthClient.Credentials(user, AuthMessages.Kind.LOGIN, pass, "", "", false, false, ""));
        }
        screen.connect(LoginFlow.Purpose.PLAY);
    }

    private void logout() {
        if (LoginFlow.active()) return;
        LoginSession.logout();
        AuthClient.clear();
        SavedLogin.clear();
        rememberChoice = false;
        clearSecrets();
        focusFirstEmpty();
    }

    private void layout(int virtualWidth) {
        left = Math.max(MIN_LEFT, virtualWidth - W - RIGHT_MARGIN);
        List<MenuTextField> fs = fields();
        boolean in = LoginSession.mode() == LoginOutcome.Mode.LOGGED_IN;
        int fieldsH = fs.size() * FIELD_STEP;
        int messageH = MESSAGE_LINES * 30 + 10;
        int rememberH = in ? 0 : REMEMBER_H;
        height = HEADER_H + (in ? IDENTITY_H : 0) + fieldsH + rememberH + messageH + 20 + ACTION_H + (in ? 0 : LINK_H);
        top = CENTER_Y - height / 2;
        int y = top + HEADER_H + (in ? IDENTITY_H : 0);
        for (MenuTextField f : fs) {
            f.x = left;
            f.w = W;
            f.y = y + 30;
            y += FIELD_STEP;
        }
        rememberY = y + 6;
        messageY = y + 6 + rememberH;
        int actionTop = messageY + messageH + 20;
        for (MenuButton b : List.of(loginButton, setButton, logoutButton, busyButton)) {
            b.x = left;
            b.y = actionTop;
        }
        toFirstTime.x = left;
        toFirstTime.y = actionTop + ACTION_H + 14;
        toLogin.x = left;
        toLogin.y = actionTop + ACTION_H + 14;
        showW = 120;
        showX = left + W - showW;
        showY = top + 14;
    }

    private MenuButton actionButton() {
        if (LoginFlow.active()) return busyButton;
        return switch (LoginSession.mode()) {
            case LOGIN -> loginButton;
            case FIRST_TIME -> setButton;
            case LOGGED_IN -> logoutButton;
        };
    }

    private MenuButton linkButton() {
        return switch (LoginSession.mode()) {
            case LOGIN -> toFirstTime;
            case FIRST_TIME -> toLogin;
            case LOGGED_IN -> null;
        };
    }

    void render(GuiGraphics g, double vx, double vy, float dt, long nowMs, int virtualWidth) {
        layout(virtualWidth);
        boolean busy = LoginFlow.active();
        LoginOutcome.Mode mode = LoginSession.mode();

        int boxLeft = left - 40;
        int boxRight = left + W + 40;
        int fromY = top - 36;
        int toY = top + height + 36;
        g.fill(boxLeft, fromY, boxRight, toY, 0x99000000);
        g.fill(boxLeft, fromY, boxRight, fromY + 1, 0x33FFFFFF);
        g.fill(boxLeft, toY - 1, boxRight, toY, 0x33FFFFFF);
        g.fill(boxLeft, fromY, boxLeft + 1, toY, 0x33FFFFFF);
        g.fill(boxRight - 1, fromY, boxRight, toY, 0x33FFFFFF);

        String header = switch (mode) {
            case LOGIN -> "LOGIN";
            case FIRST_TIME -> "FIRST TIME OR RESET";
            case LOGGED_IN -> "LOGGED IN";
        };
        MenuText.draw(g, header, left, top + 44, 30f, 0.28f, 0xFFF1EDE6);

        if (mode != LoginOutcome.Mode.LOGGED_IN) {
            boolean over = !busy && vx >= showX && vx < showX + showW && vy >= showY && vy < showY + 36;
            String label = reveal ? "HIDE" : "SHOW";
            float w = MenuText.width(label, 18f, 0.22f);
            MenuText.draw(g, label, showX + showW - w, top + 40, 18f, 0.22f, over ? 0xFFFFFFFF : 0xFF8F8A80);
        } else {
            MenuText.draw(g, "SIGNED IN AS", left, top + HEADER_H + 24, 18f, 0.22f, 0xFF8F8A80);
            MenuText.draw(g, LoginSession.username(), left, top + HEADER_H + 82, 46f, 0.06f, 0xFFFFFFFF);
        }

        for (MenuTextField f : fields()) f.draw(g, f == focus, !busy, reveal, 0, nowMs);

        if (mode != LoginOutcome.Mode.LOGGED_IN) drawRemember(g, vx, vy, busy);

        String message = LoginSession.message();
        if (!message.isEmpty() && !busy) {
            int color = LoginSession.tone() == LoginOutcome.Tone.ERROR ? 0xFFE8806E : 0xFFD9D4CB;
            List<String> lines = wrap(message, MESSAGE_EM, W, MESSAGE_LINES);
            for (int i = 0; i < lines.size(); i++) {
                MenuText.draw(g, lines.get(i), left, messageY + 22 + i * 30, MESSAGE_EM, 0.02f, color);
            }
        }

        MenuButton action = actionButton();
        action.hover = Mth.clamp(action.hover + (!busy && action.contains(vx, vy) ? 1 : -1) * dt * 8f, 0f, 1f);
        action.draw(g);
        if (busy) {
            int sweep = (int) ((nowMs / 3) % (W + 160)) - 160;
            int from = Math.max(left, left + sweep);
            int to = Math.min(left + W, left + sweep + 160);
            if (to > from) g.fill(from, action.y + ACTION_H - 3, to, action.y + ACTION_H, 0xFFFFFFFF);
            MenuText.draw(g, "ESC TO CANCEL", left, action.y + ACTION_H + 40, 18f, 0.22f, 0xFF8F8A80);
        } else {
            MenuButton link = linkButton();
            if (link != null) {
                link.hover = Mth.clamp(link.hover + (link.contains(vx, vy) ? 1 : -1) * dt * 8f, 0f, 1f);
                link.draw(g);
            }
        }
    }

    private boolean overRemember(double vx, double vy) {
        return vx >= left && vx < left + 360 && vy >= rememberY && vy < rememberY + REMEMBER_H - 6;
    }

    private void drawRemember(GuiGraphics g, double vx, double vy, boolean busy) {
        int boxY = rememberY + 8;
        int edge = !busy && overRemember(vx, vy) ? 0xFFFFFFFF : 0xFF8F8A80;
        g.fill(left, boxY, left + BOX, boxY + BOX, edge);
        g.fill(left + 2, boxY + 2, left + BOX - 2, boxY + BOX - 2, 0xFF15130F);
        if (remember()) g.fill(left + 7, boxY + 7, left + BOX - 7, boxY + BOX - 7, 0xFFF1EDE6);
        MenuText.draw(g, "REMEMBER ME", left + BOX + 18, boxY + BOX - 6, 19f, 0.22f, edge);
    }

    boolean mouseClicked(double vx, double vy, int virtualWidth) {
        layout(virtualWidth);
        boolean inside = vx >= left - 40 && vx < left + W + 40 && vy >= top - 36 && vy < top + height + 36;
        if (!inside) {
            focus = null;
            return false;
        }
        if (LoginFlow.active()) return true;
        if (LoginSession.mode() != LoginOutcome.Mode.LOGGED_IN && vx >= showX && vx < showX + showW && vy >= showY && vy < showY + 36) {
            reveal = !reveal;
            screen.playClick();
            return true;
        }
        if (LoginSession.mode() != LoginOutcome.Mode.LOGGED_IN && overRemember(vx, vy)) {
            rememberChoice = !remember();
            screen.playClick();
            return true;
        }
        for (MenuTextField f : fields()) {
            if (f.contains(vx, vy)) {
                focus = f;
                screen.clearButtonFocus();
                return true;
            }
        }
        MenuButton action = actionButton();
        if (action.contains(vx, vy)) {
            screen.playClick();
            action.action.run();
            return true;
        }
        MenuButton link = linkButton();
        if (link != null && link.contains(vx, vy)) {
            link.action.run();
            return true;
        }
        return true;
    }

    boolean charTyped(char c) {
        return !LoginFlow.active() && focus != null && focus.charTyped(c);
    }

    boolean keyPressed(int key, int modifiers) {
        if (LoginFlow.active() || focus == null) return false;
        List<MenuTextField> fs = fields();
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE:
                focus = null;
                return true;
            case GLFW.GLFW_KEY_TAB: {
                int step = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1;
                int index = fs.indexOf(focus);
                focus = fs.get(Math.floorMod(index + step, fs.size()));
                return true;
            }
            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_KP_ENTER:
                submit();
                return true;
            default:
                return focus.keyPressed(key, modifiers);
        }
    }

    boolean hasFocus() {
        return focus != null;
    }

    private static List<String> wrap(String text, float em, float maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() == 0 || MenuText.width(candidate, em, 0.02f) <= maxWidth) {
                line = new StringBuilder(candidate);
            } else {
                lines.add(line.toString());
                line = new StringBuilder(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        if (lines.size() > maxLines) {
            lines = new ArrayList<>(lines.subList(0, maxLines));
            lines.set(maxLines - 1, lines.get(maxLines - 1) + "...");
        }
        return lines;
    }
}
