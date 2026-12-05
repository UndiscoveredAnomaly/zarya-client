package dev.mirny.zarya;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ZaryaMod.ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MRSA_SMOKE =
            PARTICLES.register("mrsa_smoke", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MRSA_FLAME =
            PARTICLES.register("mrsa_flame", () -> new SimpleParticleType(false));

    private ModParticles() {
    }
}
