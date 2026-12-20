package dev.mirny.zarya.client;

import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

final class BeaconOcclusion {
    private static final long REBUILD_TICKS = 20;
    private static final long FORGET_TICKS = 400;
    private static final int CELLS_PER_PASS = 600;
    private static final int MIN_SHARE = 64;
    private static final int INITIAL_BUILDS_PER_PASS = 1;

    private static final List<Block> FRAMED_GLASS = Stream.of("framed_slope_panel", "framed_compound_slope_panel")
            .map(name -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("framedblocks", name)))
            .flatMap(Optional::stream)
            .toList();

    static final class Grid {
        final boolean[] solid = new boolean[BeaconLightMath.CELLS];
        final boolean[] building = new boolean[BeaconLightMath.CELLS];
        int cursor = -1;
        boolean ready;
        long builtAt = Long.MIN_VALUE;
        long seenAt;
        int version;
    }

    private static final Map<Long, Grid> GRIDS = new HashMap<>();
    private static final Map<BlockState, Boolean> STATIC_STATES = new IdentityHashMap<>();
    private static Level owner;
    private static int share = CELLS_PER_PASS;
    private static int initialBuilds;

    private BeaconOcclusion() {
    }

    static void beginPass(int beacons) {
        share = Math.max(MIN_SHARE, CELLS_PER_PASS / Math.max(1, beacons));
        initialBuilds = 0;
    }

    static Grid grid(Level level, BlockPos pos) {
        if (owner != level) {
            GRIDS.clear();
            STATIC_STATES.clear();
            owner = level;
        }
        long now = level.getGameTime();
        Grid grid = GRIDS.computeIfAbsent(pos.asLong(), k -> new Grid());
        grid.seenAt = now;
        if (grid.cursor < 0 && (!grid.ready || now - grid.builtAt >= REBUILD_TICKS || now < grid.builtAt)) grid.cursor = 0;
        if (grid.cursor >= 0) {
            int limit = share;
            if (!grid.ready) limit = initialBuilds++ < INITIAL_BUILDS_PER_PASS ? BeaconLightMath.CELLS : 0;
            scan(level, pos, grid, limit, now);
        }
        if (GRIDS.size() > BeaconLightMath.MAX_BEACONS * 2) {
            Iterator<Grid> it = GRIDS.values().iterator();
            while (it.hasNext()) if (now - it.next().seenAt > FORGET_TICKS) it.remove();
        }
        return grid;
    }

    private static void scan(Level level, BlockPos center, Grid grid, int limit, long now) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int r = BeaconLightMath.RADIUS;
        int g = BeaconLightMath.GRID;
        int end = Math.min(BeaconLightMath.CELLS, grid.cursor + limit);
        for (int i = grid.cursor; i < end; i++) {
            int x = i % g;
            int z = i / g % g;
            int y = i / (g * g);
            at.set(center.getX() + x - r, center.getY() + y - r, center.getZ() + z - r);
            grid.building[i] = blocks(level, at);
        }
        grid.cursor = end;
        if (end < BeaconLightMath.CELLS) return;
        if (!Arrays.equals(grid.building, grid.solid)) {
            System.arraycopy(grid.building, 0, grid.solid, 0, grid.solid.length);
            grid.version++;
        }
        grid.cursor = -1;
        grid.ready = true;
        grid.builtAt = now;
    }

    static void reset() {
        GRIDS.clear();
        STATIC_STATES.clear();
        owner = null;
    }

    static boolean blocks(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return false;
        if (state.hasBlockEntity()) return stops(level, pos, state);
        Boolean known = STATIC_STATES.get(state);
        if (known == null) {
            known = stops(level, pos, state);
            STATIC_STATES.put(state, known);
        }
        return known;
    }

    private static boolean stops(Level level, BlockPos pos, BlockState state) {
        if (state.getCollisionShape(level, pos).isEmpty()) return false;
        if (state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES)) return false;
        for (Block framed : FRAMED_GLASS) if (state.is(framed)) return false;
        return ItemBlockRenderTypes.getChunkRenderType(state) != RenderType.translucent();
    }
}
