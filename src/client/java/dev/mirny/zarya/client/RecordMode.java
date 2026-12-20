package dev.mirny.zarya.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class RecordMode {
    private static boolean on;

    private RecordMode() {
    }

    public static boolean on() {
        return on;
    }

    public static boolean hidden(Minecraft mc) {
        return mc.options.hideGui && !on;
    }

    @SubscribeEvent
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (on && !ZaryaMod.ID.equals(event.getName().getNamespace())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onClientCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("record")
                .executes(ctx -> set(!on))
                .then(Commands.argument("on", BoolArgumentType.bool()).executes(ctx -> set(BoolArgumentType.getBool(ctx, "on")))));
    }

    private static int set(boolean value) {
        on = value;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("Record mode " + (on ? "on: the hotbar and every other HUD element are hidden, the hand, chat and the alert banner stay." : "off.")), false);
        }
        return 1;
    }
}
