package dev.mirny.zarya.mixin.client.figura;

import java.util.ArrayList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PauseScreen.class, priority = 2000)
public abstract class PauseScreenFiguraMixin extends Screen {
    protected PauseScreenFiguraMixin(Component title) {
        super(title);
    }

    @Inject(method = "createPauseMenu", at = @At("RETURN"))
    private void zarya$hideFigura(CallbackInfo ci) {
        for (GuiEventListener child : new ArrayList<>(this.children())) {
            for (Class<?> type = child.getClass(); type != null; type = type.getSuperclass()) {
                if (type.getName().startsWith("org.figuramc.figura.")) {
                    this.removeWidget(child);
                    break;
                }
            }
        }
    }
}
