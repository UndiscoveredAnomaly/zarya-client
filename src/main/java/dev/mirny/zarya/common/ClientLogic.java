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

    default void explosion(dev.mirny.zarya.net.ExplosionPayload explosion) {}

    default void chemBurst(dev.mirny.zarya.net.ChemBurstPayload burst) {
    }

    default void hallucinationFigure(dev.mirny.zarya.net.HallucinationFigurePayload payload) {
    }

    default void knockdown(int ticks) {
    }

    default void auroraState(boolean active) {
    }

    default void neckBreak(int holderId, int victimId) {
    }

    default void bodyShape(dev.mirny.zarya.net.BodyShapePayload payload) {
    }

    default void commsView(net.minecraft.core.BlockPos pos, boolean open, dev.mirny.zarya.comms.CommsView view) {
    }

    default void commsClick(dev.mirny.zarya.block.CommsConsoleBE be) {
    }

    default void chemGuide(ChemGuide guide) {
    }

    default void chemLabel(net.minecraft.core.BlockPos pos, String field, String text) {
    }

    default void requisitionView(boolean open, dev.mirny.zarya.common.RequisitionView view) {
    }

    default void openTablet(dev.mirny.zarya.tablet.TabletKind kind) {
    }

    default void tabletView(dev.mirny.zarya.tablet.TabletKind kind, dev.mirny.zarya.tablet.TabletView view) {
    }

    default void commsBanner(dev.mirny.zarya.net.CommsBannerPayload banner) {
    }

    default void shockwave() {
    }

    default void modelPayload(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
    }

    default boolean holdingJobSpawn() {
        return false;
    }

    default void character(dev.mirny.zarya.net.CharacterPayload payload) {
    }

    default void intermission(dev.mirny.zarya.net.IntermissionPayload payload) {
    }

    default void jobList(dev.mirny.zarya.net.JobListPayload payload) {
    }

    default void shift(int number, double age, boolean running) {
    }

    default void admin(AdminView view) {
    }

    default void radioBypass(boolean on) {
    }

    default void chatLine(int category, int channel, String speaker, String tag, String text, boolean loud) {
    }

    default void intercomSpeak() {
    }

    default void buildRights(boolean allowed) {
    }

    default void cyclotron(CyclotronView view) {
    }

    default void seal(byte[] state) {
    }

    default void synth(SynthView view) {
    }

    default void synthTick(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
    }

    default void followSound(net.minecraft.resources.ResourceLocation sound, net.minecraft.sounds.SoundSource source, float volume) {
    }

    default void nuke(NukeView view) {
    }

    default void cyclotronDose(float dose) {
    }

    default void shiftEnd(ShiftResult result, List<String> crew) {
    }

    default void zones(List<ZoneMap.Entry> entries) {
    }

    default void zoneBorders(String filter) {
    }

    default void alarms(List<String> active) {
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

    default void buttonConfig(dev.mirny.zarya.access.ButtonConfigData data) {
    }

    default void readerConfig(dev.mirny.zarya.access.ReaderConfigData data) {
    }

    default void inspectReply(dev.mirny.zarya.access.InspectData data) {
    }

    default void cblEmitterTick(dev.mirny.zarya.block.CblEmitterBE be) {
    }

    default void mrsaTick(dev.mirny.zarya.block.MrsaBE be) {
    }

    default void machineTick(dev.mirny.zarya.block.MachineBE machine) {
    }

    default void bodyState(boolean lying, boolean helpless, boolean carrying) {
    }

    default void suitSensors(SuitSensors mode) {
    }

    default void drapes(dev.mirny.zarya.net.DrapesPayload view) {
    }

    default void crewMonitor(boolean portable, int self, java.util.List<CrewRow> rows) {
    }

    default void screenEffects(dev.mirny.zarya.net.ScreenEffectsPayload effects) {
    }

    default void corpseHotbar(java.util.List<net.minecraft.world.item.ItemStack> items) {
    }

    default void bodyVitals(BodyVitals vitals) {
    }

    default void vitals(VitalsReading reading) {
    }

    default void chemReading(ChemReading reading) {
    }
}
