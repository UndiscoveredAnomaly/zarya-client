package dev.mirny.zarya.block;

import dev.mirny.zarya.common.SealSequence;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class SealSequenceData extends SavedData {
    private static final String NAME = "zarya_tartarus_seal";
    private static final Factory<SealSequenceData> FACTORY = new Factory<>(SealSequenceData::new, SealSequenceData::load, null);

    private final SealSequence sequence = new SealSequence();

    public static SealSequenceData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    private static SealSequenceData load(CompoundTag tag, HolderLookup.Provider registries) {
        SealSequenceData data = new SealSequenceData();
        data.sequence.fromBytes(tag.getByteArray("sequence"));
        return data;
    }

    public SealSequence sequence() {
        return sequence;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putByteArray("sequence", sequence.toBytes());
        return tag;
    }
}
