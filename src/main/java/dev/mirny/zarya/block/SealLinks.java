package dev.mirny.zarya.block;

import dev.mirny.zarya.common.SealSequence;
import net.minecraft.world.level.block.Block;
import dev.mirny.zarya.panel.Control;
import dev.mirny.zarya.panel.PanelDefs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import java.util.HashSet;
import java.util.Set;

public final class SealLinks {
    private static GlobalPos seal;
    private static GlobalPos panel;
    private static final Set<GlobalPos> outputs = new HashSet<>();

    private SealLinks() {
    }

    public static void sealLoaded(Level level, BlockPos pos) {
        if (!level.isClientSide) seal = GlobalPos.of(level.dimension(), pos);
    }

    public static void panelLoaded(Level level, BlockPos pos) {
        if (!level.isClientSide) panel = GlobalPos.of(level.dimension(), pos);
    }

    public static void sealRemoved(Level level, BlockPos pos) {
        if (seal != null && seal.equals(GlobalPos.of(level.dimension(), pos))) seal = null;
    }

    public static void panelRemoved(Level level, BlockPos pos) {
        if (panel != null && panel.equals(GlobalPos.of(level.dimension(), pos))) panel = null;
    }

    public static void outputLoaded(Level level, BlockPos pos) {
        if (!level.isClientSide) outputs.add(GlobalPos.of(level.dimension(), pos));
    }

    public static void outputRemoved(Level level, BlockPos pos) {
        outputs.remove(GlobalPos.of(level.dimension(), pos));
    }

    public static void refreshOutputs(MinecraftServer server, boolean commanded, boolean fullyOpen) {
        if (server == null || outputs.isEmpty()) return;
        for (GlobalPos pos : Set.copyOf(outputs)) {
            ServerLevel level = server.getLevel(pos.dimension());
            if (level == null || !level.isLoaded(pos.pos())) continue;
            var state = level.getBlockState(pos.pos());
            if (!(state.getBlock() instanceof SealOutputBlock block)) continue;
            boolean powered = block.kind() == SealOutputBlock.Kind.COMMANDED ? commanded : fullyOpen;
            if (state.getValue(SealOutputBlock.POWERED) != powered) {
                level.setBlock(pos.pos(), state.setValue(SealOutputBlock.POWERED, powered), Block.UPDATE_ALL);
            }
        }
    }

    public static TartarusSealBE seal(MinecraftServer server) {
        if (seal == null || server == null) return null;
        ServerLevel level = server.getLevel(seal.dimension());
        if (level == null || !level.isLoaded(seal.pos())) return null;
        return level.getBlockEntity(seal.pos()) instanceof TartarusSealBE be ? be : null;
    }

    public static SealSequence sequence(MinecraftServer server) {
        return SealSequenceData.get(server).sequence();
    }

    public static void input(MinecraftServer server, int index, boolean on) {
        if (server == null) return;
        SealSequenceData data = SealSequenceData.get(server);
        data.sequence().setInput(index, on);
        data.setDirty();
    }

    public static void releasePanel(MinecraftServer server) {
        if (panel == null || server == null) return;
        ServerLevel level = server.getLevel(panel.dimension());
        if (level == null || !level.isLoaded(panel.pos())) return;
        if (!(level.getBlockEntity(panel.pos()) instanceof ConsoleBE console)) return;
        var controls = PanelDefs.SEAL.controls();
        for (int i = 0; i < controls.size(); i++) {
            Control.Bind bind = controls.get(i).bind();
            if (bind == Control.Bind.SEAL_ARM || bind == Control.Bind.SEAL_LOCK || bind == Control.Bind.SEAL_OPEN) {
                if (console.state(i) != 0) console.set(i, 0);
            }
        }
    }
}
