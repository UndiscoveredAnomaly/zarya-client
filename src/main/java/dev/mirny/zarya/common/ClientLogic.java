package dev.mirny.zarya.common;

import net.neoforged.neoforge.network.handling.IPayloadContext;

import dev.mirny.zarya.net.AuthResultPayload;

import dev.mirny.zarya.net.AuthHelloPayload;

import dev.mirny.zarya.block.MassCoilBE;
import dev.mirny.zarya.block.MrsaExhaustBE;
import dev.mirny.zarya.block.FuelLineBE;
import dev.mirny.zarya.block.CblExhaustBE;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface ClientLogic {
    String IMPLEMENTATION = "dev.mirny.zarya.client.ClientLogicImpl";

    ClientLogic NONE = new ClientLogic() {
    };

    static ClientLogic get() {
        return Holder.LOGIC;
    }

    final class Holder {
        static final ClientLogic LOGIC = load();

        private Holder() {
        }

        private static ClientLogic load() {
            try {
                return (ClientLogic) Class.forName(IMPLEMENTATION).getDeclaredConstructor().newInstance();
            } catch (ClassNotFoundException e) {
                return NONE;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("The client logic is present but cannot be created", e);
            }
        }
    }

    default void pull(double x, double y, double z, double limit) {
    }

    default void shockwave() {
    }

    default void modelPayload(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
    }

    default void shift(int number, double remaining, boolean running, boolean quotaMet) {
    }

    default void admin(AdminView view) {
    }

    default void chatLine(int category, int channel, String speaker, String tag, String text, boolean loud) {
    }

    default void intercomSpeak() {
    }

    default void cyclotron(CyclotronView view) {
    }

    default void seal(byte[] state) {
    }

    default void synth(SynthView view) {
    }

    default void synthTick(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
    }

    default void cyclotronDose(float dose, float shake) {
    }

    default void shiftEnd(ShiftResult result, List<String> crew) {
    }

    default void zones(List<ZoneMap.Entry> entries) {
    }

    default void zoneBorders(String filter) {
    }

    default void zoneSelection(String dimension, BlockPos a, BlockPos b) {
    }

    default void rackTick(Level level, BlockPos pos, BlockState state, RackBE be) {
    }

    default void massCoilTick(Level level, BlockPos pos, BlockState state, MassCoilBE be) {
    }

    default void mrsaExhaustTick(Level level, BlockPos pos, BlockState state, MrsaExhaustBE be) {
    }

    default void cyclotronExhaustTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.CyclotronExhaustBE be) {
    }

    default void fuelLineTick(Level level, BlockPos pos, BlockState state, FuelLineBE be) {
    }

    default void cblExhaustTick(Level level, BlockPos pos, BlockState state, CblExhaustBE be) {
    }

    default void authHello(AuthHelloPayload payload, IPayloadContext context) {
    }

    default void authResult(AuthResultPayload payload, IPayloadContext context) {
    }

    default void readerConfig(dev.mirny.zarya.access.ReaderConfigData data) {
    }

    default void inspectReply(dev.mirny.zarya.access.InspectData data) {
    }
}
