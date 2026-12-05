package dev.mirny.zarya.client;

import dev.mirny.zarya.common.CollapseEnding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public final class ClientPull {
    private ClientPull() {
    }

    public static void apply(double x, double y, double z, double limit) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        Vec3 v = player.getDeltaMovement().add(x, y, z);
        player.setDeltaMovement(v.scale(CollapseEnding.speedScale(v.length(), limit)));
    }
}
