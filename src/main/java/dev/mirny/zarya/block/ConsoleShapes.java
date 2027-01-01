package dev.mirny.zarya.block;

import dev.mirny.zarya.panel.Deck;
import dev.mirny.zarya.panel.PanelDef;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class ConsoleShapes {
    static final int STEPS = 8;
    private static final float STEP_DEPTH = 16F / STEPS;

    private static final Map<String, VoxelShape> CACHE = new HashMap<>();

    private ConsoleShapes() {
    }

    private static VoxelShape build(PanelDef def, int row, int turn) {
        if (def.station() != null) return station(def.station(), row, turn);
        float y0 = def.deckY();
        float towerZ = Math.min(16F, def.towerZ());
        VoxelShape shape = Shapes.empty();
        if (row == 0) {
            shape = turned(0, 0, 0, 16, y0, 16, turn);
            int steps = Math.max(1, Math.round(towerZ / STEP_DEPTH));
            float depth = towerZ / steps;
            for (int k = 0; k < steps; k++) {
                float zBack = (k + 1) * depth;
                float top = y0 + k * depth * Deck.SIN / Deck.COS;
                if (towerZ >= 16F && k == steps - 1) top = Math.min(top, 14.0F);
                if (top > y0) shape = Shapes.or(shape, turned(0, y0, k * depth, 16, top, zBack, turn));
            }
        }
        if (towerZ < 16F) shape = Shapes.or(shape, turned(0, 0, towerZ, 16, 16, 16, turn));
        return shape.optimize();
    }

    private static VoxelShape station(dev.mirny.zarya.panel.Station s, int row, int turn) {
        VoxelShape shape = Shapes.empty();
        for (int k = 0; k < 16; k++) {
            double top = Math.min(16, s.top(k + 0.5) - 16 * row);
            if (top > 0.05) shape = Shapes.or(shape, turned(0, 0, k, 16, top, k + 1, turn));
        }
        return shape.optimize();
    }

    private static VoxelShape turned(double x0, double y0, double z0, double x1, double y1, double z1, int turn) {
        for (int i = 0; i < turn; i++) {
            double nx0 = 16 - z1;
            double nx1 = 16 - z0;
            double nz0 = x0;
            double nz1 = x1;
            x0 = nx0;
            x1 = nx1;
            z0 = nz0;
            z1 = nz1;
        }
        return Block.box(x0, y0, z0, x1, y1, z1);
    }

    static synchronized VoxelShape of(PanelDef def, Direction facing, int row) {
        int turn = switch (facing) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            default -> 3;
        };
        return CACHE.computeIfAbsent(def.id() + "/" + row + "/" + turn, k -> build(def, row, turn));
    }
}
