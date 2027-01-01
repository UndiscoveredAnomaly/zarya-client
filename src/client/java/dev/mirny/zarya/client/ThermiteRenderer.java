package dev.mirny.zarya.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.block.ThermiteBurn;
import dev.mirny.zarya.block.ThermiteGroup;
import dev.mirny.zarya.block.ThermitePanelBE;
import dev.mirny.zarya.block.ThermitePanelBlock;
import dev.mirny.zarya.block.ThermitePhase;
import dev.mirny.zarya.common.ChemVessel;
import dev.mirny.zarya.common.ThermitePatch;
import dev.mirny.zarya.item.ChemItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class ThermiteRenderer implements BlockEntityRenderer<ThermitePanelBE> {
    private static final int N = ThermiteBurn.CELLS;
    private static final int NONE = 0;
    private static final int PLAIN = 1;
    private static final int CHAR = 2;
    private static final int HOT = 3;
    private static final int STAIN = 4;
    private static final int FRONT_LIGHT = 0;
    private static final int BACK_LIGHT = 1;
    private static final int INNER_LIGHT = 2;
    private static final float[][] CHARS = {{0.20F, 0.17F, 0.16F}, {0.34F, 0.22F, 0.17F}, {0.52F, 0.40F, 0.33F}, {0.70F, 0.61F, 0.55F}};
    private static final double ICON_RANGE = 5;
    private static final double ICON_SIZE = 0.62;
    private static final ResourceLocation ICON_WHITE = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/block/thermite_icon_white.png");
    private static final ResourceLocation ICON_BLACK = ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "textures/block/thermite_icon_black.png");
    private static final Map<BlockState, Boolean> BRIGHT = new java.util.HashMap<>();
    private static final Map<Key, int[]> GRIDS = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, int[]> eldest) {
            return size() > 48;
        }
    };

    private final Map<ThermitePanelBE, Mesh> meshes = new WeakHashMap<>();

    private record Key(long seed, int width, int height, boolean wall, int progress) {
    }

    private record Quad(float[] corners, float[] uv, Direction face, int kind, int level, int light) {
    }

    private record Mesh(List<Object> key, List<Quad> quads) {
    }

    private record Shape(Direction.Axis axis, Direction poured) {
        double[] local(double a, double y, double t) {
            Direction u = ThermiteGroup.u(axis);
            Direction v = ThermiteGroup.v(axis);
            double[] at = {0, 0, 0};
            at[u.getAxis().ordinal()] = a;
            at[v.getAxis().ordinal()] = y;
            at[poured.getAxis().ordinal()] = poured.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 - t : t;
            return at;
        }
    }

    public ThermiteRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(ThermitePanelBE be) {
        return new AABB(be.getBlockPos()).inflate(ThermitePatch.MAX_SIDE);
    }

    @Override
    public void render(ThermitePanelBE be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        BlockState state = be.getBlockState();
        if (!(state.getBlock() instanceof ThermitePanelBlock)) return;
        ThermitePhase phase = state.getValue(ThermitePanelBlock.PHASE);
        if (phase == ThermitePhase.INTACT) {
            tell(be, level, pose, buffers);
            return;
        }
        long now = level.getGameTime() / 2 * 2;
        double progress = 0;
        int cool = 0;
        if (phase == ThermitePhase.BURNING) progress = Mth.clamp((now - be.burnStart()) / (double) ThermiteBurn.BURN_TICKS, 0, 1);
        if (phase == ThermitePhase.OPEN) {
            progress = 1;
            cool = (int) Mth.clamp((now - be.openedAt()) * 16 / ThermiteBurn.COOL_TICKS, 0, 16);
        }
        BlockState material = be.getMaterial();
        List<Object> key = List.of(phase, (int) Math.round(progress * ThermiteBurn.BURN_TICKS), cool, be.seed(), material, be.gx(), be.gy(), be.gw(), be.gh(), be.axis(), be.poured());
        Mesh mesh = meshes.get(be);
        if (mesh == null || !mesh.key().equals(key)) {
            mesh = new Mesh(key, phase == ThermitePhase.LOADED ? stain(be) : burnt(be, phase, progress, cool / 16.0));
            meshes.put(be, mesh);
        }
        draw(be, level, material, mesh.quads(), phase == ThermitePhase.LOADED, pose.last(), buffers);
    }

    private static List<Quad> burnt(ThermitePanelBE be, ThermitePhase phase, double progress, double cool) {
        long seed = be.seed();
        int gw = be.gw();
        int gh = be.gh();
        boolean wall = be.axis() != Direction.Axis.Y;
        int width = gw * N;
        int height = gh * N;
        Key key = new Key(seed, gw, gh, wall, (int) Math.round(progress * ThermiteBurn.BURN_TICKS));
        int[] grid = GRIDS.computeIfAbsent(key, k -> ThermiteBurn.solid(seed, gw, gh, wall, progress));
        int ox = be.gx() * N;
        int oy = be.gy() * N;
        double[] dist = new double[N * N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) dist[j * N + i] = ThermiteBurn.distance(seed, gw, gh, ox + i, oy + j);
        }
        Shape shape = new Shape(be.axis(), be.poured());
        Direction u = ThermiteGroup.u(be.axis());
        Direction v = ThermiteGroup.v(be.axis());
        Direction[] faces = {be.poured(), be.poured().getOpposite(), u.getOpposite(), u, v.getOpposite(), v};
        List<Quad> quads = new ArrayList<>();
        int[] plane = new int[N * N];
        for (int face = 0; face < 6; face++) {
            for (int slice = 0; slice < N; slice++) {
                boolean any = false;
                for (int b = 0; b < N; b++) {
                    for (int a = 0; a < N; a++) {
                        int i = face < 2 ? a : face < 4 ? slice : a;
                        int j = face < 2 ? b : face < 4 ? a : slice;
                        int k = face < 2 ? slice : b;
                        int cx = ox + i;
                        int cy = oy + j;
                        int style = NONE;
                        if ((grid[cy * width + cx] >> k & 1) != 0) {
                            int nx = cx + (face == 2 ? -1 : face == 3 ? 1 : 0);
                            int ny = cy + (face == 4 ? -1 : face == 5 ? 1 : 0);
                            int nk = k + (face == 0 ? -1 : face == 1 ? 1 : 0);
                            boolean empty;
                            if (nk < 0 || nk >= N) empty = true;
                            else if (nx < 0 || ny < 0 || nx >= width || ny >= height) empty = false;
                            else empty = (grid[ny * width + nx] >> nk & 1) == 0;
                            if (empty) style = style(face, k, nk, cx, cy, dist[j * N + i], seed, grid, gw, gh, progress, cool);
                        }
                        plane[b * N + a] = style;
                        any |= style != NONE;
                    }
                }
                if (any) merge(plane, quads, shape, faces[face], face, slice);
            }
        }
        return quads;
    }

    private static int code(int kind, int level, int light) {
        return kind * 100 + level * 10 + light;
    }

    private static int style(int face, int k, int nk, int cx, int cy, double dist, long seed, int[] grid, int gw, int gh, double progress, double cool) {
        int width = gw * N;
        int height = gh * N;
        double reaches = dist * ThermiteBurn.SPREAD;
        if (face == 0 && nk < 0) {
            if (scorched(grid, width, height, cx, cy, 0)) return code(CHAR, 2, FRONT_LIGHT);
            if (reaches - progress < 0.05) return code(CHAR, 3, FRONT_LIGHT);
            return code(PLAIN, 0, FRONT_LIGHT);
        }
        if (face == 1 && nk >= N) {
            if (scorched(grid, width, height, cx, cy, N - 1)) return code(CHAR, 2, BACK_LIGHT);
            int gone = N - Integer.bitCount(grid[cy * width + cx]);
            if (cool == 0 && gone >= 13) return code(HOT, 0, BACK_LIGHT);
            if (cool == 0 && gone >= 6) return code(CHAR, gone >= 10 ? 1 : 3, BACK_LIGHT);
            if (ThermiteBurn.depth(seed, gw, gh, cx, cy, progress) >= 6) return code(CHAR, 3, BACK_LIGHT);
            return code(PLAIN, 0, BACK_LIGHT);
        }
        double age = progress - reaches - ThermiteBurn.DIG * k / N;
        double heat = Mth.clamp(1 - age / 0.25, 0, 1);
        heat = Math.max(heat, 0.3) * (1 - cool);
        if (heat > 0.45) return code(HOT, Math.min(3, (int) ((heat - 0.45) * 7)), INNER_LIGHT);
        return code(CHAR, heat > 0.2 ? 1 : 0, INNER_LIGHT);
    }

    private static boolean scorched(int[] grid, int width, int height, int cx, int cy, int k) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (Math.abs(dx) + Math.abs(dy) > 2) continue;
                int x = cx + dx;
                int y = cy + dy;
                if (x >= 0 && y >= 0 && x < width && y < height && (grid[y * width + x] >> k & 1) == 0) return true;
            }
        }
        return false;
    }

    private static void merge(int[] plane, List<Quad> quads, Shape shape, Direction normal, int face, int slice) {
        for (int b = 0; b < N; b++) {
            for (int a = 0; a < N; a++) {
                int style = plane[b * N + a];
                if (style == NONE) continue;
                int w = 1;
                while (a + w < N && plane[b * N + a + w] == style) w++;
                int h = 1;
                grow:
                while (b + h < N) {
                    for (int x = a; x < a + w; x++) if (plane[(b + h) * N + x] != style) break grow;
                    h++;
                }
                for (int y = b; y < b + h; y++) for (int x = a; x < a + w; x++) plane[y * N + x] = NONE;
                double a0 = a / (double) N;
                double a1 = (a + w) / (double) N;
                double b0 = b / (double) N;
                double b1 = (b + h) / (double) N;
                double[][] corners;
                if (face < 2) {
                    double t = (slice + (face == 0 ? 0 : 1)) / (double) N;
                    corners = new double[][]{shape.local(a0, b0, t), shape.local(a1, b0, t), shape.local(a1, b1, t), shape.local(a0, b1, t)};
                } else if (face < 4) {
                    double s = (slice + (face == 2 ? 0 : 1)) / (double) N;
                    corners = new double[][]{shape.local(s, a0, b0), shape.local(s, a1, b0), shape.local(s, a1, b1), shape.local(s, a0, b1)};
                } else {
                    double s = (slice + (face == 4 ? 0 : 1)) / (double) N;
                    corners = new double[][]{shape.local(a0, s, b0), shape.local(a1, s, b0), shape.local(a1, s, b1), shape.local(a0, s, b1)};
                }
                quads.add(quad(corners, normal, style / 100, style / 10 % 10, style % 10));
            }
        }
    }

    private static Quad quad(double[][] corners, Direction normal, int kind, int level, int light) {
        float[] points = new float[12];
        float[] uv = new float[8];
        for (int n = 0; n < 4; n++) {
            double x = corners[n][0];
            double y = corners[n][1];
            double z = corners[n][2];
            points[n * 3] = (float) x;
            points[n * 3 + 1] = (float) y;
            points[n * 3 + 2] = (float) z;
            double s = switch (normal) {
                case DOWN, UP, SOUTH -> x;
                case NORTH -> 1 - x;
                case WEST -> z;
                case EAST -> 1 - z;
            };
            double t = switch (normal) {
                case DOWN -> 1 - z;
                case UP -> z;
                default -> 1 - y;
            };
            uv[n * 2] = (float) Mth.clamp(s, 0, 1);
            uv[n * 2 + 1] = (float) Mth.clamp(t, 0, 1);
        }
        return new Quad(points, uv, normal, kind, level, light);
    }

    private static List<Quad> stain(ThermitePanelBE be) {
        Shape shape = new Shape(be.axis(), be.poured());
        List<Quad> quads = new ArrayList<>();
        int[] plane = new int[N * N];
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                double dist = ThermiteBurn.distance(be.seed(), be.gw(), be.gh(), be.gx() * N + i, be.gy() * N + j);
                plane[j * N + i] = dist > ThermiteBurn.STAIN ? NONE : code(STAIN, dist < 0.23 ? 2 : dist < 0.4 ? 1 : 0, FRONT_LIGHT);
            }
        }
        merge(plane, quads, shape, be.poured(), 0, 0);
        return quads;
    }

    private static float shade(Direction face) {
        return switch (face) {
            case UP -> 1.0F;
            case DOWN -> 0.5F;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
        };
    }

    private static TextureAtlasSprite sprite(BlockState material, Direction face) {
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(material);
        List<BakedQuad> quads = model.getQuads(material, face, RandomSource.create(42), ModelData.EMPTY, null);
        return quads.isEmpty() ? model.getParticleIcon(ModelData.EMPTY) : quads.get(0).getSprite();
    }

    private static void draw(ThermitePanelBE be, Level level, BlockState material, List<Quad> quads, boolean stain,
                             PoseStack.Pose pose, MultiBufferSource buffers) {
        BlockPos pos = be.getBlockPos();
        int front = LevelRenderer.getLightColor(level, pos.relative(be.poured()));
        int back = LevelRenderer.getLightColor(level, pos.relative(be.poured().getOpposite()));
        int inner = LightTexture.pack(Math.max(LightTexture.block(front), LightTexture.block(back)), Math.max(LightTexture.sky(front), LightTexture.sky(back)));
        VertexConsumer out = buffers.getBuffer(stain ? RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS) : RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[6];
        TextureAtlasSprite lava = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.LAVA.defaultBlockState());
        float lift = stain ? 0.004F : 0;
        for (Quad q : quads) {
            Direction face = q.face();
            float shade = shade(face);
            TextureAtlasSprite sprite = lava;
            float r;
            float g;
            float b;
            float alpha = 1;
            int light = q.light() == FRONT_LIGHT ? front : q.light() == BACK_LIGHT ? back : inner;
            if (q.kind() == HOT) {
                float glow = (0.62F + 0.127F * q.level()) * (0.75F + 0.25F * shade);
                r = g = b = glow;
                light = LightTexture.FULL_BRIGHT;
            } else {
                if (sprites[face.ordinal()] == null) sprites[face.ordinal()] = sprite(material, face);
                sprite = sprites[face.ordinal()];
                if (q.kind() == CHAR) {
                    r = CHARS[q.level()][0] * shade;
                    g = CHARS[q.level()][1] * shade;
                    b = CHARS[q.level()][2] * shade;
                } else if (q.kind() == STAIN) {
                    r = 0.42F * shade;
                    g = 0.07F * shade;
                    b = 0.04F * shade;
                    alpha = 0.4F + 0.17F * q.level();
                } else {
                    r = g = b = shade;
                }
            }
            float[] p = q.corners();
            for (int n = 0; n < 4; n++) {
                out.addVertex(pose, p[n * 3] + face.getStepX() * lift, p[n * 3 + 1] + face.getStepY() * lift, p[n * 3 + 2] + face.getStepZ() * lift)
                        .setColor(r, g, b, alpha)
                        .setUv(sprite.getU(q.uv()[n * 2]), sprite.getV(q.uv()[n * 2 + 1]))
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(pose, 0, 1, 0);
            }
        }
    }

    private static boolean holding(Player player) {
        for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            ChemVessel vessel = ChemItem.of(stack);
            if (vessel != null && vessel.pours() && ChemItem.mix(stack).contents().getOrDefault("thermite", 0.0) > 0) return true;
        }
        return false;
    }

    private static boolean bright(BlockState material, TextureAtlasSprite sprite) {
        return BRIGHT.computeIfAbsent(material, k -> {
            var image = sprite.contents().getOriginalImage();
            long sum = 0;
            int count = 0;
            for (int x = 0; x < sprite.contents().width(); x++) {
                for (int y = 0; y < sprite.contents().height(); y++) {
                    int px = image.getPixelRGBA(x, y);
                    if (((px >>> 24) & 255) < 128) continue;
                    sum += ((px & 255) * 299 + ((px >> 8) & 255) * 587 + ((px >> 16) & 255) * 114) / 1000;
                    count++;
                }
            }
            return count > 0 && sum / (double) count > 140;
        });
    }

    private static void tell(ThermitePanelBE be, Level level, PoseStack pose, MultiBufferSource buffers) {
        Player player = Minecraft.getInstance().player;
        BlockPos pos = be.getBlockPos();
        if (player == null || !holding(player) || player.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) > ICON_RANGE + 3) return;
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).isSolidRender(level, pos.relative(side))) continue;
            ThermiteGroup.Patch patch = ThermiteGroup.find(level, pos, side.getAxis());
            if (patch.verdict() != ThermitePatch.Verdict.OK || !patch.origin().equals(pos)) continue;
            Direction u = ThermiteGroup.u(side.getAxis());
            Direction v = ThermiteGroup.v(side.getAxis());
            BlockPos middle = pos.relative(u, patch.width() / 2).relative(v, patch.height() / 2).relative(side);
            if (level.getBlockState(middle).isSolidRender(level, middle)) continue;
            Shape shape = new Shape(side.getAxis(), side);
            double[] centre = shape.local(patch.width() / 2.0, patch.height() / 2.0, 0);
            Vec3 target = new Vec3(pos.getX() + centre[0], pos.getY() + centre[1], pos.getZ() + centre[2]);
            Vec3 eye = player.getEyePosition();
            if (eye.subtract(target).dot(Vec3.atLowerCornerOf(side.getNormal())) <= 0) continue;
            double distance = eye.distanceTo(target);
            double aim = player.getLookAngle().dot(target.subtract(eye).normalize());
            float alpha = (float) (Mth.clamp((aim - 0.8) / 0.15, 0, 1) * Mth.clamp((ICON_RANGE - distance) / 1.5, 0, 1));
            if (alpha <= 0.01F) continue;
            BlockState material = be.getMaterial();
            icon(shape, patch, side, alpha, bright(material, sprite(material, side)), player, pose.last(), buffers);
        }
    }

    private static void icon(Shape shape, ThermiteGroup.Patch patch, Direction side, float alpha, boolean dark, Player player,
                             PoseStack.Pose pose, MultiBufferSource buffers) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucent(dark ? ICON_BLACK : ICON_WHITE));
        double half = ICON_SIZE / 2;
        Vec3 up = side.getAxis() == Direction.Axis.Y
                ? Vec3.atLowerCornerOf(player.getDirection().getNormal()).scale(side == Direction.UP ? 1 : -1)
                : new Vec3(0, 1, 0);
        Vec3 right = up.cross(Vec3.atLowerCornerOf(side.getNormal()));
        double[] c = shape.local(patch.width() / 2.0, patch.height() / 2.0, -0.008);
        Vec3 centre = new Vec3(c[0], c[1], c[2]);
        float[][] corners = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}};
        for (float[] corner : corners) {
            Vec3 at = centre.add(right.scale(corner[0] * half)).add(up.scale(corner[1] * half));
            out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z)
                    .setColor(1.0F, 1.0F, 1.0F, alpha)
                    .setUv(corner[2], corner[3])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, 0, 1, 0);
        }
    }
}
