package dev.mirny.zarya.client;

import dev.mirny.zarya.ClientState;
import dev.mirny.zarya.ZaryaMod;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public class ZaryaClient {
    @EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ZaryaMod.SLEEPER.get(), SleeperRenderer::new);
            event.registerEntityRenderer(ZaryaMod.STRETCHER.get(), StretcherRenderer::new);
            event.registerEntityRenderer(ZaryaMod.BED_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerEntityRenderer(ZaryaMod.CRYO_SEAT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CONSOLE_BE.get(), PanelRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.RACK_BE.get(), RackRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.VALVE_BE.get(), ValveRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.FUEL_LINE_BE.get(), FuelLineRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CBL_EXHAUST_BE.get(), CblExhaustRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.STATUS_BE.get(), StatusScreenRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.MONITOR_BE.get(), MonitorRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.MINI_MONITOR_BE.get(), MiniMonitorRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.DATUM_DISPLAY_BE.get(), DatumDisplayRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.COOLANT_RESERVOIR_BE.get(), CoolantReservoirRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.MRSA_BE.get(), MrsaRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.QPU_MOUNT_BE.get(), QpuMountRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CRATE_BE.get(), CrateRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.LOCKER_BE.get(), LockerRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CBL_EMITTER_BE.get(), CblEmitterRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CBL_FUEL_CELL_BE.get(), CblFuelCellRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CYCLOTRON_MOUNT_BE.get(), CyclotronMountRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.REACTOR_CORE_BE.get(), CoreRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CORE_COLUMN_BE.get(), CoreColumnRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.ALERT_BEACON_BE.get(), AlertBeaconRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.TARTARUS_SEAL_BE.get(), TartarusSealRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CYCLOTRON_REPAIR_BE.get(), CyclotronRepairRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.CYCLOTRON_WINDOW_BE.get(), CyclotronWindowRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.SWITCHGEAR_BE.get(), SwitchgearRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.SYNTH_BE.get(), SynthRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.MACHINE_BE.get(), MachineRenderer::new);
            event.registerBlockEntityRenderer(ZaryaMod.THERMITE_PANEL_BE.get(), ThermiteRenderer::new);
        }

        @SubscribeEvent
        public static void registerShaders(net.neoforged.neoforge.client.event.RegisterShadersEvent event) throws java.io.IOException {
            event.registerShader(new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "label"),
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP),
                    shader -> ZaryaRenderTypes.labelShader = shader);
            event.registerShader(new net.minecraft.client.renderer.ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "screen_effects"),
                    com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX),
                    shader -> ScreenEffects.shader = shader);
        }

        @SubscribeEvent
        public static void registerTooltips(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(DoorjackTooltip.Bar.class, DoorjackTooltip.ClientBar::new);
        }

        @SubscribeEvent
        public static void registerItemRenderers(RegisterClientExtensionsEvent event) {
            IClientItemExtensions qpu = new IClientItemExtensions() {
                private QpuItemRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new QpuItemRenderer();
                    return renderer;
                }
            };
            event.registerItem(qpu, ZaryaMod.QPU.get(), ZaryaMod.SPENT_QPU.get());
            IClientItemExtensions requisition = new IClientItemExtensions() {
                private RequisitionItemRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new RequisitionItemRenderer();
                    return renderer;
                }
            };
            event.registerItem(requisition, ZaryaMod.CRATE_ITEM.get(), ZaryaMod.STAMP_GRANTED.get(), ZaryaMod.STAMP_DENIED.get());
            IClientItemExtensions lockers = new IClientItemExtensions() {
                private LockerItemRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new LockerItemRenderer();
                    return renderer;
                }
            };
            event.registerItem(lockers, ZaryaMod.LOCKER_ITEMS.stream().map(item -> (net.minecraft.world.item.Item) item.get()).toArray(net.minecraft.world.item.Item[]::new));
            IClientItemExtensions qcc = new IClientItemExtensions() {
                private QccItemRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new QccItemRenderer();
                    return renderer;
                }
            };
            event.registerItem(qcc, ZaryaMod.QCC.get());
            IClientItemExtensions machines = new IClientItemExtensions() {
                private MachineItemRenderer renderer;

                @Override
                public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new MachineItemRenderer();
                    return renderer;
                }
            };
            java.util.List<net.minecraft.world.item.Item> machineItems = new java.util.ArrayList<>();
            ZaryaMod.GENERATOR_ITEMS.forEach(item -> machineItems.add(item.get()));
            ZaryaMod.COMMS_SERVER_ITEMS.forEach(item -> machineItems.add(item.get()));
            ZaryaMod.PUMP_SPOT_ITEMS.forEach(item -> machineItems.add(item.get()));
            ZaryaMod.REPAIR_PARTS.values().forEach(item -> machineItems.add(item.get()));
            machineItems.add(ZaryaMod.TRANSFORMER_ITEM.get());
            machineItems.add(ZaryaMod.COOLANT_PIPE_ITEM.get());
            machineItems.add(ZaryaMod.COOLANT_PIPE_VERTICAL_ITEM.get());
            machineItems.add(ZaryaMod.HARD_DISK.get());
            machineItems.add(ZaryaMod.SELF_DESTRUCT_ITEM.get());
            machineItems.add(ZaryaMod.NUKE_DISK.get());
            machineItems.add(ZaryaMod.STRETCHER_ITEM.get());
            machineItems.add(ZaryaMod.FUEL_LINE_SECTION.get());
            machineItems.add(ZaryaMod.CYCLOTRON_PART_ITEMS.get(dev.mirny.zarya.common.CyclotronParts.Kind.PIPE).get());
            machineItems.add(ZaryaMod.CYCLOTRON_PART_ITEMS.get(dev.mirny.zarya.common.CyclotronParts.Kind.JUNCTION).get());
            ZaryaMod.MEDICAL_ITEMS.forEach((supply, item) -> {
                if (supply.organ()) machineItems.add(item.get());
            });
            ZaryaMod.MEDICAL_MACHINE_ITEMS.forEach(item -> machineItems.add(item.get()));
            machineItems.add(ZaryaMod.CYCLOTRON_PART_ITEMS.get(dev.mirny.zarya.common.CyclotronParts.Kind.RF_DRIVE).get());
            machineItems.add(ZaryaMod.SPENT_RF_DRIVE.get());
            machineItems.add(ZaryaMod.HOT_PLATE_BOARD.get());
            machineItems.add(ZaryaMod.BURNT_HOT_PLATE_BOARD.get());
            machineItems.add(ZaryaMod.SPENT_TRANSFORMER_PART.get());
            ZaryaMod.CYCLOTRON_REPAIR_ITEMS.forEach(item -> {
                if (item.get().getBlock() instanceof dev.mirny.zarya.block.CyclotronRepairBlock b && b.kind() == dev.mirny.zarya.common.CyclotronParts.Kind.RF_DRIVE) machineItems.add(item.get());
            });
            event.registerItem(machines, machineItems.toArray(net.minecraft.world.item.Item[]::new));
        }

        @SubscribeEvent
        public static void registerItemColors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
            net.minecraft.world.item.Item[] tinted = ZaryaMod.CHEM_ITEMS.values().stream().map(item -> (net.minecraft.world.item.Item) item.get()).toArray(net.minecraft.world.item.Item[]::new);
            event.register((stack, layer) -> {
                dev.mirny.zarya.common.ChemVessel vessel = dev.mirny.zarya.item.ChemItem.of(stack);
                boolean held = !dev.mirny.zarya.item.ChemItem.mix(stack).contents().isEmpty();
                boolean colored = vessel == dev.mirny.zarya.common.ChemVessel.CHEM_CANISTER ? held || layer == 1
                        : vessel != null && vessel.vial() ? layer == 0 && held : layer == 1;
                return colored ? 0xFF000000 | dev.mirny.zarya.item.ChemItem.mix(stack).color() : 0xFFFFFFFF;
            }, tinted);
            event.register((stack, layer) -> {
                dev.mirny.zarya.common.ChemMix mix = dev.mirny.zarya.item.ChemItem.mix(dev.mirny.zarya.item.HyposprayItem.vial(stack));
                return layer == 1 && !mix.contents().isEmpty() ? 0xFF000000 | mix.color() : 0xFFFFFFFF;
            }, ZaryaMod.HYPOSPRAYS.values().stream().map(item -> (net.minecraft.world.item.Item) item.get()).toArray(net.minecraft.world.item.Item[]::new));
        }

        @SubscribeEvent
        public static void registerItemProperties(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ZaryaMod.CHEM_ITEMS.values().forEach(item -> net.minecraft.client.renderer.item.ItemProperties.register(item.get(),
                        ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "fill"), (stack, level, entity, seed) -> (float) dev.mirny.zarya.item.ChemItem.fill(stack)));
                ZaryaMod.HYPOSPRAYS.values().forEach(item -> net.minecraft.client.renderer.item.ItemProperties.register(item.get(),
                        ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "vial"), (stack, level, entity, seed) -> dev.mirny.zarya.item.HyposprayItem.look(stack)));
                ZaryaMod.TOOLS.forEach((kind, item) -> {
                    if (kind.gauge()) net.minecraft.client.renderer.item.ItemProperties.register(item.get(), ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "gauge"),
                            (stack, level, entity, seed) -> dev.mirny.zarya.item.ToolItem.fuel(stack).quarters(kind.fuel()) / 4F);
                });
            });
        }

        @SubscribeEvent
        public static void wrapThermiteModel(ModelEvent.ModifyBakingResult event) {
            event.getModels().replaceAll((key, model) ->
                    key.id().equals(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "thermite_panel")) && !key.getVariant().equals("inventory")
                            ? new ThermiteModel(model) : model);
        }

        @SubscribeEvent
        public static void wrapVomitModel(ModelEvent.ModifyBakingResult event) {
            event.getModels().replaceAll((key, model) -> HiddenVomit.wrap(key.id(), key.getVariant(), model));
        }

        @SubscribeEvent
        public static void tintThermite(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
            event.register(com.simibubi.create.content.decoration.copycat.CopycatBlock.wrappedColor(), ZaryaMod.THERMITE_PANEL.get());
        }

        @SubscribeEvent
        public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
            event.register(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "rack"), RackGeometry.LOADER);
            event.register(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "machine"), MachineGeometry.LOADER);
            event.register(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "console"), ConsoleGeometry.LOADER);
        }

        @SubscribeEvent
        public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
            MrsaParticles.register(event);
        }

        @SubscribeEvent
        public static void registerMenuScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
            event.register(ZaryaMod.HEADSET_MENU.get(), HeadsetScreen::new);
            event.register(ZaryaMod.TRAY_MENU.get(), net.minecraft.client.gui.screens.inventory.ContainerScreen::new);
            event.register(ZaryaMod.POUCH_MENU.get(), net.minecraft.client.gui.screens.inventory.ContainerScreen::new);
            event.register(ZaryaMod.WEAPON_BEACON_MENU.get(), WeaponBeaconScreen::new);
        }

        @SubscribeEvent
        public static void registerGuiLayers(RegisterGuiLayersEvent event) {
            event.registerAbove(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR,
                    ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "corpse_hud"), CorpseViewClient::hud);
            event.replaceLayer(net.neoforged.neoforge.client.gui.VanillaGuiLayers.PLAYER_HEALTH, HealthMeter::heart);
            event.replaceLayer(net.neoforged.neoforge.client.gui.VanillaGuiLayers.FOOD_LEVEL, HealthMeter::hunger);
            event.replaceLayer(net.neoforged.neoforge.client.gui.VanillaGuiLayers.ARMOR_LEVEL, HealthMeter::armor);
            event.replaceLayer(net.neoforged.neoforge.client.gui.VanillaGuiLayers.AIR_LEVEL, HealthMeter::air);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "failure_flash"),
                    FailureEffects::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "ending_black"),
                    EndingEffects::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "shift_hud"),
                    ShiftHud::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "inspect"),
                    InspectHud::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "panel_tip"),
                    PanelTipHud::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "vitals"),
                    VitalsToast::render);
            event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "chat_feed"),
                    dev.mirny.zarya.client.chat.ChatFeed::render);
        }

        @SubscribeEvent
        public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((ResourceManagerReloadListener) manager -> {
                PanelModel.clear();
                Labels.clear();
                StationGlyphs.clear();
                ScreenCache.clear();
                RackOverlay.clear();
                Glow.reset();
                BeaconLights.reset();
                Lens.reset();
                ChamberProbe.reset();
                CoreLights.reset();
                CoreVolume.reset();
                CoreOcclusion.reset();
            });
        }
    }

    @EventBusSubscriber(modid = ZaryaMod.ID, value = Dist.CLIENT)
    public static class GameEvents {
        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientState.reset();
            dev.mirny.zarya.ClientPlant.reset();
            StationMotion.clear();
            BuildRights.reset();
            dev.mirny.zarya.client.chat.RadioBypass.set(false);
            MusicManager.reset();
            AlarmManager.reset();
            NukeClient.reset();
            ReactorHum.reset();
            ZoneAmbience.reset();
            CollapseCreaks.reset();
            FailureEffects.reset();
            ShaderPackWarning.reset();
            Shockwaves.reset();
            ShockwaveTriggers.reset();
            CollapseEffects.reset();
            ScreenShakes.reset();
            ShiftHud.reset();
            AdminState.reset();
            CyclotronState.reset();
            SynthState.reset();
            SealState.reset();
            SynthSounds.reset();
            CyclotronEffects.reset();
        }

        @SubscribeEvent
        public static void onTooltip(net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents event) {
            DoorjackTooltip.gather(event);
            HeadsetTooltip.gather(event);
        }

        @SubscribeEvent
        public static void onSelectMusic(SelectMusicEvent event) {
            if (Minecraft.getInstance().level != null) event.overrideMusic(null);
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            ShaderPackWarning.tick();
            if (Minecraft.getInstance().level == null) return;
            MusicManager.tick();
            AlarmManager.tick();
            AnnunciatorSounds.tick();
            ReactorHum.tick();
            ZoneAmbience.tick();
            CyclotronEffects.tick();
            CollapseCreaks.tick();
            FailureEffects.tick();
            ShockwaveTriggers.tick();
            CollapseEffects.tick();
            Shockwaves.tick();
        }
    }
}
