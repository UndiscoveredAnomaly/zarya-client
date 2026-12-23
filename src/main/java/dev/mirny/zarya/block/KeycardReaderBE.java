package dev.mirny.zarya.block;

import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.access.AccessFlag;
import dev.mirny.zarya.access.Linkable;
import dev.mirny.zarya.access.ReaderOverride;
import dev.mirny.zarya.common.ServerLogic;
import dev.mirny.zarya.common.ShiftStamped;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class KeycardReaderBE extends BlockEntity implements Linkable, ShiftStamped {
    public static final int READ_TICKS = 14;
    public static final int SLIDE_TICKS = 4;
    public static final int HACK_TICKS = 20;
    public static final String HACK_ANIMATION = "doorjack";

    public enum Phase { IDLE, READING, OUTPUT, HACKING }

    public final Set<AccessFlag> required = EnumSet.noneOf(AccessFlag.class);
    public boolean requireAll;
    public boolean remote;
    public boolean toggle;
    public int pulseTicks = 60;
    public BlockPos target;
    public boolean latched;
    public Phase phase = Phase.IDLE;
    public int timer;
    public boolean granted;
    public long animStart = Long.MIN_VALUE / 2;
    public String animTrim = "";
    public ReaderOverride override = ReaderOverride.NONE;
    private int linkId;
    private int shiftStamp;

    public KeycardReaderBE(BlockPos pos, BlockState state) {
        super(ZaryaMod.KEYCARD_READER_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KeycardReaderBE be) {
        ServerLogic.get().readerTick(level, pos, state, be);
    }

    @Override
    public int linkId() {
        return linkId;
    }

    @Override
    public void setLinkId(int id) {
        linkId = id;
        setChanged();
    }

    @Override
    public boolean linkStartsOn() {
        return toggle && latched;
    }

    @Override
    public String linkLabel() {
        return "keycard reader";
    }

    @Override
    public void unlinked() {
        setLinkId(0);
        if (!toggle && level != null) ServerLogic.get().readerRelease(level, this);
    }

    @Override
    public int shiftStamp() {
        return shiftStamp;
    }

    @Override
    public void setShiftStamp(int shift) {
        shiftStamp = shift;
        setChanged();
    }

    @Override
    public boolean expire() {
        return level != null && ServerLogic.get().readerExpire(level, this);
    }

    public void startAnimation(String trim) {
        if (level == null) return;
        animStart = level.getGameTime();
        animTrim = trim;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public void setOverride(ReaderOverride next) {
        override = next;
        if (level == null) return;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag flags = new ListTag();
        for (AccessFlag flag : required) flags.add(StringTag.valueOf(flag.key()));
        tag.put("required", flags);
        tag.putBoolean("require_all", requireAll);
        tag.putBoolean("remote", remote);
        tag.putBoolean("toggle", toggle);
        tag.putInt("pulse_ticks", pulseTicks);
        tag.putBoolean("latched", latched);
        tag.putString("phase", phase.name());
        tag.putInt("timer", timer);
        tag.putBoolean("granted", granted);
        tag.putString("override", override.key());
        tag.putInt("link", linkId);
        tag.putInt(KEY, shiftStamp);
        if (target != null) tag.put("target", NbtUtils.writeBlockPos(target));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        override = ReaderOverride.byKey(tag.getString("override"));
        if (tag.contains("link")) linkId = tag.getInt("link");
        if (tag.contains("anim_start")) {
            animStart = tag.getLong("anim_start");
            animTrim = tag.getString("anim_trim");
            return;
        }
        required.clear();
        for (Tag t : tag.getList("required", Tag.TAG_STRING)) AccessFlag.byKey(t.getAsString()).ifPresent(required::add);
        requireAll = tag.getBoolean("require_all");
        remote = tag.getBoolean("remote");
        toggle = tag.getBoolean("toggle");
        pulseTicks = tag.contains("pulse_ticks") ? tag.getInt("pulse_ticks") : 60;
        latched = tag.getBoolean("latched");
        phase = tag.contains("phase") ? Phase.valueOf(tag.getString("phase")) : Phase.IDLE;
        timer = tag.getInt("timer");
        granted = tag.getBoolean("granted");
        shiftStamp = tag.getInt(KEY);
        target = NbtUtils.readBlockPos(tag, "target").orElse(null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putLong("anim_start", animStart);
        tag.putString("anim_trim", animTrim);
        tag.putString("override", override.key());
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
