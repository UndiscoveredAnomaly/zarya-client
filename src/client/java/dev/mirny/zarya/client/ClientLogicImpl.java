package dev.mirny.zarya.client;

import dev.mirny.zarya.block.MassCoilBE;
import dev.mirny.zarya.block.MrsaExhaustBE;
import dev.mirny.zarya.block.FuelLineBE;
import dev.mirny.zarya.block.CblExhaustBE;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.common.ClientLogic;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import dev.mirny.zarya.net.AuthResultPayload;
import dev.mirny.zarya.net.AuthHelloPayload;
import dev.mirny.zarya.client.auth.AuthClient;
import dev.mirny.zarya.zone.ZoneMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class ClientLogicImpl implements ClientLogic {
    @Override
    public void modelPayload(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
        dev.mirny.zarya.client.model.ModelClient.handle(payload);
    }

    @Override
    public void pull(double x, double y, double z, double limit) {
        ClientPull.apply(x, y, z, limit);
    }

    @Override
    public void shockwave() {
        Shockwaves.trigger();
    }

    @Override
    public void shift(int number, double remaining, boolean running, boolean quotaMet) {
        ShiftHud.set(number, remaining, running, quotaMet);
    }

    @Override
    public void admin(dev.mirny.zarya.common.AdminView view) {
        AdminState.set(view);
    }

    @Override
    public void cyclotron(dev.mirny.zarya.common.CyclotronView view) {
        CyclotronState.set(view);
    }

    @Override
    public void seal(byte[] state) {
        SealState.set(state);
    }

    @Override
    public void synth(dev.mirny.zarya.common.SynthView view) {
        SynthState.set(view);
    }

    @Override
    public void synthTick(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        SynthEffects.tick(level, pos, state);
    }

    @Override
    public void cyclotronDose(float dose, float shake) {
        CyclotronEffects.dose(dose, shake);
    }

    @Override
    public void shiftEnd(dev.mirny.zarya.common.ShiftResult result, List<String> crew) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ShiftEndScreen(result, crew));
    }

    @Override
    public void zones(List<ZoneMap.Entry> entries) {
        ClientZones.setZones(entries);
    }

    @Override
    public void zoneBorders(String filter) {
        ClientZones.setBorders(filter);
    }

    @Override
    public void zoneSelection(String dimension, BlockPos a, BlockPos b) {
        ClientZones.setSelection(dimension, a, b);
    }

    @Override
    public void rackTick(Level level, BlockPos pos, BlockState state, RackBE be) {
        RackEffects.tick(level, pos, state, be);
    }

    @Override
    public void massCoilTick(Level level, BlockPos pos, BlockState state, MassCoilBE be) {
        MassCoilEffects.tick(level, pos, state, be);
    }

    @Override
    public void cyclotronExhaustTick(Level level, BlockPos pos, BlockState state, dev.mirny.zarya.block.CyclotronExhaustBE be) {
        CyclotronExhaustEffects.tick(level, pos, state, be);
    }

    @Override
    public void mrsaExhaustTick(Level level, BlockPos pos, BlockState state, MrsaExhaustBE be) {
        MrsaExhaustEffects.tick(level, pos, state, be);
    }

    @Override
    public void fuelLineTick(Level level, BlockPos pos, BlockState state, FuelLineBE be) {
        CblGasEffects.fuelLine(level, pos, state, be);
    }

    @Override
    public void cblExhaustTick(Level level, BlockPos pos, BlockState state, CblExhaustBE be) {
        CblGasEffects.exhaust(level, pos, state, be);
    }

    @Override
    public void authHello(AuthHelloPayload payload, IPayloadContext context) {
        AuthClient.onHello(payload, context);
    }

    @Override
    public void authResult(AuthResultPayload payload, IPayloadContext context) {
        AuthClient.onResult(payload, context);
    }

    @Override
    public void readerConfig(dev.mirny.zarya.access.ReaderConfigData data) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ReaderConfigScreen(data));
    }

    @Override
    public void inspectReply(dev.mirny.zarya.access.InspectData data) {
        InspectHud.show(data);
    }

    @Override
    public void chatLine(int category, int channel, String speaker, String tag, String text, boolean loud) {
        dev.mirny.zarya.client.chat.ChatLines.receive(category, channel, speaker, tag, text, loud);
    }

    @Override
    public void intercomSpeak() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(dev.mirny.zarya.ModSounds.RADIO_WALKIE.get(), 1.0F));
    }
}
