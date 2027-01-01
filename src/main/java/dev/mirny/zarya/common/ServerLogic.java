package dev.mirny.zarya.common;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import dev.mirny.zarya.net.AuthSubmitPayload;

import dev.mirny.zarya.net.AuthKeyPayload;

import dev.mirny.zarya.block.BreakerCoreBlock;
import dev.mirny.zarya.block.CblFuelCellBlock;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.block.ConsoleBlock;
import dev.mirny.zarya.block.GeneratorBlock;
import dev.mirny.zarya.block.TransformerBlock;
import dev.mirny.zarya.block.MrsaBE;
import dev.mirny.zarya.block.MrsaBlock;
import dev.mirny.zarya.block.QpuMountBE;
import dev.mirny.zarya.block.QpuMountBlock;
import dev.mirny.zarya.block.SwitchgearBlock;
import dev.mirny.zarya.block.ValveBE;
import dev.mirny.zarya.block.FuelLineBE;
import dev.mirny.zarya.block.CblExhaustBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ServerLogic {
    String IMPLEMENTATION = "dev.mirny.zarya.server.ServerLogicImpl";

    ServerLogic NONE = new ServerLogic() {
    };

    static ServerLogic get() {
        return Holder.LOGIC;
    }

    static boolean present() {
        return Holder.LOGIC != NONE;
    }

    final class Holder {
        static final ServerLogic LOGIC = load();

        private Holder() {
        }

        private static ServerLogic load() {
            try {
                return (ServerLogic) Class.forName(IMPLEMENTATION).getDeclaredConstructor().newInstance();
            } catch (ClassNotFoundException e) {
                return NONE;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("The server logic is present but cannot be created", e);
            }
        }
    }

    default double columnReach(Level level, boolean upper) {
        return ColumnShape.PARKED;
    }

    default void coreTick(Level level, BlockPos pos) {
    }

    default void suitSensors(net.minecraft.server.level.ServerPlayer player, SuitSensors mode) {
    }

    default void tabletAction(IPayloadContext context, dev.mirny.zarya.net.TabletActionPayload payload) {
    }

    default void surgeryConsole(dev.mirny.zarya.block.SurgeryConsoleBE console) {
    }

    default void drape(IPayloadContext context, dev.mirny.zarya.net.DrapePayload payload) {
    }

    default void commsAction(IPayloadContext context, dev.mirny.zarya.net.CommsActionPayload payload) {
    }

    default void breakerCoreTick(Level level, BlockPos pos, BlockState state) {
    }

    default void breakerInspect(ServerLevel level, ServerPlayer player, BlockPos pos, BreakerCoreBlock block) {
    }

    default void signalTick(Level level, BlockPos pos, BlockState state) {
    }

    default void mrsaTick(Level level, BlockPos pos, BlockState state, MrsaBE be) {
    }

    default void synthTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.SynthBE be) {
    }

    default InteractionResult synthUse(dev.mirny.zarya.block.SynthBE be, Level level, BlockPos anchor, Player player, ItemStack stack,
                                       double x, double y, double z) {
        return InteractionResult.SUCCESS;
    }

    default int lockerSlots() {
        return LockerSlots.DEFAULT;
    }

    default InteractionResult lockerUse(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.LockerBE be, Player player) {
        return InteractionResult.SUCCESS;
    }

    default void lockerTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.LockerBE be) {
    }

    default int nukeDiskSerial(Level level) {
        return 0;
    }

    default void nukeDiskLost(net.minecraft.world.entity.item.ItemEntity entity) {
    }

    default boolean shiftRefresh(Level level, ShiftStamped thing) {
        return false;
    }

    default boolean readerExpire(Level level, dev.mirny.zarya.block.KeycardReaderBE be) {
        return true;
    }

    default void crateTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.CrateBE be) {
    }

    default InteractionResult crateUse(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.CrateBE be, Player player) {
        return InteractionResult.SUCCESS;
    }

    default void qpuTick(Level level, BlockPos pos, BlockState state, QpuMountBE be) {
    }

    default void qpuRemoved(Level level, BlockPos pos, BlockState state) {
    }

    default InteractionResult qpuUse(QpuMountBlock block, QpuMountBE be, Level level, BlockPos pos, Player player, ItemStack stack) {
        return InteractionResult.SUCCESS;
    }

    default void valvePress(ValveBE be, ServerPlayer player) {
    }

    default void valveTick(Level level, BlockPos pos, BlockState state, ValveBE be) {
    }

    default void fuelLinePress(FuelLineBE be, ServerPlayer player) {
    }

    default void fuelLineTick(Level level, BlockPos pos, BlockState state, FuelLineBE be) {
    }

    default void cyclotronRepairPress(dev.mirny.zarya.block.CyclotronRepairBE be, ServerPlayer player) {
    }

    default void cyclotronRepairTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.CyclotronRepairBE be) {
    }

    default void cblExhaustTick(Level level, BlockPos pos, BlockState state, CblExhaustBE be) {
    }

    default InteractionResult stationClick(ConsoleBlock block, dev.mirny.zarya.panel.Station.Touch touch, ConsoleBE console, Level level, BlockPos pos, Player player) {
        return InteractionResult.PASS;
    }

    default InteractionResult consoleClick(ConsoleBlock block, int index, ConsoleBE console, float b, Level level, BlockPos pos, Player player) {
        return InteractionResult.SUCCESS;
    }

    default InteractionResult mrsaUse(MrsaBlock block, MrsaBE be, Level level, BlockPos pos, Player player, ItemStack stack) {
        return InteractionResult.SUCCESS;
    }

    default InteractionResult fuelCellUse(CblFuelCellBlock block, Level level, BlockPos pos, Player player, ItemStack stack) {
        return InteractionResult.SUCCESS;
    }

    default void fuelPullDone(CblFuelCellBlock block, Level level, BlockPos pos) {
    }

    default void cyclotronMountPullDone(dev.mirny.zarya.block.CyclotronMountBlock block, Level level, BlockPos pos) {
    }

    default InteractionResult cyclotronMountUse(dev.mirny.zarya.block.CyclotronMountBlock block, Level level, BlockPos pos, Player player,
                                                ItemStack stack) {
        return InteractionResult.SUCCESS;
    }

    default InteractionResult machineUse(dev.mirny.zarya.block.MachineBE machine, Player player, net.minecraft.world.InteractionHand hand) {
        return InteractionResult.PASS;
    }

    default void machineTick(dev.mirny.zarya.block.MachineBE machine) {
    }

    default void machineRemoved(Level level, BlockPos anchor) {
    }

    default InteractionResult shopPress(Level level, Player player, int button) {
        return InteractionResult.SUCCESS;
    }

    default InteractionResult switchgearUse(SwitchgearBlock block, Level level, BlockPos anchor, Player player) {
        return InteractionResult.SUCCESS;
    }

    default double reservoirPercent(MinecraftServer server) {
        return 0;
    }

    default void authKey(AuthKeyPayload payload, IPayloadContext context) {
    }

    default void authSubmit(AuthSubmitPayload payload, IPayloadContext context) {
    }

    default void shiftContinue(IPayloadContext context) {
    }

    default void jobSpawnPlaced(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, dev.mirny.zarya.access.IdJob job, float yaw) {
    }

    default void crateSpawnPlaced(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
    }

    default void crateSpawnRemoved(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
    }

    default void teleporterPlaced(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
    }

    default void teleporterRemoved(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
    }

    default void lobbyMenu(Player player) {
    }

    default void jobSpawnRemoved(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
    }

    default void characterAction(dev.mirny.zarya.net.CharacterActionPayload payload, IPayloadContext context) {
    }

    default void intermissionAction(dev.mirny.zarya.net.IntermissionActionPayload payload, IPayloadContext context) {
    }

    default void jobSelect(dev.mirny.zarya.net.JobSelectPayload payload, IPayloadContext context) {
    }

    default void modelPayload(IPayloadContext context, net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
    }

    default void readerUse(Level level, BlockPos pos, BlockState state, Player player) {
    }

    default void readerHack(Level level, BlockPos pos, Player player) {
    }

    default void doorjackTick(Level level, net.minecraft.world.item.ItemStack stack) {
    }

    default void readerPry(Level level, BlockPos pos, Player player) {
    }

    default void readerTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.KeycardReaderBE be) {
    }

    default void readerRemoved(Level level, BlockPos pos, BlockState state) {
    }

    default void doorRemote(Level level, Player player, dev.mirny.zarya.access.Department department,
                            dev.mirny.zarya.access.RemoteMode mode, BlockPos clicked) {
    }

    default InteractionResult screwdriverUse(net.minecraft.world.item.context.UseOnContext context) {
        return InteractionResult.PASS;
    }

    default void readerRelease(Level level, dev.mirny.zarya.block.KeycardReaderBE be) {
    }

    default void buttonRemoved(Level level, BlockPos pos) {
    }

    default void buttonPress(Level level, BlockPos pos, BlockState state) {
    }

    default void buttonTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.WallButtonBE be) {
    }

    default InteractionResult linkUse(net.minecraft.world.item.context.UseOnContext context) {
        return InteractionResult.PASS;
    }

    default void buttonConfigSave(IPayloadContext context, dev.mirny.zarya.access.ButtonConfigData data) {
    }

    default void readerConfigSave(IPayloadContext context, dev.mirny.zarya.access.ReaderConfigData data) {
    }

    default InteractionResult keycardAuthPress(dev.mirny.zarya.block.KeycardAuthBE be, Level level, BlockPos pos, Player player, dev.mirny.zarya.common.AuthAction code) {
        return InteractionResult.PASS;
    }

    default void keycardAuthTick(Level level, BlockPos pos, dev.mirny.zarya.block.KeycardAuthBE be) {
    }

    default void keycardAuthCardRemoved(Level level, BlockPos pos) {
    }

    default void keycardAuthRemoved(Level level, BlockPos pos) {
    }

    default void inspectRequest(IPayloadContext context, int targetId, boolean full) {
    }

    default void leaveCorpse(IPayloadContext context) {
    }

    default void grabAction(IPayloadContext context, int action, int targetId) {
    }

    default void bodyShape(IPayloadContext context, dev.mirny.zarya.net.BodyShapePayload payload) {
    }

    default InteractionResult crossingPick(net.minecraft.world.item.context.UseOnContext context) {
        return InteractionResult.PASS;
    }

    default void crossingLoaded(Level level, BlockPos pos, dev.mirny.zarya.block.HologramBE be) {
    }

    default void crossingRemoved(Level level, BlockPos pos) {
    }

    default void analyze(Player medic, net.minecraft.world.entity.Entity patient, boolean chemicals) {
    }

    default void stretcherUse(dev.mirny.zarya.entity.StretcherEntity stretcher, Player player) {
    }

    default void organ(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level) {
    }

    default void medicalUse(Player medic, net.minecraft.world.InteractionHand hand) {
    }

    default void chemUse(Player player) {
    }

    default void hypoUse(Player player, boolean inject) {
    }

    default void hypoVial(Player player, boolean loading) {
    }

    default void chemTick(net.minecraft.world.item.ItemStack stack, net.minecraft.world.entity.Entity holder) {
    }

    default void chemGuide(Player player) {
    }

    default void chemLabel(Player player, net.minecraft.core.BlockPos pos, String field, String text) {
    }

    default void openPouch(Player player, net.minecraft.world.InteractionHand hand) {
    }

    default void packKit(net.minecraft.world.item.ItemStack stack) {
    }

    default boolean holdsPaddles(Player player) {
        return true;
    }
}
