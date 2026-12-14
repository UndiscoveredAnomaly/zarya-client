package dev.mirny.zarya.mixin.client;

import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChatScreen.class)
public interface ChatScreenAccessor {
    @Accessor("commandSuggestions")
    CommandSuggestions zarya$suggestions();

    @Accessor("initial")
    String zarya$initial();
}
