package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.block.CoreBE;
import dev.mirny.zarya.common.Snapshot;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ReactorHum {
    private static final int SCAN_CHUNKS = 6;
    private static final int RESCAN_TICKS = 20;

    private static final Map<BlockPos, Hum> HUMS = new HashMap<>();
    private static final Set<BlockPos> FOUND = new HashSet<>();
    private static ClientLevel level;
    private static int ticks;

    private ReactorHum() {
    }

    private static final class Hum extends AbstractTickableSoundInstance {
        Hum(BlockPos pos) {
            super(ModSounds.REACTOR_LOOP.get(), SoundSource.AMBIENT, RandomSource.create());
            this.looping = true;
            this.delay = 0;
            this.attenuation = SoundInstance.Attenuation.LINEAR;
            this.x = pos.getX() + 0.5;
            this.y = pos.getY() + 0.5;
            this.z = pos.getZ() + 0.5;
        }

        void set(float volume, float pitch) {
            this.volume = volume;
            this.pitch = pitch;
        }

        @Override
        public void tick() {
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel now = mc.level;
        if (now == null || mc.player == null) return;
        if (now != level) {
            reset();
            level = now;
        }
        Snapshot s = ClientState.get();
        boolean audible = ReactorHumLook.audible(s, ClientState.startupAge(), ClientState.p4Clock());
        if (!audible && HUMS.isEmpty()) return;
        if (ticks++ % RESCAN_TICKS == 0 || audible && HUMS.isEmpty() && FOUND.isEmpty()) scan(now, mc.player.chunkPosition());
        var sounds = mc.getSoundManager();
        if (!audible) {
            stopAll();
            return;
        }
        int steps = ReactorHumLook.steps(s);
        HUMS.keySet().removeIf(pos -> {
            if (FOUND.contains(pos)) return false;
            sounds.stop(HUMS.get(pos));
            return true;
        });
        for (BlockPos pos : FOUND) {
            Hum hum = HUMS.get(pos);
            if (hum != null && !sounds.isActive(hum)) hum = null;
            if (hum == null) {
                hum = new Hum(pos);
                HUMS.put(pos, hum);
                hum.set(ReactorHumLook.volume(steps), ReactorHumLook.pitch(steps));
                sounds.play(hum);
            }
            hum.set(ReactorHumLook.volume(steps), ReactorHumLook.pitch(steps));
        }
    }

    private static void scan(ClientLevel in, ChunkPos centre) {
        FOUND.clear();
        for (int dx = -SCAN_CHUNKS; dx <= SCAN_CHUNKS; dx++) {
            for (int dz = -SCAN_CHUNKS; dz <= SCAN_CHUNKS; dz++) {
                LevelChunk chunk = in.getChunkSource().getChunk(centre.x + dx, centre.z + dz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
                if (chunk == null) continue;
                for (Map.Entry<BlockPos, BlockEntity> e : chunk.getBlockEntities().entrySet()) {
                    if (e.getValue() instanceof CoreBE) FOUND.add(e.getKey().immutable());
                }
            }
        }
    }

    private static void stopAll() {
        var sounds = Minecraft.getInstance().getSoundManager();
        for (Hum hum : HUMS.values()) sounds.stop(hum);
        HUMS.clear();
    }

    public static void reset() {
        stopAll();
        FOUND.clear();
        level = null;
        ticks = 0;
    }
}
