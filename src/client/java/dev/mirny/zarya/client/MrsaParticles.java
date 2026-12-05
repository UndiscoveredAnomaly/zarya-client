package dev.mirny.zarya.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.mirny.zarya.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.LargeSmokeParticle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public final class MrsaParticles {
    public static final ParticleRenderType RENDER_TYPE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public boolean isTranslucent() {
            return false;
        }

        @Override
        public String toString() {
            return "ZARYA_MRSA_EXHAUST";
        }
    };

    private MrsaParticles() {
    }

    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.MRSA_SMOKE.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Smoke(level, x, y, z, vx, vy, vz, sprites));
        event.registerSpriteSet(ModParticles.MRSA_FLAME.get(), sprites -> (type, level, x, y, z, vx, vy, vz) -> {
            Flame flame = new Flame(level, x, y, z, vx, vy, vz);
            flame.pickSprite(sprites);
            return flame;
        });
    }

    private static final class Smoke extends LargeSmokeParticle {
        Smoke(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z, vx, vy, vz, sprites);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return RENDER_TYPE;
        }
    }

    private static final class Flame extends FlameParticle {
        Flame(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            super(level, x, y, z, vx, vy, vz);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return RENDER_TYPE;
        }
    }
}
