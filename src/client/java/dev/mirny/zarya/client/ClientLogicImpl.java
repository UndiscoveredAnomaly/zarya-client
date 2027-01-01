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
    public void commsView(net.minecraft.core.BlockPos pos, boolean open, dev.mirny.zarya.comms.CommsView view) {
        if (open) CommsClientState.put(pos, view);
        else CommsClientState.drop(pos);
    }

    @Override
    public void chemGuide(dev.mirny.zarya.common.ChemGuide guide) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ChemGuideScreen(guide));
    }

    @Override
    public void requisitionView(boolean open, dev.mirny.zarya.common.RequisitionView view) {
        dev.mirny.zarya.client.comms.RequisitionState.set(view);
    }

    @Override
    public void openTablet(dev.mirny.zarya.tablet.TabletKind kind) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) return;
        var hand = mc.player.getMainHandItem().getItem() instanceof dev.mirny.zarya.item.TabletItem
                ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
        mc.setScreen(new dev.mirny.zarya.client.tablet.TabletScreen(kind, hand));
    }

    @Override
    public void tabletView(dev.mirny.zarya.tablet.TabletKind kind, dev.mirny.zarya.tablet.TabletView view) {
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof dev.mirny.zarya.client.tablet.TabletScreen screen) screen.receive(kind, view);
    }

    @Override
    public void commsClick(dev.mirny.zarya.block.CommsConsoleBE be) {
        CommsInteraction.click(be);
    }

    @Override
    public void commsBanner(dev.mirny.zarya.net.CommsBannerPayload banner) {
        dev.mirny.zarya.client.comms.CommsBanner.add(banner);
    }

    @Override
    public void pull(double x, double y, double z, double limit) {
        ClientPull.apply(x, y, z, limit);
    }

    @Override
    public void chemBurst(dev.mirny.zarya.net.ChemBurstPayload burst) {
        BurstEffects.start(burst);
    }

    @Override
    public void explosion(dev.mirny.zarya.net.ExplosionPayload explosion) {
        BurstEffects.explosion(explosion);
    }

    @Override
    public void knockdown(int ticks) {
        KnockdownClient.start(ticks);
    }

    @Override
    public void auroraState(boolean active) {
        GrabClient.strong(active);
    }

    @Override
    public void neckBreak(int holderId, int victimId) {
        LimpClient.start(holderId, victimId);
    }

    @Override
    public void bodyShape(dev.mirny.zarya.net.BodyShapePayload payload) {
        ShapeClient.received(payload);
    }

    @Override
    public void shockwave() {
        Shockwaves.trigger();
    }

    @Override
    public void shift(int number, double age, boolean running) {
        ShiftHud.set(number, age, running);
    }

    @Override
    public void admin(dev.mirny.zarya.common.AdminView view) {
        AdminState.set(view);
    }

    @Override
    public void hallucinationFigure(dev.mirny.zarya.net.HallucinationFigurePayload payload) {
        ShadowFigure.show(payload);
    }

    @Override
    public void followSound(net.minecraft.resources.ResourceLocation sound, net.minecraft.sounds.SoundSource source, float volume) {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(new net.minecraft.client.resources.sounds.SimpleSoundInstance(sound,
                source, volume, 1.0F, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom(), false, 0,
                net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    @Override
    public void nuke(dev.mirny.zarya.common.NukeView view) {
        NukeClient.accept(view);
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
    public void cyclotronDose(float dose) {
        CyclotronEffects.dose(dose);
    }

    @Override
    public void shiftEnd(dev.mirny.zarya.common.ShiftResult result, List<String> crew) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ShiftEndScreen(result, crew));
    }

    @Override
    public boolean holdingJobSpawn() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null || mc.gameMode.getPlayerMode() != net.minecraft.world.level.GameType.CREATIVE) return false;
        return mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.BlockItem item && item.getBlock() instanceof dev.mirny.zarya.block.JobSpawnBlock;
    }

    @Override
    public void character(dev.mirny.zarya.net.CharacterPayload payload) {
        dev.mirny.zarya.client.menu.CharacterState.set(payload);
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof dev.mirny.zarya.client.menu.CharacterScreen screen) screen.accept();
    }

    @Override
    public void intermission(dev.mirny.zarya.net.IntermissionPayload payload) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        dev.mirny.zarya.client.menu.IntermissionState.set(payload);
        boolean ours = mc.screen instanceof dev.mirny.zarya.client.menu.IntermissionScreen || mc.screen instanceof dev.mirny.zarya.client.menu.JobPreferencesScreen
                || mc.screen instanceof dev.mirny.zarya.client.menu.CharacterScreen;
        if (payload.open()) {
            if (mc.screen == null || (!payload.running() && mc.screen instanceof dev.mirny.zarya.client.menu.JobSelectorScreen)) mc.setScreen(new dev.mirny.zarya.client.menu.IntermissionScreen());
        } else if (ours) {
            mc.setScreen(null);
        }
    }

    @Override
    public void jobList(dev.mirny.zarya.net.JobListPayload payload) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.screen instanceof dev.mirny.zarya.client.menu.JobSelectorScreen screen) {
            if (payload.open()) screen.update(payload);
            else mc.setScreen(null);
        } else if (payload.open() && (mc.screen == null || dev.mirny.zarya.client.menu.IntermissionScreen.takeJoinRequest())) {
            mc.setScreen(new dev.mirny.zarya.client.menu.JobSelectorScreen(payload));
        }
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
    public void alarms(List<String> active) {
        AlarmManager.setCommanded(active);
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
    public void buttonConfig(dev.mirny.zarya.access.ButtonConfigData data) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ButtonConfigScreen(data));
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
    public void radioBypass(boolean on) {
        dev.mirny.zarya.client.chat.RadioBypass.set(on);
    }

    @Override
    public void chatLine(int category, int channel, String speaker, String tag, String text, boolean loud) {
        dev.mirny.zarya.client.chat.ChatLines.receive(category, channel, speaker, tag, text, loud);
    }

    @Override
    public void buildRights(boolean allowed) {
        BuildRights.set(allowed);
    }

    @Override
    public void intercomSpeak() {
        net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(dev.mirny.zarya.ModSounds.RADIO_WALKIE.get(), 1.0F));
    }

    @Override
    public void machineTick(dev.mirny.zarya.block.MachineBE machine) {
        if (machine.kind() == dev.mirny.zarya.block.MachineKind.GENERATOR) {
            GeneratorSounds.tick(machine);
            return;
        }
        boolean upright = machine.kind() == dev.mirny.zarya.block.MachineKind.COOLANT_PIPE_VERTICAL;
        if (!upright && machine.kind() != dev.mirny.zarya.block.MachineKind.COOLANT_PIPE || machine.hidden("pipe_cracked") || !machine.running()) return;
        net.minecraft.world.level.Level level = machine.getLevel();
        if (level == null) return;
        dev.mirny.zarya.block.MachineShape shape = machine.kind().shape();
        int quarter = dev.mirny.zarya.block.MachineBlock.quarter(machine.getBlockState());
        CoolantJet.spray(level, machine.getBlockPos(), shape, quarter, upright);
        CoolantSpraySound.keep(machine);
    }

    @Override
    public void cblEmitterTick(dev.mirny.zarya.block.CblEmitterBE be) {
        CblEmitterRenderer.tick(be);
    }

    @Override
    public void mrsaTick(dev.mirny.zarya.block.MrsaBE be) {
    }

    @Override
    public void bodyState(boolean lying, boolean helpless, boolean carrying) {
        BodyClient.state(lying, helpless, carrying);
    }

    @Override
    public void suitSensors(dev.mirny.zarya.common.SuitSensors mode) {
        CrewSensorsClient.choose(mode);
    }

    @Override
    public void drapes(dev.mirny.zarya.net.DrapesPayload view) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.screen instanceof DrapesScreen screen && screen.patient() == view.patient()) screen.update(view);
        else if (view.open()) mc.setScreen(new DrapesScreen(view));
    }

    @Override
    public void crewMonitor(boolean portable, int self, java.util.List<dev.mirny.zarya.common.CrewRow> rows) {
        CrewState.receive(portable, self, rows);
    }

    @Override
    public void screenEffects(dev.mirny.zarya.net.ScreenEffectsPayload effects) {
        ScreenEffects.set(effects);
    }

    @Override
    public void corpseHotbar(java.util.List<net.minecraft.world.item.ItemStack> items) {
        CorpseViewClient.hotbar(items);
    }

    @Override
    public void bodyVitals(dev.mirny.zarya.common.BodyVitals vitals) {
        BodyVitalsClient.put(vitals);
    }

    @Override
    public void vitals(dev.mirny.zarya.common.VitalsReading reading) {
        VitalsToast.show(reading);
    }

    @Override
    public void chemLabel(net.minecraft.core.BlockPos pos, String field, String text) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new ChemLabelScreen(pos, field, text));
    }

    @Override
    public void chemReading(dev.mirny.zarya.common.ChemReading reading) {
        VitalsToast.show(reading);
    }
}
