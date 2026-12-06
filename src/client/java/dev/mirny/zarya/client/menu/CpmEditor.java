package dev.mirny.zarya.client.menu;

import java.lang.reflect.Constructor;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class CpmEditor {
    private CpmEditor() {
    }

    static void open(Screen parent) throws ReflectiveOperationException {
        Class<?> gui = Class.forName("com.tom.cpm.client.GuiImpl");
        Class<?> editor = Class.forName("com.tom.cpm.shared.editor.gui.EditorGui");
        Class<?> igui = Class.forName("com.tom.cpl.gui.IGui");
        Constructor<?> editorCtor = editor.getConstructor(igui);
        Function<Object, Object> factory = g -> {
            try {
                return editorCtor.newInstance(g);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        };
        Screen screen = (Screen) gui.getConstructor(Function.class, Screen.class).newInstance(factory, parent);
        Minecraft.getInstance().setScreen(screen);
    }
}
