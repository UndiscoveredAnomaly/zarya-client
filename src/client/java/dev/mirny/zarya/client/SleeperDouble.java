package dev.mirny.zarya.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.resources.PlayerSkin;

final class SleeperDouble extends RemotePlayer {
    SleeperDouble(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    @Override
    public PlayerSkin getSkin() {
        return Minecraft.getInstance().getSkinManager().getInsecureSkin(getGameProfile());
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isInvisibleTo(Player viewer) {
        return true;
    }
}
