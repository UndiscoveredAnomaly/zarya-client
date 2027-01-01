package dev.mirny.zarya.block;

import dev.mirny.zarya.common.ColumnShape;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CoreColumns {
    private static final double WIDE = 4.5, TALL = 15, LIFT = 0.35, SHOVE = 0.12, SKIN = 1.0E-3;
    private static final Map<Level, Set<CoreColumnBE>> LOADED = new WeakHashMap<>();

    private CoreColumns() {
    }

    static synchronized void add(Level level, CoreColumnBE be) {
        LOADED.computeIfAbsent(level, l -> Collections.newSetFromMap(new WeakHashMap<>())).add(be);
    }

    static synchronized void remove(Level level, CoreColumnBE be) {
        Set<CoreColumnBE> here = LOADED.get(level);
        if (here == null) return;
        here.remove(be);
        if (here.isEmpty()) LOADED.remove(level);
    }

    private static synchronized List<CoreColumnBE> near(Level level, AABB area) {
        Set<CoreColumnBE> here = LOADED.get(level);
        if (here == null) return List.of();
        List<CoreColumnBE> out = new ArrayList<>();
        for (CoreColumnBE be : here) if (!be.isRemoved() && reach(be.getBlockPos()).intersects(area)) out.add(be);
        return out;
    }

    private static AABB reach(BlockPos pos) {
        return new AABB(pos).inflate(WIDE, TALL, WIDE);
    }

    private static List<AABB> boxes(Level level, AABB area) {
        List<AABB> out = List.of();
        for (CoreColumnBE be : near(level, area)) {
            BlockPos p = be.getBlockPos();
            for (double[] b : ColumnShape.boxes(be.upper(), be.ram())) {
                AABB box = new AABB(p.getX() + b[0], p.getY() + b[1], p.getZ() + b[2], p.getX() + b[3], p.getY() + b[4], p.getZ() + b[5]);
                if (!box.intersects(area)) continue;
                if (out.isEmpty()) out = new ArrayList<>();
                out.add(box);
            }
        }
        return out;
    }

    public static List<VoxelShape> collisions(Entity entity, Vec3 movement, List<VoxelShape> others) {
        Level level = entity.level();
        if (entity instanceof Player && !level.isClientSide) return others;
        List<AABB> boxes = boxes(level, entity.getBoundingBox().expandTowards(movement).inflate(0.1, 1.5, 0.1));
        if (boxes.isEmpty()) return others;
        List<VoxelShape> out = new ArrayList<>(others);
        for (AABB box : boxes) out.add(Shapes.create(box));
        return out;
    }

    public static boolean touches(Entity entity, AABB area) {
        return !boxes(entity.level(), area).isEmpty();
    }

    static void push(Level level, CoreColumnBE be) {
        AABB reach = reach(be.getBlockPos());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, reach)) {
            if (e.noPhysics || e.isPassenger() || e.isSpectator()) continue;
            if (e instanceof Player p ? !p.isLocalPlayer() : level.isClientSide) continue;
            AABB body = e.getBoundingBox().deflate(SKIN);
            double top = Double.NEGATIVE_INFINITY;
            for (AABB box : boxes(level, body)) top = Math.max(top, box.maxY);
            if (top == Double.NEGATIVE_INFINITY) continue;
            if (top - e.getY() <= LIFT) {
                e.setPos(e.getX(), top, e.getZ());
                continue;
            }
            Vec3 away = new Vec3(e.getX() - be.getBlockPos().getX() - 0.5, 0, e.getZ() - be.getBlockPos().getZ() - 0.5);
            away = away.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : away.normalize();
            e.setPos(e.getX() + away.x * SHOVE, e.getY(), e.getZ() + away.z * SHOVE);
        }
    }
}
