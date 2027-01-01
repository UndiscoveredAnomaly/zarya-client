package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.block.CoreBE;
import dev.mirny.zarya.block.MrsaBlock;
import dev.mirny.zarya.block.MrsaShapes;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

public class CoreRenderer implements BlockEntityRenderer<CoreBE> {
    private static final int SCAN_HORIZONTAL = 28;
    private static final int SCAN_VERTICAL = 10;
    private static final int RESCAN_TICKS = 100;
    private static final int RESCAN_EMPTY_TICKS = 40;
    private static final double DISH_AHEAD = 2.0;

    private final CoreMesh mesh = new CoreMesh();
    private final CoreMesh.Params params = new CoreMesh.Params();
    private final CoreField field = new CoreField();
    private final CoreField.Params fieldParams = new CoreField.Params();
    private final CoreMotes motes = new CoreMotes();
    private final CoreMotes.Params moteParams = new CoreMotes.Params();
    private final Shockwave shockwave = new Shockwave();
    private final Shockwave.Params shockParams = new Shockwave.Params();
    private final CoreRings rings = new CoreRings();
    private final CoreRings.Params ringParams = new CoreRings.Params();
    private final Map<CoreBE, CoreFade> fades = new WeakHashMap<>();
    private final Map<CoreBE, Arrays> arrays = new WeakHashMap<>();
    private final Map<CoreBE, CoreEjecta> ejecta = new WeakHashMap<>();
    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();

    private static final class Arrays {
        final double[] x = new double[CoreField.ARRAYS];
        final double[] y = new double[CoreField.ARRAYS];
        final double[] z = new double[CoreField.ARRAYS];
        int count;
        long scanned = Long.MIN_VALUE;
    }

    public CoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public boolean shouldRenderOffScreen(CoreBE be) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CoreBE be) {
        return AABB.INFINITE;
    }

    @Override
    public int getViewDistance() {
        return 512;
    }

    @Override
    public void render(CoreBE be, float partialTick, PoseStack pose, MultiBufferSource buffers, int unused, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        Shockwaves.noteCore(be.getBlockPos());
        CoreLook look = CoreLook.now();
        double time = AnimClock.seconds(level.getGameTime(), partialTick);
        CoreFade fade = fades.computeIfAbsent(be, b -> new CoreFade());
        fade.update(look.lit(), time, look.speed(), look.startup());

        Matrix4f m = pose.last().pose();

        double camX = -m.m30();
        double camY = -m.m31();
        double camZ = -m.m32();

        CoreMesh.Params p = params;
        p.cx = 0.5;
        p.cy = 0.5;
        p.cz = 0.5;
        p.camX = camX;
        p.camY = camY;
        p.camZ = camZ;
        p.time = time;
        p.phase = fade.phase();
        p.level = fade.level() * look.dim();
        p.radius = look.horizon() > 0F ? CoreSettings.horizon() : CoreSettings.radius() * look.scale();
        p.rim = CoreSettings.rim();
        p.bloom = CoreSettings.bloom() * look.bright() * look.dim();
        p.look = look;

        boolean horizon = look.horizon() > 0F;
        boolean lensing = horizon && Lens.available();
        p.horizon = horizon;
        mesh.build(p);

        boolean lit = p.level > 0.001F;

        if (lit && !lensing) {
            boolean solid = p.level >= 0.999F;
            VertexConsumer vc = buffers.getBuffer(solid ? ZaryaRenderTypes.core() : ZaryaRenderTypes.coreFade());
            int alpha = solid ? 0xFF : CoreMesh.bodyAlpha(p.level);
            for (int i = 0; i < mesh.bodyCount; i++) {
                vc.addVertex(m, mesh.bodyXyz[i * 3], mesh.bodyXyz[i * 3 + 1], mesh.bodyXyz[i * 3 + 2])
                        .setColor(mesh.bodyArgb[i] & 0xFFFFFF | alpha << 24).setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
            }
        }
        if (p.bloom > 0.001F && mesh.glowCount > 0 && lit) {

            int passes = Math.max(1, Math.round(look.bright()));
            for (int i = 0; i < passes; i++) Glow.submit(m, mesh.glowXyz, mesh.glowArgb, mesh.glowCount);
        }
        if (lit && look.lens() > 0.001F && CoreSettings.flare() > 0.001F) drawFlare(m, buffers, camX, camY, camZ, p.level * look.lens(), p.radius, look.bright());
        if (lensing && lit) Lens.submit(m, p.cx, p.cy, p.cz, p.radius, look.horizon() * p.level, look.diskOuter(), look.disk() * p.level, time * CoreSettings.diskSpeed());
        if (lit && look.infall() > 0F && Lens.available()) ChamberProbe.submit(be.getBlockPos(), horizon);
        drawRings(m, look, time, p);
        drawDisk(m, look, time, p);
        drawShockwaves(be, m, buffers, time, p);

        CoreEjecta shots = ejecta.computeIfAbsent(be, b -> new CoreEjecta());
        BlockPos pos = be.getBlockPos();
        shots.update(level.getGameTime(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, p.radius,
                look.ejectaPerSecond() * CoreSettings.ejecta(), (x, y, z) -> solid(level, x, y, z));

        if (CoreSettings.field() && lit) drawField(be, level, m, buffers, camX, camY, camZ, time, p.level, p.radius);
        if (lit && (CoreSettings.motes() > 0 || shots.count > 0)) drawMotes(m, buffers, camX, camY, camZ, time, p.level, p.radius, p.bloom, look.infall(), shots, partialTick, pos);

        float surface = p.level;
        if (look.horizon() > 0F) surface = p.level * Math.max(look.disk(), look.horizon() * 0.15F);
        float[] lightRgb = lightColour(look);

        float diskShape = look.horizon();
        float diskInner = p.radius * (float) CoreDisk.innerFor(CoreSettings.spin());
        float diskOuter = look.diskOuter();
        CoreLights.submit(pos, surface, p.radius, lightRgb, diskShape, diskInner, diskOuter);
        CoreVolume.submit(pos, p.level, p.radius, lightRgb, look.unrest(), Math.max(look.disk(), look.horizon()),
                diskShape, diskInner, diskOuter);
    }

    private static float[] lightColour(CoreLook look) {
        float mix = Math.max(0F, Math.min(1F, look.disk()));
        if (mix <= 0F) return CoreLook.RIM;
        return new float[]{
                CoreLook.RIM[0] + (1F - CoreLook.RIM[0]) * mix,
                CoreLook.RIM[1] + (0.97F - CoreLook.RIM[1]) * mix,
                CoreLook.RIM[2] + (0.9F - CoreLook.RIM[2]) * mix};
    }

    private final CoreFlare flareQuad = new CoreFlare();

    private void drawFlare(Matrix4f m, MultiBufferSource buffers, double camX, double camY, double camZ, float level, float radius, float bright) {
        double distance = Math.sqrt((camX - 0.5) * (camX - 0.5) + (camY - 0.5) * (camY - 0.5) + (camZ - 0.5) * (camZ - 0.5));
        float strength = CoreFlare.strength(level, bright, distance, CoreSettings.flare());
        if (strength <= 0.004F) return;
        int color = CoreFlare.argb(strength);
        double size = radius * CoreSettings.flareSize() * CoreFlare.growth(bright);
        int passes = CoreFlare.passes(bright);
        for (int sprite = 0; sprite < 2; sprite++) {
            double halfW = size * (sprite == 0 ? CoreFlare.STAR_HALF : CoreFlare.STREAK_HALF);
            double halfH = sprite == 0 ? halfW : halfW * CoreFlare.STREAK_ASPECT;
            if (!flareQuad.build(0.5, 0.5, 0.5, camX, camY, camZ, halfW, halfH)) return;
            for (int pass = 0; pass < passes; pass++) {
                VertexConsumer vc = buffers.getBuffer(sprite == 0 ? ZaryaRenderTypes.lensStar() : ZaryaRenderTypes.lensStreak());
                for (int i = 0; i < 4; i++) {
                    float u = i == 1 || i == 2 ? 1F : 0F;
                    float v = i >= 2 ? 1F : 0F;
                    vc.addVertex(m, flareQuad.xyz[i * 3], flareQuad.xyz[i * 3 + 1], flareQuad.xyz[i * 3 + 2]).setColor(color).setUv(u, v)
                            .setLight(LightTexture.FULL_BRIGHT);
                }
            }
        }
    }

    private void drawRings(Matrix4f m, CoreLook look, double time, CoreMesh.Params p) {
        int mode = CoreSettings.rings();
        if (mode == CoreSettings.RINGS_OFF || p.bloom <= 0.001F) return;
        CoreRings.Params r = ringParams;
        if (mode == CoreSettings.RINGS_ON) {
            r.age = time;
            r.window = Double.POSITIVE_INFINITY;
            r.level = 1F;
        } else {
            if (!look.lit()) return;
            r.age = CoreLook.ringAge(ClientState.purgeAge());
            r.window = CoreLook.RINGS_WINDOW;
            r.level = p.level * (float) CoreLook.ringIntensity(ClientState.purgeAge());
        }
        r.cx = p.cx;
        r.cy = p.cy;
        r.cz = p.cz;
        r.ballRadius = p.radius;
        r.bloom = p.bloom;
        r.rate = CoreSettings.ringRate();
        r.speed = CoreSettings.ringSpeed();
        rings.build(r);
        if (rings.count > 0) Glow.submit(m, rings.xyz, rings.argb, rings.count);
    }

    private static final float LENS_HALO = 0.35F;
    private final CoreDisk disk = new CoreDisk();
    private final CoreDisk.Params diskParams = new CoreDisk.Params();

    private void drawDisk(Matrix4f m, CoreLook look, double time, CoreMesh.Params p) {
        if (look.disk() <= 0.001F || p.bloom <= 0.001F || p.level <= 0.001F) return;
        CoreDisk.Params d = diskParams;
        d.cx = p.cx;
        d.cy = p.cy;
        d.cz = p.cz;
        d.camX = p.camX;
        d.camY = p.camY;
        d.camZ = p.camZ;
        d.ballRadius = p.radius;
        d.spin = CoreSettings.spin();
        d.outer = look.diskOuter();
        d.level = p.level * look.disk();
        d.bloom = p.bloom * CoreSettings.disk() * (Lens.available() ? LENS_HALO : 1F);
        d.time = time * CoreSettings.diskSpeed();
        d.shutter = CoreSettings.diskSpeed() * CoreDisk.FRAME;
        disk.build(d);
        if (disk.count > 0) {
            Glow.submit(m, disk.xyz, disk.argbBack, disk.count);
            Glow.submitLate(m, disk.xyz, disk.argbFront, disk.count);
        }
    }

    private void drawShockwaves(CoreBE be, Matrix4f m, MultiBufferSource buffers, double time, CoreMesh.Params p) {
        for (Shockwaves.Wave wave : Shockwaves.wavesOf(be.getBlockPos())) {
            double age = time - wave.start;
            if (age < 0) continue;
            Shockwave.Params s = shockParams;
            s.cx = p.cx;
            s.cy = p.cy;
            s.cz = p.cz;
            s.camX = p.camX;
            s.camY = p.camY;
            s.camZ = p.camZ;
            s.radius = Shockwave.radius(wave.spec, p.radius, age);
            s.brightness = (float) Shockwave.brightness(wave.spec, age);
            shockwave.build(s);
            if (shockwave.count == 0) continue;
            VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.shockwave());
            for (int i = 0; i < shockwave.count; i++) {
                vc.addVertex(m, shockwave.xyz[i * 3], shockwave.xyz[i * 3 + 1], shockwave.xyz[i * 3 + 2]).setColor(shockwave.argb[i])
                        .setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
            }
        }
    }

    private boolean solid(Level level, double x, double y, double z) {
        probe.set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        BlockState state = level.getBlockState(probe);
        if (state.isAir()) return false;
        VoxelShape shape = state.getCollisionShape(level, probe);
        return !shape.isEmpty() && shape.bounds().contains(x - probe.getX(), y - probe.getY(), z - probe.getZ());
    }

    private void drawField(CoreBE be, Level level, Matrix4f m, MultiBufferSource buffers, double camX, double camY, double camZ, double time, float lit, float ball) {
        Arrays found = arrays.computeIfAbsent(be, b -> new Arrays());
        long now = level.getGameTime();
        long wait = found.count == 0 ? RESCAN_EMPTY_TICKS : RESCAN_TICKS;
        if (now < found.scanned || now - found.scanned >= wait) {
            scan(level, be.getBlockPos(), found);
            found.scanned = now;
        }
        CoreField.Params f = fieldParams;
        f.cx = 0.5;
        f.cy = 0.5;
        f.cz = 0.5;
        f.camX = camX;
        f.camY = camY;
        f.camZ = camZ;
        f.time = time;
        f.level = lit;
        f.ballRadius = ball;
        f.fieldRadius = CoreSettings.fieldRadius();
        f.fieldWidth = CoreSettings.fieldWidth();
        f.arrays = found.count;
        System.arraycopy(found.x, 0, f.dishX, 0, found.count);
        System.arraycopy(found.y, 0, f.dishY, 0, found.count);
        System.arraycopy(found.z, 0, f.dishZ, 0, found.count);
        field.build(f);
        VertexConsumer lines = buffers.getBuffer(ZaryaRenderTypes.field());
        for (int i = 0; i < field.count * 4; i++) {
            lines.addVertex(m, field.xyz[i * 3], field.xyz[i * 3 + 1], field.xyz[i * 3 + 2]).setColor(field.argb[i])
                    .setUv(0.5F, 0.5F).setLight(LightTexture.FULL_BRIGHT);
        }
    }

    private static void scan(Level level, BlockPos core, Arrays out) {
        out.count = 0;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int dx = -SCAN_HORIZONTAL; dx <= SCAN_HORIZONTAL && out.count < CoreField.ARRAYS; dx++) {
            for (int dz = -SCAN_HORIZONTAL; dz <= SCAN_HORIZONTAL && out.count < CoreField.ARRAYS; dz++) {
                for (int dy = -SCAN_VERTICAL; dy <= SCAN_VERTICAL && out.count < CoreField.ARRAYS; dy++) {
                    at.set(core.getX() + dx, core.getY() + dy, core.getZ() + dz);
                    BlockState state = level.getBlockState(at);
                    if (!(state.getBlock() instanceof MrsaBlock)) continue;
                    if (state.getValue(MrsaBlock.I) != MrsaShapes.ANCHOR_I || state.getValue(MrsaBlock.J) != MrsaShapes.ANCHOR_J
                            || state.getValue(MrsaBlock.K) != MrsaShapes.ANCHOR_K) continue;
                    double ox = -dx;
                    double oz = -dz;
                    double len = Math.hypot(ox, oz);
                    if (len < 1) continue;
                    int i = out.count++;
                    out.x[i] = dx + 0.5 + ox / len * DISH_AHEAD;
                    out.y[i] = dy + 0.5;
                    out.z[i] = dz + 0.5 + oz / len * DISH_AHEAD;
                }
            }
        }
    }

    private void drawMotes(Matrix4f m, MultiBufferSource buffers, double camX, double camY, double camZ, double time, float lit, float ball,
                           float bloom, float infall, CoreEjecta shots, float partialTick, BlockPos pos) {
        CoreMotes.Params q = moteParams;
        q.cx = 0.5;
        q.cy = 0.5;
        q.cz = 0.5;
        q.camX = camX;
        q.camY = camY;
        q.camZ = camZ;
        q.time = time;
        q.level = lit;
        q.ballRadius = ball;
        q.count = CoreSettings.motes();
        q.radius = CoreSettings.moteRadius();
        q.bloom = bloom;
        q.infall = infall;
        motes.build(q);
        shots.build(motes, q, partialTick, pos.getX(), pos.getY(), pos.getZ());
        VertexConsumer vc = buffers.getBuffer(ZaryaRenderTypes.motes());
        for (int i = 0; i < motes.count * 4; i++) {
            float u = (i & 3) == 1 || (i & 3) == 2 ? 1F : 0F;
            float v = (i & 3) >= 2 ? 1F : 0F;
            vc.addVertex(m, motes.xyz[i * 3], motes.xyz[i * 3 + 1], motes.xyz[i * 3 + 2]).setColor(motes.argb[i]).setUv(u, v)
                    .setLight(LightTexture.FULL_BRIGHT);
        }
        if (bloom > 0.001F && motes.glowCount > 0) Glow.submit(m, motes.glowXyz, motes.glowArgb, motes.glowCount * 4);
    }
}
