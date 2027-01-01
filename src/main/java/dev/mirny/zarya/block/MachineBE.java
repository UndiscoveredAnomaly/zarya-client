package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ClientLogic;
import dev.mirny.zarya.common.ServerLogic;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MachineBE extends BlockEntity {
    private static final int SERVER_PERIOD = 5;

    private final Set<String> hidden = new HashSet<>();
    private final Set<String> open = new HashSet<>();
    private boolean running;
    private int slide;
    private long slideStart;
    public UUID slider;
    private float liquid;
    private int liquidColor;
    private String screen = "";

    public double[] shownDoor = new double[2];
    public double spin;
    public double spinAt = Double.NaN;

    public MachineBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.MACHINE_BE.get(), pos, state);
    }

    public static MachineBE create(BlockPos pos, BlockState state) {
        return state.getBlock() instanceof MachineBlock block && block.kind().slots() > 0 ? new StorageBE(pos, state) : new MachineBE(pos, state);
    }

    public MachineBlock block() {
        return (MachineBlock) getBlockState().getBlock();
    }

    public MachineKind kind() {
        return block().kind();
    }

    public boolean hidden(String part) {
        return hidden.contains(part);
    }

    public boolean open(String part) {
        return open.contains(part);
    }

    public boolean running() {
        return running;
    }

    public int slide() {
        return slide;
    }

    public long slideStart() {
        return slideStart;
    }

    public void slide(int direction) {
        if (level == null) return;
        slide = direction;
        slideStart = level.getGameTime();
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public void show(Set<String> nowHidden, Set<String> nowOpen, boolean nowRunning) {
        if (level == null || hidden.equals(nowHidden) && open.equals(nowOpen) && running == nowRunning) return;
        hidden.clear();
        hidden.addAll(nowHidden);
        open.clear();
        open.addAll(nowOpen);
        running = nowRunning;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public float liquid() {
        return liquid;
    }

    public int liquidColor() {
        return liquidColor;
    }

    public String screen() {
        return screen;
    }

    public void screen(String text) {
        if (level == null || screen.equals(text)) return;
        screen = text;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public net.minecraft.world.phys.Vec3 front(net.minecraft.world.phys.Vec3 at) {
        net.minecraft.core.Vec3i out = getBlockState().getValue(MachineBlock.FACING).getNormal();
        return at.add(out.getX() * 0.7, 0, out.getZ() * 0.7);
    }

    public void liquid(float level01, int color) {
        if (level == null || liquid == level01 && liquidColor == color) return;
        liquid = level01;
        liquidColor = color;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MachineBE be) {
        if (level.isClientSide) {
            ClientLogic.get().machineTick(be);
        } else if (Math.floorMod(level.getGameTime() + pos.hashCode(), SERVER_PERIOD) == 0) {
            ServerLogic.get().machineTick(be);
        }
    }

    private static ListTag list(Set<String> names) {
        ListTag out = new ListTag();
        for (String n : names.stream().sorted().toList()) out.add(StringTag.valueOf(n));
        return out;
    }

    private static void read(CompoundTag tag, String key, Set<String> into) {
        into.clear();
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) into.add(list.getString(i));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("hidden", list(hidden));
        tag.put("open", list(open));
        tag.putBoolean("running", running);
        tag.putInt("slide", slide);
        tag.putLong("slideStart", slideStart);
        tag.putFloat("liquid", liquid);
        tag.putInt("liquid_color", liquidColor);
        tag.putString("screen", screen);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        read(tag, "hidden", hidden);
        read(tag, "open", open);
        running = tag.getBoolean("running");
        slide = tag.getInt("slide");
        slideStart = tag.getLong("slideStart");
        liquid = tag.getFloat("liquid");
        liquidColor = tag.getInt("liquid_color");
        screen = tag.getString("screen");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
