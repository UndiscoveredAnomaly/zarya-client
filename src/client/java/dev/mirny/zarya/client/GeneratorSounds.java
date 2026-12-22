package dev.mirny.zarya.client;

import dev.mirny.zarya.ModSounds;
import dev.mirny.zarya.block.MachineBE;
import dev.mirny.zarya.block.MachineBlock;
import dev.mirny.zarya.block.MachineShape;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

final class GeneratorSounds {
    private static final double RANGE = 44;
    private static final Map<MachineBE, State> STATES = new WeakHashMap<>();

    private enum Role {
        STARTUP, LOOP_AFTER_STARTUP, LOOP, SHUTDOWN
    }

    private static final class State {
        boolean running;
        Engine loop;
    }

    private GeneratorSounds() {
    }

    static void tick(MachineBE generator) {
        boolean on = generator.running();
        boolean near = near(middle(generator));
        State s = STATES.get(generator);
        if (s == null) {
            s = new State();
            s.running = on;
            STATES.put(generator, s);
        }
        if (s.running != on) {
            s.running = on;
            if (near && on) {
                play(generator, Role.STARTUP);
                s.loop = play(generator, Role.LOOP_AFTER_STARTUP);
            } else if (near) {
                play(generator, Role.SHUTDOWN);
            }
        }
        if (on && near && (s.loop == null || s.loop.isStopped() || !Minecraft.getInstance().getSoundManager().isActive(s.loop))) {
            s.loop = play(generator, Role.LOOP);
        }
    }

    private static Engine play(MachineBE generator, Role role) {
        Engine sound = new Engine(generator, role);
        Minecraft.getInstance().getSoundManager().play(sound);
        return sound;
    }

    private static Vec3 middle(MachineBE generator) {
        MachineShape shape = generator.kind().shape();
        double[] m = shape.toWorld(shape.width * 8, shape.height * 8, shape.depth * 8, MachineBlock.quarter(generator.getBlockState()));
        return new Vec3(generator.getBlockPos().getX() + m[0], generator.getBlockPos().getY() + m[1], generator.getBlockPos().getZ() + m[2]);
    }

    private static boolean near(Vec3 at) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.position().distanceToSqr(at) <= RANGE * RANGE;
    }

    private static final class Engine extends AbstractTickableSoundInstance {
        private final MachineBE generator;
        private final Role role;
        private int age;
        private int released;

        private Engine(MachineBE generator, Role role) {
            super(event(role), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
            this.generator = generator;
            this.role = role;
            this.looping = role == Role.LOOP || role == Role.LOOP_AFTER_STARTUP;
            this.volume = level();
            Vec3 at = middle(generator);
            this.x = at.x;
            this.y = at.y;
            this.z = at.z;
        }

        private static SoundEvent event(Role role) {
            return switch (role) {
                case STARTUP -> ModSounds.GENERATOR_STARTUP.get();
                case SHUTDOWN -> ModSounds.GENERATOR_SHUTDOWN.get();
                default -> ModSounds.GENERATOR_LOOP.get();
            };
        }

        private float level() {
            return looping ? GeneratorSoundLook.loop(age, role == Role.LOOP_AFTER_STARTUP) : 1F;
        }

        private boolean over() {
            if (generator.isRemoved() || generator.getLevel() != Minecraft.getInstance().level) return true;
            return role != Role.SHUTDOWN && !generator.running() || looping && !near(new Vec3(x, y, z));
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            age++;
            if (released > 0 || over()) released++;
            volume = level() * GeneratorSoundLook.release(released);
            if (released >= GeneratorSoundLook.RELEASE_TICKS) stop();
        }
    }
}
