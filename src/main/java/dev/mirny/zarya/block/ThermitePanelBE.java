package dev.mirny.zarya.block;

import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class ThermitePanelBE extends CopycatBlockEntity {
    private Direction.Axis axis = Direction.Axis.Z;
    private int gx;
    private int gy;
    private int gw = 1;
    private int gh = 1;
    private Direction poured = Direction.SOUTH;
    private long seed;
    private long burnStart;
    private long openedAt;
    private int sparkTimer;
    private int crackleTimer;
    private int crackleStep;
    private int sparkStep;

    public ThermitePanelBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.THERMITE_PANEL_BE.get(), pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (controller() && level instanceof ServerLevel server) ThermiteGroup.tick(server, this);
    }

    public Direction.Axis axis() {
        return axis;
    }

    public int gx() {
        return gx;
    }

    public int gy() {
        return gy;
    }

    public int gw() {
        return gw;
    }

    public int gh() {
        return gh;
    }

    public Direction poured() {
        return poured;
    }

    public long seed() {
        return seed;
    }

    public long burnStart() {
        return burnStart;
    }

    public long openedAt() {
        return openedAt;
    }

    public int sparkTimer() {
        return sparkTimer;
    }

    public void setSparkTimer(int value) {
        sparkTimer = value;
    }

    public int crackleTimer() {
        return crackleTimer;
    }

    public void setCrackleTimer(int value) {
        crackleTimer = value;
    }

    public int nextCrackle() {
        return crackleStep++;
    }

    public int nextSpark() {
        return sparkStep++;
    }

    public boolean controller() {
        return gx == 0 && gy == 0;
    }

    public BlockPos origin() {
        return worldPosition.relative(ThermiteGroup.u(axis), -gx).relative(ThermiteGroup.v(axis), -gy);
    }

    public void pour(Direction.Axis plane, int x, int y, int width, int height, Direction side, long seedValue) {
        axis = plane;
        gx = x;
        gy = y;
        gw = width;
        gh = height;
        poured = side;
        seed = seedValue;
        notifyUpdate();
    }

    public void burn(long start) {
        burnStart = start;
        notifyUpdate();
    }

    public void open(long when) {
        openedAt = when;
        notifyUpdate();
    }

    public void reset() {
        burnStart = 0;
        openedAt = 0;
        notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("axis", axis.ordinal());
        tag.putInt("gx", gx);
        tag.putInt("gy", gy);
        tag.putInt("gw", gw);
        tag.putInt("gh", gh);
        tag.putInt("poured", poured.get3DDataValue());
        tag.putLong("seed", seed);
        tag.putLong("burn_start", burnStart);
        tag.putLong("opened_at", openedAt);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        axis = Direction.Axis.values()[Math.floorMod(tag.getInt("axis"), 3)];
        gx = tag.getInt("gx");
        gy = tag.getInt("gy");
        gw = Math.max(1, tag.getInt("gw"));
        gh = Math.max(1, tag.getInt("gh"));
        poured = Direction.from3DDataValue(tag.getInt("poured"));
        seed = tag.getLong("seed");
        burnStart = tag.getLong("burn_start");
        openedAt = tag.getLong("opened_at");
    }
}
