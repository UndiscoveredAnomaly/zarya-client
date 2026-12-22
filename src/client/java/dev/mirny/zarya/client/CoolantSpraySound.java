package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.block.MachineShape;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;

final class CoolantSpraySound extends AbstractTickableSoundInstance {
    private static final double RANGE = 24;
    private static final Map<BlockPos, CoolantSpraySound> PLAYING = new HashMap<>();

    private final MachineBE pipe;

    private CoolantSpraySound(MachineBE pipe) {
        super(ModSounds.COOLANT_SPRAY.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.pipe = pipe;
        this.looping = true;
        this.volume = 1F;
        MachineShape shape = pipe.kind().shape();
        double[] middle = shape.toWorld(shape.width * 8, 8, shape.depth * 8, MachineBlock.quarter(pipe.getBlockState()));
        this.x = pipe.getBlockPos().getX() + middle[0];
        this.y = pipe.getBlockPos().getY() + middle[1];
        this.z = pipe.getBlockPos().getZ() + middle[2];
    }

    static void keep(MachineBE pipe) {
        BlockPos pos = pipe.getBlockPos();
        Minecraft mc = Minecraft.getInstance();
        CoolantSpraySound sound = PLAYING.get(pos);
        if (sound != null && sound.pipe == pipe && !sound.isStopped() && mc.getSoundManager().isActive(sound)) return;
        if (mc.player == null || mc.player.distanceToSqr(pos.getCenter()) > RANGE * RANGE) return;
        if (sound != null) mc.getSoundManager().stop(sound);
        sound = new CoolantSpraySound(pipe);
        PLAYING.put(pos.immutable(), sound);
        mc.getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        if (pipe.isRemoved() || pipe.hidden("pipe_cracked") || !pipe.running() || pipe.getLevel() != Minecraft.getInstance().level) {
            stop();
            PLAYING.remove(pipe.getBlockPos(), this);
        }
    }
}
