package dev.mirny.zarya;

import dev.mirny.zarya.block.BreakerCoreBE;
import dev.mirny.zarya.block.GeneratorBlock;
import dev.mirny.zarya.block.SwitchgearBE;
import dev.mirny.zarya.block.TransformerBlock;
import dev.mirny.zarya.block.SwitchgearBlock;
import dev.mirny.zarya.block.SwitchgearKind;
import dev.mirny.zarya.block.BreakerCoreBlock;
import dev.mirny.zarya.block.AlertBeaconBE;
import dev.mirny.zarya.block.AlertBeaconBlock;
import dev.mirny.zarya.block.AlertBeaconOffsetBlock;
import dev.mirny.zarya.block.CblEmitterBE;
import dev.mirny.zarya.block.CblEmitterBlock;
import dev.mirny.zarya.block.CblExhaustBlock;
import dev.mirny.zarya.block.CblFuelCellBE;
import dev.mirny.zarya.block.CblFuelCellBlock;
import dev.mirny.zarya.block.ConsoleBE;
import dev.mirny.zarya.block.ConsoleBlock;
import dev.mirny.zarya.block.CoolantReservoirBE;
import dev.mirny.zarya.block.CoolantReservoirBlock;
import dev.mirny.zarya.block.UnderfloorCoolantReservoirBlock;
import dev.mirny.zarya.block.CoreBE;
import dev.mirny.zarya.block.CoreBlock;
import dev.mirny.zarya.block.DatumDisplayBE;
import dev.mirny.zarya.block.DatumDisplayBlock;
import dev.mirny.zarya.block.DatumDisplayVariant;
import dev.mirny.zarya.block.RackBE;
import dev.mirny.zarya.block.RackBlock;
import dev.mirny.zarya.block.RackKind;
import dev.mirny.zarya.block.MiniMonitorBE;
import dev.mirny.zarya.block.MiniMonitorBlock;
import dev.mirny.zarya.block.MiniMonitorVariant;
import dev.mirny.zarya.block.MonitorBE;
import dev.mirny.zarya.block.MrsaBE;
import dev.mirny.zarya.block.QpuFaceplateBlock;
import dev.mirny.zarya.block.QpuMountBE;
import dev.mirny.zarya.block.QpuMountBlock;
import dev.mirny.zarya.block.SynthBE;
import dev.mirny.zarya.block.SynthBlock;
import dev.mirny.zarya.block.MrsaBlock;
import dev.mirny.zarya.block.MassCoilBE;
import dev.mirny.zarya.block.MassCoilBlock;
import dev.mirny.zarya.block.CyclotronExhaustBE;
import dev.mirny.zarya.block.CyclotronExhaustBlock;
import dev.mirny.zarya.block.MrsaExhaustBE;
import dev.mirny.zarya.block.MrsaExhaustBlock;
import dev.mirny.zarya.block.MonitorBlock;
import dev.mirny.zarya.block.MonitorKind;
import dev.mirny.zarya.block.HydraulicLiftBE;
import dev.mirny.zarya.block.HydraulicLiftBlock;
import dev.mirny.zarya.block.SignalBE;
import dev.mirny.zarya.block.SignalBlock;
import dev.mirny.zarya.block.SignalKind;
import dev.mirny.zarya.block.StatusScreenBE;
import dev.mirny.zarya.block.StatusScreenBlock;
import dev.mirny.zarya.block.ValveBE;
import dev.mirny.zarya.block.ValveBlock;
import dev.mirny.zarya.block.ValveKind;
import dev.mirny.zarya.common.CellType;
import dev.mirny.zarya.common.ReactorConstants;
import dev.mirny.zarya.item.FuelCellItem;
import dev.mirny.zarya.panel.PanelDef;
import dev.mirny.zarya.panel.PanelDefs;
import dev.mirny.zarya.net.SnapshotPayload;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ZaryaMod.ID)
public class ZaryaMod {
    public static final String ID = "zarya";

    public static String version() {
        return ModList.get().getModContainerById(ID).orElseThrow().getModInfo().getVersion().toString();
    }

    public static final double SCREEN_MARGIN = 0.0625;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    public static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<dev.mirny.zarya.entity.SleeperEntity>> SLEEPER =
            ENTITY_TYPES.register("sleeper", () -> net.minecraft.world.entity.EntityType.Builder.<dev.mirny.zarya.entity.SleeperEntity>of(
                    dev.mirny.zarya.entity.SleeperEntity::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.9F, 0.4F).clientTrackingRange(10).build("sleeper"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<dev.mirny.zarya.entity.StretcherEntity>> STRETCHER =
            ENTITY_TYPES.register("stretcher", () -> net.minecraft.world.entity.EntityType.Builder.<dev.mirny.zarya.entity.StretcherEntity>of(
                    dev.mirny.zarya.entity.StretcherEntity::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.9F, 0.75F).clientTrackingRange(10).updateInterval(1).build("stretcher"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<dev.mirny.zarya.entity.BedSeatEntity>> BED_SEAT =
            ENTITY_TYPES.register("bed_seat", () -> net.minecraft.world.entity.EntityType.Builder.<dev.mirny.zarya.entity.BedSeatEntity>of(
                    dev.mirny.zarya.entity.BedSeatEntity::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.1F, 0.1F).clientTrackingRange(10).build("bed_seat"));
    public static final java.util.function.Supplier<net.minecraft.world.entity.EntityType<dev.mirny.zarya.entity.CryoSeatEntity>> CRYO_SEAT =
            ENTITY_TYPES.register("cryo_seat", () -> net.minecraft.world.entity.EntityType.Builder.<dev.mirny.zarya.entity.CryoSeatEntity>of(
                    dev.mirny.zarya.entity.CryoSeatEntity::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.1F, 0.1F).noSave().clientTrackingRange(10).build("cryo_seat"));
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static BlockBehaviour.Properties plate() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion();
    }

    private static BlockBehaviour.Properties hologram() {
        return plate().forceSolidOn().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                .isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false);
    }

    public static final List<DeferredBlock<ConsoleBlock>> CONSOLES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> CONSOLE_ITEMS = new ArrayList<>();

    static {
        for (PanelDef def : PanelDefs.ALL) {
            DeferredBlock<ConsoleBlock> block =
                    BLOCKS.registerBlock(def.blockId(), props -> new ConsoleBlock(props, def), plate());
            CONSOLES.add(block);
            CONSOLE_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final List<DeferredBlock<dev.mirny.zarya.block.CommsConsoleBlock>> COMMS_CONSOLES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> COMMS_CONSOLE_ITEMS = new ArrayList<>();

    static {
        for (dev.mirny.zarya.comms.CommsConsoleKind kind : dev.mirny.zarya.comms.CommsConsoleKind.values()) {
            DeferredBlock<dev.mirny.zarya.block.CommsConsoleBlock> block = BLOCKS.registerBlock(kind.blockId(),
                    props -> new dev.mirny.zarya.block.CommsConsoleBlock(props, kind), plate());
            COMMS_CONSOLES.add(block);
            COMMS_CONSOLE_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CommsConsoleBE>> COMMS_CONSOLE_BE =
            BLOCK_ENTITIES.register("comms_console", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CommsConsoleBE::new,
                    COMMS_CONSOLES.stream().map(DeferredBlock::get).toArray(dev.mirny.zarya.block.CommsConsoleBlock[]::new)).build(null));

    public static final List<DeferredBlock<RackBlock>> RACKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> RACK_ITEMS = new ArrayList<>();

    static {
        for (RackKind kind : RackKind.values()) {
            DeferredBlock<RackBlock> block = BLOCKS.registerBlock(kind.blockId(), props -> new RackBlock(props, kind), plate());
            RACKS.add(block);
            RACK_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RackBE>> RACK_BE =
            BLOCK_ENTITIES.register("rack", () -> BlockEntityType.Builder.of(RackBE::new,
                    RACKS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<ValveBlock>> VALVES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> VALVE_ITEMS = new ArrayList<>();

    static {
        for (ValveKind kind : ValveKind.values()) {
            DeferredBlock<ValveBlock> block = BLOCKS.registerBlock(kind.blockId(), props -> new ValveBlock(props, kind), plate());
            VALVES.add(block);
            VALVE_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBE>> VALVE_BE =
            BLOCK_ENTITIES.register("valve", () -> BlockEntityType.Builder.of(ValveBE::new,
                    VALVES.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredBlock<CoreBlock> REACTOR_CORE =
            BLOCKS.registerBlock("reactor_core", CoreBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                    .strength(3.0F).noOcclusion().noCollission());
    public static final DeferredItem<BlockItem> REACTOR_CORE_ITEM = ITEMS.registerSimpleBlockItem(REACTOR_CORE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoreBE>> REACTOR_CORE_BE =
            BLOCK_ENTITIES.register("reactor_core", () -> BlockEntityType.Builder.of(CoreBE::new, REACTOR_CORE.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.CoreColumnBlock> CORE_COLUMN_LOWER =
            BLOCKS.registerBlock("core_column_lower", p -> new dev.mirny.zarya.block.CoreColumnBlock(p, false), plate());
    public static final DeferredBlock<dev.mirny.zarya.block.CoreColumnBlock> CORE_COLUMN_UPPER =
            BLOCKS.registerBlock("core_column_upper", p -> new dev.mirny.zarya.block.CoreColumnBlock(p, true), plate());
    public static final DeferredItem<BlockItem> CORE_COLUMN_LOWER_ITEM = ITEMS.registerItem("core_column_lower", p -> new dev.mirny.zarya.item.CoreColumnItem(CORE_COLUMN_LOWER.get(), p, false));
    public static final DeferredItem<BlockItem> CORE_COLUMN_UPPER_ITEM = ITEMS.registerItem("core_column_upper", p -> new dev.mirny.zarya.item.CoreColumnItem(CORE_COLUMN_UPPER.get(), p, true));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CoreColumnBE>> CORE_COLUMN_BE =
            BLOCK_ENTITIES.register("core_column", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CoreColumnBE::new, CORE_COLUMN_LOWER.get(), CORE_COLUMN_UPPER.get()).build(null));

    public static final List<DeferredBlock<MonitorBlock>> MONITORS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> MONITOR_ITEMS = new ArrayList<>();

    static {
        for (MonitorKind kind : MonitorKind.values()) {
            DeferredBlock<MonitorBlock> block =
                    BLOCKS.registerBlock(kind.blockId(), props -> new MonitorBlock(props, kind), plate());
            MONITORS.add(block);
            MONITOR_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MonitorBE>> MONITOR_BE =
            BLOCK_ENTITIES.register("monitor", () -> BlockEntityType.Builder.of(MonitorBE::new,
                    MONITORS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<MiniMonitorBlock>> MINI_MONITORS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> MINI_MONITOR_ITEMS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> MINI_SCREEN_ITEMS = new ArrayList<>();

    static {
        for (MiniMonitorVariant variant : MiniMonitorVariant.values()) {
            DeferredBlock<MiniMonitorBlock> block =
                    BLOCKS.registerBlock(variant.blockId(), props -> new MiniMonitorBlock(props, variant), plate());
            MINI_MONITORS.add(block);
            DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(block);
            if (variant.content().dressing()) MINI_SCREEN_ITEMS.add(item);
            else MINI_MONITOR_ITEMS.add(item);
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MiniMonitorBE>> MINI_MONITOR_BE =
            BLOCK_ENTITIES.register("mini_monitor", () -> BlockEntityType.Builder.of(MiniMonitorBE::new,
                    MINI_MONITORS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<DatumDisplayBlock>> DATUM_DISPLAYS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> DATUM_DISPLAY_ITEMS = new ArrayList<>();

    static {
        for (DatumDisplayVariant variant : DatumDisplayVariant.values()) {
            DeferredBlock<DatumDisplayBlock> block =
                    BLOCKS.registerBlock(variant.blockId(), props -> new DatumDisplayBlock(props, variant), plate());
            DATUM_DISPLAYS.add(block);
            DATUM_DISPLAY_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DatumDisplayBE>> DATUM_DISPLAY_BE =
            BLOCK_ENTITIES.register("datum_display", () -> BlockEntityType.Builder.of(DatumDisplayBE::new,
                    DATUM_DISPLAYS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final String[] MRSA_IDS = {"mrsa_north", "mrsa_east", "mrsa_south", "mrsa_west"};
    public static final List<DeferredBlock<MrsaBlock>> MRSA_ARRAYS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> MRSA_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < MRSA_IDS.length; i++) {
            int index = i;
            DeferredBlock<MrsaBlock> block = BLOCKS.registerBlock(MRSA_IDS[i], props -> new MrsaBlock(props, index), plate());
            MRSA_ARRAYS.add(block);
            MRSA_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MrsaBE>> MRSA_BE =
            BLOCK_ENTITIES.register("mrsa", () -> BlockEntityType.Builder.of(MrsaBE::new,
                    MRSA_ARRAYS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final String[] QPU_MOUNT_IDS = {"qpu_mount_1", "qpu_mount_2", "qpu_mount_3"};
    public static final List<DeferredBlock<QpuMountBlock>> QPU_MOUNTS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> QPU_MOUNT_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < QPU_MOUNT_IDS.length; i++) {
            int index = i;
            DeferredBlock<QpuMountBlock> block = BLOCKS.registerBlock(QPU_MOUNT_IDS[i], props -> new QpuMountBlock(props, index), plate());
            QPU_MOUNTS.add(block);
            QPU_MOUNT_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredBlock<QpuFaceplateBlock> QPU_FACEPLATE = BLOCKS.registerBlock("qpu_faceplate", QpuFaceplateBlock::new,
            BlockBehaviour.Properties.of().replaceable().noCollission().noOcclusion().noLootTable().instabreak().pushReaction(PushReaction.DESTROY));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QpuMountBE>> QPU_MOUNT_BE =
            BLOCK_ENTITIES.register("qpu_mount", () -> BlockEntityType.Builder.of(QpuMountBE::new,
                    QPU_MOUNTS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.CrateBlock> CRATE = BLOCKS.registerBlock("crate", dev.mirny.zarya.block.CrateBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).noLootTable());
    public static final DeferredItem<dev.mirny.zarya.item.StampItem> STAMP_GRANTED = ITEMS.registerItem("stamp_granted",
            props -> new dev.mirny.zarya.item.StampItem(props, dev.mirny.zarya.common.CrateStamp.GRANTED), new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.StampItem> STAMP_DENIED = ITEMS.registerItem("stamp_denied",
            props -> new dev.mirny.zarya.item.StampItem(props, dev.mirny.zarya.common.CrateStamp.DENIED), new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> CRATE_ITEM = ITEMS.registerSimpleBlockItem(CRATE);
    public static final DeferredBlock<dev.mirny.zarya.block.CrateSpawnBlock> CRATE_SPAWN = BLOCKS.registerBlock("crate_spawn", dev.mirny.zarya.block.CrateSpawnBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1.0F, 3600000.0F).noLootTable());
    public static final DeferredItem<BlockItem> CRATE_SPAWN_ITEM = ITEMS.registerSimpleBlockItem(CRATE_SPAWN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CrateBE>> CRATE_BE =
            BLOCK_ENTITIES.register("crate", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CrateBE::new, CRATE.get()).build(null));

    public static final java.util.List<DeferredBlock<dev.mirny.zarya.block.LockerBlock>> LOCKERS = new java.util.ArrayList<>();
    public static final java.util.List<DeferredItem<BlockItem>> LOCKER_ITEMS = new java.util.ArrayList<>();

    static {
        for (dev.mirny.zarya.block.LockerSkin skin : dev.mirny.zarya.block.LockerSkin.values()) {
            DeferredBlock<dev.mirny.zarya.block.LockerBlock> block = BLOCKS.registerBlock(skin.id(),
                    props -> new dev.mirny.zarya.block.LockerBlock(props, skin),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F).sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion());
            LOCKERS.add(block);
            LOCKER_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.LockerBE>> LOCKER_BE =
            BLOCK_ENTITIES.register("locker", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.LockerBE::new,
                    LOCKERS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredItem<Item> QPU = ITEMS.registerSimpleItem("qpu", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> QCC = ITEMS.registerSimpleItem("qcc", new Item.Properties().stacksTo(1));

    public static final DeferredBlock<SynthBlock> QPU_SYNTHESIZER = BLOCKS.registerBlock("qpu_synthesizer", SynthBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion().dynamicShape());
    public static final DeferredItem<BlockItem> QPU_SYNTHESIZER_ITEM = ITEMS.registerSimpleBlockItem(QPU_SYNTHESIZER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SynthBE>> SYNTH_BE =
            BLOCK_ENTITIES.register("qpu_synthesizer", () -> BlockEntityType.Builder.of(SynthBE::new, QPU_SYNTHESIZER.get()).build(null));
    public static final DeferredItem<Item> SPENT_QPU = ITEMS.registerSimpleItem("spent_qpu", new Item.Properties().stacksTo(1));

    public static final DeferredBlock<MrsaExhaustBlock> MRSA_EXHAUST =
            BLOCKS.registerBlock("mrsa_exhaust", props -> new MrsaExhaustBlock(props, false), plate());
    public static final DeferredItem<BlockItem> MRSA_EXHAUST_ITEM = ITEMS.registerSimpleBlockItem(MRSA_EXHAUST);
    public static final DeferredBlock<MrsaExhaustBlock> MRSA_EXHAUST_FULL =
            BLOCKS.registerBlock("mrsa_exhaust_block", props -> new MrsaExhaustBlock(props, true), plate());
    public static final DeferredItem<BlockItem> MRSA_EXHAUST_FULL_ITEM = ITEMS.registerSimpleBlockItem(MRSA_EXHAUST_FULL);
    public static final DeferredBlock<CyclotronExhaustBlock> CYCLOTRON_EXHAUST =
            BLOCKS.registerBlock("cyclotron_exhaust", CyclotronExhaustBlock::new, plate());
    public static final DeferredItem<BlockItem> CYCLOTRON_EXHAUST_ITEM = ITEMS.registerSimpleBlockItem(CYCLOTRON_EXHAUST);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CyclotronExhaustBE>> CYCLOTRON_EXHAUST_BE =
            BLOCK_ENTITIES.register("cyclotron_exhaust", () -> BlockEntityType.Builder.of(CyclotronExhaustBE::new, CYCLOTRON_EXHAUST.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MrsaExhaustBE>> MRSA_EXHAUST_BE =
            BLOCK_ENTITIES.register("mrsa_exhaust", () -> BlockEntityType.Builder.of(MrsaExhaustBE::new, MRSA_EXHAUST.get(), MRSA_EXHAUST_FULL.get()).build(null));

    public static final DeferredBlock<MassCoilBlock> MASS_COIL = BLOCKS.registerBlock("mass", MassCoilBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> MASS_COIL_ITEM = ITEMS.registerSimpleBlockItem(MASS_COIL);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MassCoilBE>> MASS_COIL_BE =
            BLOCK_ENTITIES.register("mass_coil", () -> BlockEntityType.Builder.of(MassCoilBE::new, MASS_COIL.get()).build(null));

    public static final List<DeferredBlock<BreakerCoreBlock>> BREAKER_CORES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> BREAKER_CORE_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < ReactorConstants.BREAKER_CODES.length; i++) {
            int index = i;
            DeferredBlock<BreakerCoreBlock> block = BLOCKS.registerBlock("breaker_" + ReactorConstants.BREAKER_CODES[i].toLowerCase(Locale.ROOT) + "_core",
                    props -> new BreakerCoreBlock(props, index), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F));
            BREAKER_CORES.add(block);
            BREAKER_CORE_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BreakerCoreBE>> BREAKER_CORE_BE =
            BLOCK_ENTITIES.register("breaker_core", () -> BlockEntityType.Builder.of(BreakerCoreBE::new,
                    BREAKER_CORES.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<CblEmitterBlock>> CBL_EMITTERS = new ArrayList<>();
    public static final List<DeferredBlock<CblFuelCellBlock>> CBL_FUEL_CELLS = new ArrayList<>();
    public static final List<DeferredBlock<CblExhaustBlock>> CBL_EXHAUSTS = new ArrayList<>();
    public static final List<DeferredBlock<dev.mirny.zarya.block.FuelLineBlock>> FUEL_LINES = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> CBL_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < ReactorConstants.BREAKER_CODES.length; i++) {
            int index = i;
            String code = ReactorConstants.BREAKER_CODES[i].toLowerCase(Locale.ROOT);
            DeferredBlock<CblEmitterBlock> emitter = BLOCKS.registerBlock("cbl_" + code + "_emitter", props -> new CblEmitterBlock(props, index), plate());
            CBL_EMITTERS.add(emitter);
            CBL_ITEMS.add(ITEMS.registerSimpleBlockItem(emitter));
            for (char letter : new char[]{'A', 'B'}) {
                DeferredBlock<CblFuelCellBlock> cell = BLOCKS.registerBlock("cbl_" + code + "_fuel_" + Character.toLowerCase(letter),
                        props -> new CblFuelCellBlock(props, index, letter),
                        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.COPPER));
                CBL_FUEL_CELLS.add(cell);
                CBL_ITEMS.add(ITEMS.registerSimpleBlockItem(cell));
            }
            DeferredBlock<CblExhaustBlock> exhaust = BLOCKS.registerBlock("cbl_" + code + "_exhaust", props -> new CblExhaustBlock(props, index), plate());
            CBL_EXHAUSTS.add(exhaust);
            CBL_ITEMS.add(ITEMS.registerSimpleBlockItem(exhaust));
            for (char letter : new char[]{'A', 'B'}) {
                DeferredBlock<dev.mirny.zarya.block.FuelLineBlock> line = BLOCKS.registerBlock("cbl_" + code + "_fuel_line_" + Character.toLowerCase(letter),
                        props -> new dev.mirny.zarya.block.FuelLineBlock(props, index, letter), plate());
                FUEL_LINES.add(line);
                CBL_ITEMS.add(ITEMS.registerSimpleBlockItem(line));
            }
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CblEmitterBE>> CBL_EMITTER_BE =
            BLOCK_ENTITIES.register("cbl_emitter", () -> BlockEntityType.Builder.of(CblEmitterBE::new,
                    CBL_EMITTERS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CblExhaustBE>> CBL_EXHAUST_BE =
            BLOCK_ENTITIES.register("cbl_exhaust", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CblExhaustBE::new,
                    CBL_EXHAUSTS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.FuelLineBE>> FUEL_LINE_BE =
            BLOCK_ENTITIES.register("fuel_line", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.FuelLineBE::new,
                    FUEL_LINES.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CblFuelCellBE>> CBL_FUEL_CELL_BE =
            BLOCK_ENTITIES.register("cbl_fuel_cell", () -> BlockEntityType.Builder.of(CblFuelCellBE::new,
                    CBL_FUEL_CELLS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<dev.mirny.zarya.block.CyclotronMountBlock>> CYCLOTRON_MOUNTS = new ArrayList<>();

    static {
        for (int i = 0; i < dev.mirny.zarya.block.CyclotronMountBlock.MOUNTS; i++) {
            int index = i;
            DeferredBlock<dev.mirny.zarya.block.CyclotronMountBlock> mount = BLOCKS.registerBlock("cyclotron_mount_" + (char) ('a' + i),
                    props -> new dev.mirny.zarya.block.CyclotronMountBlock(props, index),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL));
            CYCLOTRON_MOUNTS.add(mount);
            CBL_ITEMS.add(ITEMS.registerSimpleBlockItem(mount));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CyclotronMountBE>> CYCLOTRON_MOUNT_BE =
            BLOCK_ENTITIES.register("cyclotron_mount", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CyclotronMountBE::new,
                    CYCLOTRON_MOUNTS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredBlock<AlertBeaconBlock> ALERT_BEACON =
            BLOCKS.registerBlock("alert_beacon", AlertBeaconBlock::new, plate());
    public static final DeferredItem<BlockItem> ALERT_BEACON_ITEM = ITEMS.registerSimpleBlockItem(ALERT_BEACON);
    public static final DeferredBlock<AlertBeaconOffsetBlock> ALERT_BEACON_OFFSET =
            BLOCKS.registerBlock("alert_beacon_offset", AlertBeaconOffsetBlock::new, plate());
    public static final DeferredItem<BlockItem> ALERT_BEACON_OFFSET_ITEM = ITEMS.registerSimpleBlockItem(ALERT_BEACON_OFFSET);
    public static final DeferredBlock<dev.mirny.zarya.block.CyclotronBeaconBlock> CYCLOTRON_BEACON =
            BLOCKS.registerBlock("cyclotron_alarm_beacon", dev.mirny.zarya.block.CyclotronBeaconBlock::new, plate());
    public static final DeferredItem<BlockItem> CYCLOTRON_BEACON_ITEM = ITEMS.registerSimpleBlockItem(CYCLOTRON_BEACON);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlertBeaconBE>> ALERT_BEACON_BE =
            BLOCK_ENTITIES.register("alert_beacon", () -> BlockEntityType.Builder.of(AlertBeaconBE::new, ALERT_BEACON.get(),
                    ALERT_BEACON_OFFSET.get(), CYCLOTRON_BEACON.get()).build(null));

    public static final DeferredBlock<HydraulicLiftBlock> HYDRAULIC_LIFT =
            BLOCKS.registerBlock("hydraulic_lift", HydraulicLiftBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> HYDRAULIC_LIFT_ITEM = ITEMS.registerSimpleBlockItem(HYDRAULIC_LIFT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydraulicLiftBE>> HYDRAULIC_LIFT_BE =
            BLOCK_ENTITIES.register("hydraulic_lift", () -> BlockEntityType.Builder.of(HydraulicLiftBE::new, HYDRAULIC_LIFT.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.TartarusSealBlock> TARTARUS_SEAL =
            BLOCKS.registerBlock("tartarus_seal", dev.mirny.zarya.block.TartarusSealBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion());
    public static final DeferredItem<BlockItem> TARTARUS_SEAL_ITEM = ITEMS.registerSimpleBlockItem(TARTARUS_SEAL);
    public static final DeferredBlock<dev.mirny.zarya.block.TartarusSealPartBlock> TARTARUS_SEAL_PART =
            BLOCKS.registerBlock("tartarus_seal_part", dev.mirny.zarya.block.TartarusSealPartBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion().noLootTable());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.TartarusSealBE>> TARTARUS_SEAL_BE =
            BLOCK_ENTITIES.register("tartarus_seal", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.TartarusSealBE::new,
                    TARTARUS_SEAL.get()).build(null));

    public static final DeferredBlock<Block> DULL_IRON_VENT_PANEL = BLOCKS.registerSimpleBlock("dull_iron_vent_panel",
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> DULL_IRON_VENT_PANEL_ITEM = ITEMS.registerSimpleBlockItem(DULL_IRON_VENT_PANEL);

    public static final DeferredBlock<dev.mirny.zarya.block.HologramBlock> HOLOGRAM_BARRIER =
            BLOCKS.registerBlock("hologram_barrier", props -> new dev.mirny.zarya.block.HologramBlock(props, false), hologram());
    public static final DeferredItem<BlockItem> HOLOGRAM_BARRIER_ITEM = ITEMS.registerSimpleBlockItem(HOLOGRAM_BARRIER);
    public static final DeferredBlock<dev.mirny.zarya.block.HologramBlock> CROSSING_HOLOGRAM =
            BLOCKS.registerBlock("crossing_hologram", props -> new dev.mirny.zarya.block.HologramBlock(props, true), hologram());
    public static final DeferredItem<dev.mirny.zarya.item.CrossingHologramItem> CROSSING_HOLOGRAM_ITEM =
            ITEMS.registerItem("crossing_hologram", props -> new dev.mirny.zarya.item.CrossingHologramItem(CROSSING_HOLOGRAM.get(), props));
    public static final DeferredBlock<dev.mirny.zarya.block.HologramPartBlock> HOLOGRAM_PART =
            BLOCKS.registerBlock("hologram_part", dev.mirny.zarya.block.HologramPartBlock::new, hologram().noLootTable());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.HologramBE>> HOLOGRAM_BE =
            BLOCK_ENTITIES.register("hologram", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.HologramBE::new,
                    HOLOGRAM_BARRIER.get(), CROSSING_HOLOGRAM.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.ThermitePanelBlock> THERMITE_PANEL =
            BLOCKS.registerBlock("thermite_panel", dev.mirny.zarya.block.ThermitePanelBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(-1.0F, 3600000.0F).noLootTable().noOcclusion());
    public static final DeferredItem<BlockItem> THERMITE_PANEL_ITEM = ITEMS.registerSimpleBlockItem(THERMITE_PANEL);
    public static final DeferredBlock<dev.mirny.zarya.block.SpillBlock> SPILL =
            BLOCKS.registerBlock("spill", dev.mirny.zarya.block.SpillBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noLootTable().noOcclusion().noCollission().replaceable()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.SpillBE>> SPILL_BE =
            BLOCK_ENTITIES.register("spill", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.SpillBE::new, SPILL.get()).build(null));
    public static final DeferredItem<Item> MOP = ITEMS.registerSimpleItem("mop", new Item.Properties().stacksTo(1));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.ThermitePanelBE>> THERMITE_PANEL_BE =
            BLOCK_ENTITIES.register("thermite_panel", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.ThermitePanelBE::new,
                    THERMITE_PANEL.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.SealAuthBlock> SEAL_AUTHORIZE_A =
            BLOCKS.registerBlock("seal_authorize_a", props -> new dev.mirny.zarya.block.SealAuthBlock(props, 0),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SEAL_AUTHORIZE_A_ITEM = ITEMS.registerSimpleBlockItem(SEAL_AUTHORIZE_A);
    public static final DeferredBlock<dev.mirny.zarya.block.SealAuthBlock> SEAL_AUTHORIZE_B =
            BLOCKS.registerBlock("seal_authorize_b", props -> new dev.mirny.zarya.block.SealAuthBlock(props, 1),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SEAL_AUTHORIZE_B_ITEM = ITEMS.registerSimpleBlockItem(SEAL_AUTHORIZE_B);

    public static final DeferredBlock<dev.mirny.zarya.block.SealOutputBlock> SEAL_OPEN_OUTPUT =
            BLOCKS.registerBlock("seal_open_output", props -> new dev.mirny.zarya.block.SealOutputBlock(props, dev.mirny.zarya.block.SealOutputBlock.Kind.COMMANDED),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SEAL_OPEN_OUTPUT_ITEM = ITEMS.registerSimpleBlockItem(SEAL_OPEN_OUTPUT);
    public static final DeferredBlock<dev.mirny.zarya.block.SealOutputBlock> SEAL_FULLY_OPEN_OUTPUT =
            BLOCKS.registerBlock("seal_fully_open_output", props -> new dev.mirny.zarya.block.SealOutputBlock(props, dev.mirny.zarya.block.SealOutputBlock.Kind.FULLY_OPEN),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SEAL_FULLY_OPEN_OUTPUT_ITEM = ITEMS.registerSimpleBlockItem(SEAL_FULLY_OPEN_OUTPUT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.SealOutputBE>> SEAL_OUTPUT_BE =
            BLOCK_ENTITIES.register("seal_output", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.SealOutputBE::new,
                    SEAL_OPEN_OUTPUT.get(), SEAL_FULLY_OPEN_OUTPUT.get()).build(null));

    public static final List<DeferredBlock<SignalBlock>> SIGNALS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> SIGNAL_ITEMS = new ArrayList<>();

    static {
        for (SignalKind kind : SignalKind.values()) {
            DeferredBlock<SignalBlock> block = BLOCKS.registerBlock(kind.blockId(), props -> new SignalBlock(props, kind),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
            SIGNALS.add(block);
            SIGNAL_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final List<DeferredBlock<dev.mirny.zarya.block.JobSpawnBlock>> JOB_SPAWNS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> JOB_SPAWN_ITEMS = new ArrayList<>();

    static {
        for (dev.mirny.zarya.access.IdJob job : dev.mirny.zarya.access.IdJob.values()) {
            DeferredBlock<dev.mirny.zarya.block.JobSpawnBlock> block = BLOCKS.registerBlock("job_spawn_" + job.key(), props -> new dev.mirny.zarya.block.JobSpawnBlock(props, job),
                    BlockBehaviour.Properties.of().noCollission().noOcclusion().noLootTable().strength(-1.0F, 3600000.0F).isValidSpawn((s, g, p, t) -> false));
            JOB_SPAWNS.add(block);
            JOB_SPAWN_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredBlock<dev.mirny.zarya.block.IntermediateTeleporterBlock> INTERMEDIATE_TELEPORTER =
            BLOCKS.registerBlock("intermediate_teleporter", dev.mirny.zarya.block.IntermediateTeleporterBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1.0F, 3600000.0F).noLootTable().isValidSpawn((s, g, p, t) -> false));
    public static final DeferredItem<BlockItem> INTERMEDIATE_TELEPORTER_ITEM = ITEMS.registerSimpleBlockItem(INTERMEDIATE_TELEPORTER);

    public static final DeferredBlock<dev.mirny.zarya.block.LobbyMenuBlock> LOBBY_MENU =
            BLOCKS.registerBlock("lobby_menu", dev.mirny.zarya.block.LobbyMenuBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(-1.0F, 3600000.0F).noLootTable().isValidSpawn((s, g, p, t) -> false));
    public static final DeferredItem<BlockItem> LOBBY_MENU_ITEM = ITEMS.registerSimpleBlockItem(LOBBY_MENU);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SignalBE>> SIGNAL_BE =
            BLOCK_ENTITIES.register("signal", () -> BlockEntityType.Builder.of(SignalBE::new,
                    SIGNALS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final List<DeferredBlock<SwitchgearBlock>> SWITCHGEARS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> SWITCHGEAR_ITEMS = new ArrayList<>();

    static {
        for (SwitchgearKind kind : SwitchgearKind.values()) {
            DeferredBlock<SwitchgearBlock> block = BLOCKS.registerBlock(kind.blockId(), props -> new SwitchgearBlock(props, kind),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
            SWITCHGEARS.add(block);
            SWITCHGEAR_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SwitchgearBE>> SWITCHGEAR_BE =
            BLOCK_ENTITIES.register("switchgear", () -> BlockEntityType.Builder.of(SwitchgearBE::new,
                    SWITCHGEARS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    public static final DeferredRegister<net.neoforged.neoforge.attachment.AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES, ID);

    public static final DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<dev.mirny.zarya.access.IdCardData>> ID_CARD_DATA =
            DATA_COMPONENTS.registerComponentType("id_card", b -> b.persistent(dev.mirny.zarya.access.IdCardData.CODEC)
                    .networkSynchronized(dev.mirny.zarya.access.IdCardData.STREAM_CODEC));

    public static final DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<dev.mirny.zarya.access.RemoteMode>> REMOTE_MODE =
            DATA_COMPONENTS.registerComponentType("remote_mode", b -> b.persistent(dev.mirny.zarya.access.RemoteMode.CODEC)
                    .networkSynchronized(dev.mirny.zarya.access.RemoteMode.STREAM_CODEC));

    public static final DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<dev.mirny.zarya.common.ChemMix>> CHEM_MIX =
            DATA_COMPONENTS.registerComponentType("chem_mix", b -> b.persistent(dev.mirny.zarya.common.ChemMix.CODEC)
                    .networkSynchronized(dev.mirny.zarya.common.ChemMix.STREAM_CODEC));

    public static final DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<dev.mirny.zarya.common.OrganState>> ORGAN_STATE =
            DATA_COMPONENTS.registerComponentType("organ_state", b -> b.persistent(dev.mirny.zarya.common.OrganState.CODEC)
                    .networkSynchronized(dev.mirny.zarya.common.OrganState.STREAM_CODEC));

    public static final DeferredHolder<net.minecraft.core.component.DataComponentType<?>, net.minecraft.core.component.DataComponentType<dev.mirny.zarya.common.WelderFuel>> WELDER_FUEL =
            DATA_COMPONENTS.registerComponentType("welder_fuel", b -> b
                    .persistent(com.mojang.serialization.codecs.RecordCodecBuilder.<dev.mirny.zarya.common.WelderFuel>create(i -> i.group(
                            com.mojang.serialization.Codec.INT.fieldOf("units").forGetter(dev.mirny.zarya.common.WelderFuel::units),
                            com.mojang.serialization.Codec.INT.optionalFieldOf("burned", 0).forGetter(dev.mirny.zarya.common.WelderFuel::burned)
                    ).apply(i, dev.mirny.zarya.common.WelderFuel::new)))
                    .networkSynchronized(net.minecraft.network.codec.StreamCodec.composite(
                            net.minecraft.network.codec.ByteBufCodecs.VAR_INT, dev.mirny.zarya.common.WelderFuel::units,
                            net.minecraft.network.codec.ByteBufCodecs.VAR_INT, dev.mirny.zarya.common.WelderFuel::burned,
                            dev.mirny.zarya.common.WelderFuel::new)));

    public static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<net.minecraft.world.item.ItemStack>> ID_SLOT =
            ATTACHMENT_TYPES.register("id_slot", () -> net.neoforged.neoforge.attachment.AttachmentType
                    .builder(() -> net.minecraft.world.item.ItemStack.EMPTY)
                    .serialize(net.minecraft.world.item.ItemStack.OPTIONAL_CODEC).build());

    public static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<net.minecraft.world.item.ItemStack>> HEADSET_SLOT =
            ATTACHMENT_TYPES.register("headset_slot", () -> net.neoforged.neoforge.attachment.AttachmentType
                    .builder(() -> net.minecraft.world.item.ItemStack.EMPTY)
                    .serialize(net.minecraft.world.item.ItemStack.OPTIONAL_CODEC).build());

    public static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ID);
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<dev.mirny.zarya.access.HeadsetMenu>> HEADSET_MENU =
            MENUS.register("headset", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                    (id, inventory, buf) -> new dev.mirny.zarya.access.HeadsetMenu(id, inventory, buf.readVarInt())));
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<net.minecraft.world.inventory.ChestMenu>> POUCH_MENU =
            MENUS.register("pouch", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(dev.mirny.zarya.access.PouchMenu::shown));
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<net.minecraft.world.inventory.ChestMenu>> TRAY_MENU =
            MENUS.register("chem_tray", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create((id, inventory, buf) -> dev.mirny.zarya.access.TrayMenu.shown(id, inventory)));
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<dev.mirny.zarya.access.WeaponBeaconMenu>> WEAPON_BEACON_MENU =
            MENUS.register("weapon_beacon", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                    (id, inventory, buf) -> new dev.mirny.zarya.access.WeaponBeaconMenu(id, inventory, buf.readVarInt())));

    public static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<dev.mirny.zarya.access.CharacterData>> CHARACTER =
            ATTACHMENT_TYPES.register("character", () -> net.neoforged.neoforge.attachment.AttachmentType
                    .builder(() -> dev.mirny.zarya.access.CharacterData.EMPTY)
                    .serialize(dev.mirny.zarya.access.CharacterData.CODEC).copyOnDeath().build());

    public static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<Integer>> SHIFT_STAMP =
            ATTACHMENT_TYPES.register("shift_stamp", () -> net.neoforged.neoforge.attachment.AttachmentType
                    .builder(() -> dev.mirny.zarya.common.ShiftStamped.UNSTAMPED)
                    .serialize(com.mojang.serialization.Codec.INT).copyOnDeath().build());

    public static final DeferredItem<dev.mirny.zarya.item.IdCardItem> ID_CARD = ITEMS.register("id_card",
            () -> new dev.mirny.zarya.item.IdCardItem(new Item.Properties().stacksTo(1), dev.mirny.zarya.access.IdTier.NORMAL));
    public static final DeferredItem<dev.mirny.zarya.item.IdCardItem> ID_CARD_SILVER = ITEMS.register("id_card_silver",
            () -> new dev.mirny.zarya.item.IdCardItem(new Item.Properties().stacksTo(1), dev.mirny.zarya.access.IdTier.SILVER));
    public static final DeferredItem<dev.mirny.zarya.item.IdCardItem> ID_CARD_GOLD = ITEMS.register("id_card_gold",
            () -> new dev.mirny.zarya.item.IdCardItem(new Item.Properties().stacksTo(1), dev.mirny.zarya.access.IdTier.GOLD));

    public static final DeferredItem<dev.mirny.zarya.item.IdCardItem> ID_CARD_CENTCOM = ITEMS.register("id_card_centcom",
            () -> new dev.mirny.zarya.item.IdCardItem(new Item.Properties().stacksTo(1), dev.mirny.zarya.access.IdTier.CENTCOM));

    public static dev.mirny.zarya.item.IdCardItem idCard(dev.mirny.zarya.access.IdTier tier) {
        return switch (tier) {
            case SILVER -> ID_CARD_SILVER.get();
            case GOLD -> ID_CARD_GOLD.get();
            case CENTCOM -> ID_CARD_CENTCOM.get();
            default -> ID_CARD.get();
        };
    }
    public static final DeferredItem<dev.mirny.zarya.item.DebugScrewdriverItem> DEBUG_SCREWDRIVER = ITEMS.register("debug_screwdriver",
            () -> new dev.mirny.zarya.item.DebugScrewdriverItem(new Item.Properties().stacksTo(1)));

    public static final java.util.Map<dev.mirny.zarya.common.chat.HeadsetKind, DeferredItem<dev.mirny.zarya.item.HeadsetItem>> HEADSETS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.chat.HeadsetKind.class);
    public static final java.util.Map<dev.mirny.zarya.common.chat.RadioKeyType, DeferredItem<dev.mirny.zarya.item.RadioKeyItem>> RADIO_KEYS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.chat.RadioKeyType.class);

    static {
        for (dev.mirny.zarya.common.chat.HeadsetKind kind : dev.mirny.zarya.common.chat.HeadsetKind.values()) {
            HEADSETS.put(kind, ITEMS.register(kind.itemId(),
                    () -> new dev.mirny.zarya.item.HeadsetItem(new Item.Properties().stacksTo(1), kind)));
        }
        for (dev.mirny.zarya.common.chat.RadioKeyType type : dev.mirny.zarya.common.chat.RadioKeyType.values()) {
            RADIO_KEYS.put(type, ITEMS.register("radio_key_" + type.id(),
                    () -> new dev.mirny.zarya.item.RadioKeyItem(new Item.Properties().stacksTo(1), type)));
        }
    }

    public static final java.util.Map<dev.mirny.zarya.common.chat.RadioChannel, DeferredBlock<dev.mirny.zarya.block.CommsServerBlock>> COMMS_SERVERS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.chat.RadioChannel.class);
    public static final java.util.List<DeferredItem<BlockItem>> COMMS_SERVER_ITEMS = new ArrayList<>();

    static {
        for (dev.mirny.zarya.common.chat.RadioChannel channel : dev.mirny.zarya.common.chat.RadioAccess.serverChannels()) {
            DeferredBlock<dev.mirny.zarya.block.CommsServerBlock> block = BLOCKS.registerBlock(
                    "comms_server_" + channel.name().toLowerCase(java.util.Locale.ROOT),
                    props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.COMMS_SERVER,
                            k -> new dev.mirny.zarya.block.CommsServerBlock(props, channel)),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
            COMMS_SERVERS.put(channel, block);
            COMMS_SERVER_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredBlock<dev.mirny.zarya.block.IntercomBlock> INTERCOM =
            BLOCKS.registerBlock("intercom", dev.mirny.zarya.block.IntercomBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> INTERCOM_ITEM = ITEMS.registerSimpleBlockItem(INTERCOM);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.IntercomBE>> INTERCOM_BE =
            BLOCK_ENTITIES.register("intercom", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.IntercomBE::new,
                    INTERCOM.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.KeycardAuthBlock> KEYCARD_AUTH =
            BLOCKS.registerBlock("keycard_auth", dev.mirny.zarya.block.KeycardAuthBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> KEYCARD_AUTH_ITEM = ITEMS.registerSimpleBlockItem(KEYCARD_AUTH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.KeycardAuthBE>> KEYCARD_AUTH_BE =
            BLOCK_ENTITIES.register("keycard_auth", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.KeycardAuthBE::new,
                    KEYCARD_AUTH.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.KeycardReaderBlock> KEYCARD_READER =
            BLOCKS.registerBlock("keycard_reader", dev.mirny.zarya.block.KeycardReaderBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion().noCollission()
                            .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> KEYCARD_READER_ITEM = ITEMS.registerSimpleBlockItem(KEYCARD_READER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.KeycardReaderBE>> KEYCARD_READER_BE =
            BLOCK_ENTITIES.register("keycard_reader", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.KeycardReaderBE::new,
                    KEYCARD_READER.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.WallButtonBlock> WALL_BUTTON =
            BLOCKS.registerBlock("wall_button", dev.mirny.zarya.block.WallButtonBlock::new,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion().noCollission()
                            .sound(SoundType.METAL).pushReaction(PushReaction.BLOCK));
    public static final DeferredItem<BlockItem> WALL_BUTTON_ITEM = ITEMS.registerSimpleBlockItem(WALL_BUTTON);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.WallButtonBE>> WALL_BUTTON_BE =
            BLOCK_ENTITIES.register("wall_button", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.WallButtonBE::new,
                    WALL_BUTTON.get()).build(null));
    public static final DeferredItem<dev.mirny.zarya.item.LinkingScrewdriverItem> LINKING_SCREWDRIVER = ITEMS.register("linking_screwdriver",
            () -> new dev.mirny.zarya.item.LinkingScrewdriverItem(new Item.Properties().stacksTo(1)));

    public static final java.util.Map<dev.mirny.zarya.common.ToolKind, DeferredItem<dev.mirny.zarya.item.ToolItem>> TOOLS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.ToolKind.class);

    static {
        for (dev.mirny.zarya.common.ToolKind kind : dev.mirny.zarya.common.ToolKind.values()) {
            TOOLS.put(kind, ITEMS.registerItem(kind.id, props -> new dev.mirny.zarya.item.ToolItem(props, kind),
                    new Item.Properties().stacksTo(kind == dev.mirny.zarya.common.ToolKind.CABLE_COIL ? 16 : 1)));
        }
    }

    public static final DeferredItem<Item> DIESEL_CAN = ITEMS.registerSimpleItem("diesel_can", new Item.Properties().stacksTo(16));
    public static final DeferredItem<dev.mirny.zarya.item.TabletItem> TABLET_DIRECTOR = ITEMS.registerItem("tablet_director", props -> new dev.mirny.zarya.item.TabletItem(props, dev.mirny.zarya.tablet.TabletKind.DIRECTOR), new Item.Properties().stacksTo(1));
    public static final java.util.Map<dev.mirny.zarya.access.Department, DeferredItem<dev.mirny.zarya.item.DoorRemoteItem>> DOOR_REMOTES = new java.util.EnumMap<>(dev.mirny.zarya.access.Department.class);
    public static final DeferredItem<dev.mirny.zarya.item.DoorRemoteItem> OMNI_DOOR_REMOTE = ITEMS.registerItem("omni_door_remote",
            props -> new dev.mirny.zarya.item.DoorRemoteItem(props, null), new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.WeaponBeaconItem> WEAPON_BEACON = ITEMS.registerItem("weapon_beacon",
            dev.mirny.zarya.item.WeaponBeaconItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.DoorjackItem> DOORJACK = ITEMS.registerItem("doorjack",
            dev.mirny.zarya.item.DoorjackItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> READER_BOARD = ITEMS.registerSimpleItem("reader_board", new Item.Properties().stacksTo(4));
    public static final DeferredItem<Item> BURNT_READER_BOARD = ITEMS.registerSimpleItem("burnt_reader_board", new Item.Properties().stacksTo(4));
    public static final java.util.Map<dev.mirny.zarya.common.MedicalSupply, DeferredItem<dev.mirny.zarya.item.MedicalItem>> MEDICAL_ITEMS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.MedicalSupply.class);

    static {
        for (dev.mirny.zarya.common.MedicalSupply supply : dev.mirny.zarya.common.MedicalSupply.values()) {
            MEDICAL_ITEMS.put(supply, ITEMS.registerItem(supply.id(), props -> new dev.mirny.zarya.item.MedicalItem(props, supply),
                    supply.uses > 1 ? new Item.Properties().durability(supply.uses) : new Item.Properties().stacksTo(supply.stack)));
        }
    }

    public static final java.util.Map<dev.mirny.zarya.common.ChemVessel, DeferredItem<dev.mirny.zarya.item.ChemItem>> CHEM_ITEMS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.ChemVessel.class);

    static {
        for (dev.mirny.zarya.common.ChemVessel vessel : dev.mirny.zarya.common.ChemVessel.values()) {
            CHEM_ITEMS.put(vessel, ITEMS.registerItem(vessel.id(), props -> new dev.mirny.zarya.item.ChemItem(vessel == dev.mirny.zarya.common.ChemVessel.EPIPEN ? props.component(CHEM_MIX.get(), dev.mirny.zarya.common.ChemMix.EPIPEN) : props, vessel),
                    new Item.Properties().stacksTo(vessel.stack)));
        }
    }

    public static final java.util.Map<dev.mirny.zarya.common.HypoKind, DeferredItem<dev.mirny.zarya.item.HyposprayItem>> HYPOSPRAYS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.HypoKind.class);

    static {
        for (dev.mirny.zarya.common.HypoKind kind : dev.mirny.zarya.common.HypoKind.values()) {
            HYPOSPRAYS.put(kind, ITEMS.registerItem(kind.id, props -> new dev.mirny.zarya.item.HyposprayItem(props, kind), new Item.Properties().stacksTo(1)));
        }
    }

    public static final DeferredItem<dev.mirny.zarya.item.ThermometerItem> THERMOMETER = ITEMS.registerItem("thermometer",
            dev.mirny.zarya.item.ThermometerItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.PillBottleItem> PILL_BOTTLE = ITEMS.registerItem("pill_bottle",
            dev.mirny.zarya.item.PillBottleItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.ChemKitItem> POISON_KIT = ITEMS.registerItem("poison_kit",
            dev.mirny.zarya.item.ChemKitItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.ChemKitItem> SURVIVAL_BOX = ITEMS.registerItem("survival_box",
            dev.mirny.zarya.item.ChemKitItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.ChemGuideItem> CHEM_GUIDE = ITEMS.registerItem("chem_guide",
            dev.mirny.zarya.item.ChemGuideItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> HOT_PLATE_BOARD = ITEMS.registerSimpleItem("hot_plate_board", new Item.Properties().stacksTo(4));
    public static final DeferredItem<Item> BURNT_HOT_PLATE_BOARD = ITEMS.registerSimpleItem("burnt_hot_plate_board", new Item.Properties().stacksTo(4));

    public static final DeferredItem<dev.mirny.zarya.item.StretcherItem> STRETCHER_ITEM = ITEMS.registerItem("stretcher",
            dev.mirny.zarya.item.StretcherItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.DefibPaddlesItem> DEFIB_PADDLES = ITEMS.registerItem("defib_paddles",
            dev.mirny.zarya.item.DefibPaddlesItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.HealthAnalyzerItem> HEALTH_ANALYZER = ITEMS.registerItem("health_analyzer",
            dev.mirny.zarya.item.HealthAnalyzerItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MEGAPHONE = ITEMS.registerSimpleItem("megaphone", new Item.Properties().stacksTo(1));

    static {
        for (dev.mirny.zarya.access.Department department : dev.mirny.zarya.access.Department.values()) {
            if (department == dev.mirny.zarya.access.Department.NONE) continue;
            DOOR_REMOTES.put(department, ITEMS.registerItem(department.getSerializedName() + "_door_remote",
                    props -> new dev.mirny.zarya.item.DoorRemoteItem(props, department), new Item.Properties().stacksTo(1)));
        }
    }

    public static final DeferredItem<dev.mirny.zarya.item.TabletItem> TABLET_RO = ITEMS.registerItem("tablet_ro", props -> new dev.mirny.zarya.item.TabletItem(props, dev.mirny.zarya.tablet.TabletKind.REACTOR), new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.TabletItem> TABLET_CREW = ITEMS.registerItem("tablet_crew", props -> new dev.mirny.zarya.item.TabletItem(props, dev.mirny.zarya.tablet.TabletKind.CREW), new Item.Properties().stacksTo(1));

    public static final List<DeferredBlock<GeneratorBlock>> GENERATOR_BLOCKS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> GENERATOR_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < ReactorConstants.GENERATORS; i++) {
            int index = i;
            DeferredBlock<GeneratorBlock> block = BLOCKS.registerBlock("generator_" + (char) ('a' + i),
                    props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.GENERATOR, k -> new GeneratorBlock(props, index)),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
            GENERATOR_BLOCKS.add(block);
            GENERATOR_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredBlock<TransformerBlock> TRANSFORMER_BLOCK = BLOCKS.registerBlock("transformer",
            props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.TRANSFORMER, k -> new TransformerBlock(props)),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> TRANSFORMER_ITEM = ITEMS.registerSimpleBlockItem(TRANSFORMER_BLOCK);
    public static final DeferredBlock<dev.mirny.zarya.block.ShopTerminalBlock> SHOP_TERMINAL_BLOCK = BLOCKS.registerBlock("shop_terminal",
            dev.mirny.zarya.block.ShopTerminalBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SHOP_TERMINAL_ITEM = ITEMS.registerSimpleBlockItem(SHOP_TERMINAL_BLOCK);
    public static final java.util.Map<dev.mirny.zarya.common.RepairPart, DeferredItem<dev.mirny.zarya.item.RepairPartItem>> REPAIR_PARTS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.RepairPart.class);

    static {
        for (dev.mirny.zarya.common.RepairPart part : dev.mirny.zarya.common.RepairPart.values()) {
            REPAIR_PARTS.put(part, ITEMS.registerItem(part.item, props -> new dev.mirny.zarya.item.RepairPartItem(props, part),
                    new Item.Properties().stacksTo(part == dev.mirny.zarya.common.RepairPart.CONTACT_MODULE ? 1 : 4)));
        }
    }

    public static final DeferredItem<Item> SPENT_TRANSFORMER_PART = ITEMS.registerSimpleItem("spent_transformer_part", new Item.Properties().stacksTo(1));
    public static final DeferredItem<dev.mirny.zarya.item.RepairPartItem> TRANSFORMER_PART =
            REPAIR_PARTS.get(dev.mirny.zarya.common.RepairPart.CONTACT_MODULE);
    public static final DeferredItem<Item> HARD_DISK = ITEMS.registerSimpleItem("comms_hard_disk", new Item.Properties().stacksTo(1));

    public static final List<DeferredBlock<dev.mirny.zarya.block.MachineBlock>> PUMP_SPOTS = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> PUMP_SPOT_ITEMS = new ArrayList<>();

    static {
        for (int i = 0; i < ReactorConstants.PUMPS; i++) {
            int pump = i;
            for (dev.mirny.zarya.block.MachineKind kind : new dev.mirny.zarya.block.MachineKind[]{dev.mirny.zarya.block.MachineKind.PUMP_BEARING,
                    dev.mirny.zarya.block.MachineKind.PUMP_TERMINAL_BOX, dev.mirny.zarya.block.MachineKind.PUMP_CASING}) {
                DeferredBlock<dev.mirny.zarya.block.MachineBlock> block = BLOCKS.registerBlock("pump_" + (101 + i) + "_" + kind.model.substring(5),
                        props -> dev.mirny.zarya.block.MachineBlock.of(kind, k -> new dev.mirny.zarya.block.PumpSpotBlock(props, k, pump)),
                        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
                PUMP_SPOTS.add(block);
                PUMP_SPOT_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
            }
        }
    }

    public static final DeferredBlock<dev.mirny.zarya.block.MachineBlock> COOLANT_PIPE = BLOCKS.registerBlock("coolant_pipe",
            props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.COOLANT_PIPE,
                    k -> new dev.mirny.zarya.block.MachineBlock.Plain(props, k)),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> COOLANT_PIPE_ITEM = ITEMS.registerSimpleBlockItem(COOLANT_PIPE);
    public static final DeferredBlock<dev.mirny.zarya.block.MachineBlock> COOLANT_PIPE_VERTICAL = BLOCKS.registerBlock("coolant_pipe_vertical",
            props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.COOLANT_PIPE_VERTICAL,
                    k -> new dev.mirny.zarya.block.MachineBlock.Plain(props, k)),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL));
    public static final DeferredItem<BlockItem> COOLANT_PIPE_VERTICAL_ITEM = ITEMS.registerSimpleBlockItem(COOLANT_PIPE_VERTICAL);

    public static final DeferredBlock<dev.mirny.zarya.block.MachineBlock> SELF_DESTRUCT = BLOCKS.registerBlock("self_destruct",
            props -> dev.mirny.zarya.block.MachineBlock.of(dev.mirny.zarya.block.MachineKind.SELF_DESTRUCT,
                    k -> new dev.mirny.zarya.block.MachineBlock.Plain(props, k)),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F));
    public static final DeferredItem<BlockItem> SELF_DESTRUCT_ITEM = ITEMS.registerSimpleBlockItem(SELF_DESTRUCT);
    public static final java.util.Map<dev.mirny.zarya.block.MachineKind, DeferredBlock<dev.mirny.zarya.block.MachineBlock>> MEDICAL_MACHINES =
            new java.util.EnumMap<>(dev.mirny.zarya.block.MachineKind.class);
    public static final List<DeferredItem<BlockItem>> MEDICAL_MACHINE_ITEMS = new ArrayList<>();

    static {
        for (dev.mirny.zarya.block.MachineKind kind : dev.mirny.zarya.block.MachineKind.values()) {
            if (!kind.medical()) continue;
            DeferredBlock<dev.mirny.zarya.block.MachineBlock> block = BLOCKS.registerBlock(kind.model,
                    props -> dev.mirny.zarya.block.MachineBlock.of(kind, k -> new dev.mirny.zarya.block.MachineBlock.Plain(props, k)),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL)
                            .isSuffocating((state, level, pos) -> !kind.holdsPeople() && state.blocksMotion() && state.isCollisionShapeFullBlock(level, pos))
                            .isViewBlocking((state, level, pos) -> !kind.holdsPeople() && state.blocksMotion() && state.isCollisionShapeFullBlock(level, pos)));
            MEDICAL_MACHINES.put(kind, block);
            MEDICAL_MACHINE_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
        }
    }

    public static final DeferredItem<dev.mirny.zarya.item.NukeDiskItem> NUKE_DISK = ITEMS.registerItem("nuke_disk",
            dev.mirny.zarya.item.NukeDiskItem::new, new Item.Properties().stacksTo(1).fireResistant());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.MachineBE>> MACHINE_BE =
            BLOCK_ENTITIES.register("machine", () -> {
                List<Block> all = new ArrayList<>();
                GENERATOR_BLOCKS.forEach(b -> all.add(b.get()));
                all.add(TRANSFORMER_BLOCK.get());
                COMMS_SERVERS.values().forEach(b -> all.add(b.get()));
                PUMP_SPOTS.forEach(b -> all.add(b.get()));
                all.add(COOLANT_PIPE.get());
                all.add(COOLANT_PIPE_VERTICAL.get());
                all.add(SELF_DESTRUCT.get());
                MEDICAL_MACHINES.values().forEach(b -> all.add(b.get()));
                return BlockEntityType.Builder.of(dev.mirny.zarya.block.MachineBE::create, all.toArray(Block[]::new)).build(null);
            });
    public static final java.util.Map<dev.mirny.zarya.common.CyclotronParts.Kind, DeferredItem<? extends Item>> CYCLOTRON_PART_ITEMS =
            new java.util.EnumMap<>(dev.mirny.zarya.common.CyclotronParts.Kind.class);

    static {
        CYCLOTRON_PART_ITEMS.put(dev.mirny.zarya.common.CyclotronParts.Kind.PIPE,
                ITEMS.registerSimpleItem("cyclotron_pipe_section", new Item.Properties().stacksTo(4)));
        CYCLOTRON_PART_ITEMS.put(dev.mirny.zarya.common.CyclotronParts.Kind.JUNCTION,
                ITEMS.registerSimpleItem("cyclotron_fuse_set", new Item.Properties().stacksTo(3)));
        CYCLOTRON_PART_ITEMS.put(dev.mirny.zarya.common.CyclotronParts.Kind.CABLES,
                TOOLS.get(dev.mirny.zarya.common.ToolKind.CABLE_COIL));
        ITEMS.addAlias(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "cyclotron_cable_run"), net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ZaryaMod.ID, "cable_coil"));
        CYCLOTRON_PART_ITEMS.put(dev.mirny.zarya.common.CyclotronParts.Kind.RF_DRIVE,
                ITEMS.registerSimpleItem("cyclotron_rf_module", new Item.Properties().stacksTo(1)));
    }

    private static net.minecraft.resources.ResourceLocation named(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    static {
        for (String[] merged : new String[][]{{"comms_console_reactor", "comms_console_engineering"}, {"job_spawn_reactor_technician", "job_spawn_reactor_operator"},
                {"panel_cbl_1_4", "panel_startup"}, {"panel_cbl_5_8", "panel_chamber"}, {"panel_thermal", "panel_compressors"}, {"panel_coolant", "panel_main_pumps"},
                {"panel_auxiliary", "panel_electrical"}, {"mass_1_coil", "mass"}, {"mass_2_coil", "mass"}}) {
            BLOCKS.addAlias(named(merged[0]), named(merged[1]));
            ITEMS.addAlias(named(merged[0]), named(merged[1]));
        }
        ITEMS.addAlias(named("headset_reactor_ops"), named("headset_engineering"));
        ITEMS.addAlias(named("radio_key_reactor_ops"), named("radio_key_engineering"));
        ITEMS.addAlias(named("radio_key_head_reactor_ops"), named("radio_key_chief_engineer"));
        ITEMS.addAlias(named("reactor_operations_door_remote"), named("engineering_door_remote"));
    }

    public static final DeferredItem<Item> SPENT_RF_DRIVE = ITEMS.registerSimpleItem("spent_rf_drive", new Item.Properties().stacksTo(1));

    public static final List<DeferredBlock<dev.mirny.zarya.block.CyclotronRepairBlock>> CYCLOTRON_REPAIR = new ArrayList<>();
    public static final List<DeferredItem<BlockItem>> CYCLOTRON_REPAIR_ITEMS = new ArrayList<>();

    static {
        for (dev.mirny.zarya.common.CyclotronParts.Kind kind : dev.mirny.zarya.common.CyclotronParts.Kind.values()) {
            for (int i = 0; i < kind.count; i++) {
                int index = i;
                String id = "cyclotron_" + kind.id + (kind.count == 1 ? "" : "_" + (i + 1));
                DeferredBlock<dev.mirny.zarya.block.CyclotronRepairBlock> block = BLOCKS.registerBlock(id,
                        props -> new dev.mirny.zarya.block.CyclotronRepairBlock(props, kind, index, false), plate());
                CYCLOTRON_REPAIR.add(block);
                CYCLOTRON_REPAIR_ITEMS.add(ITEMS.registerSimpleBlockItem(block));
            }
        }
        DeferredBlock<dev.mirny.zarya.block.CyclotronRepairBlock> decor = BLOCKS.registerBlock("cyclotron_cables_decor",
                props -> new dev.mirny.zarya.block.CyclotronRepairBlock(props, dev.mirny.zarya.common.CyclotronParts.Kind.CABLES, 0, true), plate());
        CYCLOTRON_REPAIR.add(decor);
        CYCLOTRON_REPAIR_ITEMS.add(ITEMS.registerSimpleBlockItem(decor));
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CyclotronRepairBE>> CYCLOTRON_REPAIR_BE =
            BLOCK_ENTITIES.register("cyclotron_repair", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CyclotronRepairBE::new,
                    CYCLOTRON_REPAIR.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.CyclotronWindowBlock> CYCLOTRON_WINDOW =
            BLOCKS.registerBlock("cyclotron_beam_window", dev.mirny.zarya.block.CyclotronWindowBlock::new, plate());
    public static final DeferredItem<BlockItem> CYCLOTRON_WINDOW_ITEM = ITEMS.registerSimpleBlockItem(CYCLOTRON_WINDOW);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.CyclotronWindowBE>> CYCLOTRON_WINDOW_BE =
            BLOCK_ENTITIES.register("cyclotron_window", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.CyclotronWindowBE::new,
                    CYCLOTRON_WINDOW.get()).build(null));

    public static final DeferredItem<Item> FUEL_LINE_SECTION = ITEMS.registerSimpleItem("fuel_line_section", new Item.Properties().stacksTo(2));

    public static final DeferredItem<Item> CAPACITOR = ITEMS.registerSimpleItem("capacitor");
    public static final DeferredItem<Item> SPENT_CAPACITOR = ITEMS.registerSimpleItem("spent_capacitor");
    public static final DeferredItem<Item> ZONE_WAND = ITEMS.registerSimpleItem("zone_wand", new Item.Properties().stacksTo(1));

    public static final List<DeferredItem<Item>> FUEL_CELLS = new ArrayList<>();
    public static final DeferredItem<Item> EMPTY_FUEL_CELL = ITEMS.registerSimpleItem("empty_fuel_cell");
    public static final DeferredItem<Item> SPENT_FUEL_CELL = ITEMS.register("spent_fuel_cell",
            () -> new FuelCellItem(new Item.Properties(), null));

    static {
        for (CellType type : CellType.values()) {
            FUEL_CELLS.add(ITEMS.register("fuel_cell_" + type.name().toLowerCase(Locale.ROOT),
                    () -> new FuelCellItem(new Item.Properties(), type)));
        }
    }

    public static final DeferredBlock<CoolantReservoirBlock> COOLANT_RESERVOIR =
            BLOCKS.registerBlock("coolant_reservoir", CoolantReservoirBlock::new, plate());
    public static final DeferredItem<BlockItem> COOLANT_RESERVOIR_ITEM = ITEMS.registerSimpleBlockItem(COOLANT_RESERVOIR);

    public static final DeferredBlock<UnderfloorCoolantReservoirBlock> COOLANT_RESERVOIR_UNDERFLOOR =
            BLOCKS.registerBlock("coolant_reservoir_underfloor", UnderfloorCoolantReservoirBlock::new, plate());
    public static final DeferredItem<BlockItem> COOLANT_RESERVOIR_UNDERFLOOR_ITEM = ITEMS.registerSimpleBlockItem(COOLANT_RESERVOIR_UNDERFLOOR);

    public static final DeferredBlock<StatusScreenBlock> STATUS_SCREEN =
            BLOCKS.registerBlock("status_screen", StatusScreenBlock::new, plate());
    public static final DeferredItem<BlockItem> STATUS_SCREEN_ITEM = ITEMS.registerSimpleBlockItem(STATUS_SCREEN);

    public static final DeferredBlock<dev.mirny.zarya.block.FlowDiagramBlock> FLOW_DIAGRAM_4X2 =
            BLOCKS.registerBlock("flow_diagram_4x2", props -> new dev.mirny.zarya.block.FlowDiagramBlock(props, 4), plate());
    public static final DeferredItem<BlockItem> FLOW_DIAGRAM_4X2_ITEM = ITEMS.registerSimpleBlockItem(FLOW_DIAGRAM_4X2);
    public static final DeferredBlock<dev.mirny.zarya.block.FlowDiagramBlock> FLOW_DIAGRAM_3X2 =
            BLOCKS.registerBlock("flow_diagram_3x2", props -> new dev.mirny.zarya.block.FlowDiagramBlock(props, 3), plate());
    public static final DeferredItem<BlockItem> FLOW_DIAGRAM_3X2_ITEM = ITEMS.registerSimpleBlockItem(FLOW_DIAGRAM_3X2);
    public static final DeferredBlock<dev.mirny.zarya.block.FlowDiagramBlock> EOP_BOARD_3X2 =
            BLOCKS.registerBlock("eop_board_3x2", props -> new dev.mirny.zarya.block.FlowDiagramBlock(props, 3), plate());
    public static final DeferredItem<BlockItem> EOP_BOARD_3X2_ITEM = ITEMS.registerSimpleBlockItem(EOP_BOARD_3X2);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConsoleBE>> CONSOLE_BE =
            BLOCK_ENTITIES.register("console", () -> BlockEntityType.Builder.of(ConsoleBE::new,
                    CONSOLES.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantReservoirBE>> COOLANT_RESERVOIR_BE =
            BLOCK_ENTITIES.register("coolant_reservoir", () ->
                    BlockEntityType.Builder.of(CoolantReservoirBE::new, COOLANT_RESERVOIR.get(), COOLANT_RESERVOIR_UNDERFLOOR.get()).build(null));

    public static final DeferredBlock<dev.mirny.zarya.block.SurgeryConsoleBlock> SURGERY_CONSOLE =
            BLOCKS.registerBlock("surgery_console", dev.mirny.zarya.block.SurgeryConsoleBlock::new, plate());
    public static final DeferredItem<BlockItem> SURGERY_CONSOLE_ITEM = ITEMS.registerSimpleBlockItem(SURGERY_CONSOLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<dev.mirny.zarya.block.SurgeryConsoleBE>> SURGERY_CONSOLE_BE =
            BLOCK_ENTITIES.register("surgery_console", () -> BlockEntityType.Builder.of(dev.mirny.zarya.block.SurgeryConsoleBE::new,
                    SURGERY_CONSOLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StatusScreenBE>> STATUS_BE =
            BLOCK_ENTITIES.register("status_screen", () ->
                    BlockEntityType.Builder.of(StatusScreenBE::new, STATUS_SCREEN.get()).build(null));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("zarya", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("Project ZARYA"))
                    .icon(() -> MONITOR_ITEMS.get(0).get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        MONITOR_ITEMS.forEach(item -> output.accept(item.get()));
                        CONSOLE_ITEMS.forEach(item -> output.accept(item.get()));
                        COMMS_CONSOLE_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(SURGERY_CONSOLE_ITEM.get());
                        RACK_ITEMS.forEach(item -> output.accept(item.get()));
                        VALVE_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(REACTOR_CORE_ITEM.get());
                        output.accept(CORE_COLUMN_LOWER_ITEM.get());
                        output.accept(CORE_COLUMN_UPPER_ITEM.get());
                        MRSA_ITEMS.forEach(item -> output.accept(item.get()));
                        QPU_MOUNT_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(QPU.get());
                        output.accept(CRATE_ITEM.get());
                        output.accept(STAMP_GRANTED.get());
                        output.accept(STAMP_DENIED.get());
                        output.accept(CRATE_SPAWN_ITEM.get());
                        output.accept(SPENT_QPU.get());
                        output.accept(QCC.get());
                        output.accept(QPU_SYNTHESIZER_ITEM.get());
                        output.accept(MRSA_EXHAUST_ITEM.get());
                        output.accept(MRSA_EXHAUST_FULL_ITEM.get());
                        output.accept(CYCLOTRON_EXHAUST_ITEM.get());
                        output.accept(MASS_COIL_ITEM.get());
                        BREAKER_CORE_ITEMS.forEach(item -> output.accept(item.get()));
                        CBL_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(ALERT_BEACON_ITEM.get());
                        output.accept(ALERT_BEACON_OFFSET_ITEM.get());
                        output.accept(CYCLOTRON_BEACON_ITEM.get());
                        output.accept(DULL_IRON_VENT_PANEL_ITEM.get());
                        output.accept(HOLOGRAM_BARRIER_ITEM.get());
                        output.accept(CROSSING_HOLOGRAM_ITEM.get());
                        output.accept(THERMITE_PANEL_ITEM.get());
                        output.accept(HYDRAULIC_LIFT_ITEM.get());
                        output.accept(TARTARUS_SEAL_ITEM.get());
                        output.accept(SEAL_AUTHORIZE_A_ITEM.get());
                        output.accept(SEAL_AUTHORIZE_B_ITEM.get());
                        output.accept(SEAL_OPEN_OUTPUT_ITEM.get());
                        output.accept(SEAL_FULLY_OPEN_OUTPUT_ITEM.get());
                        SWITCHGEAR_ITEMS.forEach(item -> output.accept(item.get()));
                        GENERATOR_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(DIESEL_CAN.get());
                        TOOLS.values().forEach(item -> output.accept(item.get()));
                        output.accept(KEYCARD_READER_ITEM.get());
                        output.accept(DEBUG_SCREWDRIVER.get());
                        output.accept(WALL_BUTTON_ITEM.get());
                        output.accept(LINKING_SCREWDRIVER.get());
                        output.accept(ID_CARD.get());
                        output.accept(ID_CARD_SILVER.get());
                        output.accept(ID_CARD_GOLD.get());
                        output.accept(TABLET_DIRECTOR.get());
                        output.accept(TABLET_RO.get());
                        output.accept(TABLET_CREW.get());
                        DOOR_REMOTES.values().forEach(item -> output.accept(item.get()));
                        output.accept(OMNI_DOOR_REMOTE.get());
                        output.accept(MEGAPHONE.get());
                        output.accept(HEALTH_ANALYZER.get());
                        MEDICAL_MACHINE_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(STRETCHER_ITEM.get());
                        MEDICAL_ITEMS.values().forEach(item -> output.accept(item.get()));
                        CHEM_ITEMS.values().forEach(item -> output.accept(item.get()));
                        HYPOSPRAYS.values().forEach(item -> output.accept(item.get()));
                        output.accept(PILL_BOTTLE.get());
                        output.accept(THERMOMETER.get());
                        output.accept(CHEM_GUIDE.get());
                        output.accept(MOP.get());
                        output.accept(POISON_KIT.get());
                        output.accept(SURVIVAL_BOX.get());
                        output.accept(HOT_PLATE_BOARD.get());
                        output.accept(BURNT_HOT_PLATE_BOARD.get());
                        output.accept(DOORJACK.get());
                        output.accept(READER_BOARD.get());
                        output.accept(BURNT_READER_BOARD.get());
                        output.accept(WEAPON_BEACON.get());
                        output.accept(INTERCOM_ITEM.get());
                        output.accept(KEYCARD_AUTH_ITEM.get());
                        COMMS_SERVER_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(TRANSFORMER_ITEM.get());
                        output.accept(SHOP_TERMINAL_ITEM.get());
                        REPAIR_PARTS.values().forEach(item -> output.accept(item.get()));
                        output.accept(SPENT_TRANSFORMER_PART.get());
                        PUMP_SPOT_ITEMS.forEach(item -> output.accept(item.get()));
                        output.accept(COOLANT_PIPE_ITEM.get());
                        output.accept(COOLANT_PIPE_VERTICAL_ITEM.get());
                        output.accept(SELF_DESTRUCT_ITEM.get());
                        output.accept(NUKE_DISK.get());
                        output.accept(FUEL_LINE_SECTION.get());
                        for (DeferredItem<BlockItem> item : CYCLOTRON_REPAIR_ITEMS) output.accept(item.get());
                        output.accept(CYCLOTRON_WINDOW_ITEM.get());
                        CYCLOTRON_PART_ITEMS.forEach((kind, item) -> {
                            if (kind != dev.mirny.zarya.common.CyclotronParts.Kind.CABLES) output.accept(item.get());
                        });
                        output.accept(SPENT_RF_DRIVE.get());
                        output.accept(CAPACITOR.get());
                        output.accept(SPENT_CAPACITOR.get());
                        output.accept(ZONE_WAND.get());
                        FUEL_CELLS.forEach(item -> output.accept(item.get()));
                        output.accept(EMPTY_FUEL_CELL.get());
                        output.accept(SPENT_FUEL_CELL.get());
                        output.accept(COOLANT_RESERVOIR_ITEM.get());
                        output.accept(COOLANT_RESERVOIR_UNDERFLOOR_ITEM.get());
                        output.accept(STATUS_SCREEN_ITEM.get());
                        output.accept(FLOW_DIAGRAM_4X2_ITEM.get());
                        output.accept(FLOW_DIAGRAM_3X2_ITEM.get());
                        output.accept(EOP_BOARD_3X2_ITEM.get());
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SCREENS = TABS.register("zarya_screens", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("ZARYA Screens"))
                    .icon(() -> MINI_MONITOR_ITEMS.get(0).get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        MINI_MONITOR_ITEMS.forEach(item -> output.accept(item.get()));
                        MINI_SCREEN_ITEMS.forEach(item -> output.accept(item.get()));
                        DATUM_DISPLAY_ITEMS.forEach(item -> output.accept(item.get()));
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SIGNALS_TAB = TABS.register("zarya_signals", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("ZARYA Signals"))
                    .icon(() -> SIGNAL_ITEMS.get(0).get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        SIGNAL_ITEMS.forEach(item -> output.accept(item.get()));
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RADIOS_TAB = TABS.register("zarya_radios", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("Zarya Radios"))
                    .icon(() -> HEADSETS.get(dev.mirny.zarya.common.chat.HeadsetKind.COMMAND_ALT).get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        for (DeferredItem<dev.mirny.zarya.item.HeadsetItem> item : HEADSETS.values()) output.accept(item.get());
                        for (dev.mirny.zarya.common.chat.RadioLoadouts.Loadout preset : dev.mirny.zarya.common.chat.RadioLoadouts.presets()) {
                            output.accept(dev.mirny.zarya.item.HeadsetItem.create(preset.kind(), preset.keys()));
                        }
                        RADIO_KEYS.values().forEach(item -> output.accept(item.get()));
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LOCKERS_TAB = TABS.register("zarya_lockers", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("Zarya Lockers"))
                    .icon(() -> LOCKER_ITEMS.get(1).get().getDefaultInstance())
                    .displayItems((params, output) -> LOCKER_ITEMS.forEach(item -> output.accept(item.get())))
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> JOB_SPAWNS_TAB = TABS.register("zarya_job_spawns", () ->
            CreativeModeTab.builder()
                    .title(Component.literal("Job Spawns"))
                    .icon(() -> JOB_SPAWN_ITEMS.get(0).get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(INTERMEDIATE_TELEPORTER_ITEM.get());
                        output.accept(LOBBY_MENU_ITEM.get());
                        JOB_SPAWN_ITEMS.forEach(item -> output.accept(item.get()));
                    })
                    .build());

    private static void letStampsWorkInAdventure(net.neoforged.neoforge.event.ModifyDefaultComponentsEvent event) {
        AdventureModePredicate canUseOnCrate = new AdventureModePredicate(
                List.of(BlockPredicate.Builder.block().of(CRATE.get()).build()), false);
        event.modify(STAMP_GRANTED, builder -> builder.set(DataComponents.CAN_PLACE_ON, canUseOnCrate));
        event.modify(STAMP_DENIED, builder -> builder.set(DataComponents.CAN_PLACE_ON, canUseOnCrate));
    }

    public ZaryaMod(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ENTITY_TYPES.register(modBus);
        modBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> e.put(SLEEPER.get(), dev.mirny.zarya.entity.SleeperEntity.attributes().build()));
        TABS.register(modBus);
        DATA_COMPONENTS.register(modBus);
        ATTACHMENT_TYPES.register(modBus);
        MENUS.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        modBus.addListener(ZaryaMod::registerPayloads);
        modBus.addListener(ZaryaMod::letStampsWorkInAdventure);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(version());
        registrar.playToClient(dev.mirny.zarya.net.CommsViewPayload.TYPE, dev.mirny.zarya.net.CommsViewPayload.CODEC, dev.mirny.zarya.net.CommsViewPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.CommsActionPayload.TYPE, dev.mirny.zarya.net.CommsActionPayload.CODEC, dev.mirny.zarya.net.CommsActionPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.DrapePayload.TYPE, dev.mirny.zarya.net.DrapePayload.CODEC, dev.mirny.zarya.net.DrapePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.DrapesPayload.TYPE, dev.mirny.zarya.net.DrapesPayload.CODEC, dev.mirny.zarya.net.DrapesPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.HypoSprayPayload.TYPE, dev.mirny.zarya.net.HypoSprayPayload.CODEC, dev.mirny.zarya.net.HypoSprayPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ChemLabelPayload.TYPE, dev.mirny.zarya.net.ChemLabelPayload.CODEC, dev.mirny.zarya.net.ChemLabelPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ChemLabelOpenPayload.TYPE, dev.mirny.zarya.net.ChemLabelOpenPayload.CODEC, dev.mirny.zarya.net.ChemLabelOpenPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.TabletActionPayload.TYPE, dev.mirny.zarya.net.TabletActionPayload.CODEC, dev.mirny.zarya.net.TabletActionPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.TabletViewPayload.TYPE, dev.mirny.zarya.net.TabletViewPayload.CODEC, dev.mirny.zarya.net.TabletViewPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ChemGuidePayload.TYPE, dev.mirny.zarya.net.ChemGuidePayload.CODEC, dev.mirny.zarya.net.ChemGuidePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.RequisitionViewPayload.TYPE, dev.mirny.zarya.net.RequisitionViewPayload.CODEC, dev.mirny.zarya.net.RequisitionViewPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CommsBannerPayload.TYPE, dev.mirny.zarya.net.CommsBannerPayload.CODEC, dev.mirny.zarya.net.CommsBannerPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.PlantPayload.TYPE, dev.mirny.zarya.net.PlantPayload.CODEC, dev.mirny.zarya.net.PlantPayload::handle);
        registrar.playToClient(SnapshotPayload.TYPE, SnapshotPayload.CODEC, SnapshotPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ShiftPayload.TYPE, dev.mirny.zarya.net.ShiftPayload.CODEC, dev.mirny.zarya.net.ShiftPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ShiftEndPayload.TYPE, dev.mirny.zarya.net.ShiftEndPayload.CODEC, dev.mirny.zarya.net.ShiftEndPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ShiftContinuePayload.TYPE, dev.mirny.zarya.net.ShiftContinuePayload.CODEC, dev.mirny.zarya.net.ShiftContinuePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.JobListPayload.TYPE, dev.mirny.zarya.net.JobListPayload.CODEC, dev.mirny.zarya.net.JobListPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.IntermissionPayload.TYPE, dev.mirny.zarya.net.IntermissionPayload.CODEC, dev.mirny.zarya.net.IntermissionPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.IntermissionActionPayload.TYPE, dev.mirny.zarya.net.IntermissionActionPayload.CODEC, dev.mirny.zarya.net.IntermissionActionPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CharacterPayload.TYPE, dev.mirny.zarya.net.CharacterPayload.CODEC, dev.mirny.zarya.net.CharacterPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.CharacterActionPayload.TYPE, dev.mirny.zarya.net.CharacterActionPayload.CODEC, dev.mirny.zarya.net.CharacterActionPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.JobSelectPayload.TYPE, dev.mirny.zarya.net.JobSelectPayload.CODEC, dev.mirny.zarya.net.JobSelectPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.AdminPayload.TYPE, dev.mirny.zarya.net.AdminPayload.CODEC, dev.mirny.zarya.net.AdminPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.FollowSoundPayload.TYPE, dev.mirny.zarya.net.FollowSoundPayload.CODEC, dev.mirny.zarya.net.FollowSoundPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.NukePayload.TYPE, dev.mirny.zarya.net.NukePayload.CODEC, dev.mirny.zarya.net.NukePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CyclotronPayload.TYPE, dev.mirny.zarya.net.CyclotronPayload.CODEC, dev.mirny.zarya.net.CyclotronPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.BuildRightsPayload.TYPE, dev.mirny.zarya.net.BuildRightsPayload.CODEC, dev.mirny.zarya.net.BuildRightsPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.SealPayload.TYPE, dev.mirny.zarya.net.SealPayload.CODEC, dev.mirny.zarya.net.SealPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.SynthPayload.TYPE, dev.mirny.zarya.net.SynthPayload.CODEC, dev.mirny.zarya.net.SynthPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ChemReadingPayload.TYPE, dev.mirny.zarya.net.ChemReadingPayload.CODEC, dev.mirny.zarya.net.ChemReadingPayload::handle);
        registrar.playBidirectional(dev.mirny.zarya.net.SuitSensorsPayload.TYPE, dev.mirny.zarya.net.SuitSensorsPayload.CODEC, dev.mirny.zarya.net.SuitSensorsPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CrewMonitorPayload.TYPE, dev.mirny.zarya.net.CrewMonitorPayload.CODEC, dev.mirny.zarya.net.CrewMonitorPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.BodyVitalsPayload.TYPE, dev.mirny.zarya.net.BodyVitalsPayload.CODEC, dev.mirny.zarya.net.BodyVitalsPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.VitalsPayload.TYPE, dev.mirny.zarya.net.VitalsPayload.CODEC, dev.mirny.zarya.net.VitalsPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ScreenEffectsPayload.TYPE, dev.mirny.zarya.net.ScreenEffectsPayload.CODEC, dev.mirny.zarya.net.ScreenEffectsPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CorpseHotbarPayload.TYPE, dev.mirny.zarya.net.CorpseHotbarPayload.CODEC, dev.mirny.zarya.net.CorpseHotbarPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.LeaveCorpsePayload.TYPE, dev.mirny.zarya.net.LeaveCorpsePayload.CODEC, dev.mirny.zarya.net.LeaveCorpsePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.BodyStatePayload.TYPE, dev.mirny.zarya.net.BodyStatePayload.CODEC, dev.mirny.zarya.net.BodyStatePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.CyclotronDosePayload.TYPE, dev.mirny.zarya.net.CyclotronDosePayload.CODEC, dev.mirny.zarya.net.CyclotronDosePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.PullPayload.TYPE, dev.mirny.zarya.net.PullPayload.CODEC, dev.mirny.zarya.net.PullPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ChemBurstPayload.TYPE, dev.mirny.zarya.net.ChemBurstPayload.CODEC, dev.mirny.zarya.net.ChemBurstPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ExplosionPayload.TYPE, dev.mirny.zarya.net.ExplosionPayload.CODEC, dev.mirny.zarya.net.ExplosionPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.HallucinationFigurePayload.TYPE, dev.mirny.zarya.net.HallucinationFigurePayload.CODEC, dev.mirny.zarya.net.HallucinationFigurePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.KnockdownPayload.TYPE, dev.mirny.zarya.net.KnockdownPayload.CODEC, dev.mirny.zarya.net.KnockdownPayload::handle);
        registrar.playBidirectional(dev.mirny.zarya.net.BodyShapePayload.TYPE, dev.mirny.zarya.net.BodyShapePayload.CODEC, dev.mirny.zarya.net.BodyShapePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.NeckBreakPayload.TYPE, dev.mirny.zarya.net.NeckBreakPayload.CODEC, dev.mirny.zarya.net.NeckBreakPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.AuroraStatePayload.TYPE, dev.mirny.zarya.net.AuroraStatePayload.CODEC, dev.mirny.zarya.net.AuroraStatePayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.GrabActionPayload.TYPE, dev.mirny.zarya.net.GrabActionPayload.CODEC, dev.mirny.zarya.net.GrabActionPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ShockwavePayload.TYPE, dev.mirny.zarya.net.ShockwavePayload.CODEC, dev.mirny.zarya.net.ShockwavePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ButtonConfigOpenPayload.TYPE, dev.mirny.zarya.net.ButtonConfigOpenPayload.CODEC, dev.mirny.zarya.net.ButtonConfigOpenPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ReaderConfigOpenPayload.TYPE, dev.mirny.zarya.net.ReaderConfigOpenPayload.CODEC, dev.mirny.zarya.net.ReaderConfigOpenPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.InspectRequestPayload.TYPE, dev.mirny.zarya.net.InspectRequestPayload.CODEC, dev.mirny.zarya.net.InspectRequestPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.InspectReplyPayload.TYPE, dev.mirny.zarya.net.InspectReplyPayload.CODEC, dev.mirny.zarya.net.InspectReplyPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ButtonConfigSavePayload.TYPE, dev.mirny.zarya.net.ButtonConfigSavePayload.CODEC, dev.mirny.zarya.net.ButtonConfigSavePayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ReaderConfigSavePayload.TYPE, dev.mirny.zarya.net.ReaderConfigSavePayload.CODEC, dev.mirny.zarya.net.ReaderConfigSavePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ZonesPayload.TYPE, dev.mirny.zarya.net.ZonesPayload.CODEC, dev.mirny.zarya.net.ZonesPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ZoneSelectionPayload.TYPE, dev.mirny.zarya.net.ZoneSelectionPayload.CODEC, dev.mirny.zarya.net.ZoneSelectionPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ZoneBordersPayload.TYPE, dev.mirny.zarya.net.ZoneBordersPayload.CODEC, dev.mirny.zarya.net.ZoneBordersPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.AlarmPayload.TYPE, dev.mirny.zarya.net.AlarmPayload.CODEC, dev.mirny.zarya.net.AlarmPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.IntercomSpeakPayload.TYPE, dev.mirny.zarya.net.IntercomSpeakPayload.CODEC, dev.mirny.zarya.net.IntercomSpeakPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ChatLinePayload.TYPE, dev.mirny.zarya.net.ChatLinePayload.CODEC, dev.mirny.zarya.net.ChatLinePayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.RadioBypassPayload.TYPE, dev.mirny.zarya.net.RadioBypassPayload.CODEC, dev.mirny.zarya.net.RadioBypassPayload::handle);
        registrar.configurationToClient(dev.mirny.zarya.net.AuthHelloPayload.TYPE, dev.mirny.zarya.net.AuthHelloPayload.CODEC, dev.mirny.zarya.net.AuthHelloPayload::handle);
        registrar.configurationToServer(dev.mirny.zarya.net.AuthKeyPayload.TYPE, dev.mirny.zarya.net.AuthKeyPayload.CODEC, dev.mirny.zarya.net.AuthKeyPayload::handle);
        registrar.configurationToServer(dev.mirny.zarya.net.AuthSubmitPayload.TYPE, dev.mirny.zarya.net.AuthSubmitPayload.CODEC, dev.mirny.zarya.net.AuthSubmitPayload::handle);
        registrar.configurationToClient(dev.mirny.zarya.net.AuthResultPayload.TYPE, dev.mirny.zarya.net.AuthResultPayload.CODEC, dev.mirny.zarya.net.AuthResultPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ModelChunkPayload.TYPE, dev.mirny.zarya.net.ModelChunkPayload.CODEC, dev.mirny.zarya.net.ModelChunkPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ModelRequestPayload.TYPE, dev.mirny.zarya.net.ModelRequestPayload.CODEC, dev.mirny.zarya.net.ModelRequestPayload::handle);
        registrar.playToServer(dev.mirny.zarya.net.ModelPingSendPayload.TYPE, dev.mirny.zarya.net.ModelPingSendPayload.CODEC, dev.mirny.zarya.net.ModelPingSendPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ModelRosterPayload.TYPE, dev.mirny.zarya.net.ModelRosterPayload.CODEC, dev.mirny.zarya.net.ModelRosterPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ModelChangedPayload.TYPE, dev.mirny.zarya.net.ModelChangedPayload.CODEC, dev.mirny.zarya.net.ModelChangedPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ModelDataPayload.TYPE, dev.mirny.zarya.net.ModelDataPayload.CODEC, dev.mirny.zarya.net.ModelDataPayload::handle);
        registrar.playToClient(dev.mirny.zarya.net.ModelPingPayload.TYPE, dev.mirny.zarya.net.ModelPingPayload.CODEC, dev.mirny.zarya.net.ModelPingPayload::handle);
    }
}
