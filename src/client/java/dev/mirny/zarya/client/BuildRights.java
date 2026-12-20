package dev.mirny.zarya.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class BuildRights {
    private static volatile boolean allowed = true;

    private BuildRights() {
    }

    public static boolean allowed() {
        return allowed;
    }

    public static void set(boolean value) {
        allowed = value;
        Player player = Minecraft.getInstance().player;
        if (player != null && Minecraft.getInstance().gameMode != null) {
            Minecraft.getInstance().gameMode.adjustPlayer(player);
        }
    }

    public static void reset() {
        allowed = true;
    }

    public static void apply(Player player) {
        if (!allowed && player != null) player.getAbilities().mayBuild = false;
    }
}
