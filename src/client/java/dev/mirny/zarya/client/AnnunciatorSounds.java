package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientPlant;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.common.AlarmSound;
import dev.mirny.zarya.common.PlantPanel;
import dev.mirny.zarya.panel.AlarmOrder;
import dev.mirny.zarya.panel.Station;
import dev.mirny.zarya.panel.StationLook;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class AnnunciatorSounds {
    private static final double RANGE = 24;
    private static final Map<BlockPos, Map<AlarmSound, Horn>> PLAYING = new HashMap<>();
    private static final Map<BlockPos, AlarmOrder> ORDER = new HashMap<>();

    private AnnunciatorSounds() {
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            PLAYING.clear();
            ORDER.clear();
            return;
        }
        for (StationMotion m : StationMotion.all()) {
            if (PLAYING.containsKey(m.origin) || mc.player.position().distanceToSqr(m.origin.getCenter()) <= RANGE * RANGE) PLAYING.computeIfAbsent(m.origin, p -> new EnumMap<>(AlarmSound.class));
        }
        for (Iterator<Map.Entry<BlockPos, Map<AlarmSound, Horn>>> it = PLAYING.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Map<AlarmSound, Horn>> e = it.next();
            boolean there = mc.level.isLoaded(e.getKey()) && mc.level.getBlockEntity(e.getKey()) instanceof ConsoleBE console && console.def().station() != null
                    && mc.player.position().distanceToSqr(e.getKey().getCenter()) <= RANGE * RANGE;
            ConsoleBE panel = there ? (ConsoleBE) mc.level.getBlockEntity(e.getKey()) : null;
            Map<AlarmSound, Station.Tile> want = there ? ORDER.computeIfAbsent(e.getKey(), p -> new AlarmOrder()).update(ringing(panel)) : Map.of();
            e.getValue().entrySet().removeIf(h -> {
                if (want.containsKey(h.getKey())) return false;
                h.getValue().over = true;
                return true;
            });
            want.forEach((s, tile) -> {
                Vec3 at = middle(panel, tile);
                Horn horn = e.getValue().get(s);
                if (horn != null && mc.getSoundManager().isActive(horn)) {
                    horn.move(at);
                    return;
                }
                horn = new Horn(s, at);
                e.getValue().put(s, horn);
                mc.getSoundManager().play(horn);
            });
            if (!there) {
                ORDER.remove(e.getKey());
                it.remove();
            }
        }
    }

    private static List<Station.Tile> ringing(ConsoleBE console) {
        return StationLook.ringing(console.def().station(), PlantPanel.byId(console.def().id()), ClientPlant.get());
    }

    private static Vec3 middle(ConsoleBE console, Station.Tile tile) {
        Station.Plane back = console.def().station().back();
        float b = (tile.b0() + tile.b1()) / 2;
        return PanelRenderer.world(console, back.x((tile.a0() + tile.a1()) / 2), back.y(b, tile.h()), back.z(b, tile.h()));
    }

    private static final class Horn extends AbstractTickableSoundInstance {
        private boolean over;

        private Horn(AlarmSound sound, Vec3 at) {
            super(ModSounds.ANNUNCIATORS.get(sound).get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            looping = true;
            volume = 1F;
            move(at);
        }

        private void move(Vec3 at) {
            x = at.x;
            y = at.y;
            z = at.z;
        }

        @Override
        public void tick() {
            if (over) stop();
        }
    }
}
