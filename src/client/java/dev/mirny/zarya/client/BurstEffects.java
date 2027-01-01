package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ExplosionSize;
import dev.mirny.zarya.net.ChemBurstPayload;
import dev.mirny.zarya.net.ExplosionPayload;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
public final class BurstEffects {
    private static final int MOST = 32;
    private static final double SEEN_BLOCKS = 64;
    private static final int SEGMENTS = 28;
    private static final double SCORCH_HOLD = 14;
    private static final double SCORCH_GONE = 26;

    private static final class Bit {
        double x;
        double y;
        double z;
        double lastX;
        double lastY;
        double lastZ;
        double vx;
        double vy;
        double vz;
        final double gravity;
        final double floor;
        final int rgb;
        final float size;
        int left;

        Bit(Vec3 at, Vec3 speed, double gravity, double floor, int rgb, float size, int life) {
            x = lastX = at.x;
            y = lastY = at.y;
            z = lastZ = at.z;
            vx = speed.x;
            vy = speed.y;
            vz = speed.z;
            this.gravity = gravity;
            this.floor = floor;
            this.rgb = rgb;
            this.size = size;
            this.left = life;
        }

        void tick() {
            lastX = x;
            lastY = y;
            lastZ = z;
            if (y <= floor && gravity > 0) {
                y = floor;
                vx = vy = vz = 0;
            } else {
                vy -= gravity;
                x += vx;
                y += vy;
                z += vz;
                vx *= 0.92;
                vy *= 0.96;
                vz *= 0.92;
            }
            left--;
        }
    }

    private static final class Live {
        final ChemBurstPayload.Kind kind;
        final Vec3 at;
        final float size;
        final int rgb;
        final Vec3 floor;
        final float[] rough = new float[SEGMENTS];
        final List<Bit> bits = new ArrayList<>();
        int age;

        Live(ChemBurstPayload burst, Vec3 floor, RandomSource random) {
            kind = burst.kind();
            at = new Vec3(burst.x(), burst.y(), burst.z());
            size = burst.size();
            rgb = burst.color();
            this.floor = floor;
            for (int i = 0; i < SEGMENTS; i++) rough[i] = 0.7F + random.nextFloat() * 0.6F;
        }

        boolean over() {
            double seconds = age / 20.0;
            if (kind == ChemBurstPayload.Kind.BLAST && floor != null) return seconds > SCORCH_GONE;
            return seconds > 3 && bits.isEmpty();
        }
    }

    private static final class Quads {
        private float[] xyz = new float[3 * 4 * 256];
        private int[] argb = new int[4 * 256];
        private int count;

        void add(Vector3f p, int color) {
            if (count == argb.length) {
                argb = java.util.Arrays.copyOf(argb, count * 2);
                xyz = java.util.Arrays.copyOf(xyz, count * 6);
            }
            xyz[count * 3] = p.x;
            xyz[count * 3 + 1] = p.y;
            xyz[count * 3 + 2] = p.z;
            argb[count++] = color;
        }

        void draw(MultiBufferSource.BufferSource buffers, RenderType type, Matrix4f m) {
            if (count == 0) return;
            VertexConsumer out = buffers.getBuffer(type);
            for (int i = 0; i < count; i++) {
                out.addVertex(m, xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]).setColor(argb[i]).setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
            }
            buffers.endBatch(type);
        }
    }

    private static final List<Live> LIVE = new ArrayList<>();

    private BurstEffects() {
    }

    static void start(ChemBurstPayload burst) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;
        RandomSource random = level.random;
        Vec3 at = new Vec3(burst.x(), burst.y(), burst.z());
        BlockHitResult down = level.clip(new ClipContext(at, at.subtract(0, 3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        Vec3 floor = down.getType() == HitResult.Type.MISS ? null : down.getLocation().add(0, 0.006, 0);
        Live live = new Live(burst, floor, random);
        double ground = floor == null ? -Double.MAX_VALUE : floor.y + 0.02;
        float size = burst.size();
        switch (burst.kind()) {
            case BLAST -> {
                int power = Math.min(8, Math.max(1, (int) size));
                scatter(level, ParticleTypes.FLAME, at, 14 * power, 0.12 + 0.02 * power, random);
                scatter(level, ParticleTypes.LAVA, at, 3 * power, 0.1, random);
                scatter(level, ParticleTypes.FIREWORK, at, 8 * power, 0.35, random);
                scatter(level, ParticleTypes.LARGE_SMOKE, at, 8 * power, 0.08 + 0.01 * power, random);
                if (burst.color() != ExplosionPayload.NO_LIQUID) {
                    scatter(level, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GLASS.defaultBlockState()), at, 18, 0.25, random);
                    drops(live, random, 22 + 4 * power, 0.22, 0.04, ground, burst.color(), 0.035F, 60);
                }
            }
            case FIZZ -> {
                scatter(level, ParticleTypes.SMOKE, at, 8, 0.02, random);
                scatter(level, ParticleTypes.BUBBLE_POP, at, 10, 0.05, random);
                drops(live, random, 8, 0.08, 0.04, ground, burst.color(), 0.025F, 30);
            }
            case FLASH -> scatter(level, ParticleTypes.FIREWORK, at, 24, 0.4, random);
            case PUSH, SHOCKWAVE -> {
                scatter(level, ParticleTypes.POOF, at, 14, 0.15 + 0.02 * size, random);
                drops(live, random, 40, 0.1 * size, 0, ground, burst.color(), 0.04F, 9);
            }
            case PULL -> {
                for (int i = 0; i < 48; i++) {
                    Vec3 way = direction(random);
                    live.bits.add(new Bit(at.add(way.scale(size)), way.scale(-size / 9.0), 0, ground, burst.color(), 0.04F, 9));
                }
            }
            case SPRAY -> drops(live, random, 60, 0.28, 0.045, ground, burst.color(), 0.04F, 50);
        }
        LIVE.add(live);
        if (LIVE.size() > MOST) LIVE.remove(0);
    }

    static void explosion(ExplosionPayload explosion) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Vec3 eye = mc.player.getEyePosition();
        shake(explosion.size(), eye.x - explosion.x(), eye.y - explosion.y(), eye.z - explosion.z());
        if (eye.distanceTo(new Vec3(explosion.x(), explosion.y(), explosion.z())) > SEEN_BLOCKS) return;
        start(new ChemBurstPayload(ChemBurstPayload.Kind.BLAST, explosion.x(), explosion.y(), explosion.z(), explosion.look(), explosion.color()));
    }

    private static void shake(ExplosionSize size, double x, double y, double z) {
        double away = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
        double base = Math.sqrt(size.max() / (away + 1));
        double strength;
        float seconds = 1F;
        if (away <= size.nearBlocks()) {
            strength = Math.min(5, base);
            seconds = 1.5F;
        } else if (away < size.farBlocks()) {
            strength = Math.min(1.5, Math.max(base, size.devastation() * 3));
        } else {
            strength = size.heavy() > 0 ? Math.min(1.5, size.devastation() / 4.0) : 0;
        }
        if (strength > 0) ScreenShakes.shake(new ScreenShake.Spec((float) strength, seconds, 11F, 2F), 1);
    }

    private static Vec3 direction(RandomSource random) {
        double y = random.nextDouble() * 2 - 1;
        double angle = random.nextDouble() * Math.PI * 2;
        double flat = Math.sqrt(1 - y * y);
        return new Vec3(Math.cos(angle) * flat, y, Math.sin(angle) * flat);
    }

    private static void scatter(ClientLevel level, ParticleOptions what, Vec3 at, int count, double speed, RandomSource random) {
        for (int i = 0; i < count; i++) {
            Vec3 way = direction(random).scale(speed * (0.3 + random.nextDouble()));
            level.addParticle(what, true, at.x, at.y, at.z, way.x, way.y, way.z);
        }
    }

    private static void drops(Live live, RandomSource random, int count, double speed, double gravity, double ground, int rgb, float size, int life) {
        for (int i = 0; i < count; i++) {
            Vec3 way = direction(random).scale(speed * (0.3 + random.nextDouble()));
            if (gravity > 0) way = way.add(0, speed * 0.6, 0);
            live.bits.add(new Bit(live.at, way, gravity, ground, rgb, size, life + random.nextInt(life / 2 + 1)));
        }
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            LIVE.clear();
            return;
        }
        if (mc.isPaused()) return;
        RandomSource random = mc.level.random;
        for (Iterator<Live> it = LIVE.iterator(); it.hasNext(); ) {
            Live live = it.next();
            live.age++;
            live.bits.forEach(Bit::tick);
            live.bits.removeIf(bit -> bit.left <= 0);
            if (live.kind == ChemBurstPayload.Kind.BLAST && live.age < 30) {
                for (int i = 0; i < 2; i++) {
                    mc.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                            live.at.x + random.nextGaussian() * 0.25, live.at.y, live.at.z + random.nextGaussian() * 0.25,
                            random.nextGaussian() * 0.006, 0.05 + random.nextDouble() * 0.03, random.nextGaussian() * 0.006);
                }
            }
            if (live.over()) it.remove();
        }
    }

    @SubscribeEvent
    public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        LIVE.clear();
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LIVE.isEmpty()) return;
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        Vector3f right = new Vector3f(camera.getLeftVector()).negate();
        Vector3f up = new Vector3f(camera.getUpVector());
        Vector3f east = new Vector3f(1, 0, 0);
        Vector3f south = new Vector3f(0, 0, 1);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Quads dark = new Quads();
        Quads light = new Quads();
        for (Live live : LIVE) {
            double t = (live.age + partial) / 20.0;
            Vector3f at = relative(live.at.x, live.at.y, live.at.z, cam);
            float size = live.size;
            switch (live.kind) {
                case BLAST -> {
                    if (live.floor != null) scorch(dark, live, relative(live.floor.x, live.floor.y, live.floor.z, cam), east, south, t);
                    float scale = 0.5F + 0.32F * Math.min(8F, size);
                    if (t < 0.12) disc(light, at, right, up, scale * 1.3F, argb(0xFFFFFF, 1 - t / 0.12 * 0.3), argb(0xFFE9B0, 0));
                    if (t < 0.5) {
                        double k = t / 0.5;
                        float radius = scale * (float) (0.5 + 1.3 * ease(k));
                        disc(light, at, right, up, radius, argb(0xFFB347, 0.95 * (1 - k)), argb(0xD9480F, 0));
                        disc(light, at, right, up, radius * 0.45F, argb(0xFFF3C4, 1 - k), argb(0xFFB347, 0));
                    }
                    if (t < 0.4) {
                        double k = t / 0.4;
                        float radius = (float) ((1.5 + 1.4 * Math.sqrt(2.0 * size)) * ease(k));
                        ring(light, at, right, up, radius * 0.82F, radius, argb(0xFFFFFF, 0), argb(0xFFE2C0, 0.45 * (1 - k)));
                        if (live.floor != null) ring(light, relative(live.at.x, live.floor.y + 0.03, live.at.z, cam), east, south, radius * 0.75F, radius, argb(0xFFFFFF, 0), argb(0xFFE2C0, 0.6 * (1 - k)));
                    }
                }
                case FLASH -> {
                    if (t < 0.35) disc(light, at, right, up, 0.6F + 0.35F * size, argb(0xFFFFFF, 1 - t / 0.35), argb(0xE8F0FF, 0));
                }
                case PUSH, PULL, SHOCKWAVE -> {
                    if (t < 0.45) {
                        double k = t / 0.45;
                        double reach = live.kind == ChemBurstPayload.Kind.PULL ? 1 - ease(k) : ease(k);
                        float radius = (float) (0.2 + size * reach);
                        int rgb = live.kind == ChemBurstPayload.Kind.SHOCKWAVE ? 0xDDEBFF : live.rgb;
                        ring(light, at, right, up, radius * 0.75F, radius, argb(rgb, 0), argb(rgb, 0.7 * (1 - k)));
                        if (live.floor != null) ring(light, relative(live.at.x, live.floor.y + 0.03, live.at.z, cam), east, south, radius * 0.7F, radius, argb(rgb, 0), argb(rgb, 0.55 * (1 - k)));
                    }
                }
                case FIZZ, SPRAY -> {
                }
            }
            for (Bit bit : live.bits) {
                Vector3f p = relative(bit.lastX + (bit.x - bit.lastX) * partial, bit.lastY + (bit.y - bit.lastY) * partial, bit.lastZ + (bit.z - bit.lastZ) * partial, cam);
                disc(dark, p, right, up, bit.size, argb(bit.rgb, 0.95), argb(bit.rgb, 0.7));
            }
        }
        Matrix4f m = event.getPoseStack().last().pose();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        dark.draw(buffers, ZaryaRenderTypes.coreFade(), m);
        light.draw(buffers, ZaryaRenderTypes.shockwave(), m);
        if (light.count > 0) Glow.submit(m, light.xyz, light.argb, light.count);
    }

    private static void scorch(Quads into, Live live, Vector3f at, Vector3f east, Vector3f south, double t) {
        double fade = t < SCORCH_HOLD ? Math.min(1, t / 0.15) : Math.max(0, 1 - (t - SCORCH_HOLD) / (SCORCH_GONE - SCORCH_HOLD));
        if (fade <= 0) return;
        float radius = 0.45F + 0.28F * Math.min(8F, live.size);
        for (int i = 0; i < SEGMENTS; i++) {
            float a = radius * live.rough[i];
            float b = radius * live.rough[(i + 1) % SEGMENTS];
            Vector3f inner0 = around(at, east, south, i, a * 0.5F);
            Vector3f inner1 = around(at, east, south, i + 1, b * 0.5F);
            into.add(at, argb(0x0B0908, 0.8 * fade));
            into.add(at, argb(0x0B0908, 0.8 * fade));
            into.add(inner1, argb(0x0B0908, 0.65 * fade));
            into.add(inner0, argb(0x0B0908, 0.65 * fade));
            into.add(inner0, argb(0x0B0908, 0.65 * fade));
            into.add(inner1, argb(0x0B0908, 0.65 * fade));
            into.add(around(at, east, south, i + 1, b), argb(0x0B0908, 0));
            into.add(around(at, east, south, i, a), argb(0x0B0908, 0));
        }
    }

    private static void disc(Quads into, Vector3f at, Vector3f right, Vector3f up, float radius, int centre, int edge) {
        int sides = radius < 0.1F ? 6 : SEGMENTS;
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides;
            double b = Math.PI * 2 * (i + 1) / sides;
            into.add(at, centre);
            into.add(at, centre);
            into.add(point(at, right, up, b, radius), edge);
            into.add(point(at, right, up, a, radius), edge);
        }
    }

    private static void ring(Quads into, Vector3f at, Vector3f right, Vector3f up, float inner, float outer, int inside, int outside) {
        for (int i = 0; i < SEGMENTS; i++) {
            into.add(around(at, right, up, i, inner), inside);
            into.add(around(at, right, up, i + 1, inner), inside);
            into.add(around(at, right, up, i + 1, outer), outside);
            into.add(around(at, right, up, i, outer), outside);
        }
    }

    private static Vector3f around(Vector3f at, Vector3f right, Vector3f up, int step, float radius) {
        return point(at, right, up, Math.PI * 2 * step / SEGMENTS, radius);
    }

    private static Vector3f point(Vector3f at, Vector3f right, Vector3f up, double angle, float radius) {
        float x = (float) Math.cos(angle) * radius;
        float y = (float) Math.sin(angle) * radius;
        return new Vector3f(at).add(right.x * x + up.x * y, right.y * x + up.y * y, right.z * x + up.z * y);
    }

    private static Vector3f relative(double x, double y, double z, Vec3 cam) {
        return new Vector3f((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z));
    }

    private static double ease(double k) {
        double left = 1 - Math.min(1, k);
        return 1 - left * left * left;
    }

    private static int argb(int rgb, double alpha) {
        return (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb & 0xFFFFFF;
    }
}
