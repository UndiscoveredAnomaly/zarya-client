package dev.mirny.zarya.client;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

final class CoreOcclusion {
    private static final long REBUILD_TICKS = 40;
    private static final long FORGET_TICKS = 1600;

    static final class Grid {
        final int radius;
        final int grid;
        final boolean[] solid;
        final long size;
        boolean[] building;
        int nextLayer;
        long builtAt = Long.MIN_VALUE;
        long buildTick = Long.MIN_VALUE;
        long seenAt;
        int version;

        Grid(int radius) {
            this.radius = radius;
            this.grid = CoreLightMath.grid(radius);
            this.size = (long) grid * grid * grid;
            this.solid = new boolean[(int) size];
        }
    }

    private static final Map<Long, Grid> GRIDS = new HashMap<>();
    private static Level owner;

    private CoreOcclusion() {
    }

    static Grid grid(Level level, BlockPos core, int radius) {
        if (owner != level) {
            GRIDS.clear();
            owner = level;
        }
        long now = level.getGameTime();
        long key = core.asLong();
        Grid grid = GRIDS.get(key);
        if (grid == null || grid.radius != radius) {
            grid = new Grid(radius);
            GRIDS.put(key, grid);
        }
        grid.seenAt = now;
        if (grid.building == null && (grid.builtAt == Long.MIN_VALUE || now - grid.builtAt >= REBUILD_TICKS || now < grid.builtAt)) {
            grid.building = Arrays.copyOf(grid.solid, grid.solid.length);
            grid.nextLayer = 0;
            grid.buildTick = Long.MIN_VALUE;
        }
        if (grid.building != null && grid.buildTick != now) {
            grid.buildTick = now;
            int layers = Math.max(2, grid.grid / 12);
            for (int i = 0; i < layers && grid.nextLayer < grid.grid; i++) {
                fillLayer(level, core, grid, grid.nextLayer);
                grid.nextLayer++;
            }
            if (grid.nextLayer >= grid.grid) {

                boolean changed = !Arrays.equals(grid.building, grid.solid);
                System.arraycopy(grid.building, 0, grid.solid, 0, grid.solid.length);
                grid.building = null;
                grid.builtAt = now;
                if (changed) grid.version++;
            }
        }
        if (GRIDS.size() > 4) {
            Iterator<Grid> it = GRIDS.values().iterator();
            while (it.hasNext()) if (now - it.next().seenAt > FORGET_TICKS) it.remove();
        }
        return grid;
    }

    private static void fillLayer(Level level, BlockPos core, Grid grid, int y) {
        int r = grid.radius;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int z = 0; z < grid.grid; z++) {
            for (int x = 0; x < grid.grid; x++) {
                at.set(core.getX() + x - r, core.getY() + y - r, core.getZ() + z - r);
                grid.building[CoreLightMath.cell(x, y, z, grid.grid)] = BeaconOcclusion.blocks(level, at);
            }
        }
    }

    static void reset() {
        GRIDS.clear();
        owner = null;
    }
}
