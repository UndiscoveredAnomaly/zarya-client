package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(value = ZaryaMod.ID, dist = Dist.CLIENT)
public final class ZaryaClientMod {
    public ZaryaClientMod(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ZaryaClientConfig.SPEC);
    }
}
