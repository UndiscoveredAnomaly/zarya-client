package dev.mirny.zarya.client;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.net.ZoneBordersPayload;
import dev.mirny.zarya.zone.ZoneKind;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class ClientZones {
    private static final ZoneMap ZONES = new ZoneMap();
    private static EnumSet<ZoneKind> current = EnumSet.noneOf(ZoneKind.class);
    private static String borders = ZoneBordersPayload.OFF;
    private static String selectionDimension = "";
    private static BlockPos selectionA;
    private static BlockPos selectionB;

    private ClientZones() {
    }

    public static boolean in(ZoneKind kind) {
        return current.contains(kind);
    }

    public static EnumSet<ZoneKind> current() {
        return EnumSet.copyOf(current);
    }

    static ZoneMap zones() {
        return ZONES;
    }

    static String borders() {
        return borders;
    }

    static String selectionDimension() {
        return selectionDimension;
    }

    static BlockPos selectionA() {
        return selectionA;
    }

    static BlockPos selectionB() {
        return selectionB;
    }

    public static void setZones(List<ZoneMap.Entry> entries) {
        ZONES.replaceAll(entries);
    }

    public static void setBorders(String filter) {
        borders = filter;
    }

    public static void setSelection(String dimension, BlockPos a, BlockPos b) {
        selectionDimension = dimension;
        selectionA = a;
        selectionB = b;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            current = EnumSet.noneOf(ZoneKind.class);
            return;
        }
        BlockPos pos = mc.player.blockPosition();
        current = ZONES.kindsAt(mc.level.dimension().location().toString(), pos.getX(), pos.getY(), pos.getZ());
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ZONES.clearAll();
        current = EnumSet.noneOf(ZoneKind.class);
        borders = ZoneBordersPayload.OFF;
        setSelection("", null, null);
    }
}
