package dev.mirny.zarya.client;

import java.util.Arrays;
import java.util.HashMap;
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

    private static final List<Block> FRAMED_GLASS = Stream.of("framed_slope_panel", "framed_compound_slope_panel")
            .map(name -> BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("framedblocks", name)))
            .flatMap(Optional::stream)
            .toList();

    static final class Grid {
        final boolean[] solid = new boolean[BeaconLightMath.CELLS];
        long builtAt = Long.MIN_VALUE;
        long seenAt;
        int version;
    }

    private static final Map<Long, Grid> GRIDS = new HashMap<>();
    private static Level owner;

    private BeaconOcclusion() {
    }

    static Grid grid(Level level, BlockPos pos) {
        if (owner != level) {
            GRIDS.clear();
            owner = level;
        }
        long now = level.getGameTime();
        Grid grid = GRIDS.computeIfAbsent(pos.asLong(), k -> new Grid());
        grid.seenAt = now;
        if (now - grid.builtAt >= REBUILD_TICKS || now < grid.builtAt) {
            grid.builtAt = now;
            boolean[] fresh = build(level, pos);
            if (!Arrays.equals(fresh, grid.solid)) {
                System.arraycopy(fresh, 0, grid.solid, 0, fresh.length);
                grid.version++;
            }
        }
        if (GRIDS.size() > BeaconLightMath.MAX_BEACONS * 2) {
            Iterator<Grid> it = GRIDS.values().iterator();
            while (it.hasNext()) if (now - it.next().seenAt > FORGET_TICKS) it.remove();
        }
        return grid;
    }

    static void reset() {
        GRIDS.clear();
        owner = null;
    }

    static boolean[] build(Level level, BlockPos center) {
        boolean[] solid = new boolean[BeaconLightMath.CELLS];
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int r = BeaconLightMath.RADIUS;
        for (int y = 0; y < BeaconLightMath.GRID; y++) {
            for (int z = 0; z < BeaconLightMath.GRID; z++) {
                for (int x = 0; x < BeaconLightMath.GRID; x++) {
                    at.set(center.getX() + x - r, center.getY() + y - r, center.getZ() + z - r);
                    solid[BeaconLightMath.cell(x, y, z)] = blocks(level, at);
                }
            }
        }
        return solid;
    }

    static boolean blocks(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getCollisionShape(level, pos).isEmpty()) return false;
        if (state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES)) return false;
        for (Block framed : FRAMED_GLASS) if (state.is(framed)) return false;
        return ItemBlockRenderTypes.getChunkRenderType(state) != RenderType.translucent();
    }
}
