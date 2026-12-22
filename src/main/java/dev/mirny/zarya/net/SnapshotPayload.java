package dev.mirny.zarya.net;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ZaryaMod;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.common.Snapshot;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SnapshotPayload(Snapshot snapshot) implements CustomPacketPayload {
    public static final Type<SnapshotPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "snapshot"));

    public static final StreamCodec<FriendlyByteBuf, SnapshotPayload> CODEC =
            StreamCodec.of(SnapshotPayload::write, SnapshotPayload::read);

    private static void write(FriendlyByteBuf buf, SnapshotPayload p) {
        Snapshot s = p.snapshot;
        buf.writeVarInt(s.mode());
        buf.writeVarInt(s.phase());
        buf.writeVarInt(s.meltdown());
        buf.writeVarInt(s.outcome());
        buf.writeDouble(s.temp());
        buf.writeDouble(s.pressure());
        buf.writeDouble(s.stress());
        buf.writeDouble(s.integrity());
        buf.writeDouble(s.fuel());
        buf.writeDouble(s.coolant());
        buf.writeDouble(s.reservoir());
        buf.writeDouble(s.overclock());
        buf.writeDouble(s.overclockRamp());
        buf.writeDouble(s.cblPower());
        buf.writeDouble(s.powerMw());
        buf.writeDouble(s.purgeCooldown());
        buf.writeDouble(s.stageTimer());
        buf.writeBoolean(s.gensOn());
        buf.writeBoolean(s.powerOn());
        buf.writeBoolean(s.evacOpen());
        buf.writeBoolean(s.codeYellow());
        buf.writeVarInt(s.ventBits());
        buf.writeVarInt(s.trippedBits());
        for (int i = 0; i < ReactorConstants.CBLS; i++) buf.writeDouble(s.cbl()[i]);
        for (int i = 0; i < ReactorConstants.CBLS; i++) buf.writeDouble(s.cblLevel()[i]);
        for (int i = 0; i < ReactorConstants.PUMPS; i++) buf.writeDouble(s.pumpLevel()[i]);
        buf.writeVarInt(s.pumpBits());
        buf.writeVarInt(s.reservoirBits());
        for (int i = 0; i < ReactorConstants.RESERVOIR_PUMPS; i++) buf.writeDouble(s.reservoirPumpSpeed(i));
        buf.writeVarInt(s.monitorState());
        buf.writeDouble(s.bootAge());
        buf.writeVarInt(s.monitorError() + 1);
        buf.writeDouble(s.failAge());
        buf.writeDouble(s.bsodAge());
        buf.writeBoolean(s.rcmsLinked());
        buf.writeDouble(s.purgeAge());
        buf.writeVarInt(s.genBits());
        for (int i = 0; i < ReactorConstants.GENERATORS; i++) buf.writeDouble(s.genSpeed()[i]);
        for (int i = 0; i < ReactorConstants.VENTS; i++) buf.writeDouble(s.ventSpeed()[i]);
        buf.writeVarInt(s.massBits());
        for (int i = 0; i < ReactorConstants.MASS_RAILS; i++) buf.writeDouble(s.massLevel()[i]);
        for (int i = 0; i < ReactorConstants.MASS_RAILS; i++) buf.writeDouble(s.massStress()[i]);
        for (int i = 0; i < ReactorConstants.MASS_RAILS; i++) buf.writeDouble(s.massReboot()[i]);
        buf.writeVarInt(s.cblPurgeBits());
        for (int i = 0; i < ReactorConstants.CBLS; i++) buf.writeDouble(s.cblCooldown()[i]);
        buf.writeBoolean(s.prep());
        buf.writeDouble(s.startupAge());
        for (int k = 0; k < ReactorConstants.FUEL_PORTS; k++) buf.writeVarInt(s.ports()[k]);
        buf.writeDouble(s.evacAge());
        buf.writeDouble(s.shutdownAge());
        buf.writeVarInt(s.shutdownResult());
        buf.writeVarInt(s.alert());
        buf.writeDouble(s.standDown());
        buf.writeDouble(s.endAge());
        buf.writeVarInt(s.grid());
        buf.writeVarInt(s.gridBits());
        buf.writeDouble(s.demandMw());
        buf.writeBoolean(s.meetingDemand());
        for (int i = 0; i < ReactorConstants.GENERATORS; i++) buf.writeDouble(s.genFuel()[i]);
        buf.writeVarInt(s.qpuBits());
        buf.writeVarInt(s.qpuSeed());
        buf.writeDouble(s.qpuGlitchAge());
        buf.writeDouble(s.evacDepartAt());
        buf.writeBoolean(s.evacTransfer());
    }

    private static SnapshotPayload read(FriendlyByteBuf buf) {
        int mode = buf.readVarInt();
        int phase = buf.readVarInt();
        int meltdown = buf.readVarInt();
        int outcome = buf.readVarInt();
        double temp = buf.readDouble();
        double pressure = buf.readDouble();
        double stress = buf.readDouble();
        double integrity = buf.readDouble();
        double fuel = buf.readDouble();
        double coolant = buf.readDouble();
        double reservoir = buf.readDouble();
        double overclock = buf.readDouble();
        double overclockRamp = buf.readDouble();
        double cblPower = buf.readDouble();
        double powerMw = buf.readDouble();
        double purgeCooldown = buf.readDouble();
        double stageTimer = buf.readDouble();
        boolean gensOn = buf.readBoolean();
        boolean powerOn = buf.readBoolean();
        boolean evacOpen = buf.readBoolean();
        boolean codeYellow = buf.readBoolean();
        int ventBits = buf.readVarInt();
        int trippedBits = buf.readVarInt();
        double[] cbl = new double[ReactorConstants.CBLS];
        for (int i = 0; i < cbl.length; i++) cbl[i] = buf.readDouble();
        double[] cblLevel = new double[ReactorConstants.CBLS];
        for (int i = 0; i < cblLevel.length; i++) cblLevel[i] = buf.readDouble();
        double[] pumpLevel = new double[ReactorConstants.PUMPS];
        for (int i = 0; i < pumpLevel.length; i++) pumpLevel[i] = buf.readDouble();
        int pumpBits = buf.readVarInt();
        int reservoirBits = buf.readVarInt();
        double[] reservoirSpeed = new double[ReactorConstants.RESERVOIR_PUMPS];
        for (int i = 0; i < reservoirSpeed.length; i++) reservoirSpeed[i] = buf.readDouble();
        int monitorState = buf.readVarInt();
        double bootAge = buf.readDouble();
        int monitorError = buf.readVarInt() - 1;
        double failAge = buf.readDouble();
        double bsodAge = buf.readDouble();
        boolean rcmsLinked = buf.readBoolean();
        double purgeAge = buf.readDouble();
        int genBits = buf.readVarInt();
        double[] genSpeed = new double[ReactorConstants.GENERATORS];
        for (int i = 0; i < genSpeed.length; i++) genSpeed[i] = buf.readDouble();
        double[] ventSpeed = new double[ReactorConstants.VENTS];
        for (int i = 0; i < ventSpeed.length; i++) ventSpeed[i] = buf.readDouble();
        int massBits = buf.readVarInt();
        double[] massLevel = new double[ReactorConstants.MASS_RAILS];
        for (int i = 0; i < massLevel.length; i++) massLevel[i] = buf.readDouble();
        double[] massStress = new double[ReactorConstants.MASS_RAILS];
        for (int i = 0; i < massStress.length; i++) massStress[i] = buf.readDouble();
        double[] massReboot = new double[ReactorConstants.MASS_RAILS];
        for (int i = 0; i < massReboot.length; i++) massReboot[i] = buf.readDouble();
        int cblPurgeBits = buf.readVarInt();
        double[] cblCooldown = new double[ReactorConstants.CBLS];
        for (int i = 0; i < cblCooldown.length; i++) cblCooldown[i] = buf.readDouble();
        boolean prep = buf.readBoolean();
        double startupAge = buf.readDouble();
        int[] ports = new int[ReactorConstants.FUEL_PORTS];
        for (int p = 0; p < ports.length; p++) ports[p] = buf.readVarInt();
        double evacAge = buf.readDouble();
        double shutdownAge = buf.readDouble();
        int shutdownResult = buf.readVarInt();
        int alert = buf.readVarInt();
        double standDown = buf.readDouble();
        double endAge = buf.readDouble();
        int grid = buf.readVarInt();
        int gridBits = buf.readVarInt();
        double demandMw = buf.readDouble();
        boolean meetingDemand = buf.readBoolean();
        double[] genFuel = new double[ReactorConstants.GENERATORS];
        for (int i = 0; i < genFuel.length; i++) genFuel[i] = buf.readDouble();
        int qpuBits = buf.readVarInt();
        int qpuSeed = buf.readVarInt();
        double qpuGlitchAge = buf.readDouble();
        double evacDepartAt = buf.readDouble();
        boolean evacTransfer = buf.readBoolean();
        return new SnapshotPayload(new Snapshot(mode, phase, meltdown, outcome, temp, pressure, stress, integrity,
                fuel, coolant, reservoir, overclock, overclockRamp, cblPower, powerMw, purgeCooldown, stageTimer, gensOn, powerOn, evacOpen,
                codeYellow, ventBits, trippedBits, cbl, cblLevel, pumpLevel, pumpBits, reservoirBits, reservoirSpeed, monitorState, bootAge,
                monitorError, failAge, bsodAge, rcmsLinked, purgeAge, genBits, genSpeed, ventSpeed,
                massBits, massLevel, massStress, massReboot, cblPurgeBits, cblCooldown, prep, startupAge, ports, evacAge, shutdownAge, shutdownResult,
                alert, standDown, endAge, grid, gridBits, demandMw, meetingDemand, genFuel, qpuBits, qpuSeed, qpuGlitchAge, evacDepartAt, evacTransfer));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SnapshotPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientState.set(payload.snapshot));
    }
}
